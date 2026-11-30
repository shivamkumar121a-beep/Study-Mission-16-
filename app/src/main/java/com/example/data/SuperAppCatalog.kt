package com.example.data

object SuperAppCatalog {

    const val ADMIN_EMAIL = "shivamkumar121a@gmail.com"

    val communityGroups = listOf(
        "सभी चर्चा",
        "भूगोल (Geography)",
        "UPSC तैयारी",
        "UGC NET/JRF",
        "दैनिक प्रश्न व संदेह",
        "16-घंटे अकाउंटेबिलिटी"
    )

    // Dedicated Exam Dashboards covering Sections 1A-1J
    val examDashboards = listOf(
        ExamDashboardInfo(
            id = "exam_upsc",
            title = "UPSC सिविल सेवा (IAS)",
            subtitle = "प्रीलिम्स • मेन्स (GS 1-4, निबंध, वैकल्पिक भूगोल) • CSAT • साक्षात्कार",
            classFilterKey = "UPSC",
            testFilterKey = "UPSC Prelims",
            syllabusUnits = listOf(
                "प्रारंभिक (Prelims): सामान्य अध्ययन पेपर-1 एवं CSAT पेपर-2",
                "मुख्य परीक्षा (Mains): निबंध, GS-1 (इतिहास/भूगोल/समाज), GS-2 (राजव्यवस्था/IR), GS-3 (अर्थव्यवस्था/पर्यावरण/विज्ञान), GS-4 (नीतिशास्त्र)",
                "वैकल्पिक विषय: भूगोल पेपर-1 (सिद्धांत) एवं पेपर-2 (भारत का भूगोल)",
                "व्यक्तित्व परीक्षण (Interview): DAF विश्लेषण एवं समसामयिक मुद्दे"
            ),
            freeStrategyTips = "NCERT (कक्षा 6–12) से शुरुआत करें, प्रतिदिन 1 संपादकीय पढ़ें और सप्ताह में कम से कम 2 मुख्य परीक्षा उत्तर लिखकर AI मूल्यांकन लें।"
        ),
        ExamDashboardInfo(
            id = "exam_net_jrf",
            title = "UGC NET/JRF (पेपर 1 व भूगोल पेपर 2)",
            subtitle = "10 इकाइयाँ • शिक्षण व शोध अभिवृत्ति • PYQ व मॉक टेस्ट",
            classFilterKey = "UGC NET/JRF",
            testFilterKey = "UGC NET/JRF भूगोल",
            syllabusUnits = listOf(
                "पेपर-1: शिक्षण अभिवृत्ति, शोध अभिवृत्ति, बोध, संप्रेषण, गणितीय तर्क, तार्किक युक्ति, ICT, लोक-पर्यावरण, उच्च शिक्षा",
                "भूगोल इकाई 1–4: भू-आकृति विज्ञान, जलवायु विज्ञान, समुद्र विज्ञान, पर्यावरण भूगोल",
                "भूगोल इकाई 5–7: जनसंख्या व अधिवास, आर्थिक व कृषि भूगोल, सांस्कृतिक-सामाजिक-राजनीतिक भूगोल",
                "भूगोल इकाई 8–10: भौगोलिक चिंतन, भौगोलिक तकनीक (GIS/RS/सांख्यिकी), भारत का भूगोल"
            ),
            freeStrategyTips = "प्रत्येक इकाई के प्रमुख भूगोलवेत्ताओं व पुस्तकों की सूची बनाएं, मानचित्रकला/GIS के सूत्र दोहराएं और पिछले वर्षों के प्रश्नों का गहन अभ्यास करें।"
        ),
        ExamDashboardInfo(
            id = "exam_ma_geo",
            title = "MA भूगोल (स्नातकोत्तर विश्वविद्यालय)",
            subtitle = "16 संपूर्ण उप-विषय • प्रयोगात्मक भूगोल • GIS एवं शोध प्रविधि",
            classFilterKey = "MA भूगोल",
            testFilterKey = "MA भूगोल",
            syllabusUnits = listOf(
                "भौतिक, भू-आकृति, जलवायु, समुद्र एवं पर्यावरण भूगोल",
                "मानव, जनसंख्या, आर्थिक, राजनीतिक भूगोल एवं प्रादेशिक नियोजन",
                "भारत का भूगोल एवं विश्व का प्रादेशिक भूगोल",
                "भौगोलिक चिंतन, शोध प्रविधि, मानचित्रकला, GIS एवं रिमोट सेंसिंग"
            ),
            freeStrategyTips = "IGNOU eGyanKosh व e-PG Pathshala के निःशुल्क हिंदी PDF से अध्याय पढ़ें और उत्तरों में स्वच्छ मानचित्र व आरेख अवश्य बनाएं।"
        ),
        ExamDashboardInfo(
            id = "exam_pcs",
            title = "UPPCS एवं अन्य राज्य PCS",
            subtitle = "प्रारंभिक • मुख्य परीक्षा (UP विशेष पेपर 5-6) • करेंट अफेयर्स",
            classFilterKey = "UPPCS / PCS",
            testFilterKey = "UPPCS / PCS",
            syllabusUnits = listOf(
                "सामान्य अध्ययन, सामान्य हिंदी, निबंध एवं राज्य-विशेष भूगोल व अर्थव्यवस्था",
                "घटनाचक्र/तथ्यात्मक रिवीजन, सरकारी योजनाएँ, जनगणना व रामसर स्थल",
                "सामान्य विज्ञान, पर्यावरण एवं भारतीय राजव्यवस्था के अनुच्छेद"
            ),
            freeStrategyTips = "UPPCS में तथ्यात्मक सटीकता और राज्य-विशेष (पेपर 5 व 6) निर्णायक होते हैं। दैनिक करेंट अफेयर्स व स्पैस्ड रिवीजन नियमित करें।"
        ),
        ExamDashboardInfo(
            id = "exam_rrb",
            title = "RRB, रेलवे, रीज़निंग, गणित व सामान्य विज्ञान",
            subtitle = "NTPC • ALP • Group-D • सामान्य विज्ञान • गणित व तर्कशक्ति",
            classFilterKey = "RRB",
            testFilterKey = "RRB व सामान्य अध्ययन",
            syllabusUnits = listOf(
                "सामान्य विज्ञान: भौतिकी, रसायन विज्ञान एवं जीव विज्ञान (NCERT आधारित)",
                "गणित: प्रतिशत, अनुपात, समय-कार्य, चाल-दूरी, क्षेत्रमिति व संख्या पद्धति",
                "तर्कशक्ति (Reasoning): श्रृंखला, कोडिंग-डिकोडिंग, कथन-निष्कर्ष, रक्त संबंध",
                "सामान्य जागरूकता, हिंदी/अंग्रेज़ी व्याकरण एवं रेलवे करेंट अफेयर्स"
            ),
            freeStrategyTips = "समयबद्ध अभ्यास (Countdown Timer) के साथ प्रतिदिन 30 प्रश्न गणित/रीज़निंग और NCERT कक्षा 9-10 विज्ञान दोहराएं।"
        )
    )

