package budgettracker

import budgettracker.model.Language
import budgettracker.service.ErrorCode
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UserServiceTest {

    @Test
    fun registerWithValidData() {
        val env = TestEnv()
        val user = env.users.register("ayse", "ayse@mail.com", "butce2026")
        assertEquals("ayse", user.username)
        assertEquals(1, env.store.data.users.size)
    }

    @Test
    fun registerWithTakenEmail() {
        val env = TestEnv()
        env.newUser()
        assertError(ErrorCode.EMAIL_TAKEN) { env.users.register("ayse2", "ayse@mail.com", "butce2026") }
        assertEquals(1, env.store.data.users.size)
    }

    @Test
    fun registerWithTakenEmailInUppercase() {
        val env = TestEnv()
        env.newUser()
        assertError(ErrorCode.EMAIL_TAKEN) { env.users.register("ayse2", "AYSE@MAIL.COM", "butce2026") }
    }

    @Test
    fun registerWithInvalidEmail() {
        assertError(ErrorCode.EMAIL_INVALID) { TestEnv().users.register("ayse", "aysemail.com", "butce2026") }
    }

    @Test
    fun registerWithSevenCharacterPassword() {
        assertError(ErrorCode.PASSWORD_TOO_SHORT) { TestEnv().users.register("mehmet", "mehmet@mail.com", "abc1234") }
    }

    @Test
    fun registerWithEightCharacterPassword() {
        val env = TestEnv()
        env.users.register("mehmet", "mehmet@mail.com", "abcd1234")
        assertEquals(1, env.store.data.users.size)
    }

    @Test
    fun registerWithEmptyUsername() {
        assertError(ErrorCode.USERNAME_EMPTY) { TestEnv().users.register("", "ayse@mail.com", "butce2026") }
    }

    @Test
    fun loginWithCorrectPassword() {
        val env = TestEnv()
        env.newUser()
        val user = env.users.login("ayse@mail.com", "butce2026")
        assertEquals("ayse", env.users.currentUser?.username)
        assertEquals("ayse", user.username)
    }

    @Test
    fun loginWithWrongPassword() {
        val env = TestEnv()
        env.newUser()
        assertError(ErrorCode.LOGIN_FAILED) { env.users.login("ayse@mail.com", "yanlis123") }
    }

    @Test
    fun loginWithUnknownEmail() {
        val env = TestEnv()
        env.newUser()
        assertError(ErrorCode.LOGIN_FAILED) { env.users.login("yok@mail.com", "butce2026") }
    }

    @Test
    fun loginWithEmptyPassword() {
        val env = TestEnv()
        env.newUser()
        assertError(ErrorCode.PASSWORD_EMPTY) { env.users.login("ayse@mail.com", "") }
    }

    @Test
    fun fourWrongAttemptsThenCorrect() {
        val env = TestEnv()
        env.newUser()
        repeat(4) { assertError(ErrorCode.LOGIN_FAILED) { env.users.login("ayse@mail.com", "yanlis123") } }
        val user = env.users.login("ayse@mail.com", "butce2026")
        assertNull(user.lockedUntil)
    }

    @Test
    fun fiveWrongAttemptsLockAccount() {
        val env = TestEnv()
        env.newUser()
        repeat(4) { assertError(ErrorCode.LOGIN_FAILED) { env.users.login("ayse@mail.com", "yanlis123") } }
        assertError(ErrorCode.ACCOUNT_LOCKED) { env.users.login("ayse@mail.com", "yanlis123") }
    }

    @Test
    fun lockedAccountRejectsCorrectPassword() {
        val env = TestEnv()
        env.newUser()
        repeat(5) { runCatching { env.users.login("ayse@mail.com", "yanlis123") } }
        env.clock.advance(Duration.ofSeconds(30))
        assertError(ErrorCode.ACCOUNT_LOCKED) { env.users.login("ayse@mail.com", "butce2026") }
    }

    @Test
    fun loginAfterLockExpires() {
        val env = TestEnv()
        env.newUser()
        repeat(5) { runCatching { env.users.login("ayse@mail.com", "yanlis123") } }
        env.clock.advance(Duration.ofSeconds(61))
        assertEquals("ayse", env.users.login("ayse@mail.com", "butce2026").username)
    }

    @Test
    fun logoutClearsCurrentUser() {
        val env = TestEnv()
        env.newUser()
        env.users.login("ayse@mail.com", "butce2026")
        env.users.logout()
        assertNull(env.users.currentUser)
    }

    @Test
    fun languageIsKeptAfterRestart() {
        val env = TestEnv()
        env.store.data.language = Language.EN
        env.store.save()
        assertEquals(Language.EN, env.reopen().data.language)
    }

    @Test
    fun passwordIsNotStoredAsPlainText() {
        val env = TestEnv()
        env.newUser()
        assertTrue(env.store.records.values.none { "butce2026" in it })
    }
}
