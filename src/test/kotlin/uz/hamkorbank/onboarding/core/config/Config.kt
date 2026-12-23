package uz.hamkorbank.onboarding.core.config

import java.io.File
import java.util.Properties

/**
 * Настройки тестов. Приоритет источников (сверху вниз):
 *  1. системное свойство        -Donb.<key>=...
 *  2. переменная окружения      ONB_<KEY>  (точки и дефисы -> "_", верхний регистр)
 *  3. local.properties          в корне проекта — личные данные, не коммитится
 *  4. config.properties         src/test/resources — общие настройки
 */
object Config {

    //берет доступ к ресрусам в properties
    private val props: Properties = Properties().apply {
        Config::class.java.getResourceAsStream("/config.properties")
            ?.reader(Charsets.UTF_8)?.use { load(it) }
            ?: error("Не найден src/test/resources/config.properties")
        val local = File("local.properties")
        if (local.exists()) local.reader(Charsets.UTF_8).use { load(it) }
    }

//Получает значение используя поиск по методу find()
    fun get(key: String): String = find(key) ?: error(
        "Не задан параметр '$key'. Укажите его в local.properties, config.properties, " +
            "-Donb.$key=... или в переменной окружения ${envName(key)}"
    )

    //Ищет значения по ключу сначала  через свойства переданные через запуск, потом через оркжуение(ci/cd), потом уже берет из памяти properties
    fun find(key: String): String? =
        System.getProperty("onb.$key") ?: System.getenv(envName(key)) ?: props.getProperty(key)

    private fun envName(key: String) = "ONB_" + key.replace('.', '_').replace('-', '_').uppercase()

    // ---------- Стенд ----------

    val baseUrl: String get() = get("baseUrl")

    /** Заголовки устройства/приложения (header.* в config.properties), уходят в каждом запросе. */
    val headers: Map<String, String>
        get() = props.stringPropertyNames()
            .filter { it.startsWith("header.") }
            .associate { it.removePrefix("header.") to get(it) }


    // ---------- Тестовый клиент ----------

    /** Тело dev/token: данные клиента, как будто их вернул MyID. */
    val devTokenRequestFile: File
        get() = File(get("devToken.requestFile")).also {
            require(it.exists()) {
                "Нет файла ${it.path}. Скопируйте testdata/dev-token-request.example.json " +
                    "в ${it.path} и заполните данными тестового клиента."
            }
        }

    object Otp {
        val phone: Long get() = get("otp.phone").toLong()
        val code: String get() = get("otp.code")
        val geoLocation: String get() = get("otp.geoLocation")
        val sendLimit: Int get() = get("otp.send.limit").toInt()
        val checkLimit: Int get() = get("otp.check.limit").toInt()
    }

    object Aml {
        val legalCleanTin: String get() = get("aml.legal.cleanTin")
        val legalBlockedTin: String get() = get("aml.legal.blockedTin")
    }

    object Client {
        val tariffId: Int get() = get("client.tariffId").toInt()
        val filialId: String get() = get("client.filialId")
        val secretWord: String get() = get("client.secretWord")
        val expectedTurnover: Long get() = get("client.expectedTurnover").toLong()
    }
}