    // Verified Legal Open Educational Resources (OER) & Public-Domain PDFs
    val openPdfResources = listOf(
        OpenPdfResource(
            id = "oer_ncert_geo",
            title = "NCERT आधिकारिक पाठ्यपुस्तकें (कक्षा 6 से 12 — हिंदी PDF)",
            provider = "NCERT (भारत सरकार)",
            category = "भूगोल (Geography)",
            language = "हिंदी / English",
            licenseLabel = "निःशुल्क आधिकारिक OER",
            description = "भौतिक भूगोल के मूल सिद्धांत, भारत भौतिक पर्यावरण, मानव भूगोल के मूल सिद्धांत, इतिहास, राजव्यवस्था व विज्ञान की आधिकारिक निःशुल्क PDF।",
            officialUrl = "https://ncert.nic.in/textbook.php"
        ),
        OpenPdfResource(
            id = "oer_egyankosh_ma_geo",
            title = "IGNOU eGyanKosh — MA भूगोल एवं स्नातक हिंदी अध्ययन सामग्री",
            provider = "इंदिरा गांधी राष्ट्रीय मुक्त विश्वविद्यालय (IGNOU)",
            category = "MA भूगोल",
            language = "हिंदी / English",
            licenseLabel = "ओपन कोर्सवेयर (निःशुल्क)",
            description = "भू-आकृति विज्ञान, जलवायु विज्ञान, भौगोलिक चिंतन, प्रादेशिक नियोजन, GIS और शोध प्रविधि की प्रामाणिक विश्वविद्यालय PDF।",
            officialUrl = "https://egyankosh.ac.in/"
        ),
        OpenPdfResource(
            id = "oer_epg_pathshala",
            title = "e-PG Pathshala (UGC-INFLIBNET) — भूगोल स्नातकोत्तर ई-पाठ्यक्रम",
            provider = "विश्वविद्यालय अनुदान आयोग (UGC)",
            category = "UGC NET/JRF",
            language = "English / द्विभाषी संदर्भ",
            licenseLabel = "निःशुल्क सरकारी OER",
            description = "UGC NET/JRF और MA भूगोल के लिए 16 पेपरों के उच्च स्तरीय मॉड्यूल, ई-टेक्स्ट और स्व-मूल्यांकन प्रश्न।",
            officialUrl = "https://epgp.inflibnet.ac.in/"
        ),
        OpenPdfResource(
            id = "oer_constitution_hindi",
            title = "भारत का संविधान (आधिकारिक हिंदी अद्यतन PDF)",
            provider = "विधायी विभाग, भारत सरकार",
            category = "UPSC",
            language = "हिंदी",
            licenseLabel = "सार्वजनिक डोमेन (निःशुल्क)",
            description = "UPSC और UPPCS राजव्यवस्था के लिए मूल संविधान के अनुच्छेदों व संशोधनों की आधिकारिक हिंदी प्रति।",
            officialUrl = "https://legislative.gov.in/constitution-of-india/"
        ),
        OpenPdfResource(
            id = "oer_upsc_pyq_portal",
            title = "UPSC आधिकारिक पिछले वर्षों के प्रश्न पत्र (PYQ Archive)",
            provider = "संघ लोक सेवा आयोग (UPSC)",
            category = "UPSC",
            language = "हिंदी / English",
            licenseLabel = "आधिकारिक परीक्षा पोर्टल",
            description = "सिविल सेवा प्रारंभिक, CSAT एवं मुख्य परीक्षा (भूगोल वैकल्पिक सहित) के प्रामाणिक आधिकारिक प्रश्न पत्र।",
            officialUrl = "https://upsc.gov.in/examinations/previous-question-papers"
        ),
        OpenPdfResource(
            id = "oer_nta_downloads",
            title = "NTA आधिकारिक अभ्यास व UGC NET संदर्भ डाउनलोड पोर्टल",
            provider = "राष्ट्रीय परीक्षा एजेंसी (NTA)",
            category = "UGC NET/JRF",
            language = "हिंदी / English",
            licenseLabel = "आधिकारिक परीक्षा पोर्टल",
            description = "UGC NET पेपर-1 और पेपर-2 के आधिकारिक पाठ्यक्रम व पिछले प्रश्न पत्रों का स्रोत।",
            officialUrl = "https://www.nta.ac.in/Downloads"
        ),
        OpenPdfResource(
            id = "oer_pib_economic_survey",
            title = "PIB हिंदी, भारत सरकार की योजनाएँ एवं आर्थिक सर्वेक्षण",
            provider = "पत्र सूचना कार्यालय (PIB / वित्त मंत्रालय)",
            category = "करेंट अफेयर्स",
            language = "हिंदी",
            licenseLabel = "सार्वजनिक सरकारी पोर्टल",
            description = "दैनिक सरकारी घोषणाएँ, प्रमुख रिपोर्ट, बजट सार और राष्ट्रीय योजनाओं की विश्वसनीय हिंदी जानकारी।",
            officialUrl = "https://pib.gov.in/indexd.aspx?reg=3&lang=2"
        )
    )

    // Verified Government Scholarships & Free Coaching Opportunities (No guarantees, official portals only)
    val scholarshipDirectory = listOf(
        ScholarshipItem(
            id = "sch_nsp",
            title = "राष्ट्रीय छात्रवृत्ति पोर्टल (National Scholarship Portal - NSP)",
            authority = "भारत सरकार (MeitY / विभिन्न मंत्रालय)",
            category = "केंद्रीय छात्रवृत्ति",
            eligibility = "SC/ST/OBC/अल्पसंख्यक/आर्थिक रूप से कमजोर मेधावी स्नातक व स्नातकोत्तर छात्र (आय सीमा योजना अनुसार)।",
            typicalTimeline = "सामान्यतः प्रतिवर्ष जुलाई से अक्टूबर/नवंबर (आधिकारिक पोर्टल पर अद्यतन तिथि देखें)",
            benefitSummary = "प्री-मैट्रिक, पोस्ट-मैट्रिक और मेरिट-कम-मीन्स छात्रवृत्ति सीधे DBT के माध्यम से।",
            officialUrl = "https://scholarships.gov.in/"
        ),
        ScholarshipItem(
            id = "sch_ugc_jrf",
            title = "UGC NET/JRF जूनियर रिसर्च फेलोशिप",
            authority = "विश्वविद्यालय अनुदान आयोग (UGC) / NTA",
            category = "शोध फेलोशिप",
            eligibility = "स्नातकोत्तर (MA/MSc) न्यूनतम 55% अंक (आरक्षित वर्ग 50%) एवं UGC NET परीक्षा में JRF उत्तीर्ण।",
            typicalTimeline = "वर्ष में दो बार — सामान्यतः जून एवं दिसंबर चक्र",
            benefitSummary = "PhD शोध हेतु मासिक फेलोशिप व आकस्मिक अनुदान (आधिकारिक UGC मानदंड के अनुसार)।",
            officialUrl = "https://ugcnet.nta.ac.in/"
        ),
        ScholarshipItem(
            id = "sch_abhyudaya",
            title = "मुख्यमंत्री अभ्युदय योजना (निःशुल्क UPSC/UPPCS/NET कोचिंग)",
            authority = "समाज कल्याण विभाग, उत्तर प्रदेश सरकार",
            category = "निःशुल्क सरकारी कोचिंग",
            eligibility = "उत्तर प्रदेश के पात्र अभ्यर्थी जो UPSC, UPPCS, JEE, NEET, NDA, CDS या प्रतियोगी परीक्षा की तैयारी कर रहे हैं।",
            typicalTimeline = "प्रतिवर्ष सत्र प्रारंभ से पूर्व ऑनलाइन पंजीकरण (आधिकारिक पोर्टल जांचें)",
            benefitSummary = "IAS/PCS अधिकारियों व विषय विशेषज्ञों द्वारा निःशुल्क ऑफ़लाइन/ऑनलाइन कक्षाएँ व मार्गदर्शन।",
            officialUrl = "https://abhyuday.up.gov.in/"
        ),
        ScholarshipItem(
            id = "sch_up_scholarship",
            title = "उत्तर प्रदेश छात्रवृत्ति एवं शुल्क प्रतिपूर्ति योजना",
            authority = "उत्तर प्रदेश सरकार",
            category = "राज्य छात्रवृत्ति",
            eligibility = "उत्तर प्रदेश के स्थायी निवासी स्नातक, MA एवं शोध छात्र जो आय एवं शैक्षणिक पात्रता पूरी करते हों।",
            typicalTimeline = "प्रतिवर्ष शैक्षणिक सत्र के दौरान (आधिकारिक तिथि पोर्टल पर देखें)",
            benefitSummary = "शैक्षणिक शुल्क प्रतिपूर्ति एवं वार्षिक छात्रवृत्ति सहायता।",
            officialUrl = "https://scholarship.up.gov.in/"
        ),
        ScholarshipItem(
            id = "sch_swayam",
            title = "SWAYAM एवं NPTEL निःशुल्क विश्वविद्यालय पाठ्यक्रम",
            authority = "शिक्षा मंत्रालय, भारत सरकार (IIT/IGNOU/UGC)",
            category = "निःशुल्क ऑनलाइन विश्वविद्यालय",
            eligibility = "सभी भारतीय छात्र (कोई प्रवेश शुल्क नहीं; प्रमाणपत्र परीक्षा हेतु मामूली शुल्क व शुल्क छूट उपलब्ध)।",
            typicalTimeline = "जनवरी एवं जुलाई सेमेस्टर में निरंतर नामांकन",
            benefitSummary = "भूगोल, GIS, रिमोट सेंसिंग, शोध प्रविधि, अर्थशास्त्र और सामान्य अध्ययन के उच्च स्तरीय निःशुल्क वीडियो व नोट्स।",
            officialUrl = "https://swayam.gov.in/"
        ),
        ScholarshipItem(
            id = "sch_dace",
            title = "डॉ. अंबेडकर उत्कृष्टता केंद्र (DACE) एवं राज्य निःशुल्क सिविल सेवा कोचिंग",
            authority = "सामाजिक न्याय व अधिकारिता मंत्रालय / केंद्रीय विश्वविद्यालय",
            category = "निःशुल्क सरकारी कोचिंग",
            eligibility = "पात्र आरक्षित एवं आर्थिक रूप से कमजोर वर्ग के UPSC अभ्यर्थी (प्रवेश परीक्षा आधारित)।",
            typicalTimeline = "विश्वविद्यालयों द्वारा वार्षिक अधिसूचना जारी की जाती है",
            benefitSummary = "केंद्रीय विश्वविद्यालयों में निःशुल्क UPSC कोचिंग, पुस्तकालय व मार्गदर्शन सुविधा।",
            officialUrl = "https://socialjustice.gov.in/"
        )
    )

