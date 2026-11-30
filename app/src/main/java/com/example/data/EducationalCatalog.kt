package com.example.data

object EducationalCatalog {

    val studySubjects = listOf(
        "भूगोल (Geography)",
        "इतिहास (History)",
        "राजव्यवस्था (Polity)",
        "अर्थव्यवस्था (Economy)",
        "पर्यावरण (Environment)",
        "करेंट अफेयर्स",
        "रीज़निंग (Reasoning)",
        "सामान्य अध्ययन (GS)"
    )

    val noteFolders = listOf(
        "भूगोल (Geography)",
        "इतिहास (History)",
        "राजव्यवस्था (Polity)",
        "अर्थव्यवस्था (Economy)",
        "पर्यावरण (Environment)",
        "करेंट अफेयर्स",
        "दैनिक डायरी",
        "वीडियो नोट्स",
        "सामान्य अध्ययन"
    )

    val geographySubTopics = listOf(
        "सभी भूगोल विषय",
        "भौतिक भूगोल (Physical)",
        "मानव भूगोल (Human)",
        "भारत का भूगोल (Indian)",
        "विश्व भूगोल (World)",
        "भू-आकृति विज्ञान (Geomorphology)",
        "जलवायु विज्ञान (Climatology)",
        "समुद्र विज्ञान (Oceanography)",
        "पर्यावरण भूगोल (Environmental)",
        "मानचित्रकला (Cartography)",
        "भौगोलिक चिंतन (Thought)",
        "शोध प्रविधि (Research)",
        "MA भूगोल",
        "UGC NET/JRF भूगोल"
    )

    val examCategories = listOf(
        "सभी",
        "UPSC",
        "भूगोल (Geography)",
        "UGC NET/JRF",
        "MA भूगोल",
        "UPPCS / PCS",
        "RRB",
        "करेंट अफेयर्स",
        "सामान्य अध्ययन"
    )

    val officialChannels = listOf(
        OfficialChannel(
            id = "drishti_ias",
            name = "Drishti IAS",
            hindiLabel = "दृष्टि IAS (हिंदी)",
            channelId = "UCzLqOSZPtUKrmSEnlH4LAvw",
            examFocus = "UPSC",
            officialUrl = "https://www.youtube.com/@DrishtiIASvideos",
            isPaidAppPartner = true,
            appDeepLink = "https://play.google.com/store/apps/details?id=com.drishti.academy.app"
        ),
        OfficialChannel(
            id = "khan_sir",
            name = "Khan GS Research Centre",
            hindiLabel = "खान सर (GS व भूगोल)",
            channelId = "UCatL-c6pmnjzEOHSyjn-sHA",
            examFocus = "UPSC",
            officialUrl = "https://www.youtube.com/@khangsresearchcentre1685"
        ),
        OfficialChannel(
            id = "sanskriti_ias",
            name = "Sanskriti IAS",
            hindiLabel = "संस्कृति IAS",
            channelId = "UC58IAk1i-6d5UgHdpamtNnQ",
            examFocus = "UPSC",
            officialUrl = "https://www.youtube.com/@SanskritiIAS"
        ),
        OfficialChannel(
            id = "studyiq_ias",
            name = "StudyIQ IAS",
            hindiLabel = "स्टडी IQ IAS",
            channelId = "UCrC8mOqJQpoB7NuIMKIS6rQ",
            examFocus = "UPSC",
            officialUrl = "https://www.youtube.com/@StudyIQEducationLtd"
        ),
        OfficialChannel(
            id = "vision_ias",
            name = "Vision IAS",
            hindiLabel = "विज़न IAS (मुफ़्त सामग्री)",
            channelId = "UCw4wosjC-DKq95xI5klz92w",
            examFocus = "UPSC",
            officialUrl = "https://www.youtube.com/@VisionIASdelhi"
        ),
        OfficialChannel(
            id = "unacademy_upsc",
            name = "Unacademy UPSC Hindi",
            hindiLabel = "अनअकैडमी UPSC हिंदी",
            channelId = "UCPhY4iS6NNoQwlRLcUYu_tw",
            examFocus = "UPSC",
            officialUrl = "https://www.youtube.com/@UnacademyUPSCHindi"
        ),
        OfficialChannel(
            id = "utkarsh_classes",
            name = "Utkarsh Classes",
            hindiLabel = "उत्कर्ष क्लासेस (करेंट/PCS/RRB)",
            channelId = "UCLuBFWwXk1sF_199_1yL5-A",
            examFocus = "UPPCS / PCS",
            officialUrl = "https://www.youtube.com/@UTKARSHCLASSES13"
        ),
        OfficialChannel(
            id = "ugc_net_geo",
            name = "NTA UGC NET Geography",
            hindiLabel = "UGC NET/JRF भूगोल",
            channelId = "UCCjKInuq6s3x5CkUinHo-0w",
            examFocus = "UGC NET/JRF",
            officialUrl = "https://www.youtube.com/@UnacademyLiveNTAUGCNET"
        )
    )

