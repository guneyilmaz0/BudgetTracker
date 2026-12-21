package budgettracker.i18n

import budgettracker.model.BadgeType
import budgettracker.model.Language
import budgettracker.model.Period
import budgettracker.model.TransactionType
import budgettracker.service.ErrorCode
import java.time.YearMonth

class Strings private constructor(private val languageCode: Language) {
    private fun text(turkish: String, english: String): String {
        return if (languageCode == Language.TR) turkish else english
    }

    val appName = "Budget Tracker"
    val introduction = text("Bütçen bir bakışta.", "Your budget at a glance.")
    val introductionBody = text(
        "Gelirini, giderlerini ve birikim hedeflerini tek yerden takip et.",
        "Keep track of your income, expenses and savings goals in one place.",
    )
    val welcomeBack = text("Tekrar hoş geldin", "Welcome back")
    val signInHint = text("Bütçeni görmek için hesabına giriş yap.", "Log in to view your budget.")
    val createAccount = text("Hesabını oluştur", "Create your account")
    val registerHint = text("Bütçeni takip etmeye başlamak için bilgilerini gir.", "Enter your details to start tracking your budget.")
    val emailHint = text("ornek@eposta.com", "name@example.com")
    val passwordHint = text("En az 8 karakter", "At least 8 characters")
    val showPassword = text("Şifreyi göster", "Show password")
    val hidePassword = text("Şifreyi gizle", "Hide password")
    val darkMode = text("Koyu temaya geç", "Use dark theme")
    val lightMode = text("Açık temaya geç", "Use light theme")
    val menu = text("Menü", "Menu")
    val overview = text("Genel bakış", "Overview")
    val totalBalance = text("Toplam bakiye", "Total balance")
    val monthlyIncome = text("Aylık gelir", "Monthly income")
    val monthlyExpense = text("Aylık gider", "Monthly expenses")
    val monthlyNet = text("Aylık net", "Monthly net")
    val firstEntry = text("İlk işlemini ekle", "Add your first transaction")
    val firstEntryHint = text(
        "Bir gelir veya gider kaydettiğinde aylık özetin ve grafiklerin burada görünecek.",
        "Record income or an expense to see your monthly activity and charts here.",
    )
    val recent = text("Son işlemler", "Recent transactions")
    val seeAll = text("Tümünü gör", "View all")
    val limits = text("Harcama limitleri", "Spending limits")
    val noLimits = text("Henüz harcama limiti belirlemedin.", "You haven't set a spending limit yet.")
    val cashFlow = text("Nakit akışı", "Cash flow")
    val pastMonths = text("Son 6 ay", "Last 6 months")
    val noActivity = text("Bu dönemde işlem yok", "No activity in this period")
    val noMatch = text("Filtrelere uygun işlem yok", "No matching transactions")
    val previousMonth = text("Önceki ay", "Previous month")
    val nextMonth = text("Sonraki ay", "Next month")
    val distribution = text("Gider dağılımı", "Expense breakdown")
    val other = text("Diğer", "Other")
    val connectionError = text("Bağlantı kurulamadı", "Connection failed")
    val dataError = text("Veriler okunamadı", "Unable to read data")
    val login = text("Giriş Yap", "Log In")
    val register = text("Kayıt Ol", "Sign Up")
    val logout = text("Çıkış Yap", "Log Out")
    val username = text("Kullanıcı Adı", "Username")
    val email = text("E-posta", "Email")
    val password = text("Şifre", "Password")
    val noAccount = text("Hesabın yok mu?", "Don’t have an account?")
    val haveAccount = text("Zaten hesabın var mı?", "Already have an account?")
    val registerSuccess = text(
        "Kayıt başarılı, giriş yapabilirsiniz",
        "Registration successful, you can log in",
    )

