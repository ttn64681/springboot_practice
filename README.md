# WMS practice service (Spring Boot 3.5, Java 21)

Run tests:   ./mvnw test          (Windows: mvnw.cmd test)
Run the app: ./mvnw spring-boot:run   -> http://localhost:8080

Seeded users: admin / admin123 (ADMIN), picker / picker123 (USER)
Warehouses: ATL1, DAL1. Items: SKU-100, SKU-200, SKU-300.

(curl / Postman):
  curl localhost:8080/api/items
  curl -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' -d '{"username":"admin","password":"admin123"}'
  curl -X POST localhost:8080/api/stock/receive -H 'Authorization: Bearer <token>' -H 'Content-Type: application/json' -d '{"sku":"SKU-100","warehouseCode":"ATL1","quantity":10}'
  curl localhost:8080/api/stock/warehouse/ATL1 -H 'Authorization: Bearer <token>'