    // Interactive Geography Map & Atlas Lab Pins
    val geographyMapPins = listOf(
        // India Physical & Rivers
        GeographyMapPin(
            id = "pin_himalaya",
            nameHindi = "हिमालय पर्वत श्रृंखला",
            nameEnglish = "Himalayan Mountain System",
            mapLayer = "INDIA_PHYSICAL",
            xFraction = 0.48f,
            yFraction = 0.19f,
            category = "पर्वत श्रृंखला",
            factsHindi = "भारतीय व यूरेशियन प्लेट के अभिसरण से निर्मित नवीन वलित पर्वत। ट्रांस, वृहद, लघु और शिवालिक हिमालय इसके प्रमुख समानांतर भाग हैं। सिडनी बुरार्ड ने नदियों के आधार पर 4 प्रादेशिक भाग (पंजाब, कुमाऊँ, नेपाल, असम) किए।",
            examRelevance = "UPSC Prelims, MA भूगोल, UGC NET भू-आकृति विज्ञान"
        ),
        GeographyMapPin(
            id = "pin_ganga_plain",
            nameHindi = "गंगा-यमुना का विशाल मैदान",
            nameEnglish = "Indo-Gangetic Alluvial Plain",
            mapLayer = "INDIA_PHYSICAL",
            xFraction = 0.50f,
            yFraction = 0.36f,
            category = "मैदान व मृदा",
            factsHindi = "जलोढ़ निक्षेप (खादर व भांगर) से निर्मित विश्व का अत्यंत उपजाऊ मैदान। भाबर, तराई, भांगर व खादर इसकी प्रमुख उच्चावच इकाइयाँ हैं। कोपेन जलवायु वर्ग: Cwg।",
            examRelevance = "UPPCS, UPSC GS-1, भारत का भूगोल"
        ),
        GeographyMapPin(
            id = "pin_thar",
            nameHindi = "थार मरुस्थल (मरुस्थली)",
            nameEnglish = "Thar Desert",
            mapLayer = "INDIA_PHYSICAL",
            xFraction = 0.25f,
            yFraction = 0.37f,
            category = "जलवायु व मरुस्थल",
            factsHindi = "अरावली के पश्चिम में वृष्टि-छाया क्षेत्र (वर्षा < 25 सेमी)। लूनी प्रमुख अंतःस्थलीय नदी है। बरखान व अनुदैर्ध्य बालुका स्तूप तथा प्लाया झीलें (सांभर, डीडवाना) प्रमुख स्थलरूप हैं। कोपेन: BWhw।",
            examRelevance = "UGC NET, UPSC, RRB"
        ),
        GeographyMapPin(
            id = "pin_narmada_rift",
            nameHindi = "नर्मदा-तापी भ्रंश घाटी",
            nameEnglish = "Narmada-Tapi Rift Valley",
            mapLayer = "INDIA_PHYSICAL",
            xFraction = 0.38f,
            yFraction = 0.50f,
            category = "नदी व विवर्तनिकी",
            factsHindi = "विंध्य और सतपुड़ा श्रेणियों के मध्य भ्रंश घाटी से पश्चिम की ओर प्रवाहित नर्मदा (अमरकंटक से उद्गम) अरब सागर में ज्वारनदमुख (Estuary) बनाती है। धुआँधार जलप्रपात जबलपुर के पास स्थित है।",
            examRelevance = "UPSC, UPPCS, UGC NET"
        ),
        GeographyMapPin(
            id = "pin_western_ghats",
            nameHindi = "पश्चिमी घाट (सह्याद्रि)",
            nameEnglish = "Western Ghats Biodiversity Hotspot",
            mapLayer = "INDIA_PHYSICAL",
            xFraction = 0.31f,
            yFraction = 0.72f,
            category = "पर्वत व जैव विविधता",
            factsHindi = "प्रायद्वीपीय पठार का भ्रंश कगार (Fault Scarp)। प्रमुख दर्रे: थालघाट, भोरघाट, पालघाट। सर्वोच्च शिखर: अनाईमुडी (2695 मी.)। यूनेस्को विश्व धरोहर एवं प्रमुख जैव-विविधता हॉटस्पॉट।",
            examRelevance = "UPSC GS-3 पर्यावरण, NET/JRF भूगोल"
        ),
        GeographyMapPin(
            id = "pin_sundarbans",
            nameHindi = "सुंदरबन डेल्टा",
            nameEnglish = "Sundarbans Mangrove Delta",
            mapLayer = "INDIA_PHYSICAL",
            xFraction = 0.68f,
            yFraction = 0.48f,
            category = "डेल्टा व आर्द्रभूमि",
            factsHindi = "गंगा-ब्रह्मपुत्र द्वारा निर्मित विश्व का सबसे बड़ा चापाकार डेल्टा व मैंग्रोव वन (सुंदरी वृक्ष)। रॉयल बंगाल टाइगर का प्रमुख आवास एवं रामसर आर्द्रभूमि स्थल।",
            examRelevance = "UPSC, UPPCS, पर्यावरण भूगोल"
        ),
        // India Resources, Agriculture & Transport
        GeographyMapPin(
            id = "pin_chotanagpur",
            nameHindi = "छोटानागपुर पठार (खनिज हृदय)",
            nameEnglish = "Chotanagpur Mineral Belt",
            mapLayer = "INDIA_RESOURCES",
            xFraction = 0.61f,
            yFraction = 0.47f,
            category = "खनिज व उद्योग",
            factsHindi = "भारत का 'रूर प्रदेश' (Ruhr of India)। कोयला (झरिया, रानीगंज), लौह अयस्क (सिंहभूम), अभ्रक और बॉक्साइट से समृद्ध। दामोदर घाटी निगम (DVC) एवं जमशेदपुर (TISCO) इस्पात केंद्र यहीं स्थित हैं।",
            examRelevance = "आर्थिक भूगोल, UPSC, UPPCS"
        ),
        GeographyMapPin(
            id = "pin_deccan_black_soil",
            nameHindi = "दक्कन ट्रैप (काली रेगुर मृदा)",
            nameEnglish = "Deccan Trap Cotton Belt",
            mapLayer = "INDIA_RESOURCES",
            xFraction = 0.39f,
            yFraction = 0.61f,
            category = "मृदा व कृषि",
            factsHindi = "क्रीटेशियस युग के दरारी ज्वालामुखी (बेसाल्ट लावा) से निर्मित। काली मृदा (रेगुर/स्वतः जुताई वाली मृदा) में नमी धारण क्षमता सर्वाधिक होती है — कपास व गन्ना कृषि हेतु आदर्श।",
            examRelevance = "UPSC, MA भूगोल, UGC NET"
        ),
        GeographyMapPin(
            id = "pin_punjab_green_rev",
            nameHindi = "पंजाब-हरियाणा हरित क्रांति क्षेत्र",
            nameEnglish = "Indo-Gangetic Wheat-Rice Belt",
            mapLayer = "INDIA_RESOURCES",
            xFraction = 0.36f,
            yFraction = 0.27f,
            category = "कृषि भूगोल",
            factsHindi = "उच्च सिंचाई सघनता, गेहूँ-धान फसल चक्र व हरित क्रांति (1966-67) का केंद्र। वर्तमान चुनौतियाँ: भूजल स्तर में गिरावट व मृदा लवणीकरण।",
            examRelevance = "UPSC GS-3, आर्थिक व कृषि भूगोल"
        ),
        GeographyMapPin(
            id = "pin_golden_quad",
            nameHindi = "मुंबई-दिल्ली औद्योगिक कॉरिडोर",
            nameEnglish = "DMIC & Western Ports",
            mapLayer = "INDIA_RESOURCES",
            xFraction = 0.31f,
            yFraction = 0.56f,
            category = "परिवहन व उद्योग",
            factsHindi = "स्वर्णिम चतुर्भुज (दिल्ली-मुंबई-चेन्नई-कोलकाता) और पश्चिमी डेडिकेटेड फ्रेट कॉरिडोर (WDFC) का प्रमुख आर्थिक गलियारा। जवाहरलाल नेहरू पोर्ट (न्हावा शेवा) प्रमुख कंटेनर बंदरगाह।",
            examRelevance = "आर्थिक भूगोल, RRB, UPPCS"
        ),
        // World Physical & Ocean Currents
        GeographyMapPin(
            id = "pin_gulf_stream",
            nameHindi = "गल्फ स्ट्रीम (गर्म धारा)",
            nameEnglish = "Gulf Stream Warm Current",
            mapLayer = "WORLD_PHYSICAL",
            xFraction = 0.30f,
            yFraction = 0.34f,
            category = "महासागरीय धारा",
            factsHindi = "उत्तरी अटलांटिक महासागर की तीव्र गर्म जलधारा। उत्तरी अटलांटिक ड्रिफ्ट के रूप में पश्चिमी यूरोप के बंदरगाहों को शीतकाल में भी बर्फ-मुक्त रखती है ('यूरोप का गर्म कंबल')। लैब्राडोर (ठंडी) से मिलने पर ग्रैंड बैंक मत्स्य क्षेत्र बनता है।",
            examRelevance = "समुद्र विज्ञान, UGC NET, UPSC"
        ),
        GeographyMapPin(
            id = "pin_humboldt",
            nameHindi = "हम्बोल्ट / पेरू (ठंडी धारा)",
            nameEnglish = "Humboldt (Peru) Cold Current",
            mapLayer = "WORLD_PHYSICAL",
            xFraction = 0.25f,
            yFraction = 0.68f,
            category = "महासागरीय धारा",
            factsHindi = "दक्षिणी प्रशांत महासागर में दक्षिण अमेरिका के पश्चिमी तट पर बहने वाली ठंडी धारा। अटाकामा मरुस्थल की शुष्कता का मुख्य कारण। एल-नीनो के समय यह कमजोर पड़ जाती है।",
            examRelevance = "जलवायु व समुद्र विज्ञान, NET/JRF"
        ),
        GeographyMapPin(
            id = "pin_sahara",
            nameHindi = "सहारा मरुस्थल (उपोष्ण उच्च दाब)",
            nameEnglish = "Sahara Desert Belt",
            mapLayer = "WORLD_PHYSICAL",
            xFraction = 0.52f,
            yFraction = 0.42f,
            category = "जलवायु क्षेत्र",
            factsHindi = "20°–30° उत्तरी अक्षांश के उपोष्ण कटिबंधीय उच्च वायुदाब (अश्व अक्षांश), व्यापारिक पवनों की अपतटीय प्रकृति तथा कनारी ठंडी धारा के कारण निर्मित विश्व का विशालतम उष्ण मरुस्थल।",
            examRelevance = "विश्व भूगोल, UPSC, UGC NET"
        ),
        GeographyMapPin(
            id = "pin_kuroshio",
            nameHindi = "क्यूरोशियो (गर्म) व ओयाशियो (ठंडी)",
            nameEnglish = "Kuroshio & Oyashio Convergence",
            mapLayer = "WORLD_PHYSICAL",
            xFraction = 0.85f,
            yFraction = 0.37f,
            category = "महासागरीय धारा",
            factsHindi = "जापान के पूर्वी तट के पास गर्म क्यूरोशियो और ठंडी ओयाशियो धाराओं के मिलन से घना कोहरा तथा विश्व के समृद्धतम मत्स्य क्षेत्र (प्लवक वृद्धि) का निर्माण होता है।",
            examRelevance = "समुद्र विज्ञान, UPSC, NET/JRF"
        ),
        GeographyMapPin(
            id = "pin_ring_of_fire",
            nameHindi = "प्रशांत परिमेखला (Ring of Fire)",
            nameEnglish = "Circum-Pacific Belt",
            mapLayer = "WORLD_PHYSICAL",
            xFraction = 0.88f,
            yFraction = 0.54f,
            category = "विवर्तनिकी व ज्वालामुखी",
            factsHindi = "विश्व के लगभग 75% सक्रिय ज्वालामुखी एवं 80%+ भूकंप इस विनाशात्मक (अभिसारी) प्लेट सीमा पर आते हैं। मारियाना गर्त (विश्व का सबसे गहरा गर्त) इसी महासागर में है।",
            examRelevance = "भू-आकृति विज्ञान, UPSC, MA भूगोल"
        )
    )

