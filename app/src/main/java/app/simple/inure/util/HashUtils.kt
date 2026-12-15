package app.simple.inure.util

import java.io.File
import java.security.MessageDigest

object HashUtils {
    fun sha512(input: String) = hashString("SHA-512", input)

    fun sha256(input: String) = hashString("SHA-256", input)

    fun sha1(input: String) = hashString("SHA-1", input)

    /**
     * Returns the SHA256 hash of the file in three formats, short,
     * long and fingerprint style in same order as mentioned.
     *
     * @return Array of strings in the order mentioned above.
     */
    fun getFileSha256(file: File): String? {
        if (!file.exists()) return null
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { fis ->
                val buffer = ByteArray(8192)
                var bytesRead: Int
                while (fis.read(buffer).also { bytesRead = it } != -1) {
                    digest.update(buffer, 0, bytesRead)
                }
            }
            val bytes = digest.digest()

            // Convert to hex
            val hexChars = "0123456789abcdef"
            val result = StringBuilder(/* capacity = */ bytes.size * 2)
            for (i in bytes.indices) {
                val b = bytes[i].toInt()
                result.append(hexChars[b shr 4 and 0x0f])
                result.append(hexChars[b and 0x0f])
            }
            result.toString()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Supported algorithms on Android:
     *
     * Algorithm    Supported API Levels
     * MD5          1+
     * SHA-1        1+
     * SHA-224      1-8,22+
     * SHA-256      1+
     * SHA-384      1+
     * SHA-512      1+
     */
    private fun hashString(type: String, input: String): String {
        val hexChars = "0123456789ABCDEF"
        val bytes = MessageDigest
            .getInstance(type)
            .digest(input.toByteArray())
        val result = StringBuilder(bytes.size * 2)

        bytes.forEach {
            val i = it.toInt()
            result.append(hexChars[i shr 4 and 0x0f])
            result.append(hexChars[i and 0x0f])
        }

        return result.toString()
    }
}