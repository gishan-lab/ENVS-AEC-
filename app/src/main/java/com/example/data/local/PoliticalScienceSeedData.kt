package com.example.data.local

import kotlinx.coroutines.flow.first

/**
 * Original Political Science (রাষ্ট্রবিজ্ঞান) PDF study packs:
 * Preserves all 3 uploaded PDFs verbatim under Political Science:
 *  1. Political Science Honours (CC ও SEC পেপার) — 4 pages, 31 Q&As
 *  2. Political Science Minor (M-2) — 2 pages, 15 Q&As
 *  3. Political Science (CC-1 / SEC গুরুত্বপূর্ণ প্রশ্ন ও উত্তর ১–১৪) — 2 pages, 14 Q&As
 */
object PoliticalScienceSeedData {

    const val SUBJECT_ID = "sub_polsc_cc1"
    const val SEMESTER_ID = "sem_cu_ba_1"
    const val SUBJECT_CODE = "Hons • CC-1 • Minor M-2 • SEC"
    const val SUBJECT_NAME = "Political Science"

    const val HONS_PDF_ASSET_URI = "asset://political_science_honours_cc_sec_qa.pdf"
    const val HONS_PDF_DISPLAY_NAME = "Political_Science_QA_Bengali.pdf"

    const val MINOR_PDF_ASSET_URI = "asset://political_science_minor_m2_qa.pdf"
    const val MINOR_PDF_DISPLAY_NAME = "Political_Science_Minor_M2_QA_Bengali.pdf"

    const val CC14_PDF_ASSET_URI = "asset://political_science_14_qa.pdf"
    const val CC14_PDF_DISPLAY_NAME = "Political_Science_14_QA_Bengali.pdf"

    val subject = SubjectEntity(
        id = SUBJECT_ID,
        semesterId = SEMESTER_ID,
        code = SUBJECT_CODE,
        name = SUBJECT_NAME,
        description = "রাষ্ট্রবিজ্ঞান (Political Science Honours CC ও SEC, Minor M-2 ও CC-1 / SEC গুরুত্বপূর্ণ প্রশ্নোত্তর) — সম্পূর্ণ বাংলা PDF নোটস।"
    )

    val chapters = listOf(
        ChapterEntity(
            id = "ch_polsc_hons_cc_sec_pdf",
            subjectId = SUBJECT_ID,
            number = 1,
            title = "রাষ্ট্রবিজ্ঞান (Political Science Honours) — CC ও SEC পেপার (PDF)",
            overview = "CC ও SEC পেপার — গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (৪ পৃষ্ঠা, ৩১টি প্রশ্নোত্তর) • PDF File: $HONS_PDF_DISPLAY_NAME",
            sourcePdfName = HONS_PDF_DISPLAY_NAME,
            approvalStatus = "APPROVED"
        ),
        ChapterEntity(
            id = "ch_polsc_minor_m2_pdf",
            subjectId = SUBJECT_ID,
            number = 2,
            title = "রাষ্ট্রবিজ্ঞান (Political Science Minor - M-2) — প্রশ্ন ও উত্তর (PDF)",
            overview = "Political Science Minor - M-2 গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (২ পৃষ্ঠা, ১৫টি প্রশ্নোত্তর) • PDF File: $MINOR_PDF_DISPLAY_NAME",
            sourcePdfName = MINOR_PDF_DISPLAY_NAME,
            approvalStatus = "APPROVED"
        ),
        ChapterEntity(
            id = "ch_polsc_cc1_sec_14_pdf",
            subjectId = SUBJECT_ID,
            number = 3,
            title = "রাষ্ট্রবিজ্ঞান (Political Science CC-1 / SEC) — প্রশ্ন ও উত্তর ১–১৪ (PDF)",
            overview = "গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪) • CC-1 / SEC • PDF File: $CC14_PDF_DISPLAY_NAME",
            sourcePdfName = CC14_PDF_DISPLAY_NAME,
            approvalStatus = "APPROVED"
        )
    )

