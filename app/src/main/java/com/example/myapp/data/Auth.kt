package com.example.myapp.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.myapp.data.db.AppDatabase
import com.example.myapp.data.db.UserEntity
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Tài khoản cục bộ: mật khẩu được băm PBKDF2 + salt rồi lưu trong Room (không lưu mật khẩu gốc),
 * phiên đăng nhập lưu trong SharedPreferences. Khi có Firebase thì thay phần này bằng Firebase Auth.
 */
object Auth {
    var name by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    val signedIn: Boolean get() = email.isNotEmpty()
    /** Tên gọi: từ cuối của họ tên (Nguyễn Văn An -> An). */
    val firstName: String get() = name.trim().substringAfterLast(' ').ifEmpty { "bạn" }

    private lateinit var appContext: Context
    private val prefs get() = appContext.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun restore(context: Context) {
        appContext = context.applicationContext
        email = prefs.getString("email", "") ?: ""
        name = prefs.getString("name", "") ?: ""
    }

    private suspend fun startSession(e: String, n: String) {
        Persistence.openUser(appContext, e) // nạp dữ liệu của user này trước khi vào app
        email = e; name = n
        prefs.edit().putString("email", e).putString("name", n).apply()
    }

    suspend fun logout() {
        email = ""; name = ""
        prefs.edit().clear().apply()
        Persistence.closeUser()
    }

    private fun hash(pass: String, salt: ByteArray): String {
        val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(PBEKeySpec(pass.toCharArray(), salt, 65_536, 256))
        return Base64.encodeToString(key.encoded, Base64.NO_WRAP)
    }

    /** Trả về null nếu thành công, hoặc thông báo lỗi. */
    suspend fun register(name: String, email: String, pass: String): String? = withContext(Dispatchers.IO) {
        val dao = AppDatabase.get(appContext).users()
        val e = email.trim().lowercase()
        if (dao.user(e) != null) return@withContext "Email này đã được đăng ký"
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        dao.addUser(UserEntity(e, name.trim(), Base64.encodeToString(salt, Base64.NO_WRAP), hash(pass, salt)))
        startSession(e, name.trim())
        null
    }

    suspend fun login(email: String, pass: String): String? = withContext(Dispatchers.IO) {
        val e = email.trim().lowercase()
        val u = AppDatabase.get(appContext).users().user(e)
        val ok = u != null && hash(pass, Base64.decode(u.salt, Base64.NO_WRAP)) == u.hash
        if (!ok) return@withContext "Email hoặc mật khẩu không đúng"
        startSession(u!!.email, u.name)
        null
    }

    /** Đăng nhập Google giả lập (chưa có Firebase). */
    suspend fun demoGoogle() = startSession("google.demo@gmail.com", "Người Dùng Google")
}
