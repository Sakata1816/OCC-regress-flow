# Автотесты client-onboarding API (открытие счёта ИП / ЮЛ)

Kotlin · Gradle · JUnit 5 · RestAssured · Jackson · AssertJ · Allure

## Быстрый старт

1. **IntelliJ IDEA → File → Open →** выбрать папку `onboarding-api-tests` → **Trust Project**.
   IDEA сама импортирует Gradle (1–2 минуты в первый раз). Нужен JDK 17+.
2. Локальные данные (в git не попадают):
   - `local.properties` — номер для SMS (`otp.phone`), шаблон `local.properties.example`;
   - `testdata/dev-token-request.json` — данные клиента для `dev/token`, шаблон рядом (`*.example.json`).
3. Запуск — выпадающий список конфигураций вверху справа (папка `.run/`):
   - **1. Тесты: безопасные (без SMS)**
   - **2. Тесты: + SMS**
   - **3. Тесты: все, включая E2E (создаёт клиента!)**
   - **4. Allure-отчёт**

   Или зелёная стрелка у любого класса/метода. Или из терминала:

```bash
./gradlew test            # безопасный набор
./gradlew test -Psms      # + тесты, отправляющие SMS
./gradlew test -Pall      # + e2e: client/create создаёт клиента и счёт в АБС dev
./gradlew allureServe     # Allure-отчёт после прогона
```

## Архитектура

Слои зависят только «вниз»: `tests → steps → api → core`, модели и данные используются всеми.

```
src/test/kotlin/uz/hamkorbank/onboarding/
├── core/                       ИНФРАСТРУКТУРА (ничего не знает о бизнесе)
│   ├── config/Config.kt          настройки: config.properties + local.properties + -Donb.* + ONB_* env
│   ├── http/RestClient.kt        базовая спецификация RestAssured: baseUrl, заголовки, токен, фильтры
│   ├── http/RequestOptions.kt    подмена/удаление заголовков для негативных тестов
│   ├── http/ConsoleLogFilter.kt  короткий лог запросов в консоль IDE
│   ├── json/Json.kt              Jackson + response.body<T>() / response.json()
│   ├── allure/AllureSteps.kt     step("...") { } для Allure
│   └── Tags.kt                   теги наборов: SMS, E2E
│
├── api/                        СЛОЙ API — один класс на группу методов, только запросы, без проверок
│   ├── Endpoints.kt              все пути
│   ├── BaseApi.kt
│   ├── AuthApi.kt                dev/token
│   ├── MyIdApi.kt                myid/session
│   ├── AmlApi.kt                 check-aml-jur
│   ├── OtpApi.kt                 otp/send, otp/check
│   ├── ClientInfoApi.kt          individuals, legal-entities/{tin}
│   ├── ClientApi.kt              client/create
│   ├── DictionaryApi.kt          dictionary/*
│   └── OnboardingApi.kt          фасад: api.aml / api.otp / api.client ...
│
├── models/                     DTO
│   ├── request/                  тела запросов
│   └── response/                 тела ответов
│
├── data/                       ТЕСТОВЫЕ ДАННЫЕ
│   ├── TestData.kt               фабрика валидных запросов (негатив — через copy())
│   └── Signatures.kt             образцы подписи PNG: валидный, не base64, JPEG, > 5 МБ ...
│
├── steps/                      БИЗНЕС-ШАГИ (предусловия)
│   ├── AuthSteps.kt              новый токен
│   └── OnboardingSession.kt      AML → OTP → данные клиента, по порядку сессии
│
├── assertions/                 ПРОВЕРКИ
│   ├── ResponseAssertions.kt     assertStatus / assertError / assertBodyContains / requireStep
│   └── Patterns.kt               UUID, UUID v4
│
└── tests/                      ТЕСТЫ ПО ФИЧАМ
    ├── BaseTest.kt
    ├── auth/  dictionary/  myid/  aml/  session/      безопасные
    ├── otp/  client/                                    тег SMS
    └── e2e/                                             тег E2E

src/test/resources/config.properties   baseUrl, заголовки, лимиты OTP, ИНН, тариф, филиал
.run/                                  готовые конфигурации запуска для IDEA
```

Пример теста:

```kotlin
@Test
fun `individuals before otp`() {
    newSession()                       // новый токен = чистая сессия
        .passAmlAsIndividual()         // предусловие
        .api.clientInfo.individuals()  // проверяемый вызов
        .assertError(417, "INVALID_REQUEST", "otp:data not found")
}
```