    private fun honsSections(): List<Triple<String, String, String>> = listOf(
        // Page 1 — ১ম পাতা (CC / Pol. Sc. - ১)
        Triple("১) ম্যাক্স ওয়েবারের শ্রেণি বিন্যাসটি সংক্ষেপে লেখো।", "পৃষ্ঠা ১ • CC / Pol. Sc. - ১",
            "ম্যাক্স ওয়েবার সমাজকে প্রধানত তিনটি ভাগে ভাগ করেছেন:\n• অর্থনৈতিক শ্রেণি (Class): সম্পত্তি ও বাজারের অবস্থানের ভিত্তিতে গঠিত।\n• সামাজিক মর্যাদা (Status Group): সম্মান, জীবনযাত্রা ও প্রতিপত্তির ভিত্তিতে গঠিত।\n• রাজনৈতিক দল (Party): ক্ষমতা দখল ও প্রভাব বিস্তারের উদ্দেশ্যে গঠিত।"),
        Triple("২) নাগরিকতার সংজ্ঞা দাও।", "পৃষ্ঠা ১ • CC / Pol. Sc. - ১",
            "নাগরিকতা হলো কোনো রাষ্ট্রের সঙ্গে ব্যক্তির আইনগত ও রাজনৈতিক সম্পর্ক, যার ফলে ব্যক্তি রাষ্ট্রের পূর্ণ অধিকার (যেমন—ভোট, সরকারি চাকরি) ভোগ করে এবং রাষ্ট্রের প্রতি কিছু কর্তব্য পালন করে।"),
        Triple("৩) জাতীয়তাবাদ বলতে কী বোঝো?", "পৃষ্ঠা ১ • CC / Pol. Sc. - ১",
            "জাতীয়তাবাদ হলো এমন এক চেতনা বা রাজনৈতিক তত্ত্ব, যেখানে একটি জাতি নিজেদের একত্ব, ইতিহাস, সংস্কৃতি ও ভূমির কথা ভাবে এবং নিজস্ব রাষ্ট্র বা স্বায়ত্তশাসনের অধিকার দাবি করে।"),
        Triple("৪) আইনের শাসক কাকে বলে?", "পৃষ্ঠা ১ • CC / Pol. Sc. - ১",
            "আইনের শাসক বলতে রাষ্ট্রের সার্বভৌম ও আইনগত কর্তৃপক্ষ বা আইনগত ব্যবস্থাকে বোঝায়, যার মাধ্যমে আইন তৈরি, কার্যকর ও নিয়ন্ত্রিত হয়।"),
        Triple("৫) জন রলস-এর লেখা বিখ্যাত বইটির নাম কী?", "পৃষ্ঠা ১ • CC / Pol. Sc. - ১",
            "A Theory of Justice (অ্যা থিওরি অব জাস্টিস)।"),
        Triple("৬) “আইন স্বাধীনতার রক্ষক”—কথাটি সংক্ষেপে ব্যাখ্যা করো।", "পৃষ্ঠা ১ • CC / Pol. Sc. - ১",
            "আইন ব্যক্তির স্বাধীনতাকে সীমাবদ্ধ করে ঠিকই, কিন্তু অন্যের স্বাধীনতায় হস্তক্ষেপ রোধ করে। তাই সুনির্দিষ্ট আইন থাকলে সাধারণ ও দুর্বল মানুষের অধিকার ও স্বাধীনতা সুরক্ষিত থাকে।"),
        Triple("৭) নেতিবাচক স্বাধীনতা ও ইতিবাচক স্বাধীনতার মধ্যে পার্থক্য লেখো।", "পৃষ্ঠা ১ • CC / Pol. Sc. - ১",
            "• নেতিবাচক স্বাধীনতা: বাইরের হস্তক্ষেপ (বিশেষত রাষ্ট্রের) অনুপস্থিতিকে বোঝায়।\n• ইতিবাচক স্বাধীনতা: ব্যক্তির নিজস্ব সম্ভাবনা বিকাশের জন্য প্রয়োজনীয় সুযোগ, শিক্ষা ও অর্থনৈতিক নিরাপত্তার উপস্থিতিকে বোঝায়।"),
        Triple("৮) কী কী কারণে নাগরিকত্ব প্রত্যাখ্যাত হয়?", "পৃষ্ঠা ১ • CC / Pol. Sc. - ১",
            "• অন্য রাষ্ট্রের নাগরিকত্ব গ্রহণ করলে।\n• রাষ্ট্রদ্রোহিতা বা গুরুতর অপরাধে দোষী সাব্যস্ত হলে।\n• দীর্ঘদিন বিদেশে অবস্থান করে রাষ্ট্রের সঙ্গে সম্পর্ক ছিন্ন করলে।\n• রাষ্ট্র-বিশেষের সামরিক বা আইনগত শর্ত ভঙ্গ করলে।"),
        // Page 2 — continued + ২য় পাতা (Pol. Sc. - চলমান) + ৩য় পাতা (SEC - পরিবেশ ও সাইবার আইন)
        Triple("৯) সার্বভৌমিকতার যে কোনো দুটি প্রধান বৈশিষ্ট্য কী কী?", "পৃষ্ঠা ২ • CC / Pol. Sc. - ১",
            "• অবিনাশ্বরতা: সার্বভৌমিকতা রাষ্ট্র থেকে আলাদা করা যায় না।\n• সর্বজনীনতা / অবিভাজ্যতা: রাষ্ট্রের ভেতরে এর চেয়ে বড় কোনো আইনগত ক্ষমতা নেই।"),
        Triple("১০) অভ্যন্তরীণ ও বাহ্যিক সার্বভৌমিকতা বলতে কী বোঝো?", "পৃষ্ঠা ২ • CC / Pol. Sc. - ১",
            "• অভ্যন্তরীণ সার্বভৌমিকতা: রাষ্ট্রের সীমানার ভেতরে সব ব্যক্তি ও সংস্থার ওপর চরম কর্তৃত্ব।\n• বাহ্যিক সার্বভৌমিকতা: অন্য কোনো রাষ্ট্রের হস্তক্ষেপ ছাড়া নিজস্ব পররাষ্ট্রনীতি ও সিদ্ধান্ত নেওয়ার স্বাধীনতা।"),
        Triple("১১) স্বাধীনতা ও অধিকারের মধ্যে সম্পর্ক কী?", "পৃষ্ঠা ২ • ২য় পাতা (Pol. Sc. - চলমান)",
            "স্বাধীনতা ও অধিকার পরিপূরক। অধিকার ছাড়া স্বাধীনতা অর্থহীন, আবার স্বাধীনতা ছাড়া অধিকার টিকতে পারে না; রাষ্ট্রের আইনগত অধিকারই স্বাধীনতাকে বাস্তব রূপ দেয়।"),
        Triple("১২) রাষ্ট্রের অপরিহার্য উপাদানগুলি আলোচনা করো (ভূখণ্ড, জনসমষ্টি, সার্বভৌমিকতা, সরকার)।", "পৃষ্ঠা ২ • ২য় পাতা (Pol. Sc. - চলমান)",
            "• ভূখণ্ড: সরকারের নিয়ন্ত্রণাধীন নির্দিষ্ট ভৌগোলিক সীমানা।\n• জনসমষ্টি: রাষ্ট্রে বসবাসকারী মানুষ (নাগরিক ও বিদেশি)।\n• সরকার: রাষ্ট্রের ইচ্ছা প্রকাশ ও কার্যকর করার যন্ত্র।\n• সার্বভৌমিকতা: অভ্যন্তরীণ ও বাহ্যিক চরম ক্ষমতা।"),
        Triple("১৩) বিপ্লব প্রতিরোধের অধিকার কি রাজনৈতিক বাধ্যবাধকতার বিপরীত? সংক্ষেপে ব্যাখ্যা করো।", "পৃষ্ঠা ২ • ২য় পাতা (Pol. Sc. - চলমান)",
            "সাধারণত নয়। যেখানে সরকার মৌলিক অধিকার ও মানবাধিকার ধ্বংস করে, সেখানে নৈতিক বা চরম পরিস্থিতিতে প্রতিরোধের প্রশ্ন উঠতে পারে; তবে সরকারের আইনগত বাধ্যবাধকতা ব্যক্তিগত খেয়াল-খুশির ওপর নির্ভর করে না।"),
        Triple("১৪) ডেভিড হেল্ড-এর লেখা গণতন্ত্র সংক্রান্ত বইটির নাম কী?", "পৃষ্ঠা ২ • ২য় পাতা (Pol. Sc. - চলমান)",
            "Models of Democracy (মডেলস অব ডেমোক্রেসি)।"),
        Triple("১৫) ক্ষমতা ও বল প্রয়োগের মধ্যে দুটি পার্থক্য লেখো।", "পৃষ্ঠা ২ • ২য় পাতা (Pol. Sc. - চলমান)",
            "• ক্ষমতা: আচরণ বা সিদ্ধান্ত প্রভাবিত করার ব্যাপক ক্ষমতা (যা সম্মতির মাধ্যমেও আসতে পারে)।\n• বল প্রয়োগ: শারীরিক বা ভৌত চাপে বাধ্য করার নির্দিষ্ট পদ্ধতি।"),
        Triple("SEC (পরিবেশ ও সাইবার আইন) — ১) ভারতীয় সংবিধানে কত নং অনুচ্ছেদে পরিবেশ সুরক্ষার কথা বলা হয়েছে?", "পৃষ্ঠা ২ • ৩য় পাতা (SEC - পরিবেশ ও সাইবার আইন)",
            "• অনুচ্ছেদ ৪৮ক (48A): রাষ্ট্রের নির্দেশমূলক নীতি হিসেবে পরিবেশ ও বন্যপ্রাণী সুরক্ষা।\n• অনুচ্ছেদ ৫১ক(ছ) [51A(g)]: নাগরিকের মৌলিক কর্তব্য হিসেবে পরিবেশ রক্ষা।"),
        // Page 3
        Triple("SEC (পরিবেশ ও সাইবার আইন) — ২) তফসিলি জাতি ও তফসিলি উপজাতির মূল উদ্দেশ্য কী?", "পৃষ্ঠা ৩ • ৩য় পাতা (SEC - পরিবেশ ও সাইবার আইন)",
            "সামাজিক, অর্থনৈতিক ও শিক্ষাগত বৈষম্য দূর করা, অত্যাচার বা বৈষম্য থেকে সুরক্ষা দেওয়া এবং উন্নয়নের সমান সুযোগ নিশ্চিত করা।"),
        Triple("SEC (পরিবেশ ও সাইবার আইন) — ৩) ন্যূনতম মজুরি আইনের দুটি প্রধান লক্ষ্য লেখো।", "পৃষ্ঠা ৩ • ৩য় পাতা (SEC - পরিবেশ ও সাইবার আইন)",
            "• শ্রমিকদের শোষণ বন্ধ করা।\n• জীবনযাত্রার ন্যূনতম মান বজায় রাখার মতো মজুরির হার নির্ধারণ করা।"),
        Triple("SEC (পরিবেশ ও সাইবার আইন) — ৪) পরিবেশ সুরক্ষা আইন কত সালে পাস হয়?", "পৃষ্ঠা ৩ • ৩য় পাতা (SEC - পরিবেশ ও সাইবার আইন)",
            "১৯৮৬ সালে (Environment Protection Act, 1986)।"),
        Triple("SEC (পরিবেশ ও সাইবার আইন) — ৫) ডিজিটাল আর্থিক জালিয়াতির প্রতিরোধে কী কী আইনি প্রতিকার রয়েছে?", "পৃষ্ঠা ৩ • ৩য় পাতা (SEC - পরিবেশ ও সাইবার আইন)",
            "• তথ্যপ্রযুক্তি আইনের (IT Act) প্রযোজ্য ধারা।\n• প্রযোজ্য ফৌজদারি আইনের ধারা।\n• সাইবার পুলিশ স্টেশন বা ন্যাশনাল সাইবার ক্রাইম রিপোর্টিং পোর্টালে অভিযোগ, অ্যাকাউন্ট ফ্রিজ ও তদন্ত।"),
        Triple("SEC (পরিবেশ ও সাইবার আইন) — ৬) দুটি সাইবার অপরাধের উদাহরণ দাও।", "পৃষ্ঠা ৩ • ৩য় পাতা (SEC - পরিবেশ ও সাইবার আইন)",
            "• ফিশিং বা ওটিপি (OTP) প্রতারণা।\n• র‍্যানসমওয়্যার বা ম্যালওয়্যার আক্রমণ।"),
        Triple("SEC (আইন ও আইনি সচেতনতা) — ১) FIR ও GD-এর মধ্যে প্রধান পার্থক্যগুলি কী কী?", "পৃষ্ঠা ৩ • ৪র্থ পাতা (SEC - আইন ও আইনি সচেতনতা)",
            "• FIR: আমলযোগ্য (cognizable) অপরাধের ক্ষেত্রে লিখিত বা মৌখিক প্রথম রিপোর্ট; এর পর তদন্ত শুরু হয়।\n• GD: থানার দৈনিক ডায়েরি; এখানে সাধারণ ঘটনা, হারানো জিনিস বা অ-আমলযোগ্য বিষয় নথিভুক্ত হয়।"),
        Triple("SEC (আইন ও আইনি সচেতনতা) — ২) FIR কাকে বলে?", "পৃষ্ঠা ৩ • ৪র্থ পাতা (SEC - আইন ও আইনি সচেতনতা)",
            "কোনো আমলযোগ্য অপরাধ সম্পর্কে পুলিশকে দেওয়া প্রথম তথ্যের আইনগত নথিভুক্তিকে FIR বলে।"),
        Triple("SEC (আইন ও আইনি সচেতনতা) — ৩) CrPC ও BNS-এর মধ্যে মৌলিক দুটি পার্থক্য কী?", "পৃষ্ঠা ৩ • ৪র্থ পাতা (SEC - আইন ও আইনি সচেতনতা)",
            "• CrPC: পুরোনো ফৌজদারি কার্যবিধি আইন (প্রক্রিয়া সংক্রান্ত)।\n• BNS (ভারতীয় ন্যায় সংহিতা): নতুন ফৌজদারি আইন (অপরাধ ও শাস্তির সংজ্ঞা সংক্রান্ত; আগের IPC-র জায়গায়)।"),
        Triple("SEC (আইন ও আইনি সচেতনতা) — ৪) Zero FIR বলতে কী বোঝো?", "পৃষ্ঠা ৩ • ৪র্থ পাতা (SEC - আইন ও আইনি সচেতনতা)",
            "ঘটনাস্থলের এখতিয়ার নির্ধারণ ছাড়াই যেকোনো থানায় FIR নেওয়ার ব্যবস্থা; পরে তা সংশ্লিষ্ট থানায় স্থানান্তর করা হয়।"),
        Triple("SEC (আইন ও আইনি সচেতনতা) — ৫) পারিবারিক হিংসা প্রতিরোধের আইন কত সালে পাস হয়?", "পৃষ্ঠা ৩ • ৪র্থ পাতা (SEC - আইন ও আইনি সচেতনতা)",
            "২০০৫ সালে (Protection of Women from Domestic Violence Act, 2005)।"),
        // Page 4
        Triple("SEC (আইন ও আইনি সচেতনতা) — ৬) Non-cognizable-এর দুটি উদাহরণ।", "পৃষ্ঠা ৪ • ৪র্থ পাতা (SEC - আইন ও আইনি সচেতনতা)",
            "• সাধারণ আঘাত (পরিস্থিতি সাপেক্ষে)।\n• মানহানি বা সাধারণ হুমকি (অ-আমলযোগ্য বিষয় হলে)।"),
        Triple("SEC (আইন ও আইনি সচেতনতা) — ৭) ইলেকট্রনিক সাক্ষী আইনি গ্রহণযোগ্যতা বলতে কী বোঝো?", "পৃষ্ঠা ৪ • ৪র্থ পাতা (SEC - আইন ও আইনি সচেতনতা)",
            "ডিজিটাল রেকর্ড, ইমেইল বা ইলেকট্রনিক নথিকে আদালতে প্রমাণ হিসেবে গ্রহণ করার আইনগত শর্ত ও প্রামাণিকতা।"),
        Triple("SEC (আইন ও আইনি সচেতনতা) — ৮) বিনামূল্যে ও বাধ্যতামূলক শিক্ষার অধিকার আইনের মূল বিষয়বস্তু আলোচনা করো।", "পৃষ্ঠা ৪ • ৪র্থ পাতা (SEC - আইন ও আইনি সচেতনতা)",
            "৬ থেকে ১৪ বছর বয়সি শিশুদের বিনামূল্যে ও বাধ্যতামূলক প্রাথমিক শিক্ষা, বিদ্যালয়ে ভর্তি ও ঝরে পড়া কমানো এবং ন্যূনতম মানের পরিকাঠামো নিশ্চিত করা।"),
        Triple("SEC (আইন ও আইনি সচেতনতা) — ৯) POCSO আইনের প্রধান উদ্দেশ্য কী?", "পৃষ্ঠা ৪ • ৪র্থ পাতা (SEC - আইন ও আইনি সচেতনতা)",
            "শিশুদের বিরুদ্ধে যৌন নির্যাতন, শোষণ ও পর্নোগ্রাফি থেকে সুরক্ষা দেওয়া এবং দ্রুত বিচারের ব্যবস্থা করা।"),
        Triple("SEC (আইন ও আইনি সচেতনতা) — ১০) UCC-এর পুরো কথা কী?", "পৃষ্ঠা ৪ • ৪র্থ পাতা (SEC - আইন ও আইনি সচেতনতা)",
            "Uniform Civil Code (ইউনিফর্ম সিভিল কোড)।")
    )

