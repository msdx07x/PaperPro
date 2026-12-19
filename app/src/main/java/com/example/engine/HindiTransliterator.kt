package com.example.engine

/**
 * Offline 3-Mode Hindi Typing Engine:
 *  1. Hinglish -> Devanagari phonetic transliteration with 160+ preloaded Indian wedding dictionary
 *  2. On-Screen Hindi Varnamala, Matras, and Conjuncts
 *  3. Direct Keyboard Mode (handled in UI by bypassing transliteration)
 */
object HindiTransliterator {

    val weddingDictionary: Map<String, List<String>> = mapOf(
        // Mangalik & Blessings
        "shree" to listOf("श्री", "श्रृ"),
        "shri" to listOf("श्री", "श्रृ"),
        "ganesh" to listOf("गणेश", "गनेश"),
        "ganeshay" to listOf("गणेशाय", "गनेशाय"),
        "ganeshaya" to listOf("गणेशाय"),
        "namah" to listOf("नमः", "नमह"),
        "namo" to listOf("नमो"),
        "om" to listOf("ॐ", "ओम"),
        "vakratunda" to listOf("वक्रतुण्ड", "वक्रतुंड"),
        "mahakaya" to listOf("महाकाय"),
        "suryakoti" to listOf("सूर्यकोटि"),
        "samaprabha" to listOf("समप्रभ"),
        "nirvighnam" to listOf("निर्विघ्नं"),
        "kurume" to listOf("कुरुमे"),
        "deva" to listOf("देव", "देवा"),
        "sarva" to listOf("सर्व"),
        "karyeshu" to listOf("कार्येषु"),
        "sarvada" to listOf("सर्वदा"),
        "mangalam" to listOf("मंगलम्", "मंगलम"),
        "mangal" to listOf("मंगल", "मङ्गल"),
        "bhagwan" to listOf("भगवान"),
        "bhagavan" to listOf("भगवान"),
        "aashirwad" to listOf("आशीर्वाद", "आशिर्वाद"),
        "ashirwad" to listOf("आशीर्वाद", "आशिर्वाद"),
        "krpa" to listOf("कृपा"),
        "kripa" to listOf("कृपा"),
        "anukampa" to listOf("अनुकम्पा", "अनुकंपा"),
        "param" to listOf("परम"),
        "pita" to listOf("पिता"),
        "parmeshwar" to listOf("परमेश्वर"),
        "mata" to listOf("माता"),
        "pujya" to listOf("पूज्य", "पूज्या"),
        "pujniya" to listOf("पूजनीय", "पूजनीया"),
        "swargiya" to listOf("स्वर्गीय", "स्व."),
        "svargiya" to listOf("स्वर्गीय", "स्व."),

        // Wedding Titles & Ceremonies
        "shubh" to listOf("शुभ", "शुभम्"),
        "shubham" to listOf("शुभम्"),
        "vivah" to listOf("विवाह", "बिवाह"),
        "shadi" to listOf("शादी"),
        "shaadi" to listOf("शादी"),
        "vaivahik" to listOf("वैवाहिक"),
        "karyakram" to listOf("कार्यक्रम"),
        "nimantran" to listOf("निमंत्रण", "निमन्त्रण"),
        "amantran" to listOf("आमंत्रण", "आमन्त्रण"),
        "aagaman" to listOf("आगमन"),
        "shubhagaman" to listOf("शुभागमन"),
        "tilak" to listOf("तिलक"),
        "tilakotsav" to listOf("तिलकोत्सव"),
        "madwa" to listOf("मड़वा", "मंडप", "मडवा"),
        "mandap" to listOf("मण्डप", "मंडप"),
        "haldi" to listOf("हल्दी"),
        "mehndi" to listOf("मेहंदी", "मेहँदी", "मेहन्दी"),
        "mehendi" to listOf("मेहंदी", "मेहँदी"),
        "sangeet" to listOf("संगीत", "सङ्गीत"),
        "mahila" to listOf("महिला"),
        "barat" to listOf("बरात", "बारात"),
        "baraat" to listOf("बारात", "बरात"),
        "prasthan" to listOf("प्रस्थान"),
        "dwar" to listOf("द्वार"),
        "dwarpuja" to listOf("द्वारपूजा"),
        "jaimala" to listOf("जयमाला", "वरमाला"),
        "varmala" to listOf("वरमाला", "जयमाला"),
        "panigrahan" to listOf("पाणिग्रहण"),
        "sanskar" to listOf("संस्कार"),
        "lagna" to listOf("लग्न"),
        "phera" to listOf("फेरा", "फेरे"),
        "vidai" to listOf("विदाई", "बिदाई"),
        "bidai" to listOf("विदाई", "बिदाई"),
        "pritibhoj" to listOf("प्रीतिभोज", "प्रीतीभोज"),
        "preeti" to listOf("प्रीति"),
        "bhoj" to listOf("भोज"),
        "bhojan" to listOf("भोजन"),
        "swagat" to listOf("स्वागत"),
        "abhinandan" to listOf("अभिनंदन", "अभिनन्दन"),
        "parichay" to listOf("परिचय"),
        "parinay" to listOf("परिणय"),
        "sutra" to listOf("सूत्र"),
        "utsav" to listOf("उत्सव"),
        "mahotsav" to listOf("महोत्सव"),
        "sneh" to listOf("स्नेह"),
        "snehil" to listOf("स्नेहिल"),
        "sadar" to listOf("सादर"),
        "saparivar" to listOf("सपरिवार"),
        "prarthna" to listOf("प्रार्थना"),
        "sandesh" to listOf("संदेश", "सन्देश"),
        "var" to listOf("वर"),
        "vadhu" to listOf("वधू", "वधु"),
        "dulha" to listOf("दूल्हा"),
        "dulhan" to listOf("दुल्हन"),

        // Relations & Honorifics
        "chiranjeevi" to listOf("चिरंजीवी", "चिरंजीव", "चि."),
        "chiranjivi" to listOf("चिरंजीवी", "चि."),
        "aayushmati" to listOf("आयुष्मती", "आयु."),
        "ayushmati" to listOf("आयुष्मती", "आयु."),
        "aayushman" to listOf("आयुष्मान", "आयुष्मान्"),
        "ayushman" to listOf("आयुष्मान"),
        "saubhagyakankshini" to listOf("सौभाग्यकांक्षिणी", "सौ."),
        "saubhagyawati" to listOf("सौभाग्यवती"),
        "saubhagya" to listOf("सौभाग्य"),
        "shrimati" to listOf("श्रीमती", "श्रीमती जी"),
        "smt" to listOf("श्रीमती"),
        "kumari" to listOf("कुमारी", "कु."),
        "sputra" to listOf("सुपुत्र"),
        "suputra" to listOf("सुपुत्र"),
        "suputri" to listOf("सुपुत्री"),
        "pautra" to listOf("पौत्र", "सुपौत्र"),
        "pautri" to listOf("पौत्री", "सुपौत्री"),
        "supautra" to listOf("सुपौत्र"),
        "supautri" to listOf("सुपौत्री"),
        "darshanabhilashi" to listOf("दर्शनाभिलाषी"),
        "darshan" to listOf("दर्शन"),
        "vinit" to listOf("विनीत", "विनीता"),
        "vineet" to listOf("विनीत"),
        "swagatankankshi" to listOf("स्वागताकांक्षी"),
        "swagatakankshi" to listOf("स्वागताकांक्षी"),
        "bal" to listOf("बाल"),
        "manuhar" to listOf("मनुहार"),
        "pratishthan" to listOf("प्रतिष्ठान"),
        "uttar" to listOf("उत्तर"),
        "parivar" to listOf("परिवार"),
        "samast" to listOf("समस्त"),
        "dada" to listOf("दादा", "दादाजी"),
        "dadi" to listOf("दादी", "दादीजी"),
        "nana" to listOf("नाना", "नानाजी"),
        "nani" to listOf("नानी", "नानीजी"),
        "mama" to listOf("मामा", "मामाजी"),
        "mami" to listOf("मामी", "मामीजी"),
        "chacha" to listOf("चाचा", "चाचाजी"),
        "chachi" to listOf("चाची", "चाचीजी"),
        "bua" to listOf("बुआ", "बुआजी"),
        "fufa" to listOf("फूफा", "फूफाजी"),
        "mausa" to listOf("मौसा", "मौसाजी"),
        "mausi" to listOf("मौसी", "मौसीजी"),
        "bhai" to listOf("भाई", "भैया"),
        "bhaiya" to listOf("भैया"),
        "bhabhi" to listOf("भाभी"),
        "behen" to listOf("बहन", "बहिन"),
        "didi" to listOf("दीदी"),
        "jija" to listOf("जीजा", "जीजाजी"),
        "mitra" to listOf("मित्र"),
        "bandhu" to listOf("बन्धु", "बंधु"),

        // Time, Dates, Days & Places
        "dinank" to listOf("दिनांक", "दि."),
        "tarikh" to listOf("तारीख", "ता."),
        "samay" to listOf("समय"),
        "sayan" to listOf("सायं", "सायंकाल"),
        "subah" to listOf("सुबह", "प्रातः"),
        "pratah" to listOf("प्रातः"),
        "ratre" to listOf("रात्रि"),
        "ratri" to listOf("रात्रि"),
        "baje" to listOf("बजे"),
        "somwar" to listOf("सोमवार"),
        "mangalwar" to listOf("मंगलवार"),
        "budhwar" to listOf("बुधवार"),
        "guruwar" to listOf("गुरुवार", "बृहस्पतिवार"),
        "shukrawar" to listOf("शुक्रवार"),
        "shaniwar" to listOf("शनिवार"),
        "raviwar" to listOf("रविवार"),
        "niwas" to listOf("निवास"),
        "sthan" to listOf("स्थान"),
        "gram" to listOf("ग्राम"),
        "post" to listOf("पोस्ट"),
        "jila" to listOf("जिला"),
        "zilla" to listOf("जिला"),
        "tehsil" to listOf("तहसील"),
        "pata" to listOf("पता"),
        "bhawan" to listOf("भवन"),
        "garden" to listOf("गार्डन"),
        "palace" to listOf("पैलेस"),
        "hotel" to listOf("होटल"),
        "mandir" to listOf("मंदिर", "मन्दिर"),
        "road" to listOf("रोड", "मार्ग"),
        "marg" to listOf("मार्ग"),
        "nagar" to listOf("नगर"),
        "colony" to listOf("कॉलोनी"),
        "vihar" to listOf("विहार"),
        "pura" to listOf("पुरा"),
        "khas" to listOf("खास"),
        "mobile" to listOf("मो.", "मोबाइल"),
        "mo" to listOf("मो."),
        "sampark" to listOf("सम्पर्क", "संपर्क"),
        "january" to listOf("जनवरी"),
        "february" to listOf("फरवरी"),
        "march" to listOf("मार्च"),
        "april" to listOf("अप्रैल"),
        "may" to listOf("मई"),
        "june" to listOf("जून"),
        "july" to listOf("जुलाई"),
        "august" to listOf("अगस्त"),
        "september" to listOf("सितम्बर", "सितंबर"),
        "october" to listOf("अक्टूबर"),
        "november" to listOf("नवम्बर", "नवंबर"),
        "december" to listOf("दिसम्बर", "दिसंबर"),

        // Common Phrases
        "mere" to listOf("मेरे", "मेले"),
        "mele" to listOf("मेले", "मेरे"),
        "ki" to listOf("की", "कि"),
        "ke" to listOf("के"),
        "ka" to listOf("का"),
        "ko" to listOf("को"),
        "se" to listOf("से"),
        "me" to listOf("में", "मे"),
        "mein" to listOf("में"),
        "par" to listOf("पर"),
        "aur" to listOf("और"),
        "evam" to listOf("एवं"),
        "sang" to listOf("संग"),
        "sath" to listOf("साथ"),
        "saath" to listOf("साथ"),
        "aap" to listOf("आप"),
        "aapka" to listOf("आपका"),
        "aapki" to listOf("आपकी"),
        "aapke" to listOf("आपके"),
        "hum" to listOf("हम"),
        "hamare" to listOf("हमारे"),
        "aana" to listOf("आना"),
        "jalul" to listOf("जलूल"),
        "jarur" to listOf("जरूर", "ज़रूर"),
        "zarur" to listOf("ज़रूर", "जरूर"),
        "kripya" to listOf("कृपया"),
        "dhanyawad" to listOf("धन्यवाद"),
        "kumar" to listOf("कुमार"),
        "kumari" to listOf("कुमारी"),
        "singh" to listOf("सिंह"),
        "sharma" to listOf("शर्मा"),
        "verma" to listOf("वर्मा"),
        "gupta" to listOf("गुप्ता"),
        "yadav" to listOf("यादव"),
        "mishra" to listOf("मिश्रा"),
        "tiwari" to listOf("तिवारी"),
        "pandey" to listOf("पाण्डेय", "पांडेय"),
        "dubey" to listOf("दुबे"),
        "patel" to listOf("पटेल"),
        "chaudhary" to listOf("चौधरी"),
        "rajput" to listOf("राजपूत"),
        "soni" to listOf("सोनी"),
        "agarwal" to listOf("अग्रवाल"),
        "jain" to listOf("जैन"),
        "maurya" to listOf("मौर्य"),
        "thakur" to listOf("ठाकुर"),
        "prajapati" to listOf("प्रजापति"),
        "vishwakarma" to listOf("विश्वकर्मा"),
        "kashyap" to listOf("कश्यप"),
        "sahu" to listOf("साहू"),
        "pandit" to listOf("पंडित", "पं."),
        "ram" to listOf("राम"),
        "shyam" to listOf("श्याम"),
        "krishna" to listOf("कृष्ण"),
        "radha" to listOf("राधा"),
        "priya" to listOf("प्रिया"),
        "rohit" to listOf("रोहित"),
        "amit" to listOf("अमित"),
        "rahul" to listOf("राहुल"),
        "ankit" to listOf("अंकित"),
        "anjali" to listOf("अंजलि"),
        "pooja" to listOf("पूजा"),
        "neha" to listOf("नेहा"),
        "vikas" to listOf("विकास"),
        "sandeep" to listOf("संदीप"),
        "deepak" to listOf("दीपक"),
        "sunita" to listOf("सुनीता"),
        "anita" to listOf("अनीता"),
        "rajesh" to listOf("राजेश"),
        "ramesh" to listOf("रमेश"),
        "suresh" to listOf("सुरेश"),
        "mahesh" to listOf("महेश"),
        "dinesh" to listOf("दिनेश"),
        "mukesh" to listOf("मुकेश"),
        "shani" to listOf("शनी", "शनि")
    )

