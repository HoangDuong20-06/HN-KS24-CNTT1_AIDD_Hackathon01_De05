# Phase 5 · Kiểm thử React qua Vite

Trình duyệt Playwright sử dụng Vite trên localhost, kết nối Spring Boot chạy bằng Gradle Wrapper và MySQL 8 tách riêng. Console của luồng hoàn tất được kiểm riêng với ca cố ý gọi API lỗi 409.

```json
{
  "pass": true,
  "newId": 41,
  "records": [
    {
      "method": "POST",
      "route": "/api/orders",
      "body": "{\"menuItemId\":1,\"companyName\":\"QA Playwright\",\"deliveryDate\":\"2026-12-23\",\"quantity\":5}",
      "status": 201,
      "data": {
        "order": {
          "id": 41,
          "status": "PENDING",
          "quantity": 5,
          "modifyCount": 0,
          "addedAmount": 0,
          "lateMinutes": 0,
          "serviceFee": 0,
          "vatAmount": 0,
          "totalAmount": 0
        }
      }
    },
    {
      "method": "GET",
      "route": "/api/orders?date=2026-12-23",
      "body": null,
      "status": 200,
      "data": {
        "ids": [
          21,
          41
        ]
      }
    },
    {
      "method": "GET",
      "route": "/api/orders?status=PENDING&date=2026-12-23",
      "body": null,
      "status": 200,
      "data": {
        "ids": [
          21,
          41
        ]
      }
    },
    {
      "method": "POST",
      "route": "/api/orders/41/confirm",
      "body": null,
      "status": 200,
      "data": {
        "order": {
          "id": 41,
          "status": "CONFIRMED",
          "quantity": 5,
          "modifyCount": 0,
          "addedAmount": 0,
          "lateMinutes": 0,
          "serviceFee": 0,
          "vatAmount": 0,
          "totalAmount": 0
        }
      }
    },
    {
      "method": "GET",
      "route": "/api/orders?status=CONFIRMED&date=2026-12-23",
      "body": null,
      "status": 200,
      "data": {
        "ids": [
          41
        ]
      }
    },
    {
      "method": "POST",
      "route": "/api/orders/41/quantity",
      "body": "{\"newQuantity\":16}",
      "status": 200,
      "data": {
        "order": {
          "id": 41,
          "status": "CONFIRMED",
          "quantity": 16,
          "modifyCount": 1,
          "addedAmount": 490500,
          "lateMinutes": 0,
          "serviceFee": 0,
          "vatAmount": 0,
          "totalAmount": 0
        },
        "fee": 490500,
        "history": [
          {
            "id": 6,
            "oldQuantity": 5,
            "newQuantity": 16,
            "addedQuantity": 11,
            "fee": 490500,
            "changedDate": "2026-12-16"
          }
        ]
      }
    },
    {
      "method": "GET",
      "route": "/api/orders/41/history",
      "body": null,
      "status": 200,
      "data": {
        "history": [
          {
            "id": 6,
            "oldQuantity": 5,
            "newQuantity": 16,
            "addedQuantity": 11,
            "fee": 490500,
            "changedDate": "2026-12-16"
          }
        ]
      }
    },
    {
      "method": "GET",
      "route": "/api/orders?date=2026-12-16",
      "body": null,
      "status": 200,
      "data": {
        "ids": [
          1,
          2,
          19,
          20,
          34,
          35,
          36,
          37
        ]
      }
    },
    {
      "method": "GET",
      "route": "/api/reports/daily?date=2026-12-15",
      "body": null,
      "status": 200,
      "data": {
        "date": "2026-12-15",
        "deliveredOrderCount": 4,
        "deliveredQuantity": 100,
        "occupancyRate": 31,
        "revenue": 5338000
      }
    },
    {
      "method": "GET",
      "route": "/api/reports/daily?date=2026-12-16",
      "body": null,
      "status": 200,
      "data": {
        "date": "2026-12-16",
        "deliveredOrderCount": 6,
        "deliveredQuantity": 90,
        "occupancyRate": 28,
        "revenue": 9245250
      }
    },
    {
      "method": "POST",
      "route": "/api/orders/20/deliver",
      "body": "{\"lateMinutes\":30}",
      "status": 200,
      "data": {
        "order": {
          "id": 20,
          "status": "DELIVERED",
          "quantity": 20,
          "modifyCount": 0,
          "addedAmount": 0,
          "lateMinutes": 30,
          "serviceFee": 0,
          "vatAmount": 88000,
          "totalAmount": 1188000
        }
      }
    },
    {
      "method": "GET",
      "route": "/api/reports/daily?date=2026-12-16",
      "body": null,
      "status": 200,
      "data": {
        "date": "2026-12-16",
        "deliveredOrderCount": 7,
        "deliveredQuantity": 110,
        "occupancyRate": 34,
        "revenue": 10433250
      }
    },
    {
      "method": "POST",
      "route": "/api/orders",
      "body": "{\"menuItemId\":1,\"companyName\":\"QA Playwright rejection\",\"deliveryDate\":\"2026-12-23\",\"quantity\":61}",
      "status": 409,
      "data": {
        "error": "Not enough remaining portions (44 left)"
      }
    }
  ],
  "afterReload": {
    "history": [
      {
        "id": 6,
        "oldQuantity": 5,
        "newQuantity": 16,
        "addedQuantity": 11,
        "fee": 490500,
        "changedDate": "2026-12-16"
      }
    ],
    "delivered": "DELIVERED"
  },
  "normalConsoleErrors": [],
  "deliberateError": {
    "banner": "Not enough remaining portions (44 left)",
    "console": [
      "Failed to load resource: the server responded with a status of 409 (Conflict)"
    ]
  },
  "scriptErrors": [],
  "sqlEvidence": {
    "orderFromBrowser": "CONFIRMED\t16\t1\t490500",
    "quantityLogFromBrowser": "5\t16\t11\t490500\t2026-12-16",
    "deliveryFromBrowser": "DELIVERED\t30\t0\t88000\t1188000\t2026-12-16"
  }
}
```