    val curatedOfficialPlaylists = listOf(
        LectureItem(
            id = "cur_geo_geomorphology",
            videoId = "",
            title = "भू-आकृति विज्ञान (Geomorphology): अपरदन चक्र, प्लेट विवर्तनिकी एवं स्थलरूप",
            teacherOrChannel = "UGC NET/JRF भूगोल हिंदी प्लेलिस्ट",
            examCategory = "UGC NET/JRF",
            subject = "भूगोल (Geography)",
            subTopic = "भू-आकृति विज्ञान (Geomorphology)",
            durationLabel = "विषय प्लेलिस्ट",
            publishedLabel = "निःशुल्क आधिकारिक स्रोत",
            officialWatchUrl = "https://www.youtube.com/results?search_query=Geomorphology+UGC+NET+Geography+Hindi+marathon",
            playlistUrl = "https://www.youtube.com/results?search_query=Geomorphology+UGC+NET+Geography+Hindi"
        ),
        LectureItem(
            id = "cur_geo_climatology",
            videoId = "",
            title = "जलवायु विज्ञान (Climatology): वायुदाब पेटियाँ, जेट स्ट्रीम व कोपेन वर्गीकरण",
            teacherOrChannel = "MA व UGC NET भूगोल हिंदी",
            examCategory = "MA भूगोल",
            subject = "भूगोल (Geography)",
            subTopic = "जलवायु विज्ञान (Climatology)",
            durationLabel = "पूर्ण व्याख्यान श्रृंखला",
            publishedLabel = "निःशुल्क आधिकारिक स्रोत",
            officialWatchUrl = "https://www.youtube.com/results?search_query=Climatology+Geography+Hindi+MA+UGC+NET",
            playlistUrl = "https://www.youtube.com/results?search_query=Climatology+Geography+Hindi+playlist"
        ),
        LectureItem(
            id = "cur_geo_oceanography",
            videoId = "",
            title = "समुद्र विज्ञान (Oceanography): महासागरीय नितल, लवणता, धाराएँ व प्रवाल भित्तियाँ",
            teacherOrChannel = "Drishti IAS / भूगोल विशेष",
            examCategory = "UGC NET/JRF",
            subject = "भूगोल (Geography)",
            subTopic = "समुद्र विज्ञान (Oceanography)",
            durationLabel = "मैराथन प्लेलिस्ट",
            publishedLabel = "निःशुल्क आधिकारिक स्रोत",
            officialWatchUrl = "https://www.youtube.com/results?search_query=Oceanography+Geography+Hindi+UPSC+NET+JRF"
        ),
        LectureItem(
            id = "cur_geo_thought",
            videoId = "",
            title = "भौगोलिक चिंतन का इतिहास (Geographical Thought): हम्बोल्ट, रिटर, रैटज़ेल व मात्रात्मक क्रांति",
            teacherOrChannel = "MA भूगोल एवं NET/JRF",
            examCategory = "MA भूगोल",
            subject = "भूगोल (Geography)",
            subTopic = "भौगोलिक चिंतन (Thought)",
            durationLabel = "अध्यायवार श्रृंखला",
            publishedLabel = "निःशुल्क आधिकारिक स्रोत",
            officialWatchUrl = "https://www.youtube.com/results?search_query=Geographical+Thought+Hindi+UGC+NET+MA+Geography"
        ),
        LectureItem(
            id = "cur_geo_cartography",
            videoId = "",
            title = "मानचित्रकला एवं शोध प्रविधि (Cartography, GIS, Remote Sensing & Research Methodology)",
            teacherOrChannel = "UGC NET Paper 2 भूगोल",
            examCategory = "UGC NET/JRF",
            subject = "भूगोल (Geography)",
            subTopic = "मानचित्रकला (Cartography)",
            durationLabel = "प्रयोगात्मक व सिद्धांत",
            publishedLabel = "निःशुल्क आधिकारिक स्रोत",
            officialWatchUrl = "https://www.youtube.com/results?search_query=Cartography+GIS+Research+Methodology+Geography+Hindi+NET"
        ),
        LectureItem(
            id = "cur_geo_indian",
            videoId = "",
            title = "भारत का भूगोल (Indian Geography): हिमालय, अपवाह तंत्र, मानसून, मृदा एवं खनिज",
            teacherOrChannel = "Khan Sir / Drishti IAS",
            examCategory = "UPSC",
            subject = "भूगोल (Geography)",
            subTopic = "भारत का भूगोल (Indian)",
            durationLabel = "मानचित्र आधारित कक्षा",
            publishedLabel = "निःशुल्क आधिकारिक स्रोत",
            officialWatchUrl = "https://www.youtube.com/results?search_query=Indian+Geography+Hindi+Khan+Sir+Drishti+IAS"
        ),
        LectureItem(
            id = "cur_geo_world_human",
            videoId = "",
            title = "मानव, पर्यावरण एवं विश्व भूगोल: जनसंख्या सिद्धांत, नगरीकरण एवं जैव विविधता",
            teacherOrChannel = "Sanskriti IAS / StudyIQ IAS",
            examCategory = "UPSC",
            subject = "भूगोल (Geography)",
            subTopic = "मानव भूगोल (Human)",
            durationLabel = "UPSC व NET विशेष",
            publishedLabel = "निःशुल्क आधिकारिक स्रोत",
            officialWatchUrl = "https://www.youtube.com/results?search_query=Human+Environmental+World+Geography+Hindi+UPSC+NET"
        ),
        LectureItem(
            id = "cur_upsc_drishti",
            videoId = "",
            title = "Drishti IAS — द हिंदू व दैनिक समाचार विश्लेषण + UPSC हिंदी माध्यम कक्षाएँ",
            teacherOrChannel = "Drishti IAS",
            examCategory = "UPSC",
            subject = "सामान्य अध्ययन (GS)",
            subTopic = "दैनिक विश्लेषण",
            durationLabel = "आधिकारिक चैनल",
            publishedLabel = "निःशुल्क YouTube",
            officialWatchUrl = "https://www.youtube.com/@DrishtiIASvideos/streams",
            playlistUrl = "https://www.youtube.com/@DrishtiIASvideos/playlists"
        ),
        LectureItem(
            id = "cur_drishti_paid_official",
            videoId = "",
            title = "Drishti Learning App — सशुल्क पूर्ण फाउंडेशन व वैकल्पिक भूगोल बैच (आधिकारिक ऐप)",
            teacherOrChannel = "Drishti IAS Official App",
            examCategory = "UPSC",
            subject = "भूगोल (Geography)",
            subTopic = "आधिकारिक सशुल्क बैच",
            durationLabel = "आधिकारिक ऐप लिंक",
            publishedLabel = "सदस्यता आवश्यक (सशुल्क)",
            officialWatchUrl = "https://www.drishtiias.com/hindi",
            requiresOfficialPurchase = true,
            officialPurchaseUrl = "https://play.google.com/store/apps/details?id=com.drishti.academy.app",
            freeAlternativeTitle = "निःशुल्क विकल्प: Drishti IAS आधिकारिक YouTube हिंदी भूगोल व समाचार विश्लेषण",
            freeAlternativeUrl = "https://www.youtube.com/@DrishtiIASvideos/playlists"
        ),
        LectureItem(
            id = "cur_upsc_sanskriti",
            videoId = "",
            title = "Sanskriti IAS — भारतीय राजव्यवस्था, इतिहास एवं UPSC मुख्य परीक्षा उत्तर लेखन",
            teacherOrChannel = "Sanskriti IAS",
            examCategory = "UPSC",
            subject = "राजव्यवस्था (Polity)",
            subTopic = "UPSC प्रीलिम्स व मेन्स",
            durationLabel = "आधिकारिक प्लेलिस्ट",
            publishedLabel = "निःशुल्क YouTube",
            officialWatchUrl = "https://www.youtube.com/@SanskritiIAS/playlists"
        ),
        LectureItem(
            id = "cur_upsc_vision",
            videoId = "",
            title = "Vision IAS — PT 365 एवं करंट अफेयर्स हिंदी सार्वजनिक कक्षाएँ",
            teacherOrChannel = "Vision IAS",
            examCategory = "UPSC",
            subject = "करेंट अफेयर्स",
            subTopic = "PT 365 व संपादकीय",
            durationLabel = "सार्वजनिक निःशुल्क",
            publishedLabel = "Vision IAS आधिकारिक",
            officialWatchUrl = "https://www.youtube.com/@VisionIASdelhi/playlists"
        ),
        LectureItem(
            id = "cur_uppcs_utkarsh",
            videoId = "",
            title = "Utkarsh Classes — दैनिक फूल पत्ती वाली क्लास करेंट अफेयर्स एवं UPPCS विशेष",
            teacherOrChannel = "Utkarsh Classes",
            examCategory = "UPPCS / PCS",
            subject = "करेंट अफेयर्स",
            subTopic = "UPPCS व राज्य PCS",
            durationLabel = "दैनिक लाइव श्रृंखला",
            publishedLabel = "आधिकारिक YouTube",
            officialWatchUrl = "https://www.youtube.com/@UTKARSHCLASSES13/streams"
        ),
        LectureItem(
            id = "cur_rrb_gs_reasoning",
            videoId = "",
            title = "RRB / ALP / राज्य परीक्षा — सामान्य विज्ञान, रीज़निंग एवं सामान्य अध्ययन पूर्ण बैच",
            teacherOrChannel = "Khan GS / Utkarsh Classes",
            examCategory = "RRB",
            subject = "रीज़निंग (Reasoning)",
            subTopic = "RRB एवं ALP",
            durationLabel = "निःशुल्क अभ्यास श्रृंखला",
            publishedLabel = "आधिकारिक प्लेलिस्ट",
            officialWatchUrl = "https://www.youtube.com/results?search_query=RRB+ALP+General+Science+Reasoning+Hindi+Utkarsh+Khan+Sir"
        )
    )