    fun suggestions(romanWord: String): List<String> {
        val w = romanWord.trim().lowercase()
        if (w.isEmpty()) return emptyList()

        val result = LinkedHashSet<String>()
        weddingDictionary[w]?.let { result.addAll(it) }

        // Prefix dictionary hints
        if (result.size < 3 && w.length >= 2) {
            for ((k, vals) in weddingDictionary) {
                if (k.startsWith(w) && k != w) {
                    result.add(vals.first())
                    if (result.size >= 4) break
                }
            }
        }

        // Phonetic rule fallback
        val phonetic = transliteratePhonetic(w)
        if (phonetic.isNotBlank()) {
            result.add(phonetic)
        }

        return result.take(4).toList()
    }

    private val vowelsStandalone = listOf(
        "aa" to "आ", "ee" to "ई", "oo" to "ऊ", "ai" to "ऐ", "au" to "औ",
        "ri" to "ऋ", "a" to "अ", "i" to "इ", "u" to "उ", "e" to "ए", "o" to "ओ"
    )
    private val matras = listOf(
        "aa" to "ा", "ee" to "ी", "oo" to "ू", "ai" to "ै", "au" to "ौ",
        "a" to "", "i" to "ि", "u" to "ु", "e" to "े", "o" to "ो"
    )
    private val consonants = listOf(
        "ksh" to "क्ष", "shr" to "श्र", "gya" to "ज्ञ", "tra" to "त्र",
        "kh" to "ख", "gh" to "घ", "chh" to "छ", "ch" to "च", "jh" to "झ",
        "th" to "थ", "dh" to "ध", "ph" to "फ", "bh" to "भ", "sh" to "श",
        "ng" to "ं", "k" to "क", "g" to "ग", "j" to "ज", "t" to "त",
        "d" to "द", "n" to "न", "p" to "प", "f" to "फ", "b" to "ब",
        "m" to "म", "y" to "य", "r" to "र", "l" to "ल", "v" to "व",
        "w" to "व", "s" to "स", "h" to "ह", "z" to "ज़", "q" to "क"
    )

