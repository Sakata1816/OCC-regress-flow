package uz.hamkorbank.onboarding.data

import java.awt.BasicStroke
import java.awt.Color
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.util.Base64
import javax.imageio.ImageIO
import kotlin.random.Random

/** Образцы подписи для client/create: валидный PNG и невалидные варианты. */
object Signatures {

    private const val MB = 1024 * 1024

    /** Валидная подпись: PNG с прозрачным фоном, base64 без префикса. */
    val validPng: String by lazy { b64(png(drawSignature(400, 150))) }

    /** Валидный PNG c data-URI префиксом — по ТЗ base64 должен быть БЕЗ префикса. */
    val pngWithDataUriPrefix: String by lazy { "data:image/png;base64,$validPng" }

    /** Строка, которая не декодируется из base64. */
    const val NOT_BASE64 = "@@@ это не base64 @@@"

    /** Корректный base64, но внутри не картинка. */
    val base64OfText: String = b64("hello, I am not a PNG".toByteArray())

    /** Корректная картинка, но JPEG, а не PNG. */
    val jpeg: String by lazy {
        val rgb = BufferedImage(400, 150, BufferedImage.TYPE_INT_RGB)
        rgb.createGraphics().apply { color = Color.WHITE; fillRect(0, 0, 400, 150); dispose() }
        b64(encode(rgb, "jpg"))
    }

    /** PNG больше 5 МБ (шум не сжимается). */
    val pngOver5Mb: String by lazy {
        val size = 1300 // 1300*1300*4 ≈ 6.4 МБ
        val img = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
        val rnd = Random(42)
        for (y in 0 until size) for (x in 0 until size) img.setRGB(x, y, rnd.nextInt())
        val bytes = png(img)
        check(bytes.size > 5 * MB) { "Сгенерированный PNG всего ${bytes.size} байт" }
        b64(bytes)
    }

    private fun drawSignature(w: Int, h: Int): BufferedImage {
        val img = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB) // прозрачный фон
        img.createGraphics().apply {
            setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            color = Color(20, 40, 120)
            stroke = BasicStroke(4f)
            drawPolyline(intArrayOf(20, 80, 120, 170, 230, 300, 380), intArrayOf(110, 40, 120, 50, 115, 60, 90), 7)
            dispose()
        }
        return img
    }

    private fun png(img: BufferedImage) = encode(img, "png")

    private fun encode(img: BufferedImage, format: String): ByteArray =
        ByteArrayOutputStream().use { ImageIO.write(img, format, it); it.toByteArray() }

    private fun b64(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)
}
