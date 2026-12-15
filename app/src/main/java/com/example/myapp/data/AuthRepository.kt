package com.example.myapp.data

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.userProfileChangeRequest
import kotlin.coroutines.resume
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

data class Session(val name: String, val email: String) {
    /** Tên gọi: từ cuối của họ tên (Nguyễn Văn An -> An). */
    val firstName: String get() = name.trim().substringAfterLast(' ').ifEmpty { "bạn" }
}

interface AuthRepository {
    val session: StateFlow<Session?>

    /** Các hàm trả về null nếu thành công, hoặc thông báo lỗi. */
    suspend fun register(name: String, email: String, pass: String): String?
    suspend fun login(email: String, pass: String): String?
    suspend fun resetPassword(email: String): String?
    suspend fun demoGoogle()
    suspend fun logout()
}

/**
 * Tài khoản dùng Firebase Authentication (email/mật khẩu).
 * Phiên được nhớ thêm trong SharedPreferences; dữ liệu trên máy vẫn tách theo email.
 */
class FirebaseAuthRepository(context: Context, private val finance: FinanceRepository) : AuthRepository {
    private val firebase get() = FirebaseAuth.getInstance()
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(restore())
    override val session = state.asStateFlow()

    private fun restore(): Session? {
        val email = prefs.getString("email", "").orEmpty()
        if (email.isEmpty()) return null
        // Phiên cũ (tài khoản cục bộ) không có trên Firebase thì phải đăng nhập lại.
        if (email != DEMO_EMAIL && firebase.currentUser == null) {
            prefs.edit().clear().apply()
            return null
        }
        return Session(prefs.getString("name", "").orEmpty(), email)
    }

    private suspend fun startSession(email: String, name: String) {
        finance.openUser(email) // nạp dữ liệu của user này trước khi vào app
        prefs.edit().putString("email", email).putString("name", name).apply()
        state.value = Session(name, email)
    }

    override suspend fun logout() {
        /** Lưu dữ liệu tài chính trước **/
        finance.closeUser()

        /** Đăng xuất Firebase **/
        firebase.signOut()

        /** Xóa thông tin phiên đăng nhập **/
        prefs.edit().clear().apply()

        state.value = null
    }

    override suspend fun demoGoogle() = startSession(DEMO_EMAIL, "Người Dùng Google")

    override suspend fun register(name: String, email: String, pass: String): String? {
        val e = email.trim().lowercase()
        val n = name.trim()
        try {
            val user = firebase.createUserWithEmailAndPassword(e, pass).await().user ?: return "Có lỗi xảy ra, vui lòng thử lại"
            user.updateProfile(userProfileChangeRequest { displayName = n }).await()
        } catch (ex: Exception) {
            return message(ex)
        }
        startSession(e, n)
        return null
    }

    override suspend fun login(email: String, pass: String): String? {
        val e = email.trim().lowercase()
        val n = try {
            firebase.signInWithEmailAndPassword(e, pass).await().user?.displayName
        } catch (ex: Exception) {
            return message(ex)
        }
        startSession(e, n?.takeIf { it.isNotBlank() } ?: e.substringBefore('@'))
        return null
    }

    override suspend fun resetPassword(email: String): String? = try {
        firebase.sendPasswordResetEmail(email.trim().lowercase()).await()
        null
    } catch (ex: Exception) {
        message(ex)
    }

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
        addOnCompleteListener { t ->
            if (t.isSuccessful) cont.resume(t.result)
            else cont.resumeWithException(t.exception ?: IllegalStateException("Tác vụ bị hủy"))
        }
    }

    private fun message(e: Exception): String = when {
        e.message.orEmpty().contains("CONFIGURATION_NOT_FOUND") -> "Chưa bật Authentication trên Firebase Console"
        e is FirebaseNetworkException -> "Không có kết nối mạng"
        e is FirebaseTooManyRequestsException -> "Thử quá nhiều lần, vui lòng đợi một lát"
        e is FirebaseAuthException -> when (e.errorCode) {
            "ERROR_EMAIL_ALREADY_IN_USE" -> "Email này đã được đăng ký"
            "ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND" -> "Email hoặc mật khẩu không đúng"
            "ERROR_INVALID_EMAIL" -> "Email không đúng định dạng"
            "ERROR_WEAK_PASSWORD" -> "Mật khẩu quá yếu"
            "ERROR_USER_DISABLED" -> "Tài khoản đã bị khóa"
            "ERROR_OPERATION_NOT_ALLOWED" -> "Chưa bật đăng nhập Email/Password trên Firebase"
            else -> "Không thực hiện được (${e.errorCode})"
        }
        else -> "Có lỗi xảy ra, vui lòng thử lại".also { android.util.Log.w("Auth", "Lỗi xác thực", e) }
    }

    private companion object {
        /** Đăng nhập Google giả lập (chưa cấu hình Google Sign-In). */
        const val DEMO_EMAIL = "google.demo@gmail.com"
    }
}