    val currentAffairsCategories = listOf(
        "सभी",
        "Utkarsh करेंट",
        "UPSC / UPPCS",
        "द हिंदू विश्लेषण",
        "संपादकीय विश्लेषण",
        "राष्ट्रीय",
        "अंतर्राष्ट्रीय",
        "सरकारी योजनाएं",
        "अर्थव्यवस्था",
        "विज्ञान व तकनीक",
        "पर्यावरण",
        "प्रमुख नियुक्तियाँ"
    )

    val currentAffairsCompilations = listOf("दैनिक", "साप्ताहिक", "मासिक")

    val currentAffairsList = listOf(
        CurrentAffairsItem(
            id = "ca_1",
            title = "हिमालयी पारिस्थितिकी संरक्षण एवं भूस्खलन पूर्व-चेतावनी प्रणाली (NDMA व GSI पहल)",
            summary = "उत्तराखंड, हिमाचल व सिक्किम के संवेदनशील क्षेत्रों में रियल-टाइम भूस्खलन निगरानी सेंसर व GIS मानचित्रण का विस्तार।",
            details = "भारतीय भूवैज्ञानिक सर्वेक्षण (GSI) और राष्ट्रीय आपदा प्रबंधन प्राधिकरण (NDMA) ने हिमालयी राज्यों में भूस्खलन संवेदनशीलता मानचित्रण (Landslide Susceptibility Mapping) को सुदृढ़ किया है। यह विषय भूगोल (पर्यावरण भूगोल व आपदा प्रबंधन) तथा UPSC GS-3 के लिए अत्यंत महत्वपूर्ण है।",
            keyPoints = listOf(
                "GSI द्वारा राष्ट्रीय भूस्खलन पूर्वानुमान केंद्र (NLFC) की स्थापना कोलकाता में की गई है।",
                "रिमोट सेंसिंग और GIS के माध्यम से ढाल प्रवणता व वर्षा सीमा का विश्लेषण किया जाता है।",
                "हिमालयी क्षेत्र नव-विवर्तनिक (Neo-tectonic) रूप से सक्रिय होने के कारण अत्यधिक संवेदनशील है।"
            ),
            category = "पर्यावरण",
            compilation = "दैनिक",
            sourceName = "PIB / Drishti IAS विश्लेषण",
            sourceUrl = "https://www.drishtiias.com/hindi/current-affairs-news-analysis-editorials",
            dateLabel = "आज का संकलन",
            examTags = listOf("UPSC GS-3", "NET/JRF भूगोल", "UPPCS")
        ),
        CurrentAffairsItem(
            id = "ca_2",
            title = "द हिंदू संपादकीय विश्लेषण: भारतीय मानसून पर एल-नीनो, ला-नीना व हिंद महासागर द्विध्रुव (IOD) का प्रभाव",
            summary = "जलवायु परिवर्तन के दौर में दक्षिण-पश्चिम मानसून के बदलते स्थानिक वितरण और कृषि उत्पादकता पर विस्तृत विश्लेषण।",
            details = "द हिंदू के प्रमुख संपादकीय में चर्चा की गई है कि कैसे हिंद महासागर का तीव्र तापन (Indian Ocean Warming) और धनात्मक IOD भारतीय मानसून की अनियमितता को प्रभावित कर रहा है। मध्य भारत में अत्यधिक वर्षा की घटनाएँ बढ़ी हैं जबकि गंगा के मैदानी क्षेत्रों में वर्षा के दिनों की संख्या में परिवर्तन देखा गया है।",
            keyPoints = listOf(
                "सकारात्मक IOD (Positive Indian Ocean Dipole) प्रायः भारतीय मानसून को मज़बूत करता है।",
                "IMD द्वारा दीर्घावधि औसत (LPA) 1971–2020 के आधार पर गणना की जाती है।",
                "जेट स्ट्रीम और मैडेन-जूलियन ऑसिलेशन (MJO) मानसून की सक्रियता में निर्णायक हैं।"
            ),
            category = "द हिंदू विश्लेषण",
            compilation = "दैनिक",
            sourceName = "द हिंदू हिंदी सार",
            sourceUrl = "https://www.youtube.com/@DrishtiIASvideos",
            dateLabel = "आज का संपादकीय",
            examTags = listOf("UPSC", "MA भूगोल", "NET/JRF")
        ),
        CurrentAffairsItem(
            id = "ca_3",
            title = "उत्कर्ष करेंट अफेयर्स विशेष: भारत के प्रमुख अंतरिक्ष मिशन — गगनयान, चंद्रयान-4 एवं NISAR उपग्रह",
            summary = "ISRO एवं NASA के संयुक्त रडार उपग्रह NISAR से पृथ्वी की सतह, हिमनदों और भूकंपीय विरूपण का सटीक अध्ययन।",
            details = "NISAR (NASA-ISRO Synthetic Aperture Radar) विश्व का पहला दोहरी आवृत्ति (L-बैंड व S-बैंड) वाला रडार इमेजिंग उपग्रह है। यह प्रत्येक 12 दिनों में संपूर्ण पृथ्वी की भूमि और हिम सतह का मानचित्रण करेगा, जो भूगोल और आपदा प्रबंधन के लिए ऐतिहासिक डेटा प्रदान करेगा।",
            keyPoints = listOf(
                "NISAR में NASA का L-बैंड और ISRO का S-बैंड रडार प्रयुक्त है।",
                "यह कृषि बायोमास, भूजल स्तर, हिमनद पिघलने व टेक्टोनिक हलचल को मापेगा।",
                "सतीश धवन अंतरिक्ष केंद्र, श्रीहरिकोटा से GSLV Mk-II द्वारा प्रक्षेपण।"
            ),
            category = "Utkarsh करेंट",
            compilation = "दैनिक",
            sourceName = "Utkarsh Classes आधिकारिक संदर्भ",
            sourceUrl = "https://www.youtube.com/@UTKARSHCLASSES13",
            dateLabel = "आज का विशेष",
            examTags = listOf("RRB", "UPPCS", "UPSC")
        ),
        CurrentAffairsItem(
            id = "ca_4",
            title = "सरकारी योजनाएँ: पीएम सूर्य घर मुफ्त बिजली योजना व राष्ट्रीय हरित हाइड्रोजन मिशन",
            summary = "नवीकरणीय ऊर्जा लक्ष्य 500 GW (2030) की दिशा में भारत की प्रमुख ऊर्जा संक्रमण योजनाओं का परीक्षा-उपयोगी सार।",
            details = "भारत ने वर्ष 2030 तक 500 गीगावाट गैर-जीवाश्म ऊर्जा क्षमता तथा वर्ष 2070 तक नेट-ज़ीरो उत्सर्जन का लक्ष्य निर्धारित किया है। पीएम सूर्य घर योजना के तहत 1 करोड़ परिवारों को रूफटॉप सोलर सब्सिडी प्रदान की जा रही है।",
            keyPoints = listOf(
                "राष्ट्रीय हरित हाइड्रोजन मिशन का लक्ष्य प्रति वर्ष कम से कम 5 MMT हरित हाइड्रोजन उत्पादन है।",
                "अंतर्राष्ट्रीय सौर गठबंधन (ISA) का मुख्यालय गुरुग्राम (हरियाणा) में स्थित है।",
                "UPPCS व UPSC प्रीलिम्स में योजनाओं के मंत्रालय व लक्ष्य वर्ष सीधे पूछे जाते हैं।"
            ),
            category = "सरकारी योजनाएं",
            compilation = "साप्ताहिक",
            sourceName = "PIB / सरकारी पोर्टल",
            sourceUrl = "https://pib.gov.in",
            dateLabel = "साप्ताहिक संकलन",
            examTags = listOf("UPSC", "UPPCS", "राज्य PCS")
        ),
        CurrentAffairsItem(
            id = "ca_5",
            title = "संपादकीय विश्लेषण: भारत में नगरीकरण, हीट आइलैंड प्रभाव (UHI) एवं सतत शहरी नियोजन",
            summary = "बढ़ते महानगरों में ऊष्मा द्वीप प्रभाव, भूजल संकट और स्पंज सिटी मॉडल की आवश्यकता।",
            details = "नगरीय भूगोल और UPSC GS-1 के दृष्टिकोण से नगरीय ऊष्मा द्वीप (Urban Heat Island) एक प्रमुख समकालीन चुनौती है। कंक्रीट संरचनाओं, हरित आवरण की कमी और वाहन उत्सर्जन के कारण शहरों का तापमान आसपास के ग्रामीण क्षेत्रों से 3–5°C अधिक रहता है।",
            keyPoints = listOf(
                "स्पंज सिटी मॉडल वर्षा जल संचयन, आर्द्रभूमि पुनरुद्धार व पारगम्य सड़कों पर केंद्रित है।",
                "AMRUT 2.0 और स्मार्ट सिटी मिशन शहरी जल सुरक्षा से जुड़े प्रमुख कार्यक्रम हैं।",
                "मास्टर प्लान में ब्लू-ग्रीन इन्फ्रास्ट्रक्चर को शामिल करना आवश्यक है।"
            ),
            category = "संपादकीय विश्लेषण",
            compilation = "साप्ताहिक",
            sourceName = "संपादकीय सार (हिंदी)",
            sourceUrl = "https://www.drishtiias.com/hindi",
            dateLabel = "साप्ताहिक संपादकीय",
            examTags = listOf("UPSC Mains", "MA भूगोल", "NET/JRF")
        ),
        CurrentAffairsItem(
            id = "ca_6",
            title = "अर्थव्यवस्था व प्रमुख नियुक्तियाँ: RBI मौद्रिक नीति, GDP वृद्धि अनुमान एवं संवैधानिक संस्थान",
            summary = "रेपो दर, मुद्रास्फीति लक्ष्य (4% ± 2%) तथा राष्ट्रीय-अंतर्राष्ट्रीय प्रमुख नियुक्तियों का मासिक सार।",
            details = "भारतीय रिज़र्व बैंक की मौद्रिक नीति समिति (MPC) में कुल 6 सदस्य होते हैं (3 RBI से व 3 केंद्र सरकार द्वारा नामित)। उपभोक्ता मूल्य सूचकांक (CPI) आधारित मुद्रास्फीति को 2% से 6% के दायरे में रखना इसका प्रमुख दायित्व है।",
            keyPoints = listOf(
                "MPC की अध्यक्षता RBI गवर्नर करते हैं और वर्ष में कम से कम 4 बैठकें अनिवार्य हैं।",
                "16वें वित्त आयोग के अध्यक्ष डॉ. अरविंद पनगढ़िया हैं।",
                "नियमित रिवीजन के लिए मासिक करेंट अफेयर्स नोट्स में प्रमुख सूचकांक संकलित करें।"
            ),
            category = "अर्थव्यवस्था",
            compilation = "मासिक",
            sourceName = "मासिक आर्थिक सार",
            sourceUrl = "https://www.rbi.org.in",
            dateLabel = "मासिक संकलन",
            examTags = listOf("UPSC", "UPPCS", "RRB")
        ),
        CurrentAffairsItem(
            id = "ca_7",
            title = "अंतर्राष्ट्रीय व राष्ट्रीय समाचार: BRICS विस्तार, हिंद-प्रशांत भू-राजनीति व उत्तर प्रदेश विशेष",
            summary = "वैश्विक दक्षिण (Global South) में भारत की भूमिका और उत्तर प्रदेश के एक्सप्रेसवे व औद्योगिक कॉरिडोर।",
            details = "BRICS समूह के विस्तार से वैश्विक भू-राजनीति एवं बहुध्रुवीय विश्व व्यवस्था में नए समीकरण बने हैं। वहीं UPPCS परीक्षा हेतु उत्तर प्रदेश के डिफेंस कॉरिडोर (आगरा, अलीगढ़, चित्रकूट, झाँसी, कानपुर, लखनऊ) और प्रमुख रामसर स्थल अत्यंत महत्वपूर्ण हैं।",
            keyPoints = listOf(
                "उत्तर प्रदेश में 10 रामसर आर्द्रभूमि स्थल हैं (जैसे हैदरपुर, बखिरा, नवाबगंज, सूर सरोवर)।",
                "भारत हिंद महासागर क्षेत्र में SAGAR दृष्टिकोण के तहत समुद्री सहयोग बढ़ा रहा है।",
                "भू-राजनीति (Geopolitics) में मैकिंडर का हार्टलैंड व स्पाइकमैन का रिमलैंड सिद्धांत स्मरण रखें।"
            ),
            category = "UPSC / UPPCS",
            compilation = "मासिक",
            sourceName = "UPSC व UPPCS मासिक सार",
            sourceUrl = "https://www.sanskritiias.com/hindi",
            dateLabel = "मासिक संकलन",
            examTags = listOf("UPPCS", "UPSC", "NET/JRF भूगोल")
        )
    )