    private fun minorSections(): List<Triple<String, String, String>> = listOf(
        Triple("১) নাগরিকতার দুটি অর্জনের উপায় লেখো।", "পৃষ্ঠা ১ • Political Science Minor - M-2",
            "নাগরিকতা অর্জনের প্রধান দুটি উপায় হলো:\n• জন্মসূত্রে নাগরিকতা: কোনো ব্যক্তি যে দেশে জন্মগ্রহণ করে বা তার পিতা-মাতা যে দেশের নাগরিক, সেই সূত্রে নাগরিকত্ব লাভ করে।\n• অনুমোদন বা দেশীয়করণের মাধ্যমে নাগরিকতা: নির্দিষ্ট সময় কোনো দেশে বসবাস করার পর সেই দেশের সরকারের কাছে আবেদন করে ও আইনগত শর্ত পূরণের মাধ্যমে নাগরিকত্ব অর্জন করা।"),
        Triple("২) উদারনৈতিক গণতন্ত্রের প্রধান বৈশিষ্ট্য লেখো।", "পৃষ্ঠা ১ • Political Science Minor - M-2",
            "• মৌলিক অধিকারের সুরক্ষা: নাগরিকদের বাকস্বাধীনতা, ধর্মীয় স্বাধীনতা ও সমানাধিকার সংবিধানের মাধ্যমে সুরক্ষিত থাকে।\n• আইনের শাসন ও স্বাধীন বিচারব্যবস্থা: আইনের চোখে সবাই সমান এবং বিচারবিভাগ শাসনবিভাগ ও আইনবিভাগ থেকে স্বাধীন থাকে।\n• বহুদলীয় ব্যবস্থা ও নিয়মিত নির্বাচন: অবাধ, সুষ্ঠু ও নিয়মিত নির্বাচনের মাধ্যমে জনগণ তাদের প্রতিনিধি নির্বাচন করে।"),
        Triple("৩) নাগরিকতা বর্জনের দুটি উপায় লেখো।", "পৃষ্ঠা ১ • Political Science Minor - M-2",
            "• স্বেচ্ছায় ত্যাগ: কোনো নাগরিক নিজেই আবেদন করে তার নাগরিকত্ব ত্যাগ করতে পারে।\n• অন্য রাষ্ট্রের নাগরিকত্ব গ্রহণ: কোনো ব্যক্তি অন্য কোনো দেশের নাগরিকত্ব গ্রহণ করলে আগের দেশের নাগরিকত্ব বাতিল হয়ে যায়।"),
        Triple("৪) ১৯৭১ সালে উঠে আসা ন্যায়ের ক্ষেত্রে বিখ্যাত রাজনৈতিক দার্শনিকের নাম লেখো।", "পৃষ্ঠা ১ • Political Science Minor - M-2",
            "সঠিক উত্তর হলো জন রলস। (১৯৭১ সালে তাঁর বিখ্যাত গ্রন্থ A Theory of Justice প্রকাশিত হয়; খাতায় জেরেমি বেন্থামের নাম লেখা থাকলেও সেটি এখানে সঠিক নয়।)"),
        Triple("৫) আইনের শাসন বলতে কী বোঝো?", "পৃষ্ঠা ১ • Political Science Minor - M-2",
            "আইনের শাসন হলো রাষ্ট্র পরিচালনার এমন একটি নীতি, যেখানে আইনের দৃষ্টিতে সবাই সমান এবং আইনের স্থান সবার ওপরে। অর্থাৎ, কোনো ব্যক্তি বা শাসকের খেয়াল-খুশির বদলে আইন অনুযায়ী রাষ্ট্র পরিচালিত হয় এবং সব নাগরিক সমান আইনি আশ্রয় লাভ করে।"),
        Triple("৬) জন রলস-এর লেখা বিখ্যাত বইটির নাম কী?", "পৃষ্ঠা ১ • Political Science Minor - M-2",
            "জন রলস-এর লেখা বিখ্যাত বইটির নাম হলো অ্যা থিওরি অব জাস্টিস (A Theory of Justice), যা ১৯৭১ সালে প্রকাশিত হয়।"),
        Triple("৭) রাষ্ট্র কাকে বলে?", "পৃষ্ঠা ১ • Political Science Minor - M-2",
            "একটি নির্দিষ্ট ভূখণ্ডে স্থায়ীভাবে বসবাসকারী জনসমষ্টি যখন বহিঃশক্তির নিয়ন্ত্রণমুক্ত (সার্বভৌম) হয়ে একটি সংগঠিত সরকারের অধীনে বসবাস করে, তখন তাকে রাষ্ট্র বলে।"),
        Triple("৮) সার্বভৌমিকতার যেকোনো দুটি বৈশিষ্ট্য কী?", "পৃষ্ঠা ২ • Political Science Minor - M-2",
            "• স্থায়িত্ব ও অবিভাজ্যতা: সার্বভৌমিকতা রাষ্ট্রের স্থায়ী ও অবিচ্ছেদ্য প্রাণ; এটিকে ভাগ করা যায় না।\n• সর্বোচ্চ ও চরম ক্ষমতা: সার্বভৌম ক্ষমতার ওপরে রাষ্ট্রের ভেতরে আর কোনো আইনগত ক্ষমতা নেই।"),
        Triple("৯) রাষ্ট্রের অপরিহার্য উপাদানগুলি কী কী?", "পৃষ্ঠা ২ • Political Science Minor - M-2",
            "রাষ্ট্রের অপরিহার্য উপাদান চারটি:\n1. জনসমষ্টি\n2. নির্দিষ্ট ভূখণ্ড\n3. সরকার\n4. সার্বভৌমিকতা"),
        Triple("১০) নাগরিকতা আইন ভারতে কত সালে পাস হয়?", "পৃষ্ঠা ২ • Political Science Minor - M-2",
            "ভারতে নাগরিকতা আইন ১৯৫৫ সালে (৩০শে ডিসেম্বর) পাস হয়।"),
        Triple("১১) রাজনৈতিক দল বলতে কী বোঝো?", "পৃষ্ঠা ২ • Political Science Minor - M-2",
            "রাজনৈতিক দল হলো সমমনা নাগরিকদের এমন একটি সংগঠিত গোষ্ঠী, যারা নির্বাচনের মাধ্যমে রাজনৈতিক ক্ষমতা অর্জন করে সরকার গঠন এবং শাসনকার্যে অংশগ্রহণের লক্ষ্যে একসঙ্গে কাজ করে। সাধারণত দলের সদস্যদের মধ্যে নির্দিষ্ট আদর্শ, কর্মসূচি ও নীতি নিয়ে ঐকমত্য থাকে।"),
        Triple("১২) নেতিবাচক স্বাধীনতা ও ইতিবাচক স্বাধীনতার পার্থক্য লেখো।", "পৃষ্ঠা ২ • Political Science Minor - M-2",
            "• নেতিবাচক স্বাধীনতা: এতে রাষ্ট্রের বা বাইরের হস্তক্ষেপ সীমিত থাকে, যাতে ব্যক্তি নিজের মতো করে চলতে ও সিদ্ধান্ত নিতে পারে।\n• ইতিবাচক স্বাধীনতা: এতে ব্যক্তির বিকাশের জন্য রাষ্ট্র শিক্ষা, কর্মসংস্থান ও সামাজিক নিরাপত্তার মতো প্রয়োজনীয় সুযোগ-সুবিধা তৈরি করে দেয়।"),
        Triple("১৩) ভারতের সংবিধানে মোট কয়টি মৌলিক অধিকারের কথা উল্লেখ আছে?", "পৃষ্ঠা ২ • Political Science Minor - M-2",
            "বর্তমানে ভারতের সংবিধানে মোট ৬টি মৌলিক অধিকারের কথা উল্লেখ আছে (সাম্যের অধিকার, স্বাধীনতার অধিকার, শোষণের বিরুদ্ধে অধিকার, ধর্মীয় স্বাধীনতার অধিকার, সংস্কৃতি ও শিক্ষাবিষয়ক অধিকার এবং সাংবিধানিক প্রতিকারের অধিকার)।"),
        Triple("১৪) স্বাধীনতা ও অধিকারের মধ্যে সম্পর্ক কী?", "পৃষ্ঠা ২ • Political Science Minor - M-2",
            "স্বাধীনতা ও অধিকার একে অপরের পরিপূরক। অধিকার ছাড়া স্বাধীনতা অর্থহীন হয়ে পড়ে, আবার স্বাধীনতা ছাড়া অধিকার ভোগ করা যায় না। রাষ্ট্র কর্তৃক স্বীকৃত অধিকারই নাগরিকের স্বাধীনতাকে বাস্তব রূপ ও নিরাপত্তা দেয়।"),
        Triple("১৫) নাগরিকতার সংজ্ঞা দাও।", "পৃষ্ঠা ২ • Political Science Minor - M-2",
            "নাগরিকতা হলো কোনো রাষ্ট্রের সঙ্গে ব্যক্তির আইনগত ও রাজনৈতিক সম্পর্ক, যার ফলে ব্যক্তি সেই রাষ্ট্রের পূর্ণ সদস্য হিসেবে বিভিন্ন অধিকার ভোগ করে এবং রাষ্ট্রের প্রতি কিছু কর্তব্য পালন করে।")
    )

