package com.example.util

import com.example.data.model.AppLanguage

data class PrivacyStrings(
    val pageTitle: String,
    val pageSubtitle: String,
    val topShowcaseCaption: String,
    val guidelinesHeader: String,
    val studentPrivacyTitle: String,
    val studentPrivacyPoints: List<String>,
    val accountSecurityTitle: String,
    val accountSecurityPoints: List<String>,
    val studyDataTitle: String,
    val studyDataPoints: List<String>,
    val aiGuidelinesTitle: String,
    val aiGuidelinesPoints: List<String>,
    val uploadGuidelinesTitle: String,
    val uploadGuidelinesPoints: List<String>,
    val importantNoticeTitle: String,
    val importantNoticeBody: String,
    val controlsHeader: String,
    val ctrlPrivacyPolicyTitle: String,
    val ctrlPrivacyPolicyDesc: String,
    val ctrlAccountSecurityTitle: String,
    val ctrlAccountSecurityDesc: String,
    val ctrlManageHistoryTitle: String,
    val ctrlManageHistoryDesc: String,
    val ctrlManageBookmarksTitle: String,
    val ctrlManageBookmarksDesc: String,
    val ctrlNotificationPrefsTitle: String,
    val ctrlNotificationPrefsDesc: String,
    val ctrlPrivateUploadsTitle: String,
    val ctrlPrivateUploadsDesc: String,
    val ctrlDeleteAccountTitle: String,
    val ctrlDeleteAccountDesc: String,
    val ctrlContactSupportTitle: String,
    val ctrlContactSupportDesc: String,
    val actionClose: String,
    val actionSave: String,
    val actionCancel: String
)

