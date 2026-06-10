package com.example.ui.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage(val code: String, val displayName: String, val dir: LayoutDirection) {
    ENGLISH("en", "English", LayoutDirection.Ltr),
    BENGALI("bn", "বাংলা", LayoutDirection.Ltr),
    ARABIC("ar", "العربية", LayoutDirection.Rtl)
}

interface AppStrings {
    val appName: String
    val loginHeader: String
    val signUpHeader: String
    val emailOrPhone: String
    val password: String
    val confirmPassword: String
    val fullName: String
    val showPassword: String
    val hidePassword: String
    val forgotPassword: String
    val createAccount: String
    val loginButton: String
    val signUpButton: String
    val alreadyHaveAccount: String
    val resetEmailSent: String
    val enterOtp: String
    val verifyProceed: String
    val otpSentMessage: String
    val sendResetLink: String
    val searchVault: String
    val securityScore: String
    val totalSecured: String
    val lastUpdated: String
    
    // Categories
    val all: String
    val accounts: String
    val passwords: String
    val contacts: String
    val websites: String
    val notes: String
    val business: String
    val study: String
    
    // Actions
    val addNew: String
    val editItem: String
    val save: String
    val delete: String
    val cancel: String
    val details: String
    val securityLevel: String
    val title: String
    val usernameOrEmail: String
    val websiteUrl: String
    val notesHint: String
    val passwordStrength: String
    val generatePassword: String
    val copySuccess: String
    val favorite: String
    
    // Verification
    val emailVerify: String
    val phoneVerify: String
    val success: String
    val errorMismatch: String
    val requireFields: String
    val logout: String
    val logInWithGoogle: String
    val logInWithMicrosoft: String
    val forgotTitle: String
    val backToLogin: String
}

object EnglishStrings : AppStrings {
    override val appName = "Personal Digital Vault"
    override val loginHeader = "SECURE INGRESS"
    override val signUpHeader = "CREATE IDENTITY"
    override val emailOrPhone = "Email Address or Phone Number"
    override val password = "Vault Master Password"
    override val confirmPassword = "Confirm Master Password"
    override val fullName = "Full Name"
    override val showPassword = "Show Code"
    override val hidePassword = "Hide Code"
    override val forgotPassword = "Forgot Password?"
    override val createAccount = "Create New Account"
    override val loginButton = "INITIALIZE INSIGHT"
    override val signUpButton = "ESTABLISH SECURITY"
    override val alreadyHaveAccount = "Already registered? Login"
    override val resetEmailSent = "A secure reset link has been dispatched to your email."
    override val enterOtp = "Enter 6-Digit OTP"
    override val verifyProceed = "VERIFY IDENTITY"
    override val otpSentMessage = "A secure verification code has been dispatched via SMS."
    override val sendResetLink = "DISPATCH LINK"
    override val searchVault = "Search secure vault..."
    override val securityScore = "VAULT VIGIL INTEGRITY"
    override val totalSecured = "SECURED ARTIFACTS"
    override val lastUpdated = "Last Guard Check"
    
    override val all = "ALL"
    override val accounts = "ACCOUNTS"
    override val passwords = "PASSWORDS"
    override val contacts = "CONTACTS"
    override val websites = "WEBSITES"
    override val notes = "NOTES"
    override val business = "BUSINESS"
    override val study = "STUDY"
    
    override val addNew = "ADD ARTIFACT"
    override val editItem = "EDIT ARTIFACT"
    override val save = "SAVE ARTIFACT"
    override val delete = "PURGE"
    override val cancel = "ABORT"
    override val details = "ARTIFACT DETAILS"
    override val securityLevel = "INTEGRITY METRIC"
    override val title = "Resource Name / Title"
    override val usernameOrEmail = "Username / Email ID"
    override val websiteUrl = "Secure Website URL"
    override val notesHint = "Write encrypted notes, recovery keys, or study data..."
    override val passwordStrength = "COMPLEXITY BAR"
    override val generatePassword = "GENERATE CIPHER"
    override val copySuccess = "Copied to Clipboard Securly"
    override val favorite = "FAVORITE"
    