    val testCategories = listOf(
        "सभी",
        "केवल PYQ",
        "दैनिक टेस्ट",
        "UGC NET/JRF भूगोल",
        "UGC NET/JRF पेपर-1",
        "MA भूगोल",
        "UPSC Prelims",
        "UPSC CSAT / गणित व रीज़निंग",
        "UPPCS / PCS",
        "RRB व सामान्य अध्ययन",
        "साप्ताहिक / मासिक"
    )

    val mockTests = listOf(
        MockTest(
            id = "net_jrf_geo_1",
            title = "UGC NET/JRF भूगोल — भू-आकृति, जलवायु एवं भौगोलिक चिंतन",
            subtitle = "NTA NET/JRF पेपर-2 एवं MA भूगोल स्तरीय महत्वपूर्ण MCQ",
            category = "UGC NET/JRF भूगोल",
            subject = "भूगोल (Geography)",
            durationMinutes = 15,
            defaultNegativeMarking = 0.0,
            questions = listOf(
                McqQuestion(
                    id = "ng1",
                    question = "विलियम मॉरिस डेविस के 'भौगोलिक अपरदन चक्र' (1899) के अनुसार, स्थलरूप किसका प्रतिफल होते हैं?",
                    options = listOf(
                        "संरचना, प्रक्रम और अवस्था (Structure, Process and Stage)",
                        "केवल विवर्तनिक उत्थान और जलवायु",
                        "चट्टान का घनत्व और समुद्री धाराएँ",
                        "अक्षांश, देशांतर और ऊँचाई"
                    ),
                    correctIndex = 0,
                    explanation = "डब्ल्यू. एम. डेविस ने प्रतिपादित किया कि 'स्थलरूप संरचना, प्रक्रम तथा अवस्था का प्रतिफल होता है' (Landscape is a function of structure, process and stage)। इन तीनों को 'डेविस का त्रिकुट' (Trio of Davis) कहा जाता है।",
                    topic = "भू-आकृति विज्ञान (Geomorphology)"
                ),
                McqQuestion(
                    id = "ng2",
                    question = "'वर्तमान भूत की कुंजी है' (The present is the key to the past) — यह एकरूपतावाद का सिद्धांत किसने दिया?",
                    options = listOf(
                        "अल्फ्रेड वेगनर",
                        "जेम्स हटन (James Hutton)",
                        "वाल्थर पेंक",
                        "एल. सी. किंग"
                    ),
                    correctIndex = 1,
                    explanation = "स्कॉटिश भूवैज्ञानिक जेम्स हटन ने 1785 में एकरूपतावाद (Uniformitarianism) की संकल्पना प्रस्तुत की, जिसका अर्थ है कि जो भूगर्भिक प्रक्रम आज कार्यरत हैं वे अतीत में भी सक्रिय थे।",
                    topic = "भू-आकृति विज्ञान (Geomorphology)"
                ),
                McqQuestion(
                    id = "ng3",
                    question = "कोपेन के जलवायु वर्गीकरण के अनुसार, गंगा के मैदानी क्षेत्र की अधिकांश जलवायु को किस संकेत से दर्शाया जाता है?",
                    options = listOf("Amw", "BWhw", "Cwg", "ET"),
                    correctIndex = 2,
                    explanation = "कोपेन ने उत्तरी भारत के गंगा के मैदान (शुष्क शीत ऋतु वाली मानसूनी जलवायु) के लिए 'Cwg' संकेत का प्रयोग किया है। 'Amw' पश्चिमी तट के लिए तथा 'BWhw' थार मरुस्थल के लिए है।",
                    topic = "जलवायु विज्ञान (Climatology)"
                ),
                McqQuestion(
                    id = "ng4",
                    question = "'कॉसमॉस' (Cosmos) किस प्रसिद्ध जर्मन भूगोलवेत्ता की अमर कृति है?",
                    options = listOf(
                        "कार्ल रिटर",
                        "अलेक्जेंडर वॉन हम्बोल्ट",
                        "फ्रेडरिक रैटज़ेल",
                        "अल्फ्रेड हेटनर"
                    ),
                    correctIndex = 1,
                    explanation = "अलेक्जेंडर वॉन हम्बोल्ट को आधुनिक भूगोल का संस्थापक माना जाता है। उन्होंने 'कॉसमॉस' (5 खंडों में) की रचना की, जबकि कार्ल रिटर की प्रसिद्ध कृति 'अर्डकुंडे' (Erdkunde) है।",
                    topic = "भौगोलिक चिंतन (Thought)"
                ),
                McqQuestion(
                    id = "ng5",
                    question = "महासागरीय लवणता (Salinity) के वितरण के संदर्भ में निम्नलिखित में से कौन-सा जल निकाय सर्वाधिक लवणता रखता है?",
                    options = listOf(
                        "मृत सागर (Dead Sea)",
                        "ग्रेट सॉल्ट लेक",
                        "वान झील (तुर्की)",
                        "लाल सागर"
                    ),
                    correctIndex = 2,
                    explanation = "तुर्की की वान झील (Lake Van) की लवणता लगभग 330‰ (प्रति हजार) है, जो मृत सागर (238‰) और ग्रेट सॉल्ट लेक (220‰) से अधिक है।",
                    topic = "समुद्र विज्ञान (Oceanography)"
                ),
                McqQuestion(
                    id = "ng6",
                    question = "क्रिस्टालर के केंद्रीय स्थल सिद्धांत (Central Place Theory) में 'परिवहन सिद्धांत' (Transport Principle) का K-मान कितना होता है?",
                    options = listOf("K = 3", "K = 4", "K = 7", "K = 9"),
                    correctIndex = 1,
                    explanation = "वाल्टर क्रिस्टालर (1933) ने तीन पदानुक्रम दिए: बाज़ार सिद्धांत (K = 3), परिवहन सिद्धांत (K = 4), और प्रशासनिक सिद्धांत (K = 7)।",
                    topic = "मानव भूगोल (Human)"
                ),
                McqQuestion(
                    id = "ng7",
                    question = "यदि किसी मानचित्र का निरूपक भिन्न (R.F.) 1 : 50,000 है, तो मानचित्र पर 2 सेमी की दूरी धरातल पर कितनी दूरी दर्शाएगी?",
                    options = listOf("500 मीटर", "1 किलोमीटर", "2 किलोमीटर", "5 किलोमीटर"),
                    correctIndex = 1,
                    explanation = "1 : 50,000 का अर्थ है 1 सेमी = 50,000 सेमी = 500 मीटर। अतः 2 सेमी = 1,00,000 सेमी = 1 किलोमीटर।",
                    topic = "मानचित्रकला (Cartography)"
                ),
                McqQuestion(
                    id = "ng8",
                    question = "शोध प्रविधि (Research Methodology) में 'शून्य परिकल्पना' (Null Hypothesis - H₀) का सही अर्थ क्या है?",
                    options = listOf(
                        "दो चरों के बीच कोई सार्थक अंतर या संबंध नहीं है",
                        "शोध का परिणाम सदैव शून्य होता है",
                        "दो चरों के बीच धनात्मक सहसंबंध निश्चित है",
                        "न्यादर्श का आकार शून्य रखा जाता है"
                    ),
                    correctIndex = 0,
                    explanation = "शून्य परिकल्पना (H₀) यह मानती है कि अध्ययन किए जा रहे दो चरों या समूहों के बीच कोई सांख्यिकीय रूप से सार्थक अंतर नहीं है।",
                    topic = "शोध प्रविधि (Research)"
                )
            )
        ),
        MockTest(
            id = "upsc_prelims_daily_1",
            title = "UPSC Prelims दैनिक GS एवं भारत का भूगोल मॉक टेस्ट",
            subtitle = "संघ लोक सेवा आयोग प्रारंभिक परीक्षा पैटर्न (ऋणात्मक अंकन सहित)",
            category = "UPSC Prelims",
            subject = "सामान्य अध्ययन (GS)",
            durationMinutes = 12,
            defaultNegativeMarking = 0.33,
            questions = listOf(
                McqQuestion(
                    id = "up1",
                    question = "निम्नलिखित में से कौन-सी नदियाँ भ्रंश घाटी (Rift Valley) से होकर प्रवाहित होती हैं?",
                    options = listOf(
                        "नर्मदा, तापी और दामोदर",
                        "गोदावरी, कृष्णा और कावेरी",
                        "गंगा, यमुना और घाघरा",
                        "महानदी, ब्राह्मणी और वैतरणी"
                    ),
                    correctIndex = 0,
                    explanation = "भारत में नर्मदा, तापी (पश्चिम वाहिनी) तथा दामोदर (पूर्व वाहिनी) नदियाँ भ्रंश घाटी से होकर प्रवाहित होती हैं।",
                    topic = "भारत का भूगोल (Indian)"
                ),
                McqQuestion(
                    id = "up2",
                    question = "भारतीय संविधान के किस अनुच्छेद के अंतर्गत 'अंतर्राज्यीय नदी जल विवादों' के न्यायनिर्णयन का प्रावधान है?",
                    options = listOf("अनुच्छेद 262", "अनुच्छेद 263", "अनुच्छेद 280", "अनुच्छेद 312"),
                    correctIndex = 0,
                    explanation = "अनुच्छेद 262 संसद को अंतर्राज्यीय नदियों या नदी घाटियों के जल के प्रयोग, वितरण या नियंत्रण से संबंधित किसी विवाद के न्यायनिर्णयन हेतु विधि बनाने की शक्ति देता है। अनुच्छेद 263 अंतर्राज्यीय परिषद से संबंधित है।",
                    topic = "राजव्यवस्था (Polity)"
                ),
                McqQuestion(
                    id = "up3",
                    question = "पश्चिमी घाट को भारत के प्रमुख जैव-विविधता हॉटस्पॉट में गिना जाता है। इसकी सबसे ऊँची चोटी कौन-सी है?",
                    options = listOf("दोदाबेट्टा", "अनाईमुडी", "महेंद्रगिरि", "कलसुबाई"),
                    correctIndex = 1,
                    explanation = "अनाईमुडी (2,695 मीटर, केरल की अन्नामलाई पहाड़ियों में स्थित) पश्चिमी घाट तथा संपूर्ण प्रायद्वीपीय भारत की सबसे ऊँची चोटी है।",
                    topic = "भारत का भूगोल (Indian)"
                ),
                McqQuestion(
                    id = "up4",
                    question = "पर्यावरण संरक्षण के संदर्भ में 'मॉन्ट्रियल प्रोटोकॉल (1987)' मुख्य रूप से किससे संबंधित है?",
                    options = listOf(
                        "ग्रीनहाउस गैसों की कटौती",
                        "ओज़ोन परत को क्षीण करने वाले पदार्थों पर नियंत्रण",
                        "आर्द्रभूमियों का संरक्षण",
                        "संकटग्रस्त प्रजातियों का अंतर्राष्ट्रीय व्यापार"
                    ),
                    correctIndex = 1,
                    explanation = "मॉन्ट्रियल प्रोटोकॉल ओज़ोन परत को नुकसान पहुँचाने वाले पदार्थों (जैसे CFC, HCFC) के उत्पादन व उपयोग को चरणबद्ध तरीके से समाप्त करने से संबंधित है।",
                    topic = "पर्यावरण (Environment)"
                ),
                McqQuestion(
                    id = "up5",
                    question = "1929 के भारतीय राष्ट्रीय कांग्रेस के लाहौर अधिवेशन की अध्यक्षता किसने की थी, जिसमें 'पूर्ण स्वराज' का प्रस्ताव पारित हुआ?",
                    options = listOf(
                        "महात्मा गांधी",
                        "सरदार वल्लभभाई पटेल",
                        "पंडित जवाहरलाल नेहरू",
                        "सुभाष चंद्र बोस"
                    ),
                    correctIndex = 2,
                    explanation = "दिसंबर 1929 के लाहौर अधिवेशन की अध्यक्षता पंडित जवाहरलाल नेहरू ने की थी और रावी नदी के तट पर तिरंगा फहराकर 'पूर्ण स्वराज' का संकल्प लिया गया।",
                    topic = "इतिहास (History)"
                ),
                McqQuestion(
                    id = "up6",
                    question = "भारत में 'काली मृदा' (रेगुर मृदा) के संदर्भ में कौन-सा कथन सही है?",
                    options = listOf(
                        "इसमें जल धारण क्षमता बहुत कम होती है",
                        "यह दक्कन के बेसाल्ट लावा के अपक्षय से बनी है और कपास हेतु उत्तम है",
                        "यह केवल हिमालयी क्षेत्रों में पाई जाती है",
                        "इसमें नाइट्रोजन व ह्यूमस की अत्यधिक प्रचुरता होती है"
                    ),
                    correctIndex = 1,
                    explanation = "काली मृदा को रेगुर या स्वतः जुताई वाली मृदा भी कहते हैं। इसका निर्माण दक्कन ट्रैप की बेसाल्ट चट्टानों के अपक्षय से हुआ है और इसमें उच्च जल-धारण क्षमता होती है।",
                    topic = "भारत का भूगोल (Indian)"
                )
            )
        ),
        MockTest(
            id = "daily_current_gs_1",
            title = "दैनिक टेस्ट — करेंट अफेयर्स + UPPCS + सामान्य अध्ययन",
            subtitle = "त्वरित 10 मिनट दैनिक अभ्यास और सटीकता जांच",
            category = "दैनिक टेस्ट",
            subject = "करेंट अफेयर्स",
            durationMinutes = 10,
            defaultNegativeMarking = 0.25,
            questions = listOf(
                McqQuestion(
                    id = "dc1",
                    question = "NISAR उपग्रह किन दो अंतरिक्ष एजेंसियों का संयुक्त पृथ्वी अवलोकन मिशन है?",
                    options = listOf("ISRO और ESA", "ISRO और NASA", "ISRO और JAXA", "NASA और CNSA"),
                    correctIndex = 1,
                    explanation = "NISAR (NASA-ISRO Synthetic Aperture Radar) अमेरिका की NASA और भारत की ISRO का संयुक्त मिशन है जो दोहरी आवृत्ति रडार से पृथ्वी की निगरानी करेगा।",
                    topic = "विज्ञान व तकनीक"
                ),
                McqQuestion(
                    id = "dc2",
                    question = "उत्तर प्रदेश का एकमात्र राष्ट्रीय उद्यान 'दुधवा राष्ट्रीय उद्यान' किस जिले में स्थित है?",
                    options = listOf("पीलीभीत", "लखीमपुर खीरी", "बहराइच", "सोनभद्र"),
                    correctIndex = 1,
                    explanation = "दुधवा राष्ट्रीय उद्यान उत्तर प्रदेश के लखीमपुर खीरी जिले में नेपाल सीमा के निकट स्थित है और बारहसिंघा व बाघ संरक्षण के लिए प्रसिद्ध है।",
                    topic = "UPPCS विशेष"
                ),
                McqQuestion(
                    id = "dc3",
                    question = "अंतर्राष्ट्रीय सौर गठबंधन (ISA) का मुख्यालय भारत के किस शहर में स्थित है?",
                    options = listOf("नई दिल्ली", "गुरुग्राम", "पुणे", "बेंगलुरु"),
                    correctIndex = 1,
                    explanation = "अंतर्राष्ट्रीय सौर गठबंधन (ISA) का मुख्यालय गुरुग्राम, हरियाणा में स्थित है। इसकी शुरुआत भारत व फ्रांस ने COP21 (2015) में की थी।",
                    topic = "पर्यावरण (Environment)"
                ),
                McqQuestion(
                    id = "dc4",
                    question = "भारत के 16वें वित्त आयोग के अध्यक्ष कौन हैं?",
                    options = listOf("एन. के. सिंह", "डॉ. अरविंद पनगढ़िया", "वाई. वी. रेड्डी", "रघुराम राजन"),
                    correctIndex = 1,
                    explanation = "केंद्र सरकार ने नीति आयोग के पूर्व उपाध्यक्ष डॉ. अरविंद पनगढ़िया को 16वें वित्त आयोग का अध्यक्ष नियुक्त किया है।",
                    topic = "अर्थव्यवस्था (Economy)"
                ),
                McqQuestion(
                    id = "dc5",
                    question = "प्रवाल भित्तियों (Coral Reefs) के विकास के लिए आदर्श समुद्री तापमान कितना माना जाता है?",
                    options = listOf("5°C से 10°C", "20°C से 25°C", "35°C से 40°C", "0°C से 4°C"),
                    correctIndex = 1,
                    explanation = "प्रवाल उष्णकटिबंधीय स्वच्छ उथले सागरों में 20°C–25°C तापमान तथा 27‰–30‰ लवणता में सर्वाधिक विकसित होते हैं।",
                    topic = "समुद्र विज्ञान (Oceanography)"
                )
            )
        ),
        MockTest(
            id = "ma_geo_practice_1",
            title = "MA भूगोल विशेष — आर्थिक, नगरीय एवं पर्यावरण भूगोल",
            subtitle = "स्नातकोत्तर भूगोल व NET पेपर-2 सिद्धांत अभ्यास",
            category = "MA भूगोल",
            subject = "भूगोल (Geography)",
            durationMinutes = 12,
            defaultNegativeMarking = 0.0,
            questions = listOf(
                McqQuestion(
                    id = "ma1",
                    question = "अल्फ्रेड वेबर का 'न्यूनतम लागत सिद्धांत' (1909) किस क्षेत्र से संबंधित है?",
                    options = listOf(
                        "कृषि अवस्थिति",
                        "औद्योगिक अवस्थिति (Industrial Location)",
                        "जनसंख्या संक्रमण",
                        "नगरीय भूमि उपयोग"
                    ),
                    correctIndex = 1,
                    explanation = "अल्फ्रेड वेबर ने 1909 में औद्योगिक अवस्थिति का न्यूनतम परिवहन व श्रम लागत सिद्धांत (आइसोडापेन संकल्पना सहित) प्रतिपादित किया।",
                    topic = "मानव भूगोल (Human)"
                ),
                McqQuestion(
                    id = "ma2",
                    question = "वॉन थ्यूनेन के कृषि अवस्थिति मॉडल (1826) में नगर के सबसे निकट प्रथम पेटी में किसकी कृषि होती है?",
                    options = listOf(
                        "पशुपालन",
                        "अनाज की विस्तृत खेती",
                        "साग-सब्जी एवं दुग्ध उत्पादन (बाज़ार बागवानी)",
                        "ईंधन लकड़ी के वन"
                    ),
                    correctIndex = 2,
                    explanation = "वॉन थ्यूनेन के अनुसार प्रथम संकेंद्रित पेटी में शीघ्र नष्ट होने वाली वस्तुएँ जैसे ताज़ी सब्ज़ियाँ और दूध उत्पादित होते हैं।",
                    topic = "मानव भूगोल (Human)"
                ),
                McqQuestion(
                    id = "ma3",
                    question = "नगरीय संरचना का 'संकेंद्रित वलय सिद्धांत' (Concentric Zone Model) किसने प्रस्तुत किया था?",
                    options = listOf("अर्नेस्ट बर्गस", "होमर होयट", "हैरिस व उलमैन", "मार्क जेफरसन"),
                    correctIndex = 0,
                    explanation = "अर्नेस्ट बर्गस (1925) ने शिकागो नगर के अध्ययन के आधार पर संकेंद्रित वलय सिद्धांत दिया। होयट ने खंड सिद्धांत (Sector) व हैरिस-उलमैन ने बहुनाभिक सिद्धांत दिया।",
                    topic = "मानव भूगोल (Human)"
                ),
                McqQuestion(
                    id = "ma4",
                    question = "पृथ्वी के वायुमंडल में 'क्षोभसीमा' (Tropopause) की ऊँचाई सर्वाधिक कहाँ होती है?",
                    options = listOf("ध्रुवों पर", "विषुवत रेखा (भूमध्य रेखा) पर", "45° अक्षांश पर", "सभी जगह समान"),
                    correctIndex = 1,
                    explanation = "भूमध्य रेखा पर तीव्र संवहनीय धाराओं के कारण क्षोभमंडल की ऊँचाई लगभग 16–18 किमी होती है, जबकि ध्रुवों पर यह लगभग 8 किमी रहती है।",
                    topic = "जलवायु विज्ञान (Climatology)"
                )
            )
        ),
        MockTest(
            id = "rrb_gs_reasoning_1",
            title = "RRB / ALP — सामान्य विज्ञान, रीज़निंग एवं सामान्य ज्ञान टेस्ट",
            subtitle = "रेलवे व एकदिवसीय प्रतियोगी परीक्षा अभ्यास (1/3 ऋणात्मक अंकन)",
            category = "RRB व सामान्य अध्ययन",
            subject = "रीज़निंग (Reasoning)",
            durationMinutes = 10,
            defaultNegativeMarking = 0.33,
            questions = listOf(
                McqQuestion(
                    id = "rb1",
                    question = "श्रेणी को पूरा कीजिए: 3, 7, 15, 31, 63, ?",
                    options = listOf("125", "127", "126", "129"),
                    correctIndex = 1,
                    explanation = "प्रत्येक संख्या पिछली संख्या के दोगुने से 1 अधिक है: (3×2)+1=7, (7×2)+1=15, ..., (63×2)+1 = 127।",
                    topic = "रीज़निंग (Reasoning)"
                ),
                McqQuestion(
                    id = "rb2",
                    question = "विद्युत प्रतिरोध (Electrical Resistance) का SI मात्रक क्या है?",
                    options = listOf("वोल्ट", "एम्पियर", "ओम (Ohm)", "वाट"),
                    correctIndex = 2,
                    explanation = "विद्युत प्रतिरोध का SI मात्रक ओम (Ω) है। ओम के नियम के अनुसार V = I × R होता है।",
                    topic = "सामान्य विज्ञान"
                ),
                McqQuestion(
                    id = "rb3",
                    question = "मानव शरीर में रक्त के थक्के जमने (Blood Clotting) के लिए कौन-सा विटामिन आवश्यक है?",
                    options = listOf("विटामिन A", "विटामिन C", "विटामिन D", "विटामिन K"),
                    correctIndex = 3,
                    explanation = "विटामिन K (फाइलोक्विनोन) यकृत में प्रोथ्रॉम्बिन के निर्माण में सहायता कर रक्त का थक्का जमाने में महत्वपूर्ण भूमिका निभाता है।",
                    topic = "सामान्य विज्ञान"
                ),
                McqQuestion(
                    id = "rb4",
                    question = "यदि दक्षिण-पूर्व को उत्तर कहा जाए और उत्तर-पूर्व को पश्चिम कहा जाए, तो दक्षिण-पश्चिम को क्या कहा जाएगा?",
                    options = listOf("पूर्व", "दक्षिण", "उत्तर", "पश्चिम"),
                    correctIndex = 0,
                    explanation = "यहाँ प्रत्येक दिशा को घड़ी की विपरीत दिशा में 135° घुमाया जा रहा है। दक्षिण-पश्चिम से 135° वामावर्त घूमने पर 'पूर्व' दिशा प्राप्त होती है।",
                    topic = "रीज़निंग (Reasoning)"
                )
            )
        )
    )
}