    fun transliteratePhonetic(input: String): String {
        val s = input.lowercase()
        val out = StringBuilder()
        var i = 0
        while (i < s.length) {
            val ch = s[i]
            if (!ch.isLetter()) {
                out.append(ch)
                i++
                continue
            }
            var matchedCons: Pair<String, String>? = null
            for (c in consonants) {
                if (s.startsWith(c.first, i)) {
                    matchedCons = c
                    break
                }
            }
            if (matchedCons != null) {
                out.append(matchedCons.second)
                i += matchedCons.first.length
                // Check following vowel matra
                var matchedMatra: Pair<String, String>? = null
                for (m in matras) {
                    if (s.startsWith(m.first, i)) {
                        matchedMatra = m
                        break
                    }
                }
                if (matchedMatra != null) {
                    out.append(matchedMatra.second)
                    i += matchedMatra.first.length
                } else if (i < s.length && s[i].isLetter()) {
                    // Check if followed by consonant -> add halant
                    out.append("्")
                }
            } else {
                var matchedVowel: Pair<String, String>? = null
                for (v in vowelsStandalone) {
                    if (s.startsWith(v.first, i)) {
                        matchedVowel = v
                        break
                    }
                }
                if (matchedVowel != null) {
                    out.append(matchedVowel.second)
                    i += matchedVowel.first.length
                } else {
                    out.append(ch)
                    i++
                }
            }
        }
        return out.toString()
    }

    // Mode 2: On-Screen Hindi Varnamala & Matra Keypad datasets
    val swars = listOf("अ", "आ", "इ", "ई", "उ", "ऊ", "ऋ", "ए", "ऐ", "ओ", "औ", "अं", "अः")
    val matraKeys = listOf("ा", "ि", "ी", "ु", "ू", "ृ", "े", "ै", "ो", "ौ", "ं", "ँ", "ः", "्")
    val vyanjans = listOf(
        "क", "ख", "ग", "घ", "ङ",
        "च", "छ", "ज", "झ", "ञ",
        "ट", "ठ", "ड", "ढ", "ण",
        "त", "थ", "द", "ध", "न",
        "प", "फ", "ब", "भ", "म",
        "य", "र", "ल", "व", "श",
        "ष", "स", "ह", "ड़", "ढ़"
    )
    val conjuncts = listOf("क्ष", "त्र", "ज्ञ", "श्र", "ॐ", "॥", "।", "卐", "श्री", "₹", "—", "•")
}