    override val emailVerify = "Verify Email Address"
    override val phoneVerify = "Verify Phone Device"
    override val success = "Security Operations Completed Exceptionally!"
    override val errorMismatch = "Passwords do not match."
    override val requireFields = "All credentials must be specified."
    override val logout = "LOCK VAULT & LOG OUT"
    override val logInWithGoogle = "Connect Google Keyring"
    override val logInWithMicrosoft = "Connect Microsoft Session"
    override val forgotTitle = "RESTORE ACCOUNT"
    override val backToLogin = "BACK TO TERMINAL"
}

object BengaliStrings : AppStrings {
    override val appName = "পার্সোনাল ডিজিটাল ভল্ট"
    override val loginHeader = "নিরাপদ প্রবেশদ্বার"
    override val signUpHeader = "নতুন অ্যাকাউন্ট তৈরি করুন"
    override val emailOrPhone = "ইমেল বা ফোন নম্বর"
    override val password = "ভল্ট মাস্টার পাসওয়ার্ড"
    override val confirmPassword = "পাসওয়ার্ড নিশ্চিত করুন"
    override val fullName = "সম্পূর্ণ নাম"
    override val showPassword = "পাসওয়ার্ড দেখান"
    override val hidePassword = "পাসওয়ার্ড লুকান"
    override val forgotPassword = "পাসওয়ার্ড ভুলে গেছেন?"
    override val createAccount = "নতুন ডেটাবেস আইডি তৈরি করুন"
    override val loginButton = "লগইন করুন"
    override val signUpButton = "নিরাপত্তা নিশ্চিত করুন"
    override val alreadyHaveAccount = "ইতিমধ্যে নিবন্ধিত? লগইন করুন"
    override val resetEmailSent = "একটি নিরাপদ রিসেট লিংক আপনার ইমেইলে পাঠানো হয়েছে।"
    override val enterOtp = "৬-ডিজিটের ওটিপি লিখুন"
    override val verifyProceed = "পরিচয় যাচাই করুন"
    override val otpSentMessage = "একটি নিরাপদ ওটিপি কোড আপনার ফোনে এসএমএস করা হয়েছে।"
    override val sendResetLink = "রিসেট লিংক পাঠান"
    override val searchVault = "ভল্ট অনুসন্ধান করুন..."
    override val securityScore = "ভল্ট সিকিউরিটি স্কোর"
    override val totalSecured = "সংরক্ষিত ডেটা সংখ্যা"
    override val lastUpdated = "সর্বশেষ আপডেট"
    
    override val all = "সব"
    override val accounts = "অ্যাকাউন্ট"
    override val passwords = "পাসওয়ার্ড"
    override val contacts = "যোগাযোগ"
    override val websites = "ওয়েবসাইট"
    override val notes = "নোট"
    override val business = "ব্যবসা"
    override val study = "অধ্যয়ন"
    
    override val addNew = "তথ্য যুক্ত করুন"
    override val editItem = "সম্পাদনা করুন"
    override val save = "সংরক্ষণ করুন"
    override val delete = "মুছে ফেলুন"
    override val cancel = "বাতিল"
    override val details = "বিস্তারিত বিবরণ"
    override val securityLevel = "নিরাপত্তা মাত্রা"
    override val title = "শিরোনাম"
    override val usernameOrEmail = "ব্যবহারকারীর নাম / ইমেল"
    override val websiteUrl = "ওয়েবসাইট লিংক (URL)"
    override val notesHint = "নিরাপদ নোট বা গুরুত্বপূর্ণ তথ্য লিখুন..."
    override val passwordStrength = "পাসওয়ার্ডের জটিলতা"
    override val generatePassword = "পাসওয়ার্ড তৈরি করুন"
    override val copySuccess = "ক্লিপবোর্ডে নিরাপদে কপি করা হয়েছে"
    override val favorite = "প্রিয় তালিকা"
    
    override val emailVerify = "ইমেল যাচাইকরণ"
    override val phoneVerify = "ফোন নম্বর যাচাইকরণ"
    override val success = "নিরাপত্তা কার্যক্রম সফলভাবে সম্পন্ন হয়েছে!"
    override val errorMismatch = "পাসওয়ার্ড মিলছে না।"
    override val requireFields = "সব তথ্য প্রদান করা আবশ্যক।"
    override val logout = "ভল্ট লক ও লগ আউট"
    override val logInWithGoogle = "গুগল আইডি সংযুক্ত করুন"
    override val logInWithMicrosoft = "মাইক্রোসফট সেশন যুক্ত করুন"
    override val forgotTitle = "অ্যাকাউন্ট পুনরুদ্ধার"
    override val backToLogin = "লগইন স্ক্রিনে ফিরে যান"
}

