# Запити до SportNutrition API

Підніміть PostgreSQL і застосунок:

~~~powershell
docker compose up -d
.\mvnw.cmd spring-boot:run
~~~

## Сторінка 1: page=0

~~~powershell
curl.exe "http://localhost:8080/api/supplements/page?page=0&size=5&sort=price,asc"
~~~

Фрагмент відповіді:

~~~json
{
  "content": [
    {"id": 11, "name": "Vitamin D3 2000 IU", "brand": "NOW Foods", "price": 390.00, "imageUrl": null},
    {"id": 5, "name": "Omega-3 Fish Oil", "brand": "NOW Foods", "price": 450.00, "imageUrl": null}
  ],
  "page": 0,
  "size": 5,
  "totalElements": 20,
  "totalPages": 4
}
~~~

## Сторінка 2: page=1

~~~powershell
curl.exe "http://localhost:8080/api/supplements/page?page=1&size=5&sort=price,asc"
~~~

Фрагмент відповіді:

~~~json
{
  "content": [
    {"id": 2, "name": "Creatine Monohydrate", "brand": "Universal Nutrition", "price": 620.00, "imageUrl": null},
    {"id": 19, "name": "L-Glutamine", "brand": "Scitec Nutrition", "price": 630.00, "imageUrl": null}
  ],
  "page": 1,
  "size": 5,
  "totalElements": 20,
  "totalPages": 4
}
~~~

## Фільтр за категорією

~~~powershell
curl.exe "http://localhost:8080/api/supplements/page?category=Протеїн&page=0&size=5&sort=price,desc"
~~~

## VIEW і збережена функція

~~~powershell
curl.exe "http://localhost:8080/api/supplements/insights/categories"
curl.exe "http://localhost:8080/api/supplements/insights/count?category=Протеїн"
~~~

VIEW повертає кількість добавок і середню ціну для кожної категорії. Функція рахує кількість для заданої категорії без урахування регістру.

## CRUD

~~~powershell
curl.exe "http://localhost:8080/api/supplements"
curl.exe "http://localhost:8080/api/supplements/1"
curl.exe -i -X POST "http://localhost:8080/api/supplements" -H "Content-Type: application/json" -d '{"name":"Casein Gold Standard","brand":"Optimum Nutrition","price":1950.00,"weightGrams":1820,"category":"Протеїн","flavor":"Шоколад"}'
curl.exe -i -X PUT "http://localhost:8080/api/supplements/1" -H "Content-Type: application/json" -d '{"name":"100% Whey Gold Standard","brand":"Optimum Nutrition","price":1999.00,"weightGrams":2270,"category":"Протеїн","flavor":"Ваніль"}'
curl.exe -i -X DELETE "http://localhost:8080/api/supplements/3"
~~~