fun privacyStringsFor(language: AppLanguage): PrivacyStrings = when (language) {
    AppLanguage.ENGLISH -> PrivacyStrings(
        pageTitle = "Privacy & Trust",
        pageSubtitle = "Student Data Protection & Controls",
        topShowcaseCaption = "Creator & Academic Integrity Showcase",
        guidelinesHeader = "TRUST & PRIVACY GUIDELINES",
        studentPrivacyTitle = "Student Privacy",
        studentPrivacyPoints = listOf(
            "Student personal information must be protected.",
            "Never share private account information with unauthorized people.",
            "Student email addresses and phone numbers must remain protected.",
            "Only authorized administrators can access permitted administrative information."
        ),
        accountSecurityTitle = "Account Security",
        accountSecurityPoints = listOf(
            "Always keep your password private.",
            "Never share your OTP with anyone.",
            "Log out when using a shared device.",
            "Report suspicious account activity."
        ),
        studyDataTitle = "Study Data Protection",
        studyDataPoints = listOf(
            "Your study activity—such as opened chapters, reading progress, mock test scores, and bookmarks—is saved privately to your account.",
            "Protect personal bookmarks, notes and reading history.",
            "Students can view and clear their saved study history at any time.",
            "Uploaded PDFs and study notes remain private by default unless you choose to request public sharing."
        ),
        aiGuidelinesTitle = "AI Study Guidelines",
        aiGuidelinesPoints = listOf(
            "AI-generated answers are educational assistance.",
            "Students should verify important academic information.",
            "AI-generated content must be reviewed before official publication.",
            "Do not present unverified information as confirmed facts."
        ),
        uploadGuidelinesTitle = "Student Upload Guidelines",
        uploadGuidelinesPoints = listOf(
            "Upload only educational and permitted materials.",
            "Do not upload someone else's private information.",
            "Public sharing requires appropriate Super Admin approval."
        ),
        importantNoticeTitle = "Important Notice",
        importantNoticeBody = "ENVS / AEC® is designed to support students in their academic learning. We aim to maintain a safe, respectful and privacy-conscious learning environment.",
        controlsHeader = "PRIVACY CONTROLS",
        ctrlPrivacyPolicyTitle = "View Privacy Policy",
        ctrlPrivacyPolicyDesc = "Read full data handling & storage details",
        ctrlAccountSecurityTitle = "Account Security",
        ctrlAccountSecurityDesc = "Change password, recovery question & report alerts",
        ctrlManageHistoryTitle = "Manage Study History",
        ctrlManageHistoryDesc = "Review or clear saved reading history",
        ctrlManageBookmarksTitle = "Manage Bookmarks",
        ctrlManageBookmarksDesc = "View or clear saved chapter & Q&A bookmarks",
        ctrlNotificationPrefsTitle = "Notification Preferences",
        ctrlNotificationPrefsDesc = "Control study updates, test & upload alerts",
        ctrlPrivateUploadsTitle = "Private PDF and Notes Settings",
        ctrlPrivateUploadsDesc = "Default upload privacy & manage personal files",
        ctrlDeleteAccountTitle = "Request Account Deletion",
        ctrlDeleteAccountDesc = "Submit deletion request or erase account data",
        ctrlContactSupportTitle = "Contact Support",
        ctrlContactSupportDesc = "Send a privacy or academic support message",
        actionClose = "Close",
        actionSave = "Save",
        actionCancel = "Cancel"
    )

    AppLanguage.BENGALI -> PrivacyStrings(
        pageTitle = "গোপনীয়তা ও বিশ্বাস",
        pageSubtitle = "শিক্ষার্থী তথ্য সুরক্ষা ও নিয়ন্ত্রণ",
        topShowcaseCaption = "নির্মাতা ও একাডেমিক সততার প্রদর্শনী",
        guidelinesHeader = "TRUST & PRIVACY GUIDELINES",
        studentPrivacyTitle = "শিক্ষার্থীর গোপনীয়তা (Student Privacy)",
        studentPrivacyPoints = listOf(
            "শিক্ষার্থীদের ব্যক্তিগত তথ্য অবশ্যই সুরক্ষিত রাখতে হবে।",
            "অননুমোদিত কারো সাথে ব্যক্তিগত অ্যাকাউন্টের তথ্য কখনোই শেয়ার করবেন না।",
            "শিক্ষার্থীদের ইমেইল ঠিকানা এবং মোবাইল নম্বর সুরক্ষিত থাকবে।",
            "শুধুমাত্র অনুমোদিত অ্যাডমিনিস্ট্রেটররা প্রয়োজনীয় প্রশাসনিক তথ্য দেখতে পারবেন।"
        ),
        accountSecurityTitle = "অ্যাকাউন্ট নিরাপত্তা (Account Security)",
        accountSecurityPoints = listOf(
            "সর্বদা আপনার পাসওয়ার্ড গোপন রাখুন।",
            "আপনার OTP কখনোই কারো সাথে শেয়ার করবেন না।",
            "শেয়ার্ড বা অন্যের ডিভাইস ব্যবহার করলে অবশ্যই লগ আউট করুন।",
            "সন্দেহজনক অ্যাকাউন্ট কার্যক্রম দেখলে সাথে সাথে রিপোর্ট করুন।"
        ),
        studyDataTitle = "অধ্যয়ন তথ্য সুরক্ষা (Study Data Protection)",
        studyDataPoints = listOf(
            "আপনার খোলা অধ্যায়, পড়ার অগ্রগতি, মক টেস্টের নম্বর এবং বুকমার্ক কেবল আপনার অ্যাকাউন্টে ব্যক্তিগতভাবে সংরক্ষিত হয়।",
            "ব্যক্তিগত বুকমার্ক, নোট এবং পড়ার ইতিহাস সুরক্ষিত রাখা হয়।",
            "শিক্ষার্থীরা যেকোনো সময় তাদের সংরক্ষিত অধ্যয়নের ইতিহাস পরিচালনা ও মুছতে পারবেন।",
            "আপলোড করা ব্যক্তিগত পিডিএফ এবং নোট আপনি শেয়ার করতে না চাইলে ব্যক্তিগতই থাকবে।"
        ),
        aiGuidelinesTitle = "AI অধ্যয়ন নির্দেশিকা (AI Study Guidelines)",
        aiGuidelinesPoints = listOf(
            "AI-তৈরি উত্তরগুলো কেবল শিক্ষামূলক সহায়তা।",
            "শিক্ষার্থীদের গুরুত্বপূর্ণ একাডেমিক তথ্য যাচাই করে নেওয়া উচিত।",
            "আনুষ্ঠানিক প্রকাশের আগে AI-তৈরি বিষয়বস্তু অবশ্যই পর্যালোচনা করতে হবে।",
            "অযাচাইকৃত তথ্যকে নিশ্চিত সত্য হিসেবে উপস্থাপন করবেন না।"
        ),
        uploadGuidelinesTitle = "শিক্ষার্থী আপলোড নির্দেশিকা (Student Upload Guidelines)",
        uploadGuidelinesPoints = listOf(
            "শুধুমাত্র শিক্ষামূলক এবং অনুমোদিত উপকরণ আপলোড করুন।",
            "অন্য কারো ব্যক্তিগত তথ্য আপলোড করবেন না।",
            "সর্বজনীনভাবে শেয়ার করার জন্য উপযুক্ত অনুমোদন প্রয়োজন।"
        ),
        importantNoticeTitle = "গুরুত্বপূর্ণ বিজ্ঞপ্তি (Important Notice)",
        importantNoticeBody = "ENVS / AEC® শিক্ষার্থীদের একাডেমিক শিক্ষায় সহায়তা করার জন্য তৈরি। আমরা একটি নিরাপদ, সম্মানজনক এবং গোপনীয়তা-সচেতন শিক্ষার পরিবেশ বজায় রাখতে প্রতিশ্রুতিবদ্ধ।",
        controlsHeader = "গোপনীয়তা নিয়ন্ত্রণ (PRIVACY CONTROLS)",
        ctrlPrivacyPolicyTitle = "গোপনীয়তা নীতি দেখুন",
        ctrlPrivacyPolicyDesc = "সম্পূর্ণ তথ্য সুরক্ষা ও সংরক্ষণ বিবরণ পড়ুন",
        ctrlAccountSecurityTitle = "অ্যাকাউন্ট নিরাপত্তা",
        ctrlAccountSecurityDesc = "পাসওয়ার্ড পরিবর্তন, রিকভারি প্রশ্ন ও নিরাপত্তা রিপোর্ট",
        ctrlManageHistoryTitle = "অধ্যয়নের ইতিহাস পরিচালনা",
        ctrlManageHistoryDesc = "সংরক্ষিত পড়ার ইতিহাস দেখুন বা মুছুন",
        ctrlManageBookmarksTitle = "বুকমার্ক পরিচালনা",
        ctrlManageBookmarksDesc = "সংরক্ষিত বুকমার্ক দেখুন বা মুছুন",
        ctrlNotificationPrefsTitle = "বিজ্ঞপ্তি পছন্দসমূহ",
        ctrlNotificationPrefsDesc = "অধ্যয়ন আপডেট, টেস্ট ও আপলোড সতর্কতা নিয়ন্ত্রণ",
        ctrlPrivateUploadsTitle = "ব্যক্তিগত পিডিএফ ও নোট সেটিংস",
        ctrlPrivateUploadsDesc = "ডিফল্ট প্রাইভেসি ও ব্যক্তিগত ফাইল পরিচালনা",
        ctrlDeleteAccountTitle = "অ্যাকাউন্ট মুছে ফেলার অনুরোধ",
        ctrlDeleteAccountDesc = "মুছে ফেলার অনুরোধ বা অ্যাকাউন্ট ডেটা মুছুন",
        ctrlContactSupportTitle = "সাপোর্টে যোগাযোগ করুন",
        ctrlContactSupportDesc = "গোপনীয়তা বা একাডেমিক সহায়তার বার্তা পাঠান",
        actionClose = "বন্ধ করুন",
        actionSave = "সংরক্ষণ",
        actionCancel = "বাতিল"
    )

    AppLanguage.HINDI -> PrivacyStrings(
        pageTitle = "गोपनीयता और विश्वास",
        pageSubtitle = "छात्र डेटा सुरक्षा और नियंत्रण",
        topShowcaseCaption = "निर्माता और शैक्षणिक सत्यनिष्ठा प्रदर्शनी",
        guidelinesHeader = "TRUST & PRIVACY GUIDELINES",
        studentPrivacyTitle = "छात्र गोपनीयता (Student Privacy)",
        studentPrivacyPoints = listOf(
            "छात्रों की व्यक्तिगत जानकारी सुरक्षित रखी जानी चाहिए।",
            "अनधिकृत व्यक्तियों के साथ कभी भी निजी खाता जानकारी साझा न करें।",
            "छात्रों के ईमेल पते और फ़ोन नंबर सुरक्षित रखे जाएंगे।",
            "केवल अधिकृत प्रशासक ही अनुमत प्रशासनिक जानकारी देख सकते हैं।"
        ),
        accountSecurityTitle = "खाता सुरक्षा (Account Security)",
        accountSecurityPoints = listOf(
            "अपना पासवर्ड हमेशा निजी रखें।",
            "अपना OTP कभी भी किसी के साथ साझा न करें।",
            "साझा डिवाइस का उपयोग करते समय लॉग आउट अवश्य करें।",
            "संदिग्ध खाता गतिविधि की तुरंत रिपोर्ट करें।"
        ),
        studyDataTitle = "अध्ययन डेटा सुरक्षा (Study Data Protection)",
        studyDataPoints = listOf(
            "आपकी अध्ययन गतिविधि—जैसे खोले गए अध्याय, पठन प्रगति, मॉक टेस्ट स्कोर और बुकमार्क—आपके खाते में निजी रूप से सहेजी जाती है।",
            "व्यक्तिगत बुकमार्क, नोट्स और पठन इतिहास सुरक्षित रखा जाता है।",
            "छात्र किसी भी समय अपने सहेजे गए अध्ययन इतिहास को देख और साफ़ कर सकते हैं।",
            "अपलोड की गई निजी PDF और नोट्स तब तक निजी रहते हैं जब तक छात्र उन्हें साझा न करे।"
        ),
        aiGuidelinesTitle = "AI अध्ययन दिशानिर्देश (AI Study Guidelines)",
        aiGuidelinesPoints = listOf(
            "AI द्वारा उत्पन्न उत्तर केवल शैक्षणिक सहायता हैं।",
            "छात्रों को महत्वपूर्ण शैक्षणिक जानकारी की पुष्टि स्वयं करनी चाहिए।",
            "आधिकारिक प्रकाशन से पहले AI सामग्री की समीक्षा आवश्यक है।",
            "असत्यापित जानकारी को पुष्ट तथ्यों के रूप में प्रस्तुत न करें।"
        ),
        uploadGuidelinesTitle = "छात्र अपलोड दिशानिर्देश (Student Upload Guidelines)",
        uploadGuidelinesPoints = listOf(
            "केवल शैक्षणिक और अनुमत सामग्री ही अपलोड करें।",
            "किसी अन्य व्यक्ति की निजी जानकारी अपलोड न करें।",
            "सार्वजनिक साझाकरण के लिए उचित प्रशासनिक अनुमोदन आवश्यक है।"
        ),
        importantNoticeTitle = "महत्वपूर्ण सूचना (Important Notice)",
        importantNoticeBody = "ENVS / AEC® छात्रों को उनकी शैक्षणिक शिक्षा में सहायता करने के लिए बनाया गया है। हम एक सुरक्षित, सम्मानजनक और गोपनीयता-सचेत शिक्षण वातावरण बनाए रखने का लक्ष्य रखते हैं।",
        controlsHeader = "गोपनीयता नियंत्रण (PRIVACY CONTROLS)",
        ctrlPrivacyPolicyTitle = "गोपनीयता नीति देखें",
        ctrlPrivacyPolicyDesc = "डेटा सुरक्षा और संग्रहण विवरण पढ़ें",
        ctrlAccountSecurityTitle = "खाता सुरक्षा",
        ctrlAccountSecurityDesc = "पासवर्ड बदलें, रिकवरी प्रश्न और संदिग्ध गतिविधि रिपोर्ट",
        ctrlManageHistoryTitle = "अध्ययन इतिहास प्रबंधित करें",
        ctrlManageHistoryDesc = "सहेजे गए पठन इतिहास को देखें या हटाएं",
        ctrlManageBookmarksTitle = "बुकमार्क प्रबंधित करें",
        ctrlManageBookmarksDesc = "सहेजे गए बुकमार्क देखें या हटाएं",
        ctrlNotificationPrefsTitle = "सूचना प्राथमिकताएं",
        ctrlNotificationPrefsDesc = "अध्ययन अपडेट, टेस्ट और अपलोड अलर्ट नियंत्रण",
        ctrlPrivateUploadsTitle = "निजी PDF और नोट्स सेटिंग्स",
        ctrlPrivateUploadsDesc = "डिफ़ॉल्ट अपलोड गोपनीयता और फ़ाइलें प्रबंधित करें",
        ctrlDeleteAccountTitle = "खाता हटाने का अनुरोध",
        ctrlDeleteAccountDesc = "खाता हटाने का अनुरोध या डेटा स्थायी रूप से हटाएं",
        ctrlContactSupportTitle = "सहायता से संपर्क करें",
        ctrlContactSupportDesc = "गोपनीयता या शैक्षणिक सहायता संदेश भेजें",
        actionClose = "बंद करें",
        actionSave = "सहेजें",
        actionCancel = "रद्द करें"
    )
}