object ArabicStrings : AppStrings {
    override val appName = "المخزن الرقمي الشخصي"
    override val loginHeader = "الدخول الآمن"
    override val signUpHeader = "إنشاء هوية جديدة"
    override val emailOrPhone = "البريد الإلكتروني أو الهاتف"
    override val password = "كلمة مرور المخزن الرئيسية"
    override val confirmPassword = "تأكيد كلمة المرور"
    override val fullName = "الاسم الكامل"
    override val showPassword = "عرض الرمز"
    override val hidePassword = "إخفاء الرمز"
    override val forgotPassword = "هل نسيت كلمة المرور؟"
    override val createAccount = "إنشاء حساب جديد"
    override val loginButton = "تهيئة الدخول"
    override val signUpButton = "تأسيس الحماية"
    override val alreadyHaveAccount = "هل لديك حساب بالفعل؟ دخول"
    override val resetEmailSent = "تم إرسال رابط إعادة تعيين آمن إلى بريدك الإلكتروني."
    override val enterOtp = "أدخل رمز التحقق (OTP) المكون من 6 أرقام"
    override val verifyProceed = "التحقق من الهوية"
    override val otpSentMessage = "تم إرسال رمز تحقق آمن عبر الرسائل النصية."
    override val sendResetLink = "إرسال رابط استعادة"
    override val searchVault = "البحث في المخزن الآمن..."
    override val securityScore = "مقياس النزاهة والتحصين"
    override val totalSecured = "العناصر المؤمنة"
    override val lastUpdated = "آخر حماية للمستند"
    
    override val all = "الكل"
    override val accounts = "الحسابات"
    override val passwords = "كلمات المرور"
    override val contacts = "الهواتف"
    override val websites = "المواقع"
    override val notes = "الملاحظات"
    override val business = "الأعمال"
    override val study = "الدراسة"
    
    override val addNew = "إضافة عنصر"
    override val editItem = "تعديل العنصر"
    override val save = "حفظ البيانات"
    override val delete = "تطهير وحذف"
    override val cancel = "إلغاء العملية"
    override val details = "تفاصيل المستند المشفر"
    override val securityLevel = "نزاهة التشفير"
    override val title = "اسم المورد / العنوان"
    override val usernameOrEmail = "اسم المستخدم / البريد الإلكتروني"
    override val websiteUrl = "عنوان الموقع الآمن (URL)"
    override val notesHint = "اكتب ملاحظات مشفرة أو مفاتيح استرداد..."
    override val passwordStrength = "مقياس التعقيد"
    override val generatePassword = "توليد كلمة مرور"
    override val copySuccess = "تم النسخ إلى الحافظة بأمان"
    override val favorite = "مفضلة"
    
    override val emailVerify = "التحقق من البريد الإلكتروني"
    override val phoneVerify = "التحقق من الهاتف"
    override val success = "اكتملت العمليات الأمنية بنجاح تام!"
    override val errorMismatch = "كلمات المرور غير متطابقة."
    override val requireFields = "يجب تحديد جميع البيانات المطلوبة."
    override val logout = "قفل المخزن وتسجيل الخروج"
    override val logInWithGoogle = "ربط مفاتيح Google"
    override val logInWithMicrosoft = "ربط جلسة Microsoft"
    override val forgotTitle = "استعادة الحساب"
    override val backToLogin = "العودة لمحطة الدخول"
}

typealias LanguageState = androidx.compose.runtime.MutableState<AppLanguage>

val LocalLanguage: ProvidableCompositionLocal<AppLanguage> = compositionLocalOf { AppLanguage.ENGLISH }
val LocalStrings: ProvidableCompositionLocal<AppStrings> = compositionLocalOf { EnglishStrings }

@Composable
fun ProvideLocalizedApp(
    currentLanguage: AppLanguage,
    content: @Composable () -> Unit
) {
    val strings = when (currentLanguage) {
        AppLanguage.ENGLISH -> EnglishStrings
        AppLanguage.BENGALI -> BengaliStrings
        AppLanguage.ARABIC -> ArabicStrings
    }
    CompositionLocalProvider(
        LocalLanguage provides currentLanguage,
        LocalStrings provides strings,
        content = content
    )
}
