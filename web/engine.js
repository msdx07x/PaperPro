/* PagePro 7.0 — Exact-mm Engine, 3-Mode Hindi Typing, 15 SVG Cliparts & Wedding Snippets */
(function () {
  const MM_TO_PT = 72 / 25.4;

  const FONTS = [
    // Hindi Festive & Royal Headings
    { key: "Rozha One", label: "Rozha One", cat: "hindi", sample: "॥ श्री गणेशाय नमः ॥" },
    { key: "Yatra One", label: "Yatra One", cat: "hindi", sample: "शुभ विवाह निमंत्रण" },
    { key: "Eczar", label: "Eczar", cat: "hindi", sample: "वैवाहिक कार्यक्रम" },
    { key: "Khand", label: "Khand", cat: "hindi", sample: "मांगलिक उत्सव" },
    { key: "Amita", label: "Amita", cat: "hindi", sample: "स्नेहिल आमंत्रण" },
    { key: "Kalam", label: "Kalam", cat: "hindi", sample: "दर्शनाभिलाषी" },
    { key: "Tiro Devanagari Hindi", label: "Tiro Devanagari", cat: "hindi", sample: "चिरंजीवी एवं आयुष्मती" },
    { key: "Modak", label: "Modak", cat: "hindi", sample: "शुभ लग्न" },
    // Hindi Body
    { key: "Noto Sans Devanagari", label: "Noto Sans Devanagari", cat: "hindi", sample: "दिनांक व समय : सायं 7 बजे" },
    { key: "Noto Serif Devanagari", label: "Noto Serif Devanagari", cat: "hindi", sample: "सपरिवार सादर आमंत्रित हैं" },
    { key: "Hind", label: "Hind", cat: "hindi", sample: "प्रीतिभोज एवं आशीर्वाद" },
    { key: "Mukta", label: "Mukta", cat: "hindi", sample: "निवास स्थान एवं मार्ग" },
    { key: "Poppins", label: "Poppins", cat: "hindi", sample: "विनीत : समस्त परिवार" },
    // English Wedding Fonts
    { key: "Great Vibes", label: "Great Vibes", cat: "english", sample: "Wedding Invitation" },
    { key: "Alex Brush", label: "Alex Brush", cat: "english", sample: "Save The Date" },
    { key: "Allura", label: "Allura", cat: "english", sample: "With Best Compliments" },
    { key: "Dancing Script", label: "Dancing Script", cat: "english", sample: "Royal Celebration" },
    { key: "Playfair Display", label: "Playfair Display", cat: "english", sample: "Shubh Vivah" },
    { key: "Cinzel", label: "Cinzel", cat: "english", sample: "CORDIALLY INVITES" },
    { key: "Cormorant Garamond", label: "Cormorant Garamond", cat: "english", sample: "Reception & Dinner" },
    { key: "Montserrat", label: "Montserrat", cat: "english", sample: "RSVP • FAMILY & FRIENDS" },
  ];

  const WEDDING_DICT = {
    shree: ["श्री", "श्रृ"], shri: ["श्री"], ganesh: ["गणेश"], ganeshay: ["गणेशाय"],
    namah: ["नमः"], om: ["ॐ", "ओम"], vakratunda: ["वक्रतुण्ड", "वक्रतुंड"], mahakaya: ["महाकाय"],
    suryakoti: ["सूर्यकोटि"], samaprabha: ["समप्रभ"], nirvighnam: ["निर्विघ्नं"], kurume: ["कुरुमे"],
    deva: ["देव"], sarva: ["सर्व"], karyeshu: ["कार्येषु"], sarvada: ["सर्वदा"],
    shubh: ["शुभ"], shubham: ["शुभम्"], vivah: ["विवाह"], shadi: ["शादी"], shaadi: ["शादी"],
    vaivahik: ["वैवाहिक"], karyakram: ["कार्यक्रम"], nimantran: ["निमंत्रण"], amantran: ["आमंत्रण"],
    aagaman: ["आगमन"], shubhagaman: ["शुभागमन"], tilak: ["तिलक"], tilakotsav: ["तिलकोत्सव"],
    madwa: ["मड़वा", "मंडप"], mandap: ["मण्डप", "मंडप"], haldi: ["हल्दी"], mehndi: ["मेहंदी", "मेहन्दी"],
    sangeet: ["संगीत"], mahila: ["महिला"], barat: ["बरात", "बारात"], baraat: ["बारात"],
    prasthan: ["प्रस्थान"], dwarpuja: ["द्वारपूजा"], jaimala: ["जयमाला"], varmala: ["वरमाला"],
    panigrahan: ["पाणिग्रहण"], sanskar: ["संस्कार"], lagna: ["लग्न"], vidai: ["विदाई"],
    pritibhoj: ["प्रीतिभोज"], bhoj: ["भोज"], swagat: ["स्वागत"], abhinandan: ["अभिनंदन"],
    parinay: ["परिणय"], utsav: ["उत्सव"], snehil: ["स्नेहिल"], sadar: ["सादर"],
    saparivar: ["सपरिवार"], sandesh: ["संदेश"], var: ["वर"], vadhu: ["वधू"],
    chiranjeevi: ["चिरंजीवी", "चि."], aayushmati: ["आयुष्मती", "आयु."], ayushmati: ["आयुष्मती", "आयु."],
    saubhagyakankshini: ["सौभाग्यकांक्षिणी", "सौ."], saubhagyawati: ["सौभाग्यवती"],
    shrimati: ["श्रीमती"], kumari: ["कुमारी", "कु."], suputra: ["सुपुत्र"], suputri: ["सुपुत्री"],
    pautra: ["पौत्र"], pautri: ["पौत्री"], supautra: ["सुपौत्र"], supautri: ["सुपौत्री"],
    darshanabhilashi: ["दर्शनाभिलाषी"], vinit: ["विनीत"], vineet: ["विनीत"],
    swagatakankshi: ["स्वागताकांक्षी"], bal: ["बाल"], manuhar: ["मनुहार"],
    samast: ["समस्त"], parivar: ["परिवार"], dada: ["दादाजी"], dadi: ["दादीजी"],
    nana: ["नानाजी"], nani: ["नानीजी"], mama: ["मामाजी"], mami: ["मामीजी"],
    chacha: ["चाचाजी"], chachi: ["चाचीजी"], bua: ["बुआजी"], fufa: ["फूफाजी"],
    bhai: ["भाई", "भैया"], bhabhi: ["भाभी"], behen: ["बहन"], didi: ["दीदी"],
    dinank: ["दिनांक", "दि."], samay: ["समय"], sayan: ["सायं"], pratah: ["प्रातः"],
    ratri: ["रात्रि"], baje: ["बजे"], somwar: ["सोमवार"], mangalwar: ["मंगलवार"],
    budhwar: ["बुधवार"], guruwar: ["गुरुवार"], shukrawar: ["शुक्रवार"], shaniwar: ["शनिवार"],
    raviwar: ["रविवार"], niwas: ["निवास"], sthan: ["स्थान"], gram: ["ग्राम"],
    post: ["पोस्ट"], jila: ["जिला"], tehsil: ["तहसील"], pata: ["पता"],
    bhawan: ["भवन"], garden: ["गार्डन"], palace: ["पैलेस"], hotel: ["होटल"],
    mandir: ["मंदिर"], road: ["रोड"], marg: ["मार्ग"], nagar: ["नगर"],
    mo: ["मो."], mobile: ["मोबाइल"], sampark: ["सम्पर्क"],
    february: ["फरवरी"], january: ["जनवरी"], march: ["मार्च"], april: ["अप्रैल"],
    may: ["मई"], june: ["जून"], july: ["जुलाई"], august: ["अगस्त"],
    september: ["सितम्बर"], october: ["अक्टूबर"], november: ["नवम्बर"], december: ["दिसम्बर"],
    mele: ["मेले", "मेरे"], mere: ["मेरे"], ki: ["की"], ke: ["के"], ka: ["का"],
    se: ["से"], mein: ["में"], me: ["में"], aur: ["और"], evam: ["एवं"], sang: ["संग"],
    aana: ["आना"], jalul: ["जलूल"], jarur: ["ज़रूर"], kripya: ["कृपया"],
    aashirwad: ["आशीर्वाद"], swargiya: ["स्वर्गीय"], pujya: ["पूज्य"],
    kumar: ["कुमार"], singh: ["सिंह"], sharma: ["शर्मा"], verma: ["वर्मा"],
    gupta: ["गुप्ता"], yadav: ["यादव"], mishra: ["मिश्रा"], tiwari: ["तिवारी"],
    pandey: ["पाण्डेय"], dubey: ["दुबे"], patel: ["पटेल"], rajput: ["राजपूत"],
    jain: ["जैन"], agarwal: ["अग्रवाल"], shani: ["शनी", "शनि"], amit: ["अमित"],
    priya: ["प्रिया"], rohit: ["रोहित"], rahul: ["राहुल"], anjali: ["अंजलि"], pooja: ["पूजा"],
  };

  function phonetic(input) {
    const s = (input || "").toLowerCase();
    const vowels = [["aa", "आ"], ["ee", "ई"], ["oo", "ऊ"], ["ai", "ऐ"], ["au", "औ"], ["ri", "ऋ"], ["a", "अ"], ["i", "इ"], ["u", "उ"], ["e", "ए"], ["o", "ओ"]];
    const matras = [["aa", "ा"], ["ee", "ी"], ["oo", "ू"], ["ai", "ै"], ["au", "ौ"], ["a", ""], ["i", "ि"], ["u", "ु"], ["e", "े"], ["o", "ो"]];
    const cons = [
      ["ksh", "क्ष"], ["shr", "श्र"], ["gya", "ज्ञ"], ["tra", "त्र"],
      ["kh", "ख"], ["gh", "घ"], ["chh", "छ"], ["ch", "च"], ["jh", "झ"],
      ["th", "थ"], ["dh", "ध"], ["ph", "फ"], ["bh", "भ"], ["sh", "श"],
      ["ng", "ं"], ["k", "क"], ["g", "ग"], ["j", "ज"], ["t", "त"],
      ["d", "द"], ["n", "न"], ["p", "प"], ["f", "फ"], ["b", "ब"],
      ["m", "म"], ["y", "य"], ["r", "र"], ["l", "ल"], ["v", "व"],
      ["w", "व"], ["s", "स"], ["h", "ह"], ["z", "ज़"],
    ];
    let out = "", i = 0;
    while (i < s.length) {
      if (!/[a-z]/.test(s[i])) { out += s[i++]; continue; }
      const mc = cons.find(([k]) => s.startsWith(k, i));
      if (mc) {
        out += mc[1]; i += mc[0].length;
        const mm = matras.find(([k]) => s.startsWith(k, i));
        if (mm) { out += mm[1]; i += mm[0].length; }
        else if (i < s.length && /[a-z]/.test(s[i])) out += "्";
      } else {
        const mv = vowels.find(([k]) => s.startsWith(k, i));
        if (mv) { out += mv[1]; i += mv[0].length; }
        else { out += s[i++]; }
      }
    }
    return out;
  }

  function suggestHindi(word) {
    const w = (word || "").trim().toLowerCase();
    if (!w) return [];
    const set = new Set(WEDDING_DICT[w] || []);
    if (set.size < 3 && w.length >= 2) {
      for (const [k, vals] of Object.entries(WEDDING_DICT)) {
        if (k.startsWith(w) && k !== w) set.add(vals[0]);
        if (set.size >= 4) break;
      }
    }
    const p = phonetic(w);
    if (p) set.add(p);
    return Array.from(set).slice(0, 4);
  }

  const KEYPAD = {
    matras: ["ा", "ि", "ी", "ु", "ू", "ृ", "े", "ै", "ो", "ौ", "ं", "ँ", "ः", "्"],
    conjuncts: ["क्ष", "त्र", "ज्ञ", "श्र", "ॐ", "॥", "।", "卐", "श्री", "—", "•"],
    swars: ["अ", "आ", "इ", "ई", "उ", "ऊ", "ऋ", "ए", "ऐ", "ओ", "औ", "अं", "अः"],
    vyanjans: ["क", "ख", "ग", "घ", "ङ", "च", "छ", "ज", "झ", "ञ", "ट", "ठ", "ड", "ढ", "ण", "त", "थ", "द", "ध", "न", "प", "फ", "ब", "भ", "म", "य", "र", "ल", "व", "श", "ष", "स", "ह", "ड़", "ढ़"],
  };

  // 15 Authentic Indian Wedding Vector SVG Cliparts (0..100 viewBox)
  const CLIPARTS = [
    {
      key: "ganesh_royal", name: "Ganesh Ji", cat: "sacred", w: 20, h: 24,
      svg: (c) => `<circle cx="50" cy="50" r="44" fill="none" stroke="${c}" stroke-width="2"/><circle cx="50" cy="50" r="40" fill="none" stroke="${c}" stroke-width="1.2"/><path d="M35 34 L39 20 L44 27 L50 12 L56 27 L61 20 L65 34 Z" fill="${c}"/><path d="M36 38 C14 30,12 64,32 60 C36 58,38 49,36 38Z M64 38 C86 30,88 64,68 60 C64 58,62 49,64 38Z" fill="none" stroke="${c}" stroke-width="3.2"/><path d="M34 35 Q50 29 66 35 M46 48 C45 62,40 75,52 81 C60 85,66 77,60 72 C56 69,52 73,55 76" fill="none" stroke="${c}" stroke-width="5" stroke-linecap="round"/><circle cx="42" cy="44" r="2.3" fill="${c}"/><circle cx="58" cy="44" r="2.3" fill="${c}"/><path d="M50 36 L47 44 L53 44 Z" fill="none" stroke="${c}" stroke-width="2"/><path d="M26 88 Q50 78 74 88 Q50 94 26 88Z" fill="${c}"/>`
    },
    {
      key: "swastika_sacred", name: "Swastika", cat: "sacred", w: 16, h: 16,
      svg: (c) => `<path d="M50 18 V82 M18 50 H82 M50 18 H84 M50 82 H16 M82 50 V84 M18 50 V16" stroke="${c}" stroke-width="10" stroke-linecap="square" fill="none"/><circle cx="34" cy="34" r="5" fill="${c}"/><circle cx="66" cy="34" r="5" fill="${c}"/><circle cx="34" cy="66" r="5" fill="${c}"/><circle cx="66" cy="66" r="5" fill="${c}"/>`
    },
    {
      key: "kalash_mangal", name: "Mangal Kalash", cat: "sacred", w: 18, h: 24,
      svg: (c) => `<ellipse cx="50" cy="23" rx="11" ry="11" fill="${c}"/><path d="M41 32 Q18 16 12 36 Q28 32 41 38Z M59 32 Q82 16 88 36 Q72 32 59 38Z" fill="${c}"/><rect x="33" y="36" width="34" height="8" rx="4" fill="${c}"/><path d="M36 44 C14 58,18 88,38 90 H62 C82 88,86 58,64 44 Z" fill="none" stroke="${c}" stroke-width="3.6"/><line x1="25" y1="64" x2="75" y2="64" stroke="${c}" stroke-width="1.8"/><rect x="32" y="88" width="36" height="6" rx="3" fill="${c}"/>`
    },
    {
      key: "om_emblem", name: "Om Emblem", cat: "sacred", w: 18, h: 18,
      svg: (c) => `<circle cx="50" cy="50" r="45" fill="none" stroke="${c}" stroke-width="3.6"/><text x="50" y="72" text-anchor="middle" font-size="62" font-weight="700" fill="${c}">ॐ</text>`
    },
    {
      key: "corner_royal", name: "Royal Corner", cat: "borders", w: 26, h: 26,
      svg: (c) => `<path d="M6 94 V6 H94" fill="none" stroke="${c}" stroke-width="4"/><path d="M14 80 V14 H80" fill="none" stroke="${c}" stroke-width="2"/><circle cx="24" cy="24" r="9.5" fill="${c}"/><circle cx="24" cy="24" r="4.5" fill="#fff"/><circle cx="24" cy="24" r="2.2" fill="${c}"/><path d="M36 22 C52 16,60 32,46 32 M22 36 C16 52,32 60,32 46 M58 18 Q74 28 88 14 M18 58 Q28 74 14 88" fill="none" stroke="${c}" stroke-width="3"/>`
    },
    {
      key: "corner_paisley", name: "Paisley Corner", cat: "borders", w: 24, h: 24,
      svg: (c) => `<path d="M6 92 V6 H92" fill="none" stroke="${c}" stroke-width="2.4"/><path d="M16 16 C48 10,68 36,48 52 C30 66,10 48,16 16Z" fill="none" stroke="${c}" stroke-width="3.5"/><circle cx="34" cy="34" r="8.5" fill="${c}"/><circle cx="72" cy="16" r="3.5" fill="${c}"/><circle cx="16" cy="72" r="3.5" fill="${c}"/>`
    },
    {
      key: "corner_floral", name: "Floral Corner", cat: "borders", w: 24, h: 24,
      svg: (c) => `<path d="M8 92 V8 H92" fill="none" stroke="${c}" stroke-width="3.4"/>${[0,45,90,135,180,225,270,315].map(a=>`<ellipse cx="26" cy="16" rx="4" ry="7" fill="none" stroke="${c}" stroke-width="2.4" transform="rotate(${a} 26 26)"/>`).join("")}<circle cx="26" cy="26" r="5" fill="${c}"/>`
    },
    {
      key: "side_lotus", name: "Lotus Repeat", cat: "borders", w: 34, h: 10,
      svg: (c) => `<line x1="0" y1="12" x2="100" y2="12" stroke="${c}" stroke-width="3"/><line x1="0" y1="88" x2="100" y2="88" stroke="${c}" stroke-width="3"/>${[17,50,83].map(x=>`<path d="M${x} 20 Q${x+12} 48 ${x} 78 Q${x-12} 48 ${x} 20Z" fill="${c}"/>`).join("")}`
    },
    {
      key: "side_chain", name: "Chain Border", cat: "borders", w: 36, h: 8,
      svg: (c) => `<line x1="0" y1="14" x2="100" y2="14" stroke="${c}" stroke-width="2"/><line x1="0" y1="86" x2="100" y2="86" stroke="${c}" stroke-width="2"/>${[10,30,50,70,90].map(x=>`<polygon points="${x},36 ${x+10},50 ${x},64 ${x-10},50" fill="none" stroke="${c}" stroke-width="3"/><circle cx="${x}" cy="50" r="3.4" fill="${c}"/>`).join("")}`
    },
    {
      key: "lotus_divider", name: "Lotus Divider", cat: "borders", w: 48, h: 9,
      svg: (c) => `<line x1="2" y1="50" x2="36" y2="50" stroke="${c}" stroke-width="3.2"/><line x1="64" y1="50" x2="98" y2="50" stroke="${c}" stroke-width="3.2"/><polygon points="50,28 66,50 50,72 34,50" fill="none" stroke="${c}" stroke-width="3.2"/><polygon points="50,40 58,50 50,60 42,50" fill="${c}"/>`
    },
    {
      key: "shahnai_pair", name: "Shahnai Pair", cat: "ceremony", w: 28, h: 16,
      svg: (c) => `<g transform="rotate(-22 50 50)"><path d="M10 47 L72 43 L90 30 V70 L72 57 L10 53 Z" fill="none" stroke="${c}" stroke-width="3.2"/><ellipse cx="90" cy="50" rx="4" ry="20" fill="${c}"/></g><g transform="rotate(22 50 50)"><path d="M10 47 L72 43 L90 30 V70 L72 57 L10 53 Z" fill="none" stroke="${c}" stroke-width="3.2"/><ellipse cx="90" cy="50" rx="4" ry="20" fill="${c}"/></g><circle cx="50" cy="50" r="5" fill="${c}"/>`
    },
    {
      key: "doli_palki", name: "Doli / Palki", cat: "ceremony", w: 30, h: 18,
      svg: (c) => `<line x1="4" y1="40" x2="96" y2="40" stroke="${c}" stroke-width="4"/><path d="M22 40 C30 14,70 14,78 40Z" fill="${c}"/><circle cx="50" cy="12" r="4.5" fill="${c}"/><rect x="26" y="40" width="48" height="38" fill="none" stroke="${c}" stroke-width="3.5"/><path d="M28 42 Q42 56 28 74Z M72 42 Q58 56 72 74Z" fill="${c}"/>${[28,39,50,61,72].map(x=>`<line x1="${x}" y1="78" x2="${x}" y2="88" stroke="${c}" stroke-width="2"/><circle cx="${x}" cy="89" r="2.2" fill="${c}"/>`).join("")}`
    },
    {
      key: "couple_silhouette", name: "Bride & Groom", cat: "ceremony", w: 24, h: 24,
      svg: (c) => `<path d="M10 90 V44 Q50 -2 90 44 V90" fill="none" stroke="${c}" stroke-width="2.2"/><circle cx="36" cy="34" r="9" fill="${c}"/><path d="M25 32 Q36 16 47 30Z M24 46 H48 L51 86 H22Z" fill="${c}"/><circle cx="64" cy="37" r="8" fill="${c}"/><path d="M54 48 H74 L84 86 H48Z" fill="${c}"/><path d="M42 48 Q50 64 58 48" fill="none" stroke="${c}" stroke-width="3.4"/><line x1="8" y1="88" x2="92" y2="88" stroke="${c}" stroke-width="3"/>`
    },
    {
      key: "frame_ornamental", name: "Date Frame Box", cat: "frames", w: 36, h: 24,
      svg: (c) => `<rect x="6" y="8" width="88" height="84" rx="8" fill="none" stroke="${c}" stroke-width="3.6"/><rect x="12" y="14" width="76" height="72" rx="5" fill="none" stroke="${c}" stroke-width="1.6"/>${[[8,10],[92,10],[8,90],[92,90],[50,8],[50,92]].map(([x,y])=>`<polygon points="${x},${y-5} ${x+5},${y} ${x},${y+5} ${x-5},${y}" fill="${c}"/>`).join("")}`
    },
    {
      key: "frame_arch", name: "Arch Date Frame", cat: "frames", w: 34, h: 26,
      svg: (c) => `<path d="M8 92 V36 C8 14,34 18,50 6 C66 18,92 14,92 36 V92 Z" fill="none" stroke="${c}" stroke-width="3.6"/><path d="M15 85 V39 C15 22,37 24,50 14 C63 24,85 22,85 39 V85 Z" fill="none" stroke="${c}" stroke-width="1.6"/><circle cx="50" cy="6" r="3.8" fill="${c}"/>`
    }
  ];

  const uid = () => "el_" + Math.random().toString(36).slice(2, 10);

  function createStarterDoc() {
    const doc = {
      id: uid(),
      title: "Shubh Vivah — Royal Sample",
      orientation: "LANDSCAPE", // 297 x 210 mm
      cardWidthMm: 200,
      cardHeightMm: 140,
      printCardOuterBorder: false,
      printCalibrationBar: true,
      foldConfig: { type: "NONE", direction: "VERTICAL", gapMm: 12.7 },
      noPrintZones: [],
      elements: [],
      updatedAt: Date.now()
    };
    const x0 = (297 - 200) / 2, y0 = (210 - 140) / 2, cx = 297 / 2;
    const s = 22, pad = 4;
    doc.elements.push(
      { id: uid(), type: "clipart", name: "Top-Left Corner", xMm: x0 + pad, yMm: y0 + pad, wMm: s, hMm: s, rot: 0, opacity: 1, color: "#000000", assetKey: "corner_royal", flipH: false, flipV: false, invert: false, tileCount: 1, visible: true, locked: false },
      { id: uid(), type: "clipart", name: "Top-Right Corner", xMm: x0 + 200 - pad - s, yMm: y0 + pad, wMm: s, hMm: s, rot: 0, opacity: 1, color: "#000000", assetKey: "corner_royal", flipH: true, flipV: false, invert: false, tileCount: 1, visible: true, locked: false },
      { id: uid(), type: "clipart", name: "Bottom-Left Corner", xMm: x0 + pad, yMm: y0 + 140 - pad - s, wMm: s, hMm: s, rot: 0, opacity: 1, color: "#000000", assetKey: "corner_royal", flipH: false, flipV: true, invert: false, tileCount: 1, visible: true, locked: false },
      { id: uid(), type: "clipart", name: "Bottom-Right Corner", xMm: x0 + 200 - pad - s, yMm: y0 + 140 - pad - s, wMm: s, hMm: s, rot: 0, opacity: 1, color: "#000000", assetKey: "corner_royal", flipH: true, flipV: true, invert: false, tileCount: 1, visible: true, locked: false },
      { id: uid(), type: "clipart", name: "Ganesh Ji", xMm: cx - 9, yMm: y0 + 7, wMm: 18, hMm: 20, rot: 0, opacity: 1, color: "#000000", assetKey: "ganesh_royal", flipH: false, flipV: false, invert: false, tileCount: 1, visible: true, locked: false },
      { id: uid(), type: "text", name: "Shree Ganeshay Namah", xMm: cx - 44, yMm: y0 + 27, wMm: 88, hMm: 10, rot: 0, opacity: 1, color: "#000000", text: "॥ श्री गणेशाय नमः ॥", font: "Rozha One", sizePt: 16, weight: 700, strokePt: 0, align: "center", lineHeight: 1.2, visible: true, locked: false },
      { id: uid(), type: "clipart", name: "Lotus Divider", xMm: cx - 25, yMm: y0 + 37, wMm: 50, hMm: 6.5, rot: 0, opacity: 1, color: "#000000", assetKey: "lotus_divider", flipH: false, flipV: false, invert: false, tileCount: 1, visible: true, locked: false },
      { id: uid(), type: "shape", name: "Program Pill Banner", kind: "pill", xMm: cx - 34, yMm: y0 + 46, wMm: 68, hMm: 10.5, rot: 0, opacity: 1, fill: "#000000", border: "#000000", borderPt: 0.6, radiusMm: 5.2, transparent: false, visible: true, locked: false },
      { id: uid(), type: "text", name: "वैवाहिक कार्यक्रम", xMm: cx - 32, yMm: y0 + 48, wMm: 64, hMm: 8, rot: 0, opacity: 1, color: "#ffffff", text: "वैवाहिक कार्यक्रम", font: "Yatra One", sizePt: 14, weight: 700, strokePt: 0, align: "center", lineHeight: 1.15, visible: true, locked: false }
    );
    const events = [
      ["शुभ तिलक", "14 फरवरी 2026\nसायं 5:00 बजे"],
      ["शुभ मड़वा", "16 फरवरी 2026\nप्रातः 10:00 बजे"],
      ["शुभ विवाह", "17 फरवरी 2026\nसायं 7:00 बजे"],
      ["विदाई / प्रीतिभोज", "18 फरवरी 2026\nप्रातः 9:00 बजे"],
    ];
    const totalW = 162, gap = 4, bw = (totalW - gap * 3) / 4, sx = cx - totalW / 2;
    events.forEach(([t, d], i) => {
      const bx = sx + i * (bw + gap);
      doc.elements.push(
        { id: uid(), type: "clipart", name: `Date Frame ${i + 1}`, xMm: bx, yMm: y0 + 62, wMm: bw, hMm: 26, rot: 0, opacity: 1, color: "#000000", assetKey: "frame_ornamental", flipH: false, flipV: false, invert: false, tileCount: 1, visible: true, locked: false },
        { id: uid(), type: "text", name: t, xMm: bx + 2, yMm: y0 + 65.5, wMm: bw - 4, hMm: 7, rot: 0, opacity: 1, color: "#000000", text: t, font: "Eczar", sizePt: 9.5, weight: 700, strokePt: 0, align: "center", lineHeight: 1.2, visible: true, locked: false },
        { id: uid(), type: "text", name: `${t} Date`, xMm: bx + 2, yMm: y0 + 73, wMm: bw - 4, hMm: 12, rot: 0, opacity: 1, color: "#000000", text: d, font: "Noto Sans Devanagari", sizePt: 7.5, weight: 500, strokePt: 0, align: "center", lineHeight: 1.3, visible: true, locked: false }
      );
    });
    doc.elements.push(
      { id: uid(), type: "text", name: "Bride & Groom", xMm: cx - 68, yMm: y0 + 96, wMm: 136, hMm: 13, rot: 0, opacity: 1, color: "#000000", text: "चि. अमित कुमार   संग   आयु. प्रिया कुमारी", font: "Rozha One", sizePt: 16.5, weight: 700, strokePt: 0, align: "center", lineHeight: 1.2, visible: true, locked: false },
      { id: uid(), type: "text", name: "Footer Hosts", xMm: cx - 64, yMm: y0 + 114, wMm: 128, hMm: 12, rot: 0, opacity: 1, color: "#000000", text: "विनीत : समस्त परिवारजन  •  मो. 98765-43210", font: "Noto Serif Devanagari", sizePt: 9.5, weight: 600, strokePt: 0, align: "center", lineHeight: 1.3, visible: true, locked: false }
    );
    return doc;
  }

  const SNIPPETS = [
    {
      id: "mangalik", title: "Mangalik Heading", sub: "॥ श्री गणेशाय नमः ॥ + Ganesh Ji",
      build: (doc) => {
        const cx = (doc.orientation === "PORTRAIT" ? 210 : 297) / 2;
        const y0 = ((doc.orientation === "PORTRAIT" ? 297 : 210) - doc.cardHeightMm) / 2 + 8;
        return [
          { id: uid(), type: "clipart", name: "Ganesh Ji", xMm: cx - 9, yMm: y0, wMm: 18, hMm: 20, rot: 0, opacity: 1, color: "#000000", assetKey: "ganesh_royal", flipH: false, flipV: false, invert: false, tileCount: 1, visible: true, locked: false },
          { id: uid(), type: "text", name: "Shree Ganeshay Namah", xMm: cx - 42, yMm: y0 + 20, wMm: 84, hMm: 10, rot: 0, opacity: 1, color: "#000000", text: "॥ श्री गणेशाय नमः ॥", font: "Rozha One", sizePt: 16, weight: 700, strokePt: 0, align: "center", lineHeight: 1.2, visible: true, locked: false },
        ];
      }
    },
    {
      id: "shloka", title: "Vakratunda Shloka", sub: "वक्रतुण्ड महाकाय सूर्यकोटि समप्रभ...",
      build: (doc) => {
        const cx = (doc.orientation === "PORTRAIT" ? 210 : 297) / 2;
        const y0 = ((doc.orientation === "PORTRAIT" ? 297 : 210) - doc.cardHeightMm) / 2 + 16;
        return [{ id: uid(), type: "text", name: "Vakratunda Shloka", xMm: cx - 64, yMm: y0, wMm: 128, hMm: 16, rot: 0, opacity: 1, color: "#000000", text: "॥ वक्रतुण्ड महाकाय सूर्यकोटि समप्रभ ।\nनिर्विघ्नं कुरु मे देव सर्वकार्येषु सर्वदा ॥", font: "Tiro Devanagari Hindi", sizePt: 10.5, weight: 600, strokePt: 0, align: "center", lineHeight: 1.35, visible: true, locked: false }];
      }
    },
    {
      id: "program4", title: "वैवाहिक कार्यक्रम (4-Date Block)", sub: "Black pill banner + 4 aligned date frames",
      build: (doc) => {
        const pw = doc.orientation === "PORTRAIT" ? 210 : 297;
        const ph = doc.orientation === "PORTRAIT" ? 297 : 210;
        const cx = pw / 2, top = (ph - doc.cardHeightMm) / 2 + 34;
        const totalW = Math.min(doc.cardWidthMm - 20, 160), gap = 4, bw = (totalW - gap * 3) / 4, sx = cx - totalW / 2;
        const arr = [
          { id: uid(), type: "shape", name: "Program Pill", kind: "pill", xMm: cx - 34, yMm: top, wMm: 68, hMm: 10, rot: 0, opacity: 1, fill: "#000000", border: "#000000", borderPt: 0.6, radiusMm: 5, transparent: false, visible: true, locked: false },
          { id: uid(), type: "text", name: "वैवाहिक कार्यक्रम", xMm: cx - 32, yMm: top + 1.5, wMm: 64, hMm: 8, rot: 0, opacity: 1, color: "#ffffff", text: "वैवाहिक कार्यक्रम", font: "Yatra One", sizePt: 13.5, weight: 700, strokePt: 0, align: "center", lineHeight: 1.15, visible: true, locked: false },
        ];
        [["शुभ तिलक", "14 फरवरी 2026\nसायं 5 बजे"], ["शुभ मड़वा", "16 फरवरी 2026\nप्रातः 10 बजे"], ["शुभ विवाह", "17 फरवरी 2026\nसायं 7 बजे"], ["विदाई / प्रीतिभोज", "18 फरवरी 2026\nप्रातः 9 बजे"]].forEach(([t, d], i) => {
          const bx = sx + i * (bw + gap);
          arr.push(
            { id: uid(), type: "clipart", name: `Date Box ${i + 1}`, xMm: bx, yMm: top + 14, wMm: bw, hMm: 26, rot: 0, opacity: 1, color: "#000000", assetKey: "frame_ornamental", flipH: false, flipV: false, invert: false, tileCount: 1, visible: true, locked: false },
            { id: uid(), type: "text", name: t, xMm: bx + 2, yMm: top + 17.5, wMm: bw - 4, hMm: 7, rot: 0, opacity: 1, color: "#000000", text: t, font: "Eczar", sizePt: 9.5, weight: 700, strokePt: 0, align: "center", lineHeight: 1.2, visible: true, locked: false },
            { id: uid(), type: "text", name: `${t} Date`, xMm: bx + 2, yMm: top + 25, wMm: bw - 4, hMm: 12, rot: 0, opacity: 1, color: "#000000", text: d, font: "Noto Sans Devanagari", sizePt: 7.5, weight: 500, strokePt: 0, align: "center", lineHeight: 1.3, visible: true, locked: false }
          );
        });
        return arr;
      }
    },
    {
      id: "couple", title: "Bride & Groom Block", sub: "चिरंजीवी (वर) संग आयुष्मती (वधू)",
      build: (doc) => {
        const pw = doc.orientation === "PORTRAIT" ? 210 : 297, ph = doc.orientation === "PORTRAIT" ? 297 : 210;
        const cx = pw / 2, top = (ph - doc.cardHeightMm) / 2 + 54;
        return [
          { id: uid(), type: "text", name: "Groom Block", xMm: cx - 72, yMm: top, wMm: 60, hMm: 28, rot: 0, opacity: 1, color: "#000000", text: "चिरंजीवी\nअमित कुमार\n(सुपुत्र : श्री रमेश कुमार शर्मा)", font: "Rozha One", sizePt: 11.5, weight: 700, strokePt: 0, align: "center", lineHeight: 1.35, visible: true, locked: false },
          { id: uid(), type: "text", name: "Sang", xMm: cx - 10, yMm: top + 7, wMm: 20, hMm: 10, rot: 0, opacity: 1, color: "#000000", text: "संग", font: "Amita", sizePt: 14, weight: 700, strokePt: 0, align: "center", lineHeight: 1.2, visible: true, locked: false },
          { id: uid(), type: "text", name: "Bride Block", xMm: cx + 12, yMm: top, wMm: 60, hMm: 28, rot: 0, opacity: 1, color: "#000000", text: "आयुष्मती\nप्रिया कुमारी\n(सुपुत्री : श्री सुरेश प्रसाद गुप्ता)", font: "Rozha One", sizePt: 11.5, weight: 700, strokePt: 0, align: "center", lineHeight: 1.35, visible: true, locked: false },
        ];
      }
    },
    {
      id: "bal_manuhar", title: "बाल मनुहार (Cute Request)", sub: "मेले मामा/चाचा की शादी में जलूल आना !",
      build: (doc) => {
        const pw = doc.orientation === "PORTRAIT" ? 210 : 297, ph = doc.orientation === "PORTRAIT" ? 297 : 210;
        return [{ id: uid(), type: "text", name: "Bal Manuhar", xMm: pw / 2 - 58, yMm: (ph + doc.cardHeightMm) / 2 - 18, wMm: 116, hMm: 12, rot: 0, opacity: 1, color: "#000000", text: "बाल मनुहार : मेले मामा / चाचा की शादी में जलूल से जलूल आना !", font: "Kalam", sizePt: 10, weight: 700, strokePt: 0, align: "center", lineHeight: 1.2, visible: true, locked: false }];
      }
    },
    {
      id: "corners", title: "4-Corner Royal Borders", sub: "Auto-mirrored corners fitted to card",
      build: (doc) => {
        const pw = doc.orientation === "PORTRAIT" ? 210 : 297, ph = doc.orientation === "PORTRAIT" ? 297 : 210;
        const x0 = (pw - doc.cardWidthMm) / 2 + 4, y0 = (ph - doc.cardHeightMm) / 2 + 4, s = 22;
        return [
          { id: uid(), type: "clipart", name: "TL Corner", xMm: x0, yMm: y0, wMm: s, hMm: s, rot: 0, opacity: 1, color: "#000000", assetKey: "corner_royal", flipH: false, flipV: false, invert: false, tileCount: 1, visible: true, locked: false },
          { id: uid(), type: "clipart", name: "TR Corner", xMm: x0 + doc.cardWidthMm - 8 - s, yMm: y0, wMm: s, hMm: s, rot: 0, opacity: 1, color: "#000000", assetKey: "corner_royal", flipH: true, flipV: false, invert: false, tileCount: 1, visible: true, locked: false },
          { id: uid(), type: "clipart", name: "BL Corner", xMm: x0, yMm: y0 + doc.cardHeightMm - 8 - s, wMm: s, hMm: s, rot: 0, opacity: 1, color: "#000000", assetKey: "corner_royal", flipH: false, flipV: true, invert: false, tileCount: 1, visible: true, locked: false },
          { id: uid(), type: "clipart", name: "BR Corner", xMm: x0 + doc.cardWidthMm - 8 - s, yMm: y0 + doc.cardHeightMm - 8 - s, wMm: s, hMm: s, rot: 0, opacity: 1, color: "#000000", assetKey: "corner_royal", flipH: true, flipV: true, invert: false, tileCount: 1, visible: true, locked: false },
        ];
      }
    }
  ];

  window.PageProEngine = { MM_TO_PT, FONTS, WEDDING_DICT, suggestHindi, KEYPAD, CLIPARTS, SNIPPETS, createStarterDoc, uid };
})();