    // Interactive Geography Diagrams & Practical Lab
    val geographyDiagrams = listOf(
        GeographyDiagramModel(
            id = "diag_rock_cycle",
            titleHindi = "शैल चक्र (Rock Cycle)",
            subtitleEnglish = "आग्नेय → अवसादी → कायांतरित रूपांतरण चक्र",
            category = "भू-आकृति विज्ञान",
            keyConcepts = listOf(
                "आग्नेय शैल (Igneous): मैग्मा के शीतलन से निर्मित प्राथमिक शैल (ग्रेनाइट, बेसाल्ट)।",
                "अवसादी शैल (Sedimentary): अपक्षय, अपरदन व निक्षेपण द्वारा परतदार शैल (बलुआ पत्थर, चूना पत्थर) — जीवाश्म युक्त।",
                "कायांतरित शैल (Metamorphic): उच्च ताप व दाब से रूप परिवर्तन (चूना पत्थर → संगमरमर, कोयला → ग्रेफाइट/हीरा)।"
            ),
            hindiExplanation = "पृथ्वी की भूपर्पटी पर कोई भी शैल स्थायी नहीं है। मैग्मा के ठंडे होने से बनी आग्नेय शैल अपक्षय-अपरदन से अवसादी शैल में, तथा ताप-दाब के प्रभाव से कायांतरित शैल में बदलती है। पुनः भूगर्भ में गलन (Melting) होने पर यह मैग्मा बनकर चक्र पूर्ण करती है।",
            practiceQuestion = "निम्नलिखित में से कौन-सी शैल में जीवाश्म (Fossils) एवं खनिज तेल प्रमुखता से पाए जाते हैं?",
            practiceAnswer = "अवसादी शैल (Sedimentary Rocks), क्योंकि इनका निर्माण परतों के रूप में अवसादों के निक्षेपण से होता है।"
        ),
        GeographyDiagramModel(
            id = "diag_plate_tectonics",
            titleHindi = "प्लेट विवर्तनिकी (Plate Tectonics)",
            subtitleEnglish = "अभिसारी • अपसारी • रूपांतरित प्लेट सीमाएँ",
            category = "भू-आकृति विज्ञान",
            keyConcepts = listOf(
                "अपसारी सीमा (Divergent): प्लेटें दूर हटती हैं — मध्य-अटलांटिक कटक व नई भूपर्पटी का निर्माण।",
                "अभिसारी सीमा (Convergent): प्लेटें टकराती हैं — वलित पर्वत (हिमालय, एंडीज़), महासागरीय गर्त व ज्वालामुखी।",
                "संरक्षी/रूपांतरित सीमा (Transform): प्लेटें समानांतर खिसकती हैं — सैन एंड्रियास भ्रंश (तीव्र भूकंप)।"
            ),
            hindiExplanation = "हैरी हेस के सागर नितल प्रसरण और टुजो विल्सन, मैकेंज़ी, पार्कर तथा मॉर्गन (1967-68) के योगदान से प्लेट विवर्तनिकी सिद्धांत विकसित हुआ। स्थलमंडल (Lithosphere) की 7 प्रमुख व अनेक लघु प्लेटें दुर्बलतामंडल (Asthenosphere) पर संवहन धाराओं द्वारा गतिमान हैं।",
            practiceQuestion = "मध्य-अटलांटिक कटक (Mid-Atlantic Ridge) किस प्रकार की प्लेट सीमा का उदाहरण है?",
            practiceAnswer = "रचनात्मक या अपसारी प्लेट सीमा (Divergent Plate Boundary), जहाँ मैग्मा ऊपर आकर नया सागरीय नितल बनाता है।"
        ),
        GeographyDiagramModel(
            id = "diag_atmospheric_cells",
            titleHindi = "वायुमंडलीय परिसंचरण व दाब पेटियाँ",
            subtitleEnglish = "हैडली • फेरल • ध्रुवीय कोष्ठ एवं सनातनी पवनें",
            category = "जलवायु विज्ञान",
            keyConcepts = listOf(
                "हैडली कोष्ठ (0°–30°): विषुवतीय निम्न दाब (ITCZ) से हवा उठकर उपोष्ण उच्च दाब (अश्व अक्षांश) पर उतरती है — व्यापारिक पवनें।",
                "फेरल कोष्ठ (30°–60°): मध्य अक्षांश में पछुआ पवनें (Westerlies) एवं शीतोष्ण चक्रवात (वाताग्र निर्माण)।",
                "ध्रुवीय कोष्ठ (60°–90°): ध्रुवीय उच्च दाब से उपध्रुवीय निम्न दाब की ओर ध्रुवीय पूर्वी पवनें।"
            ),
            hindiExplanation = "त्रिकोषीय देशांतरीय परिसंचरण (Tricellular Meridional Circulation) पृथ्वी पर ऊष्मा संतुलन बनाए रखता है। कोरिऑलिस बल के कारण उत्तरी गोलार्ध में पवनें अपनी दाईं ओर तथा दक्षिणी गोलार्ध में बाईं ओर विक्षेपित होती हैं (फेरल का नियम)।",
            practiceQuestion = "अश्व अक्षांश (Horse Latitudes) किन अक्षांशों के मध्य स्थित उपोष्ण उच्च वायुदाब पेटी को कहा जाता है?",
            practiceAnswer = "दोनों गोलार्धों में लगभग 30° से 35° अक्षांशों के मध्य, जहाँ वायु का अवतलन (Subsidence) होता है।"
        ),
        GeographyDiagramModel(
            id = "diag_monsoon",
            titleHindi = "भारतीय मानसून क्रियाविधि",
            subtitleEnglish = "ITCZ विस्थापन • तिब्बत का तापन • उष्णकटिबंधीय पूर्वी जेट",
            category = "जलवायु विज्ञान",
            keyConcepts = listOf(
                "ग्रीष्मकाल में ITCZ का 20°–25°N (गंगा के मैदान) की ओर खिसकना तथा तिब्बत के पठार का तीव्र तापन।",
                "उपोष्ण पश्चिमी जेट स्ट्रीम का हिमालय के उत्तर में स्थानांतरण और उष्णकटिबंधीय पूर्वी जेट (TEJ) की उत्पत्ति।",
                "मेडागास्कर के पूर्व मैस्करीन उच्च दाब से दक्षिण-पूर्वी व्यापारिक पवनों का विषुवत रेखा पार कर दक्षिण-पश्चिम मानसून बनना।"
            ),
            hindiExplanation = "आधुनिक जेट स्ट्रीम सिद्धांत (कोटेश्वरम, फ्लॉन व यिन) के अनुसार भारतीय मानसून केवल स्थल-समुद्र तापीय अंतर नहीं, बल्कि ऊपरी क्षोभमंडलीय जेट स्ट्रीम, तिब्बत पठार, एल-नीनो (ENSO) और हिंद महासागर द्विध्रुव (IOD) की संयुक्त प्रणाली है।",
            practiceQuestion = "भारत में दक्षिण-पश्चिम मानसून के आगमन के साथ कौन-सी जेट स्ट्रीम प्रायद्वीपीय भारत के ऊपर प्रवाहित होती है?",
            practiceAnswer = "उष्णकटिबंधीय पूर्वी जेट स्ट्रीम (Tropical Easterly Jet - TEJ), जो तिब्बत के पठार के तापन से संबद्ध है।"
        ),
        GeographyDiagramModel(
            id = "diag_pop_pyramid",
            titleHindi = "जनसंख्या पिरामिड एवं जनांकिकीय संक्रमण",
            subtitleEnglish = "विस्तृत आधार • घंटीनुमा (स्थिर) • संकुचित आधार",
            category = "जनसंख्या भूगोल",
            keyConcepts = listOf(
                "विस्तृत आधार (Expansive): उच्च जन्म दर व युवा जनसंख्या अधिक (विकासशील देश — अवस्था 2)।",
                "घंटीनुमा/स्थिर (Stationary): जन्म व मृत्यु दर संतुलित (अवस्था 3-4, जनसांख्यिकीय लाभांश)।",
                "संकुचित आधार (Constrictive): अति निम्न जन्म दर व वृद्ध जनसंख्या अधिक (जापान, जर्मनी — अवस्था 5)।"
            ),
            hindiExplanation = "आयु-लिंग पिरामिड किसी देश की श्रम शक्ति, आश्रितता अनुपात और भविष्य की जनसंख्या वृद्धि को दर्शाता है। थॉम्पसन और नोटेस्टीन के जनांकिकीय संक्रमण सिद्धांत से इसे जोड़कर UGC NET व UPSC में प्रश्न पूछे जाते हैं।",
            practiceQuestion = "किस प्रकार का जनसंख्या पिरामिड कम जन्म दर और उच्च जीवन प्रत्याशा (वृद्ध होती जनसंख्या) को दर्शाता है?",
            practiceAnswer = "संकुचित आधार वाला पिरामिड (Constrictive / Urn-shaped Pyramid), जैसे जापान और यूरोपीय देश।"
        ),
        GeographyDiagramModel(
            id = "diag_gis_rs",
            titleHindi = "GIS, रिमोट सेंसिंग एवं स्थलाकृतिक मानचित्र (Toposheet)",
            subtitleEnglish = "वेक्टर/रास्टर डेटा • विद्युत-चुंबकीय स्पेक्ट्रम • समोच्च रेखाएँ",
            category = "प्रयोगात्मक भूगोल",
            keyConcepts = listOf(
                "GIS डेटा मॉडल: वेक्टर (बिंदु, रेखा, बहुभुज — सड़क, सीमाएँ) एवं रास्टर (पिक्सेल ग्रिड — उपग्रह चित्र, ऊँचाई DEM)।",
                "रिमोट सेंसिंग: सक्रिय सेंसर (RADAR, LiDAR — स्वयं ऊर्जा भेजते हैं) व निष्क्रिय सेंसर (Landsat, IRS — सूर्य प्रकाश परावर्तन)।",
                "स्थलाकृतिक मानचित्र (SOI Toposheet): समोच्च रेखाएँ (Contours) पास होने पर तीव्र ढाल, दूर होने पर मंद ढाल; V-आकार नदी घाटी।"
            ),
            hindiExplanation = "MA भूगोल प्रयोगात्मक व UGC NET इकाई-9 के लिए मानचित्र प्रक्षेप (Projection), निरूपक भिन्न (R.F.), समोच्च रेखाओं से स्थलरूप पहचान (शंक्वाकार पहाड़ी, पठार, जलप्रपात, भृगु) और GIS ओवरले विश्लेषण अत्यंत महत्वपूर्ण हैं।",
            practiceQuestion = "रिमोट सेंसिंग में 'NDVI' (Normalized Difference Vegetation Index) किन दो स्पेक्ट्रल बैंड का उपयोग करता है?",
            practiceAnswer = "निकट अवरक्त (Near-Infrared - NIR) और लाल (Red) बैंड: NDVI = (NIR - Red) / (NIR + Red)।"
        )
    )

