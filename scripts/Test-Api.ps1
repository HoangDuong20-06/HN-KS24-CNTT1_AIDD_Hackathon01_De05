#requires -Version 5.1
[CmdletBinding()]
param(
    [uri]$BaseUri = 'http://127.0.0.1:8080',
    [switch]$DisposableSeed,
    [string]$EvidencePath = (Join-Path ([IO.Path]::GetTempPath()) 'cateringbox-phase5-api.md'),
    [string]$MySqlClient,
    [int]$MySqlPort,
    [string]$MySqlUser = 'root',
    [string]$IsolatedDataDirectory
)

$ErrorActionPreference = 'Stop'
if (!$DisposableSeed -or !$BaseUri.IsLoopback) {
    throw 'Pass -DisposableSeed only for a fresh, disposable copy of the starter-kit on localhost.'
}
$withSql = [bool]$MySqlClient
if ($withSql -and (!$IsolatedDataDirectory -or $MySqlPort -le 0 -or $MySqlPort -eq 3306)) {
    throw 'SQL fixtures require an isolated datadir and an explicit non-default MySQL port.'
}

Add-Type -AssemblyName System.Net.Http
$transport = [System.Net.Http.HttpClientHandler]::new()
$transport.UseProxy = $false
$client = [System.Net.Http.HttpClient]::new($transport)
$client.BaseAddress = $BaseUri
$client.Timeout = [TimeSpan]::FromSeconds(12)
$lines = [System.Collections.Generic.List[string]]::new()

function Assert-Equal($Actual, $Expected, [string]$Case) {
    if ("$Actual" -cne "$Expected") { throw "$Case expected [$Expected], got [$Actual]" }
}

function Invoke-Api([string]$Method, [string]$Route, [int]$Expected, $Payload = $null) {
    $request = [System.Net.Http.HttpRequestMessage]::new(
        [System.Net.Http.HttpMethod]::new($Method), $Route)
    $response = $null
    try {
        $body = ''
        if ($null -ne $Payload) {
            $body = if ($Payload -is [string]) { $Payload } else { ConvertTo-Json -InputObject $Payload -Compress }
            $request.Content = [System.Net.Http.StringContent]::new($body, [Text.Encoding]::UTF8, 'application/json')
        }
        $lines.Add(("REQUEST $Method $Route $body").TrimEnd())
        $response = $client.SendAsync($request).GetAwaiter().GetResult()
        $status = [int]$response.StatusCode
        $raw = $response.Content.ReadAsStringAsync().GetAwaiter().GetResult()
        $lines.Add("HTTP $status $raw")
        Assert-Equal $status $Expected "$Method $Route"
        $data = ConvertFrom-Json -InputObject $raw
        if ($status -in 400, 404, 409) {
            Assert-Equal ($data.PSObject.Properties.Name -join ',') 'error' 'API error properties'
            if ($data.error -isnot [string] -or !$data.error) { throw 'Missing error message' }
        }
        return $data
    } finally {
        if ($response) { $response.Dispose() }
        $request.Dispose()
    }
}

function Invoke-Sql([string]$Query) {
    $arguments = @('--no-defaults','--protocol=TCP','--host=127.0.0.1',"--port=$MySqlPort","--user=$MySqlUser",
        '--database=cateringbox_db','--batch','--skip-column-names','--raw',"--execute=$Query")
    $output = & $MySqlClient @arguments
    if ($LASTEXITCODE -ne 0) { throw "mysql.exe failed with exit code $LASTEXITCODE" }
    $lines.Add("SQL $Query")
    foreach ($row in $output) { $lines.Add($row) }
    return $output
}

function New-Order([int]$Menu, [string]$Date, $Quantity, [int]$Expected = 201) {
    Invoke-Api POST '/api/orders' $Expected @{
        menuItemId = $Menu; deliveryDate = $Date; quantity = $Quantity; companyName = 'Phase 5 API QA'
    }
}