    val dashboard = text("Ana Sayfa", "Home")
    val transactions = text("İşlemler", "Transactions")
    val categories = text("Kategoriler", "Categories")
    val goals = text("Hedefler", "Goals")
    val recurring = text("Tekrarlayan", "Recurring")
    val reports = text("Raporlar", "Reports")
    val balance = text("Bakiye", "Balance")
    val income = text("Gelir", "Income")
    val expense = text("Gider", "Expense")
    val remaining = text("Kalan", "Remaining")
    val amount = text("Tutar", "Amount")
    val category = text("Kategori", "Category")
    val date = text("Tarih", "Date")
    val description = text("Açıklama", "Description")
    val type = text("Tür", "Type")

    val save = text("Kaydet", "Save")
    val cancel = text("İptal", "Cancel")
    val add = text("Ekle", "Add")
    val edit = text("Düzenle", "Edit")
    val delete = text("Sil", "Delete")
    val yes = text("Evet", "Yes")
    val no = text("Hayır", "No")
    val all = text("Tümü", "All")
    val allMonths = text("Tüm aylar", "All months")

    val addTransaction = text("İşlem Ekle", "Add Transaction")
    val editTransaction = text("İşlemi Düzenle", "Edit Transaction")
    val deleteConfirm = text(
        "Bu işlemi silmek istediğinize emin misiniz?",
        "Are you sure you want to delete this transaction?",
    )
    val noTransactions = text("Henüz kayıtlı işleminiz yok", "You have no transactions yet")

    val newCategory = text("Yeni Kategori", "New Category")
    val categoryName = text("Kategori adı", "Category name")
    val limit = text("Limit", "Limit")
    val setLimit = text("Limit Belirle", "Set Limit")
    val noLimit = text("Limit yok", "No limit")
    val limitNear = text("Limite yaklaşıldı", "Approaching the limit")

    val newGoal = text("Yeni Hedef", "New Goal")
    val goalName = text("Hedef adı", "Goal name")
    val targetAmount = text("Hedef tutar", "Target amount")
    val saved = text("Biriken", "Saved")
    val addMoney = text("Para Ekle", "Add Money")
    val completed = text("Tamamlandı", "Completed")
    val noGoals = text("Henüz tasarruf hedefiniz yok", "You have no savings goals yet")

    val newRecurring = text("Tekrarlayan İşlem Tanımla", "New Recurring Transaction")
    val period = text("Periyot", "Period")
    val startDate = text("Başlangıç", "Start")
    val stop = text("Durdur", "Stop")
    val stopped = text("Durduruldu", "Stopped")
    val noRecurring = text("Tanımlı tekrarlayan işlem yok", "No recurring transactions")

    val monthlySummary = text("Aylık Özet", "Monthly Summary")
    val categoryDistribution = text("Kategori Dağılımı", "Category Distribution")
    val noExpenses = text("Bu ay için gider kaydı yok", "No expenses for this month")
    val exportCsv = text("CSV olarak dışa aktar", "Export as CSV")
    val exportPdf = text("PDF olarak dışa aktar", "Export as PDF")

    val badges = text("Rozetler", "Badges")
    val noBadges = text("Henüz rozet kazanılmadı", "No badges earned yet")

    val dataCorrupted = text(
        "Veritabanındaki bazı kayıtlar okunamadı. Bu kayıtlar yedek koleksiyona taşınıp devam edilsin mi?",
        "Some records in the database could not be read. Move them to a backup collection and continue?",
    )
    val databaseUnavailable = text(
        "MongoDB'ye bağlanılamadı. MongoDB'nin localhost:27017 üzerinde çalıştığından emin olun.",
        "Could not connect to MongoDB. Make sure MongoDB is running on localhost:27017.",
    )
    val retry = text("Tekrar Dene", "Retry")
    val resetData = text("Devam Et", "Continue")
    val exit = text("Kapat", "Close")
    val language = text("Dil", "Language")
    val dateHint = text("gg.aa.yyyy", "dd.mm.yyyy")

    fun percent(value: String) = text("%$value", "$value%")
    fun limitExceeded(amount: String) = text("$amount aşıldı", "Exceeded by $amount")
    fun exported(path: String) = text("Dosya kaydedildi: $path", "File saved: $path")
    fun newBadge(name: String) = text("Yeni rozet kazandınız: $name", "New badge earned: $name")
    fun welcome(name: String) = text("Hoş geldin, $name", "Welcome, $name")