    // Additional Verified PYQ & Exam Question Banks (Never invent fake PYQs — clearly label PYQ vs Practice)
    val additionalMockTests = listOf(
        MockTest(
            id = "pyq_ugc_net_paper1_1",
            title = "UGC NET/JRF पेपर-1: शिक्षण, शोध अभिवृत्ति, तर्कशक्ति व पर्यावरण",
            subtitle = "NTA UGC NET पेपर-1 पाठ्यक्रम आधारित मानक अभ्यास एवं PYQ अवधारणा",
            category = "UGC NET/JRF पेपर-1",
            subject = "शोध व शिक्षण अभिवृत्ति",
            durationMinutes = 15,
            defaultNegativeMarking = 0.0,
            isPyqPaper = true,
            questions = listOf(
                McqQuestion(
                    id = "np1_1",
                    question = "निम्नलिखित में से किस प्रकार के शोध में 'कारण और प्रभाव' (Cause and Effect) संबंध को नियंत्रित परिस्थितियों में स्थापित किया जाता है?",
                    options = listOf("ऐतिहासिक शोध", "प्रयोगात्मक शोध (Experimental Research)", "दार्शनिक शोध", "वर्णनात्मक शोध"),
                    correctIndex = 1,
                    explanation = "प्रयोगात्मक शोध में स्वतंत्र चर (Independent Variable) में हेरफेर करके आश्रित चर (Dependent Variable) पर उसके प्रभाव का नियंत्रित अध्ययन किया जाता है।",
                    topic = "शोध अभिवृत्ति (Research Aptitude)",
                    examYear = "NTA NET अवधारणा",
                    sourceLabel = "आधिकारिक पाठ्यक्रम PYQ पैटर्न",
                    difficulty = "आसान",
                    isVerifiedPyq = true
                ),
                McqQuestion(
                    id = "np1_2",
                    question = "शिक्षण के तीन स्तरों — स्मृति स्तर (Memory), अवबोध स्तर (Understanding) तथा चिंतनशील स्तर (Reflective) के क्रमशः मुख्य प्रवर्तक कौन हैं?",
                    options = listOf(
                        "हर्बर्ट, मॉरिसन और हंट",
                        "पियाजे, वाइगोत्स्की और स्किनर",
                        "ब्लूम, गगने और ब्रूनर",
                        "डेवी, फ्रोबेल और मोंटेसरी"
                    ),
                    correctIndex = 0,
                    explanation = "स्मृति स्तर: जॉन फ्रेडरिक हर्बर्ट; अवबोध स्तर: हेनरी सी. मॉरिसन; चिंतनशील (विमर्शी) स्तर: मॉरिस एल. हंट। यह UGC NET पेपर-1 का अत्यंत प्रसिद्ध विषय है।",
                    topic = "शिक्षण अभिवृत्ति (Teaching Aptitude)",
                    examYear = "NTA NET PYQ",
                    sourceLabel = "आधिकारिक PYQ संदर्भ",
                    difficulty = "मध्यम",
                    isVerifiedPyq = true
                ),
                McqQuestion(
                    id = "np1_3",
                    question = "मॉन्ट्रियल प्रोटोकॉल (1987) मुख्य रूप से किस पर्यावरणीय समस्या के समाधान हेतु हस्ताक्षरित किया गया था?",
                    options = listOf(
                        "मरुस्थलीकरण की रोकथाम",
                        "ओज़ोन परत को क्षीण करने वाले पदार्थों (ODS) का चरणबद्ध उन्मूलन",
                        "आर्द्रभूमियों का संरक्षण",
                        "अंतर्राष्ट्रीय वन्यजीव व्यापार नियंत्रण"
                    ),
                    correctIndex = 1,
                    explanation = "मॉन्ट्रियल प्रोटोकॉल (16 सितंबर 1987, प्रभावी 1989) क्लोरोफ्लोरोकार्बन (CFC) जैसे ओज़ोन-क्षरणकारी पदार्थों के नियंत्रण से संबंधित है। किगाली संशोधन (2016) इसमें HFC को जोड़ता है।",
                    topic = "लोक, विकास और पर्यावरण",
                    examYear = "NTA NET / UPSC PYQ",
                    sourceLabel = "आधिकारिक PYQ संदर्भ",
                    difficulty = "आसान",
                    isVerifiedPyq = true
                ),
                McqQuestion(
                    id = "np1_4",
                    question = "यदि किसी कूट भाषा में 'EARTH' को 'FBSUI' लिखा जाता है, तो 'MAPS' को उसी भाषा में क्या लिखा जाएगा?",
                    options = listOf("NBQT", "LZOR", "NBQS", "MBQT"),
                    correctIndex = 0,
                    explanation = "प्रत्येक अक्षर में +1 जोड़ा गया है: E→F, A→B, R→S, T→U, H→I। अतः M(+1)=N, A(+1)=B, P(+1)=Q, S(+1)=T → NBQT।",
                    topic = "तर्कशक्ति (Reasoning)",
                    examYear = "अभ्यास 2026",
                    sourceLabel = "अभ्यास प्रश्न",
                    difficulty = "आसान",
                    isVerifiedPyq = false
                ),
                McqQuestion(
                    id = "np1_5",
                    question = "भारत में उच्च शिक्षा के लिए नि:शुल्क ऑनलाइन पाठ्यक्रम पोर्टल 'SWAYAM' का पूर्ण रूप क्या है?",
                    options = listOf(
                        "Study Webs of Active-Learning for Young Aspiring Minds",
                        "Smart Web Access for Youth Academic Modules",
                        "System for Worldwide Academic Youth Learning",
                        "Student Web Archive for Young Achievers Mission"
                    ),
                    correctIndex = 0,
                    explanation = "SWAYAM का पूर्ण रूप 'Study Webs of Active-Learning for Young Aspiring Minds' है, जिसे शिक्षा मंत्रालय द्वारा पहुँच, समता और गुणवत्ता के तीन सिद्धांतों पर संचालित किया जाता है।",
                    topic = "उच्च शिक्षा प्रणाली (Higher Education)",
                    examYear = "NTA NET PYQ",
                    sourceLabel = "आधिकारिक PYQ संदर्भ",
                    difficulty = "मध्यम",
                    isVerifiedPyq = true
                )
            )
        ),
        MockTest(
            id = "upsc_csat_reasoning_math_1",
            title = "UPSC CSAT, RRB गणित एवं तार्किक योग्यता (Reasoning) अभ्यास सेट",
            subtitle = "संख्या पद्धति, प्रतिशत, चाल-दूरी एवं विश्लेषणात्मक तर्कशक्ति (व्याख्या सहित)",
            category = "UPSC CSAT / गणित व रीज़निंग",
            subject = "गणित व रीज़निंग",
            durationMinutes = 15,
            defaultNegativeMarking = 0.33,
            isPyqPaper = false,
            questions = listOf(
                McqQuestion(
                    id = "rm_1",
                    question = "यदि किसी छात्र की अध्ययन क्षमता पहले 20% बढ़ाई जाती है और फिर किसी कारणवश 20% घट जाती है, तो कुल शुद्ध परिवर्तन कितना होगा?",
                    options = listOf("कोई परिवर्तन नहीं (0%)", "4% की कमी", "4% की वृद्धि", "2% की कमी"),
                    correctIndex = 1,
                    explanation = "क्रमिक प्रतिशत सूत्र: x + y + (xy/100) = +20 - 20 + (20 × -20)/100 = -4%। अतः कुल 4% की कमी होगी।",
                    topic = "प्रतिशत (Mathematics)",
                    sourceLabel = "अभ्यास प्रश्न",
                    difficulty = "आसान"
                ),
                McqQuestion(
                    id = "rm_2",
                    question = "A किसी कार्य को 12 दिनों में और B उसी कार्य को 18 दिनों में पूरा कर सकता है। यदि दोनों मिलकर कार्य करें तो कार्य कितने दिनों में पूर्ण होगा?",
                    options = listOf("7.2 दिन", "8 दिन", "6.5 दिन", "9 दिन"),
                    correctIndex = 0,
                    explanation = "कुल कार्य = LCM(12, 18) = 36 इकाई। A की क्षमता = 3 इकाई/दिन, B की क्षमता = 2 इकाई/दिन। संयुक्त क्षमता = 5 इकाई/दिन। कुल समय = 36 / 5 = 7.2 दिन।",
                    topic = "समय और कार्य (Mathematics)",
                    sourceLabel = "अभ्यास प्रश्न",
                    difficulty = "आसान"
                ),
                McqQuestion(
                    id = "rm_3",
                    question = "कथन: (1) सभी भूगोलवेत्ता मानचित्र प्रेमी हैं। (2) कुछ मानचित्र प्रेमी शोधार्थी हैं।\nनिष्कर्ष: I. कुछ भूगोलवेत्ता शोधार्थी हैं। II. कुछ मानचित्र प्रेमी भूगोलवेत्ता हैं।",
                    options = listOf(
                        "केवल निष्कर्ष I अनुसरण करता है",
                        "केवल निष्कर्ष II अनुसरण करता है",
                        "दोनों I और II अनुसरण करते हैं",
                        "न तो I और न ही II अनुसरण करता है"
                    ),
                    correctIndex = 1,
                    explanation = "कथन (1) 'सभी A, B हैं' से निश्चित रूप से निकलता है कि 'कुछ B, A हैं' (निष्कर्ष II सत्य)। परंतु भूगोलवेत्ता और शोधार्थी के बीच कोई निश्चित संबंध नहीं दिया गया (निष्कर्ष I अनिश्चित/असत्य)।",
                    topic = "न्याय निगमन (Syllogism Reasoning)",
                    sourceLabel = "अभ्यास प्रश्न",
                    difficulty = "मध्यम"
                ),
                McqQuestion(
                    id = "rm_4",
                    question = "एक रेलगाड़ी 72 किमी/घंटा की चाल से चलकर 250 मीटर लंबे पुल को 25 सेकंड में पार करती है। रेलगाड़ी की लंबाई कितनी है?",
                    options = listOf("200 मीटर", "250 मीटर", "300 मीटर", "150 मीटर"),
                    correctIndex = 1,
                    explanation = "चाल = 72 × (5/18) = 20 मीटर/सेकंड। 25 सेकंड में तय कुल दूरी = 20 × 25 = 500 मीटर। रेलगाड़ी की लंबाई = 500 - 250 = 250 मीटर।",
                    topic = "चाल, समय और दूरी (RRB / CSAT)",
                    sourceLabel = "अभ्यास प्रश्न",
                    difficulty = "मध्यम"
                ),
                McqQuestion(
                    id = "rm_5",
                    question = "श्रृंखला में अगला पद ज्ञात कीजिए: 3, 7, 15, 31, 63, ?",
                    options = listOf("125", "127", "126", "129"),
                    correctIndex = 1,
                    explanation = "प्रत्येक पद पिछले पद का दोगुना + 1 है: (3×2)+1=7, (7×2)+1=15, (15×2)+1=31, (31×2)+1=63, अतः (63×2)+1 = 127।",
                    topic = "संख्या श्रृंखला (Reasoning)",
                    sourceLabel = "अभ्यास प्रश्न",
                    difficulty = "आसान"
                )
            )
        ),
        MockTest(
            id = "ma_geo_thought_regional_1",
            title = "MA भूगोल: भौगोलिक चिंतन, प्रादेशिक नियोजन एवं राजनीतिक भूगोल",
            subtitle = "विश्वविद्यालय MA एवं UGC NET पेपर-2 उच्च स्तरीय अवधारणात्मक प्रश्न",
            category = "MA भूगोल",
            subject = "भूगोल (Geography)",
            durationMinutes = 15,
            defaultNegativeMarking = 0.0,
            isPyqPaper = true,
            questions = listOf(
                McqQuestion(
                    id = "mag_1",
                    question = "'हार्टलैंड सिद्धांत' (Heartland Theory - 1904) किस भूगोलवेत्ता द्वारा प्रतिपादित किया गया था?",
                    options = listOf("निकोलस स्पाइकमैन", "सर हैल्फोर्ड मैकिंडर", "फ्रेडरिक रैटज़ेल", "अल्फ्रेड महान"),
                    correctIndex = 1,
                    explanation = "सर हैल्फोर्ड जॉन मैकिंडर ने 1904 में 'The Geographical Pivot of History' प्रस्तुत किया और 1919 में इसे 'Heartland' नाम दिया। स्पाइकमैन ने इसके उत्तर में 'रिमलैंड सिद्धांत' (Rimland Theory) दिया।",
                    topic = "राजनीतिक भूगोल (Political Geography)",
                    examYear = "UGC NET / MA PYQ",
                    sourceLabel = "आधिकारिक PYQ संदर्भ",
                    difficulty = "आसान",
                    isVerifiedPyq = true
                ),
                McqQuestion(
                    id = "mag_2",
                    question = "कृषि अवस्थिति सिद्धांत (Agricultural Location Theory - 1826) में वॉन थ्यूनेन ने 'आइसोलेटेड स्टेट' में कुल कितनी संकेंद्रित पेटियाँ बताईं?",
                    options = listOf("4 पेटियाँ", "5 पेटियाँ", "6 पेटियाँ", "8 पेटियाँ"),
                    correctIndex = 2,
                    explanation = "जॉन हेनरिक वॉन थ्यूनेन (1826) ने नगर केंद्र के चारों ओर परिवहन लागत व आर्थिक लगान (Economic Rent) के आधार पर 6 संकेंद्रित कृषि पेटियाँ बताईं।",
                    topic = "आर्थिक भूगोल (Economic Geography)",
                    examYear = "UGC NET / MA PYQ",
                    sourceLabel = "आधिकारिक PYQ संदर्भ",
                    difficulty = "मध्यम",
                    isVerifiedPyq = true
                ),
                McqQuestion(
                    id = "mag_3",
                    question = "'संभववाद' (Possibilism) शब्द का सर्वप्रथम प्रयोग किस फ्रांसीसी विद्वान ने किया था?",
                    options = listOf("विडाल डी ला ब्लाश", "लूसियन फेब्रे", "जीन ब्रून्स", "एल्बर्ट डिमांजिया"),
                    correctIndex = 1,
                    explanation = "संभववाद शब्द का सर्वप्रथम प्रयोग इतिहासकार लूसियन फेब्रे ने किया था, जबकि विडाल डी ला ब्लाश को भूगोल में संभववाद विचारधारा का मुख्य प्रवर्तक माना जाता है।",
                    topic = "भौगोलिक चिंतन (Geographical Thought)",
                    examYear = "UGC NET PYQ",
                    sourceLabel = "आधिकारिक PYQ संदर्भ",
                    difficulty = "मध्यम",
                    isVerifiedPyq = true
                ),
                McqQuestion(
                    id = "mag_4",
                    question = "'वृद्धि ध्रुव सिद्धांत' (Growth Pole Theory - 1955) के मूल प्रतिपादक कौन थे?",
                    options = listOf("फ्रांस्वा पेरॉक्स (François Perroux)", "गुन्नार मिर्डल", "जॉन फ्रीडमैन", "अल्फ्रेड वेबर"),
                    correctIndex = 0,
                    explanation = "फ्रांसीसी अर्थशास्त्री फ्रांस्वा पेरॉक्स ने 1955 में अमूर्त आर्थिक स्थान में 'वृद्धि ध्रुव' (Growth Pole) सिद्धांत दिया, जिसे बाद में बॉडेविले (Boudeville) ने भौगोलिक स्थान पर लागू किया।",
                    topic = "प्रादेशिक नियोजन (Regional Planning)",
                    examYear = "UGC NET / MA PYQ",
                    sourceLabel = "आधिकारिक PYQ संदर्भ",
                    difficulty = "कठिन",
                    isVerifiedPyq = true
                )
            )
        )
    )