function Assert-Report($Report, [string]$Date, [string]$Values) {
    Assert-Equal $Report.date $Date 'Report date'
    Assert-Equal (@($Report.deliveredOrderCount, $Report.deliveredQuantity, $Report.occupancyRate, $Report.revenue) -join ',') $Values "Report $Date"
}

function Assert-Delivered($Result, [string]$Amounts) {
    $order = $Result.order
    Assert-Equal (@($order.lateMinutes, $order.serviceFee, $order.vatAmount, $order.totalAmount) -join ',') $Amounts 'Delivery charges'
    Assert-Equal $order.status 'DELIVERED' 'Delivery status'
    Assert-Equal $order.deliveredDate '2026-12-16' 'Delivered date'
}

function New-DeliveryFixture([long]$Base, [long]$Added = 0, [string]$Date = '2026-12-16', [string]$Status = 'CONFIRMED') {
    return [int](Invoke-Sql "INSERT INTO meal_orders (menu_item_id,company_name,delivery_date,quantity,unit_price,base_amount,added_amount,status) VALUES (1,'QA fixture','$Date',10,45000,$Base,$Added,'$Status'); SELECT LAST_INSERT_ID()")
}

try {
    $lines.Add(("Target {0}, UTC {1}" -f $BaseUri, [DateTime]::UtcNow.ToString('o')))
    Assert-Equal (Invoke-Api GET '/api/health' 200).today '2026-12-16' 'Seed TODAY'
    $menus = (Invoke-Api GET '/api/menu-items' 200).menuItems
    $seed = (Invoke-Api GET '/api/orders' 200).orders
    Assert-Equal ($seed.id -join ',') ((1..22) -join ',') 'Fresh starter-kit IDs'
    Assert-Equal ($menus.dailyLimit -join ',') '60,50,40,30,40,30' 'Fresh menu limits'
    Assert-Equal (($seed | Where-Object id -eq 2).status) 'PENDING' 'Fresh confirmation fixture'
    Assert-Equal (($seed | Where-Object id -eq 5).quantity) 40 'Fresh quantity fixture'
    Assert-Equal (($seed | Where-Object id -eq 1).status) 'CONFIRMED' 'Fresh delivery fixture'
    Assert-Report (Invoke-Api GET '/api/reports/daily?date=2026-12-15' 200) '2026-12-15' '4,100,40,5338000'
    if ($withSql) {
        $server = (Invoke-Sql 'SELECT @@port, @@datadir').Split([char]9)
        Assert-Equal $server[0] $MySqlPort 'Isolated MySQL port'
        $dataDirectory = (Resolve-Path -LiteralPath $IsolatedDataDirectory).Path
        Assert-Equal ([IO.Path]::GetFullPath($server[1]).TrimEnd([char]92, [char]47).ToLowerInvariant()) $dataDirectory.ToLowerInvariant() 'Isolated MySQL datadir'
        Assert-Equal (Invoke-Sql 'SELECT COUNT(*) FROM quantity_change_logs') '0' 'No seed history'
    }

    $lines.Add('4.1 create, filter and confirm')
    Assert-Equal ((Invoke-Api GET '/api/orders?date=2026-12-18' 200).orders.id -join ',') '5,6,7,8' 'Date filter'
    Assert-Equal ((Invoke-Api GET '/api/orders?date=2026-12-18&status=PENDING' 200).orders.id -join ',') '5,7' 'Combined filter'
    $pending = (Invoke-Api GET '/api/orders?status=PENDING' 200).orders
    Assert-Equal (($pending | Where-Object status -ne 'PENDING' | Measure-Object).Count) 0 'Status-only filter'
    $null = Invoke-Api GET '/api/orders?date=2026-13-01' 400
    $null = Invoke-Api GET '/api/orders?status=UNKNOWN' 400
    $null = New-Order 4 '2026-12-19' 4 400
    $null = New-Order 4 '2026-12-19' 5.5 400
    $null = New-Order 4 '2026-12-19' '5' 400
    $null = New-Order 4 '2026-12-16' 5 400
    $null = New-Order 999999 '2026-12-19' 5 404
    $null = New-Order 4 '2026-12-19' 10 409
    $exact = (New-Order 4 '2026-12-19' 5).order
    Assert-Equal $exact.quantity 5 'Exact remaining create'
    Assert-Equal (Invoke-Api POST "/api/orders/$($exact.id)/confirm" 200).order.status 'CONFIRMED' 'Future confirmation'
    Assert-Equal (Invoke-Api POST '/api/orders/2/confirm' 200).order.status 'CONFIRMED' 'TODAY confirmation'
    $null = Invoke-Api POST '/api/orders/2/confirm' 409
    $null = Invoke-Api POST '/api/orders/999999/confirm' 404
    $null = Invoke-Api POST '/api/orders/abc/confirm' 400
    if ($withSql) {
        $past = New-DeliveryFixture 450000 0 '2026-12-14' 'PENDING'
        $null = Invoke-Api POST "/api/orders/$past/confirm" 409
        Assert-Equal (Invoke-Sql "SELECT status FROM meal_orders WHERE id=$past") 'PENDING' 'Past order unchanged'
        $alt = [int](Invoke-Sql "INSERT INTO menu_items(name,unit_price,daily_limit) VALUES ('QA other menu',73005,70); SELECT LAST_INSERT_ID()")
        $values = "($alt,'QA pending','2027-01-15',20,73005,1460100,'PENDING'),($alt,'QA confirmed','2027-01-15',15,73005,1095075,'CONFIRMED'),($alt,'QA delivered','2027-01-15',25,73005,1825125,'DELIVERED'),($alt,'QA cancelled','2027-01-15',50,73005,3650250,'CANCELLED')"
        $null = Invoke-Sql "INSERT INTO meal_orders(menu_item_id,company_name,delivery_date,quantity,unit_price,base_amount,status) VALUES $values"
        $null = Invoke-Sql "SELECT status,SUM(quantity) FROM meal_orders WHERE menu_item_id=$alt AND delivery_date='2027-01-15' GROUP BY status ORDER BY status"
        $null = New-Order $alt '2027-01-15' 11 409
        Assert-Equal (New-Order $alt '2027-01-15' 10).order.baseAmount 730050 'Alternate menu price and exact capacity'
    }

    $lines.Add('4.2 increase, cutoff and history')
    $null = Invoke-Api POST '/api/orders/5/quantity' 409 @{newQuantity = 46}
    foreach ($json in '{}','{"newQuantity":null}','{"newQuantity":39}','{"newQuantity":40}','{"newQuantity":71}','{"newQuantity":41.0}','{"newQuantity":41.5}','{"newQuantity":"41"}') {
        $null = Invoke-Api POST '/api/orders/5/quantity' 400 $json
    }
    Assert-Equal (Invoke-Api GET '/api/orders/5/history' 200).history.Count 0 'No log after validation failures'
    Assert-Equal (((Invoke-Api GET '/api/orders?date=2026-12-18' 200).orders | Where-Object id -eq 5).quantity) 40 'Rejected change leaves quantity unchanged'
    $increase = Invoke-Api POST '/api/orders/5/quantity' 200 @{newQuantity = 45}
    Assert-Equal (@($increase.order.quantity, $increase.order.modifyCount, $increase.order.baseAmount, $increase.order.addedAmount, $increase.fee) -join ',') '45,1,1800000,225000,225000' 'Exact change and fixed base'
    $history = (Invoke-Api GET '/api/orders/5/history' 200).history
    Assert-Equal (@($history[0].oldQuantity,$history[0].newQuantity,$history[0].addedQuantity,$history[0].fee,$history[0].changedDate) -join ',') '40,45,5,225000,2026-12-16' 'Persisted history'
    Assert-Equal (((Invoke-Api GET '/api/menu-items' 200).menuItems | Where-Object id -eq 1).dailyLimit) 60 'Menu capacity unchanged'
    $null = Invoke-Api POST '/api/orders/5/quantity' 409 @{newQuantity = 46}
    $null = Invoke-Api POST '/api/orders/1/quantity' 409 @{newQuantity = 31}
    Assert-Equal (Invoke-Api POST '/api/orders/3/quantity' 409 @{newQuantity = 26}).error 'Kitchen cutoff has passed' 'Tomorrow cutoff'
    $null = Invoke-Api POST '/api/orders/8/quantity' 409 @{newQuantity = 13}
    $null = Invoke-Api POST '/api/orders/11/quantity' 409 @{newQuantity = 26}
    $null = Invoke-Api POST '/api/orders/9/quantity' 409 @{newQuantity = 19}
    Assert-Equal (Invoke-Api GET '/api/orders/9/history' 200).history.Count 0 'No invented history'
    $null = Invoke-Api POST '/api/orders/999999/quantity' 404 @{newQuantity = 20}
    $null = Invoke-Api GET '/api/orders/999999/history' 404
    foreach ($case in @(@{Day='2026-12-25'; Delta=10; Fee=450000}, @{Day='2026-12-26'; Delta=11; Fee=490500}, @{Day='2026-12-27'; Delta=30; Fee=1260000})) {
        $id = (New-Order 1 $case.Day 5).order.id
        $change = Invoke-Api POST "/api/orders/$id/quantity" 200 @{newQuantity = 5 + $case.Delta}
        Assert-Equal $change.fee $case.Fee "Fee for $($case.Delta) portions"
        if ($case.Delta -eq 10) {
            $second = Invoke-Api POST "/api/orders/$id/quantity" 200 @{newQuantity = 30}
            Assert-Equal ($second.history.fee -join ',') '450000,652500' 'Independent fees in history order'
            $null = Invoke-Api POST "/api/orders/$id/quantity" 409 @{newQuantity = 31}
        }
    }
    if ($withSql) {
        $null = Invoke-Sql "SELECT quantity,modify_count,base_amount,added_amount FROM meal_orders WHERE id=5"
        $null = Invoke-Sql "SELECT order_id,old_quantity,new_quantity,added_quantity,fee,changed_date FROM quantity_change_logs WHERE order_id=5 ORDER BY id"
        $rollbackId = (New-Order 1 '2027-01-17' 5).order.id
        $stateQuery = "SELECT quantity,modify_count,base_amount,added_amount FROM meal_orders WHERE id=$rollbackId"
        $original = Invoke-Sql $stateQuery
        $null = Invoke-Sql "CREATE TRIGGER qa_reject_log BEFORE INSERT ON quantity_change_logs FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='QA rollback'"
        try {
            $null = Invoke-Api POST "/api/orders/$rollbackId/quantity" 500 @{newQuantity = 6}
        } finally {
            $null = Invoke-Sql 'DROP TRIGGER qa_reject_log'
        }
        Assert-Equal (Invoke-Sql $stateQuery) $original 'Order rolled back when log write failed'
        Assert-Equal (Invoke-Sql "SELECT COUNT(*) FROM quantity_change_logs WHERE order_id=$rollbackId") '0' 'Failed write has no history'
    }

    $lines.Add('4.3 deliver, rounding and reporting')
    Assert-Report (Invoke-Api GET '/api/reports/daily?date=2026-12-15' 200) '2026-12-15' $(if ($withSql) { '4,100,31,5338000' } else { '4,100,40,5338000' })
    Assert-Report (Invoke-Api GET '/api/reports/daily?date=2026-12-31' 200) '2026-12-31' '0,0,0,0'
    $null = Invoke-Api GET '/api/reports/daily' 400
    $null = Invoke-Api GET '/api/reports/daily?date=2026-02-30' 400
    foreach ($json in '{"lateMinutes":-1}','{"lateMinutes":29.0}','{"lateMinutes":29.5}','{"lateMinutes":"29"}','{"lateMinutes":null}','null') {
        $null = Invoke-Api POST '/api/orders/1/deliver' 400 $json
    }
    $null = Invoke-Api POST '/api/orders/3/deliver' 409 @{lateMinutes = 0}
    $null = Invoke-Api POST '/api/orders/17/deliver' 409 @{lateMinutes = 0}
    $null = Invoke-Api POST '/api/orders/999999/deliver' 404
    Assert-Delivered (Invoke-Api POST '/api/orders/1/deliver' 200) '0,68000,113000,1531000'
    $null = Invoke-Api POST '/api/orders/1/confirm' 409
    $null = Invoke-Api POST '/api/orders/1/deliver' 409
    $null = Invoke-Api POST '/api/orders/1/quantity' 409 @{newQuantity = 31}
    Assert-Delivered (Invoke-Api POST '/api/orders/2/deliver' 200 @{lateMinutes = 29}) '29,50000,84000,1134000'
    if ($withSql) {
        $lateId = New-DeliveryFixture 1350000
        Assert-Delivered (Invoke-Api POST "/api/orders/$lateId/deliver" 200 @{lateMinutes = 30}) '30,0,108000,1458000'
        $roundId = New-DeliveryFixture 1000000 224000
        Assert-Delivered (Invoke-Api POST "/api/orders/$roundId/deliver" 200 '{}') '0,62000,103000,1389000'
        $capId = New-DeliveryFixture 3200000
        Assert-Delivered (Invoke-Api POST "/api/orders/$capId/deliver" 200 @{lateMinutes = 0}) '0,150000,268000,3618000'
        $vatId = New-DeliveryFixture 106250
        Assert-Delivered (Invoke-Api POST "/api/orders/$vatId/deliver" 200 @{lateMinutes = 30}) '30,0,9000,115250'
        $null = Invoke-Sql 'SELECT id,status,late_minutes,service_fee,vat_amount,total_amount,delivered_date FROM meal_orders WHERE id IN (1,2) ORDER BY id'
        $null = Invoke-Sql "INSERT INTO meal_orders(menu_item_id,company_name,delivery_date,quantity,unit_price,base_amount,status,delivered_date,total_amount) VALUES (1,'QA report A','2027-01-16',60,45000,2700000,'DELIVERED','2027-01-17',3000000),(2,'QA report B','2027-01-16',50,50000,2500000,'DELIVERED','2027-01-17',2800000),($alt,'QA report C','2027-01-16',10,73005,730050,'DELIVERED','2027-01-17',820000)"
        Assert-Equal (Invoke-Sql 'SELECT SUM(daily_limit) FROM menu_items') '320' 'Alternate total capacity'
        Assert-Report (Invoke-Api GET '/api/reports/daily?date=2027-01-16' 200) '2027-01-16' '3,120,38,6620000'
        Assert-Report (Invoke-Api GET '/api/reports/daily?date=2027-01-17' 200) '2027-01-17' '0,0,0,0'
    } else {
        Assert-Delivered (Invoke-Api POST '/api/orders/20/deliver' 200 @{lateMinutes = 30}) '30,0,88000,1188000'
        $lines.Add('SQL assertions and SQL-specific fixtures skipped.')
    }
    $lines.Add('PASS: all executed API and SQL assertions.')
} catch {
    $lines.Add("FAILED: $($_.Exception.Message)")
    throw
} finally {
    $client.Dispose()
    $fence = [string][char]96 * 3
    $markdown = @('# Phase 5 - API and SQL evidence', '', ($fence + 'text')) + $lines.ToArray() + $fence
    $lineFeed = [string][char]10
    $evidenceFile = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($EvidencePath)
    [IO.File]::WriteAllText($evidenceFile, ($markdown -join $lineFeed) + $lineFeed, [Text.UTF8Encoding]::new($false))
    Write-Host "Evidence: $EvidencePath"
}