    private fun cc14Sections(): List<Triple<String, String, String>> = listOf(
        Triple("১) আইনের দুটি উৎস লেখো?", "পৃষ্ঠা ১ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "1. প্রথা / রীতিনীতি।\n2. আইনসভা প্রণীত আইন / বিধিবদ্ধ আইন।"),
        Triple("২) সার্বভৌমিকতাকে তত্ত্বগত দিক থেকে কয়টি ভাগে ভাগ করা যায়?", "পৃষ্ঠা ১ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "দুটি ভাগে ভাগ করা যায়। যথা:\n1. একত্ববাদী তত্ত্ব\n2. বহুত্ববাদী তত্ত্ব"),
        Triple("৩) জন স্টুয়ার্ট মিলের লেখা একটি বইয়ের নাম লেখো?", "পৃষ্ঠা ১ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "On Liberty (অন লিবার্টি)।"),
        Triple("৪) ডেভিড হেল্ড-এর লেখা একটি বইয়ের নাম লেখো?", "পৃষ্ঠা ১ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "Models of Democracy (মডেলস অব ডেমোক্রেসি)।"),
        Triple("৫) জন রলস-এর লেখা একটি বইয়ের নাম লেখো?", "পৃষ্ঠা ১ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "A Theory of Justice (অ্যা থিওরি অব জাস্টিস)।"),
        Triple("৬) নাগরিকত্ব বিলোপের দুটি কারণ লেখো?", "পৃষ্ঠা ১ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "1. প্রতারণা করে বা মিথ্যা তথ্য দিয়ে নাগরিকত্ব নিলে।\n2. দীর্ঘদিন ধরে বিদেশে বসবাস করলে বা অন্য দেশের প্রতি আনুগত্য দেখালে।"),
        Triple("৭) উদারনীতিবাদের দুজন তাত্ত্বিকের নাম লেখো?", "পৃষ্ঠা ১ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "1. টমাস হিল গ্রিন (T. H. Green)\n2. এল. টি. হবহাউস (L. T. Hobhouse)"),
        Triple("৮) “কর্তৃত্ব হলো বৈধ ক্ষমতা”—উক্তিটি কার?", "পৃষ্ঠা ১ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "ম্যাক্স ওয়েবারের।"),
        Triple("৯) জনগণের সার্বভৌমিকতার দুজন তাত্ত্বিকের নাম লেখো?", "পৃষ্ঠা ১ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "1. জাঁ-জাক রুশো।\n2. জন স্টুয়ার্ট মিল।"),
        Triple("১০) Lectures on Jurisprudence বইটি কার লেখা?", "পৃষ্ঠা ২ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "জন অস্টিন (John Austin)।"),
        Triple("১১) সার্বভৌমিকতার একত্ববাদী তত্ত্বের দুজন প্রবক্তার নাম লেখো?", "পৃষ্ঠা ২ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "1. জাঁ বোদাঁ (Jean Bodin)।\n2. জন অস্টিন (John Austin)।"),
        Triple("১২) সার্বভৌমিকতার বহুত্ববাদী তত্ত্বের দুজন প্রবক্তার নাম লেখো?", "পৃষ্ঠা ২ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "1. হ্যারল্ড ল্যাস্কি (Harold Laski)।\n2. জি. ডি. এইচ. কোল (G. D. H. Cole)।"),
        Triple("১৩) “আইন হলো সার্বভৌমের আদেশ”—এটি কার উক্তি?", "পৃষ্ঠা ২ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "জন অস্টিনের উক্তি।"),
        Triple("১৪) ম্যাক্স ওয়েবার রাজনৈতিক কর্তৃত্বের কটি উৎসের কথা বলেছেন?", "পৃষ্ঠা ২ • গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪)", "তিনটি উৎসের কথা বলেছেন:\n1. ঐতিহ্যগত কর্তৃত্ব (Traditional Authority)\n2. ক্যারিশম্যাটিক / সম্মোহনী কর্তৃত্ব (Charismatic Authority)\n3. যুক্তিসঙ্গত-আইনগত কর্তৃত্ব (Rational-Legal Authority)")
    )

    private fun toSectionsJson(items: List<Triple<String, String, String>>): String {
        val arr = org.json.JSONArray()
        items.forEach { (h, s, b) ->
            arr.put(
                org.json.JSONObject()
                    .put("heading", h)
                    .put("subheading", s)
                    .put("body", b)
            )
        }
        return arr.toString()
    }

    val materials: List<StudyMaterialEntity> by lazy {
        listOf(
            StudyMaterialEntity(
                id = "mat_polsc_hons_cc_sec_pdf",
                chapterId = "ch_polsc_hons_cc_sec_pdf",
                title = HONS_PDF_DISPLAY_NAME,
                type = "DETAILED_NOTES",
                originalLanguage = "bn",
                summary = "PDF File • Honours CC & SEC • রাষ্ট্রবিজ্ঞান (Political Science Honours) — CC ও SEC পেপার গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (৪ পৃষ্ঠা)",
                sectionsJson = toSectionsJson(honsSections()),
                definitionsJson = "[]",
                comparisonTableJson = "",
                keyPointsJson = """[
                  "PDF File: Political_Science_QA_Bengali.pdf (4 Pages) • Honours CC & SEC",
                  "১ম ও ২য় পাতা (CC / Pol. Sc.): ম্যাক্স ওয়েবার, নাগরিকতা, জাতীয়তাবাদ, স্বাধীনতা, সার্বভৌমিকতা ও রাষ্ট্রের উপাদান (১–১৫)",
                  "৩য় পাতা (SEC - পরিবেশ ও সাইবার আইন): অনুচ্ছেদ ৪৮ক/৫১ক(ছ), পরিবেশ সুরক্ষা আইন ১৯৮৬ ও সাইবার অপরাধ (১–৬)",
                  "৪র্থ পাতা (SEC - আইন ও আইনি সচেতনতা): FIR/GD, CrPC/BNS, Zero FIR, POCSO, RTE ও UCC (১–১০)"
                ]""",
                revisionSummary = "PDF File: $HONS_PDF_DISPLAY_NAME — রাষ্ট্রবিজ্ঞান (Political Science Honours) CC ও SEC পেপার সম্পূর্ণ ৪ পৃষ্ঠার ৩১টি প্রশ্ন ও উত্তর।",
                sourcePdfPath = HONS_PDF_ASSET_URI,
                sourcePdfName = HONS_PDF_DISPLAY_NAME,
                approvalStatus = "APPROVED"
            ),
            StudyMaterialEntity(
                id = "mat_polsc_minor_m2_pdf",
                chapterId = "ch_polsc_minor_m2_pdf",
                title = MINOR_PDF_DISPLAY_NAME,
                type = "DETAILED_NOTES",
                originalLanguage = "bn",
                summary = "PDF File • Minor M-2 • রাষ্ট্রবিজ্ঞান (Political Science Minor - M-2) — গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (২ পৃষ্ঠা)",
                sectionsJson = toSectionsJson(minorSections()),
                definitionsJson = "[]",
                comparisonTableJson = "",
                keyPointsJson = """[
                  "PDF File: Political_Science_Minor_M2_QA_Bengali.pdf (2 Pages) • Minor M-2",
                  "নাগরিকতা অর্জন ও বর্জন, নাগরিকতা আইন ১৯৫৫ এবং উদারনৈতিক গণতন্ত্র",
                  "জন রলস (A Theory of Justice, 1971), আইনের শাসন, রাষ্ট্র ও সার্বভৌমিকতা",
                  "রাজনৈতিক দল, নেতিবাচক ও ইতিবাচক স্বাধীনতা এবং ৬টি মৌলিক অধিকার"
                ]""",
                revisionSummary = "PDF File: $MINOR_PDF_DISPLAY_NAME — রাষ্ট্রবিজ্ঞান (Political Science Minor - M-2) সম্পূর্ণ ২ পৃষ্ঠার ১৫টি প্রশ্ন ও উত্তর।",
                sourcePdfPath = MINOR_PDF_ASSET_URI,
                sourcePdfName = MINOR_PDF_DISPLAY_NAME,
                approvalStatus = "APPROVED"
            ),
            StudyMaterialEntity(
                id = "mat_polsc_cc1_sec_14_pdf",
                chapterId = "ch_polsc_cc1_sec_14_pdf",
                title = CC14_PDF_DISPLAY_NAME,
                type = "DETAILED_NOTES",
                originalLanguage = "bn",
                summary = "PDF File • CC-1 / SEC • রাষ্ট্রবিজ্ঞান (Political Science) — গুরুত্বপূর্ণ প্রশ্ন ও উত্তর (১–১৪) (২ পৃষ্ঠা)",
                sectionsJson = toSectionsJson(cc14Sections()),
                definitionsJson = "[]",
                comparisonTableJson = "",
                keyPointsJson = """[
                  "PDF File: Political_Science_14_QA_Bengali.pdf (2 Pages) • CC-1 / SEC",
                  "আইনের উৎস, সার্বভৌমিকতার একত্ববাদী ও বহুত্ববাদী তত্ত্ব",
                  "জন স্টুয়ার্ট মিল, ডেভিড হেল্ড, জন রলস, রুশো, বোদাঁ, জন অস্টিন ও ম্যাক্স ওয়েবার"
                ]""",
                revisionSummary = "PDF File: $CC14_PDF_DISPLAY_NAME — রাষ্ট্রবিজ্ঞান (Political Science CC-1 / SEC) সম্পূর্ণ ২ পৃষ্ঠার ১৪টি প্রশ্ন ও উত্তর।",
                sourcePdfPath = CC14_PDF_ASSET_URI,
                sourcePdfName = CC14_PDF_DISPLAY_NAME,
                approvalStatus = "APPROVED"
            )
        )
    }

    private fun buildQuestions(
        prefix: String,
        chapterId: String,
        items: List<Triple<String, String, String>>
    ): List<QuestionEntity> = items.mapIndexed { idx, (qText, meta, ans) ->
        QuestionEntity(
            id = "${prefix}_${idx + 1}",
            courseId = "course_ba",
            semesterId = SEMESTER_ID,
            chapterId = chapterId,
            subjectId = SUBJECT_ID,
            questionText = qText,
            answerText = ans,
            explanation = meta,
            type = "SHORT",
            isImportant = true,
            originalLanguage = "bn",
            approvalStatus = "APPROVED"
        )
    }

    val questions: List<QuestionEntity> by lazy {
        buildQuestions("q_polsc_hons", "ch_polsc_hons_cc_sec_pdf", honsSections()) +
            buildQuestions("q_polsc_minor", "ch_polsc_minor_m2_pdf", minorSections()) +
            buildQuestions("q_polsc_cc14", "ch_polsc_cc1_sec_14_pdf", cc14Sections())
    }

    suspend fun seedIfMissing(dao: ScholarDao) {
        val existingChapters = dao.observeApprovedChapters().first()
            .filter { it.subjectId == SUBJECT_ID }
        val existingQuestions = dao.observeApprovedQuestions().first()
        val hasHons = existingChapters.any { it.id == "ch_polsc_hons_cc_sec_pdf" && it.sourcePdfName == HONS_PDF_DISPLAY_NAME }
        val hasMinor = existingChapters.any { it.id == "ch_polsc_minor_m2_pdf" && it.sourcePdfName == MINOR_PDF_DISPLAY_NAME }
        val hasCc14 = existingChapters.any { it.id == "ch_polsc_cc1_sec_14_pdf" && it.sourcePdfName == CC14_PDF_DISPLAY_NAME }
        val honsQCount = existingQuestions.count { it.chapterId == "ch_polsc_hons_cc_sec_pdf" }
        val minorQCount = existingQuestions.count { it.chapterId == "ch_polsc_minor_m2_pdf" }
        val cc14QCount = existingQuestions.count { it.chapterId == "ch_polsc_cc1_sec_14_pdf" }
        if (!hasHons || !hasMinor || !hasCc14 || honsQCount < 31 || minorQCount < 15 || cc14QCount < 14) {
            dao.insertSubject(subject)
            dao.insertChapters(chapters)
            dao.insertStudyMaterials(materials)
            dao.insertQuestions(questions)
        }
    }
}