Как добавить новый метод: путь в `Endpoints` → метод в нужном `*Api` → модели в `models/` → фабрика в `TestData` → тест в `tests/<фича>/`.

## Как устроен API (важно для тестов)

Бэкенд хранит состояние онбординга в Redis-сессии, привязанной к токену. Шаги нужно проходить строго по порядку (sequence-диаграмма):

```
dev/token → check-aml-jur → otp/send → otp/check → individuals | legal-entities/{tin} → client/create
```

Пропущенный шаг даёт ответ `417 {"code":"INVALID_REQUEST","message":"Session data incomplete: <ключ> not found"}`.
Каждый новый `dev/token` создаёт чистую сессию. Поэтому каждый тест сам готовит своё состояние через `OnboardingFlow`:

```kotlin
val flow = OnboardingFlow().passAmlAsIndividual().sendOtp().confirmOtp()
flow.api.individuals().assertStatus(200)
```

## Покрытие

| Класс | Метод | Тег | Что проверяется |
|---|---|---|---|
| `DictionaryTest` | GET /dictionary/* | — | 200, непустые списки, уникальные id, UUID филиалов, тариф и филиал из конфига есть в справочниках, без X-Device-Type → 400 |
| `AuthTest` | dev/token, все защищённые методы | — | JWT с sub = ПИНФЛ, новый токен на каждый вызов, без токена или с битым токеном → 401 |
| `MyIdSessionTest` | GET /myid/session | — | 200, sessionId — UUID v4, уникален |
| `CheckAmlJurTest` | POST /check-aml-jur | — | ИП: 200. ЮЛ: чистый ИНН → 200, ИНН из чёрного списка → 417, невалидный tin → 417. Валидация: тело, requestId, clientType, tin → 400 |
| `SessionOrderTest` | порядок шагов | — | нельзя вызвать individuals, legal-entities, otp/check или client/create, пропустив шаг |
| `OtpSendTest` | POST /otp/send | sms | 200, без phone → 400, ошибка SMS-сервиса → 417 SMS_SEND_FAILED, лимит отправок → 406 и удаление сессии |
| `OtpCheckTest` | POST /otp/check | sms | верный код → 200, неверный → 417, без кода → 400, лимит попыток → 406 и удаление сессии |
| `ClientDataTest` | GET /individuals, /legal-entities/{tin} | sms | 200 и данные после AML и OTP |
| `ClientCreateValidationTest` | POST /client/create, шаг 0 | sms | signature (отсутствует, пустая, не base64, не PNG, JPEG, > 5 МБ, с data-URI) → 417; expectedTurnover, sourceOfFunds, purposeOfFunds → 417 INCOMPLETE_IABS_PAYLOAD с именами полей; подпись проверяется первой |
| `OnboardingE2ETest` | весь сценарий | e2e | ИП и ЮЛ: client/create → 201, повтор → 409 |

Что не автоматизировано:
- `myid/identification-status` — работает только из мобильного MyID SDK.
- Ветка 423 → окно OneID — зависит от состояния iHamkor, на стенде её не воспроизвести.
- client-details, account-pdf, client/password — требований по ним нет.

## Открытые вопросы к требованиям

1. **Лимиты OTP.** «otp_check = 8, далее уменьшаем на 1, при нуле — 406». Неясно, на какой по счёту ошибке приходит 406: на 8-й или на 9-й. Тесты сейчас ждут 406 на `limit + 1` попытке (с otp_send — так же). Если окажется иначе, поправьте `otp.check.limit` и `otp.send.limit` в config.properties.
2. **otp/check: GET или POST?** В Confluence указан GET, в коллекции и на диаграмме — POST.
3. **Формат ответов фронту.** Описаны ответы внешних систем (iHamkor, ABS, MyID), но не ответы самого client-onboarding. Например, для check-aml-jur на стенде: ИП → 200 с пустым телом, ИНН из чёрного списка → 417 с пустым телом. Тесты проверяют фактическое поведение. Нужен контракт.
4. **requestId не валидируется** как UUID: `"abc"` принимается с ответом 200.
5. **Ошибки 417 в client/create.** В ТЗ указаны коды `INCOMPLETE_IABS_PAYLOAD` / `SIGNATURE_DATA_INVALID`, но не сказано, в каком поле тела они приходят. Тест ищет их в любом месте тела.
6. **Коллекция Postman устарела для client/create.** В ней нет обязательного поля `signature`.
7. **Версия приложения.** С `X-App-Version: 1.0.11(3)-debug`, как в коллекции, бэкенд отвечает `MUST_UPDATE`. В тестах используется `1.0.22-debug`.