    // Static Offline AI Fallback Study Bank (used honestly when offline or AI unavailable)
    val offlineStudyFallbackMap = listOf(
        "अपरदन" to "【ऑफ़लाइन संदर्भ: डेविस का अपरदन चक्र】\n• प्रवर्तक: डब्ल्यू. एम. डेविस (1899)\n• त्रिकुट: संरचना (Structure), प्रक्रम (Process), अवस्था (Stage)\n• तीन अवस्थाएँ: तरुणावस्था (V-आकार घाटी), प्रौढ़ावस्था (बाढ़ का मैदान व विसर्प), वृद्धावस्था (पेनीप्लेन व मोनाडनॉक)।\n• तुलना: वाल्थर पेंक ने उत्थान और अपरदन को साथ-साथ माना और 'एंडरम्फ' व 'प्राइमारम्फ' शब्द दिए।",
        "मानसून" to "【ऑफ़लाइन संदर्भ: भारतीय मानसून】\n• प्रमुख कारक: ITCZ का उत्तर खिसकना, तिब्बत पठार का तापन, उष्णकटिबंधीय पूर्वी जेट (TEJ), मैस्करीन उच्च दाब।\n• ENSO प्रभाव: एल-नीनो सामान्यतः भारतीय मानसून को कमजोर और ला-नीना मजबूत करता है।\n• सकारात्मक IOD (Indian Ocean Dipole) वर्षा के लिए अनुकूल होता है।",
        "चिंतन" to "【ऑफ़लाइन संदर्भ: भौगोलिक चिंतन (NET/JRF)】\n• हम्बोल्ट: कॉसमॉस (क्रमबद्ध भूगोल) | रिटर: अर्डकुंडे (प्रादेशिक भूगोल)\n• रैटज़ेल: एंथ्रोपोज्योग्राफी (निश्चयवाद) | ब्लाश: संभववाद | ग्रिफिथ टेलर: नव-निश्चयवाद (रुको और जाओ)।\n• मात्रात्मक क्रांति (1950-60): शेफर, बंगे, चोर्ले, हैगेट।",
        "संविधान" to "【ऑफ़लाइन संदर्भ: भारतीय राजव्यवस्था प्रमुख अनुच्छेद】\n• मूल अधिकार: अनुच्छेद 12–35 (भाग 3) | DPSP: अनुच्छेद 36–51 (भाग 4) | मूल कर्तव्य: 51A (42वां संशोधन)।\n• नदी जल विवाद: अनुच्छेद 262 | अंतर्राज्यीय परिषद: अनुच्छेद 263 | वित्त आयोग: अनुच्छेद 280।"
    )