    fun transactionType(type: TransactionType) = if (type == TransactionType.INCOME) income else expense

    fun period(period: Period) = when (period) {
        Period.WEEKLY -> text("Haftalık", "Weekly")
        Period.MONTHLY -> text("Aylık", "Monthly")
    }

    fun badgeRule(type: BadgeType) = when (type) {
        BadgeType.GOAL_HUNTER -> text("İlk birikim hedefini tamamla.", "Complete your first savings goal.")
        BadgeType.REGULAR_RECORDER -> text("30 gün üst üste her gün işlem kaydet.", "Record a transaction every day for 30 days.")
        BadgeType.DISCIPLINED_BUDGETER -> text(
            "En az bir limit belirle. Gider kaydettiğin ayı hiçbir limiti aşmadan bitir.",
            "Set at least one limit. Finish a month with expenses and stay within every limit.",
        )
    }

    fun badge(type: BadgeType) = when (type) {
        BadgeType.GOAL_HUNTER -> text("Hedef Avcısı", "Goal Hunter")
        BadgeType.DISCIPLINED_BUDGETER -> text("Disiplinli Bütçeci", "Disciplined Budgeter")
        BadgeType.REGULAR_RECORDER -> text("Düzenli Kayıtçı", "Regular Recorder")
    }

    private val months = if (languageCode == Language.TR) {
        listOf("Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
               "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık")
    } else {
        listOf("January", "February", "March", "April", "May", "June",
               "July", "August", "September", "October", "November", "December")
    }

    fun monthName(month: Int) = months[month - 1]

    fun yearMonth(value: YearMonth) = "${monthName(value.monthValue)} ${value.year}"

    fun error(code: ErrorCode) = when (code) {
        ErrorCode.USERNAME_EMPTY -> text("Kullanıcı adı boş olamaz", "Username cannot be empty")
        ErrorCode.EMAIL_INVALID -> text("Geçerli bir e-posta adresi girin", "Enter a valid email address")
        ErrorCode.EMAIL_TAKEN -> text("Bu e-posta adresi zaten kayıtlı", "This email is already registered")
        ErrorCode.PASSWORD_TOO_SHORT -> text("Şifre en az 8 karakter olmalı", "Password must be at least 8 characters")
        ErrorCode.PASSWORD_EMPTY -> text("Şifre boş olamaz", "Password cannot be empty")
        ErrorCode.LOGIN_FAILED -> text("E-posta veya şifre hatalı", "Incorrect email or password")
        ErrorCode.ACCOUNT_LOCKED -> text(
            "Çok fazla hatalı deneme. Hesap 1 dakika kilitlendi",
            "Too many failed attempts. Account locked for 1 minute",
        )
        ErrorCode.AMOUNT_INVALID -> text("Geçerli bir tutar girin", "Enter a valid amount")
        ErrorCode.AMOUNT_NOT_POSITIVE -> text("Tutar sıfırdan büyük olmalı", "Amount must be greater than zero")
        ErrorCode.CATEGORY_REQUIRED -> text("Kategori seçilmeli", "Select a category")
        ErrorCode.CATEGORY_NAME_EMPTY -> text("Kategori adı boş olamaz", "Category name cannot be empty")
        ErrorCode.CATEGORY_EXISTS -> text(
            "Bu isimde bir kategori zaten var",
            "A category with this name already exists",
        )
        ErrorCode.GOAL_NAME_EMPTY -> text("Hedef adı boş olamaz", "Goal name cannot be empty")
        ErrorCode.DATE_INVALID -> text("Tarih gg.aa.yyyy biçiminde olmalı", "Date must be in dd.mm.yyyy format")
        ErrorCode.NOT_FOUND -> text("Kayıt bulunamadı", "Record not found")
        ErrorCode.DATABASE_UNAVAILABLE -> text("Veritabanına bağlanılamadı", "Could not connect to the database")
    }

    companion object {
        val TR = Strings(Language.TR)
        val EN = Strings(Language.EN)

        fun of(language: Language) = if (language == Language.EN) EN else TR
    }
}