    // Feature Status Dashboard (Section 32 Transparency)
    val featureStatusDashboard = listOf(
        FeatureStatusEntry("होम डैशबोर्ड व परीक्षा डैशबोर्ड (UPSC/NET/MA/PCS/RRB)", "पूर्ण (Completed)", "दैनिक लक्ष्य, स्ट्रीक, प्रगति रिंग, कमज़ोर विषय व सभी मॉड्यूल शॉर्टकट सक्रिय।"),
        FeatureStatusEntry("आधिकारिक YouTube कक्षाएँ व शिक्षक लाइब्रेरी", "पूर्ण (Completed)", "लाइव RSS/Atom फ़ीड, ध्यान-भंग मुक्त प्लेयर, सशुल्क बैच के लिए स्वतः निःशुल्क विकल्प व टूटा लिंक रिपोर्ट।"),
        FeatureStatusEntry("सुपर AI शिक्षक, 9 मोड व 'विशेषज्ञ की तरह सोचें'", "पूर्ण (Firebase AI Logic)", "ऑनलाइन Firebase AI Logic (App Check सुरक्षित) + ऑफ़लाइन स्थिर संदर्भ फ़ॉलबैक।"),
        FeatureStatusEntry("AI वॉइस शिक्षक (माइक्रोफ़ोन + हिंदी उच्चारण)", "अनुमति आवश्यक", "बोलकर पूछने के लिए RECORD_AUDIO अनुमति व धीमे/सामान्य TTS उच्चारण का समर्थन।"),
        FeatureStatusEntry("उत्तर लेखन मूल्यांकन (UPSC Mains / MA भूगोल)", "पूर्ण (Firebase AI Logic)", "टाइप उत्तर व हस्तलिखित फ़ोटो अपलोड, 8-मानदंड रूब्रिक एवं पारदर्शी अभ्यास अस्वीकरण।"),
        FeatureStatusEntry("PDF विश्वविद्यालय (बिल्ट-इन PdfRenderer रीडर)", "पूर्ण (ऑफ़लाइन समर्थित)", "डिवाइस PDF पढ़ें, ज़ूम, पेज बुकमार्क, एनोटेशन, AI पेज सारांश व NCERT/IGNOU OER लिंक।"),
        FeatureStatusEntry("भूगोल मानचित्र, एटलस व आरेख लैब", "पूर्ण (ऑफ़लाइन समर्थित)", "इंटरैक्टिव भारत/विश्व मानचित्र पिन, स्थान पहचान क्विज़ व 6 सदिश भौगोलिक आरेख।"),
        FeatureStatusEntry("टेस्ट सीरीज़, PYQ बैंक व गलत-उत्तर नोटबुक", "पूर्ण (Completed)", "काउंटडाउन टाइमर, नेगेटिव मार्किंग, PYQ बनाम अभ्यास भेद, बुकमार्क व PDF परिणाम रिपोर्ट।"),
        FeatureStatusEntry("व्यक्तिगत नोटबुक (वॉइस-टू-टेक्स्ट, चित्र, PDF निर्यात)", "पूर्ण (ऑफ़लाइन + क्लाउड)", "Google लॉगिन पर क्लाउड सिंक व ऑफ़लाइन कैश; अतिथि मोड में सत्र-आधारित उपयोग।"),
        FeatureStatusEntry("16-घंटे स्टडी ट्रैकर, कैलेंडर, प्लानर व स्पैस्ड रिवीजन", "पूर्ण (Completed)", "एकाग्र बनाम ब्रेक समय, परीक्षा काउंटडाउन, बैकलॉग रीशेड्यूल व प्रदर्शन चार्ट।"),
        FeatureStatusEntry("फोकस मोड व Do Not Disturb नियंत्रण", "अनुमति आवश्यक", "Android DND नीति व Digital Wellbeing शॉर्टकट; कोई अनधिकृत सिस्टम हैक नहीं।"),
        FeatureStatusEntry("छात्रवृत्ति खोज, अध्ययन समुदाय व एडमिन पैनल", "लॉगिन/क्लाउड", "समुदाय पोस्ट/रिपोर्ट और एडमिन प्रबंधन Google साइन-इन व सख्त Firestore नियमों द्वारा सुरक्षित।")
    )
}
