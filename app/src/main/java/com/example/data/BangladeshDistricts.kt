package com.example.data

object BangladeshDistricts {
    val all: List<DistrictInfo> = listOf(
        // Dhaka Division (13)
        DistrictInfo("dhaka", "ঢাকা", "Dhaka", Division.DHAKA, DeliveryTier.EXPRESS_CITY, 42, "কাচ্চি বিরিয়ানি ও বাকরখানি", "ধানমন্ডি, মিরপুর, উত্তরা, সাভার"),
        DistrictInfo("gazipur", "গাজীপুর", "Gazipur", Division.DHAKA, DeliveryTier.EXPRESS_CITY, 14, "কাঁঠাল ও দেশী পিঠা", "টঙ্গী, জয়দেবপুর, কালিয়াকৈর"),
        DistrictInfo("narayanganj", "নারায়ণগঞ্জ", "Narayanganj", Division.DHAKA, DeliveryTier.EXPRESS_CITY, 12, "পানতোয়া ও চটপটি", "চাষাঢ়া, ফতুল্লা, রূপগঞ্জ"),
        DistrictInfo("tangail", "টাঙ্গাইল", "Tangail", Division.DHAKA, DeliveryTier.DISTRICT_HUB, 9, "পোড়াবাড়ির চমচম", "সদর, মির্জাপুর, সখীপুর"),
        DistrictInfo("narsingdi", "নরসিংদী", "Narsingdi", Division.DHAKA, DeliveryTier.DISTRICT_HUB, 7, "সাগর কলা ও লটকন", "সদর, মাধবদী, পলাশ"),
        DistrictInfo("manikganj", "মানিকগঞ্জ", "Manikganj", Division.DHAKA, DeliveryTier.DISTRICT_HUB, 6, "খেজুরের গুড় ও পাটালি", "সদর, সিংগাইর, সাটুরিয়া"),
        DistrictInfo("munshiganj", "মুন্সিগঞ্জ", "Munshiganj", Division.DHAKA, DeliveryTier.DISTRICT_HUB, 6, "বিক্রমপুরের পাতক্ষীর", "সদর, শ্রীনগর, টঙ্গীবাড়ী"),
        DistrictInfo("faridpur", "ফরিদপুর", "Faridpur", Division.DHAKA, DeliveryTier.DISTRICT_HUB, 8, "খেজুরের গুড় ও মিষ্টি", "সদর, ভাঙ্গা, বোয়ালমারী"),
        DistrictInfo("gopalganj", "গোপালগঞ্জ", "Gopalganj", Division.DHAKA, DeliveryTier.UNION_RELAY, 5, "রসগোল্লা ও নারিকেল নাড়ু", "সদর, টুঙ্গিপাড়া, কাশিয়ানী"),
        DistrictInfo("madaripur", "মাদারীপুর", "Madaripur", Division.DHAKA, DeliveryTier.UNION_RELAY, 5, "খেজুরের রস ও পিঠা", "সদর, শিবচর, কালকিনি"),
        DistrictInfo("rajbari", "রাজবাড়ী", "Rajbari", Division.DHAKA, DeliveryTier.UNION_RELAY, 5, "চমচম ও পদ্মার মাছ", "সদর, গোয়ালন্দ, পাংশা"),
        DistrictInfo("shariatpur", "শরীয়তপুর", "Shariatpur", Division.DHAKA, DeliveryTier.UNION_RELAY, 5, "পদ্মার তাজা ইলিশ", "সদর, জাজিরা, ভেদরগঞ্জ"),
        DistrictInfo("kishoreganj", "কিশোরগঞ্জ", "Kishoreganj", Division.DHAKA, DeliveryTier.DISTRICT_HUB, 7, "অষ্টগ্রামের পনির ও বালিশ মিষ্টি", "সদর, ভৈরব, বাজিতপুর"),

        // Chattogram Division (11)
        DistrictInfo("chattogram", "চট্টগ্রাম", "Chattogram", Division.CHATTOGRAM, DeliveryTier.EXPRESS_CITY, 28, "মেজবানি মাংস ও কালাভুনা", "আগ্রাবাদ, জিইসি, নাসিরাবাদ, পটিয়া"),
        DistrictInfo("coxsbazar", "কক্সবাজার", "Cox's Bazar", Division.CHATTOGRAM, DeliveryTier.DISTRICT_HUB, 11, "সামুদ্রিক মাছ ও লোইট্টা ফ্রাই", "কলাতলী, সদর, চকরিয়া, টেকনাফ"),
        DistrictInfo("cumilla", "কুমিল্লা", "Cumilla", Division.CHATTOGRAM, DeliveryTier.EXPRESS_CITY, 13, "মাতৃভাণ্ডারের রসমালাই", "কান্দিরপাড়, সদর, দাউদকান্দি"),
        DistrictInfo("feni", "ফেনী", "Feni", Division.CHATTOGRAM, DeliveryTier.DISTRICT_HUB, 7, "খন্ডলের মিষ্টি ও পিঠা", "সদর, ছাগলনাইয়া, দাগনভূঞা"),
        DistrictInfo("noakhali", "নোয়াখালী", "Noakhali", Division.CHATTOGRAM, DeliveryTier.DISTRICT_HUB, 8, "নারিকেল নাড়ু ও হাঁসের মাংস", "মাইজদী, চৌমুহনী, হাতিয়া"),
        DistrictInfo("brahmanbaria", "ব্রাহ্মণবাড়িয়া", "Brahmanbaria", Division.CHATTOGRAM, DeliveryTier.DISTRICT_HUB, 7, "ছানামুখী মিষ্টি", "সদর, আশুগঞ্জ, সরাইল"),
        DistrictInfo("chandpur", "চাঁদপুর", "Chandpur", Division.CHATTOGRAM, DeliveryTier.DISTRICT_HUB, 7, "চাঁদপুরের রূপালী ইলিশ", "সদর, হাজীগঞ্জ, মতলব"),
        DistrictInfo("lakshmipur", "লক্ষ্মীপুর", "Lakshmipur", Division.CHATTOGRAM, DeliveryTier.UNION_RELAY, 5, "সুপারি ও নারিকেল পিঠা", "সদর, রায়পুর, রামগঞ্জ"),
        DistrictInfo("rangamati", "রাঙ্গামাটি", "Rangamati", Division.CHATTOGRAM, DeliveryTier.UNION_RELAY, 4, "বাঁশের কোঁড়ল ও জুম ভাত", "সদর, কাপ্তাই, বাঘাইছড়ি"),
        DistrictInfo("khagrachhari", "খাগড়াছড়ি", "Khagrachhari", Division.CHATTOGRAM, DeliveryTier.UNION_RELAY, 4, "হলুদ ফুল ও পাহাড়ি আনারস", "সদর, দীঘিনালা, মাটিরাঙ্গা"),
        DistrictInfo("bandarban", "বান্দরবান", "Bandarban", Division.CHATTOGRAM, DeliveryTier.UNION_RELAY, 4, "মুন্ডি ও পাহাড়ি কমলা", "সদর, লামা, রুমা"),

        // Rajshahi Division (8)
        DistrictInfo("rajshahi", "রাজশাহী", "Rajshahi", Division.RAJSHAHI, DeliveryTier.EXPRESS_CITY, 16, "কালাভুনা ও হিমসাগর আম", "সাহেববাজার, উপশহর, বাঘা"),
        DistrictInfo("bogura", "বগুড়া", "Bogura", Division.RAJSHAHI, DeliveryTier.EXPRESS_CITY, 12, "বগুড়ার বিখ্যাত দই", "সাতমাথা, শেরপুর, শিবগঞ্জ"),
        DistrictInfo("natore", "নাটোর", "Natore", Division.RAJSHAHI, DeliveryTier.DISTRICT_HUB, 7, "নাটোরের কাঁচাগোল্লা", "সদর, সিংড়া, বড়াইগ্রাম"),
        DistrictInfo("pabna", "পাবনা", "Pabna", Division.RAJSHAHI, DeliveryTier.DISTRICT_HUB, 8, "প্যারা সন্দেশ ও ঘি", "সদর, ঈশ্বরদী, সাঁথিয়া"),
        DistrictInfo("sirajganj", "সিরাজগঞ্জ", "Sirajganj", Division.RAJSHAHI, DeliveryTier.DISTRICT_HUB, 7, "যমুনার মাছ ও দই", "সদর, শাহজাদপুর, উল্লাপাড়া"),
        DistrictInfo("naogaon", "নওগাঁ", "Naogaon", Division.RAJSHAHI, DeliveryTier.UNION_RELAY, 6, "প্যারা সন্দেশ ও নাকফজলি আম", "সদর, সাপাহার, বদলগাছী"),
        DistrictInfo("chapainawabganj", "চাঁপাইনবাবগঞ্জ", "Chapainawabganj", Division.RAJSHAHI, DeliveryTier.UNION_RELAY, 6, "কলাই রুটি ও ফজলি আম", "সদর, শিবগঞ্জ, গোমস্তাপুর"),
        DistrictInfo("joypurhat", "জয়পুরহাট", "Joypurhat", Division.RAJSHAHI, DeliveryTier.UNION_RELAY, 4, "লতি ও তাজা সবজি", "সদর, পাঁচবিবি, আক্কেলপুর"),

        // Khulna Division (10)
        DistrictInfo("khulna", "খুলনা", "Khulna", Division.KHULNA, DeliveryTier.EXPRESS_CITY, 18, "চুইঝাল গরুর মাংস", "শিববাড়ি, সোনাডাঙ্গা, দৌলতপুর"),
        DistrictInfo("jashore", "যশোর", "Jashore", Division.KHULNA, DeliveryTier.DISTRICT_HUB, 9, "জামতলার সন্দেশ ও গুড়", "সদর, বেনাপোল, ঝিকরগাছা"),
        DistrictInfo("satkhira", "সাতক্ষীরা", "Satkhira", Division.KHULNA, DeliveryTier.DISTRICT_HUB, 7, "সুন্দরবনের খাঁটি মধু ও চিংড়ি", "সদর, শ্যামনগর, তালা"),
        DistrictInfo("kushtia", "কুষ্টিয়া", "Kushtia", Division.KHULNA, DeliveryTier.DISTRICT_HUB, 8, "তিলের খাজা ও কুলফি মালাই", "সদর, কুমারখালী, ভেড়ামারা"),
        DistrictInfo("bagerhat", "বাগেরহাট", "Bagerhat", Division.KHULNA, DeliveryTier.UNION_RELAY, 5, "গলদা চিংড়ি ও নারিকেল", "সদর, মোংলা, ফকিরহাট"),
        DistrictInfo("jhenaidah", "ঝিনাইদহ", "Jhenaidah", Division.KHULNA, DeliveryTier.UNION_RELAY, 5, "কলা ও মিষ্টি পাটালি", "সদর, শৈলকুপা, কালীগঞ্জ"),
        DistrictInfo("chuadanga", "চুয়াডাঙ্গা", "Chuadanga", Division.KHULNA, DeliveryTier.UNION_RELAY, 4, "দেশী সবজি ও খেজুরের গুড়", "সদর, আলমডাঙ্গা, দর্শনা"),
        DistrictInfo("meherpur", "মেহেরপুর", "Meherpur", Division.KHULNA, DeliveryTier.UNION_RELAY, 4, "সাবিত্রী মিষ্টি ও রসকদম", "সদর, মুজিবনগর, গাংনী"),
        DistrictInfo("magura", "মাগুরা", "Magura", Division.KHULNA, DeliveryTier.UNION_RELAY, 4, "রসমালাই ও পিঠা", "সদর, শ্রীপুর, মহম্মদপুর"),
        DistrictInfo("narail", "নড়াইল", "Narail", Division.KHULNA, DeliveryTier.UNION_RELAY, 4, "খেজুর গুড় ও নকশি পিঠা", "সদর, লোহাগড়া, কালিয়া"),

        // Sylhet Division (4)
        DistrictInfo("sylhet", "সিলেট", "Sylhet", Division.SYLHET, DeliveryTier.EXPRESS_CITY, 17, "সাত রঙা চা ও সাতকরা বিফ", "জিন্দাবাজার, আম্বরখানা, উপশহর"),
        DistrictInfo("moulvibazar", "মৌলভীবাজার", "Moulvibazar", Division.SYLHET, DeliveryTier.DISTRICT_HUB, 8, "শ্রীমঙ্গলের সাত রঙা চা ও আনারস", "সদর, শ্রীমঙ্গল, কুলাউড়া"),
        DistrictInfo("habiganj", "হবিগঞ্জ", "Habiganj", Division.SYLHET, DeliveryTier.DISTRICT_HUB, 6, "পাহাড়ি লেবু ও সাতকরা", "সদর, মাধবপুর, চুনারুঘাট"),
        DistrictInfo("sunamganj", "সুনামগঞ্জ", "Sunamganj", Division.SYLHET, DeliveryTier.UNION_RELAY, 6, "হাওরের তাজা মাছ ও শুঁটকি", "সদর, তাহিরপুর, ছাতক"),

        // Barishal Division (6)
        DistrictInfo("barishal", "বরিশাল", "Barishal", Division.BARISHAL, DeliveryTier.EXPRESS_CITY, 14, "ইলিশ ভাজা ও বালাম চাল", "সদর রোড, নথুল্লাবাদ, বানারীপাড়া"),
        DistrictInfo("bhola", "ভোলা", "Bhola", Division.BARISHAL, DeliveryTier.UNION_RELAY, 6, "মহিষের দই ও তাজা ইলিশ", "সদর, চরফ্যাশন, লালমোহন"),
        DistrictInfo("patuakhali", "পটুয়াখালী", "Patuakhali", Division.BARISHAL, DeliveryTier.UNION_RELAY, 6, "কুয়াকাটার সামুদ্রিক মাছ", "সদর, কুয়াকাটা, কলাপাড়া"),
        DistrictInfo("pirojpur", "পিরোজপুর", "Pirojpur", Division.BARISHAL, DeliveryTier.UNION_RELAY, 5, "স্বরূপকাঠির পেয়ারা ও আমড়া", "সদর, নেছারাবাদ, মঠবাড়িয়া"),
        DistrictInfo("jhalokathi", "ঝালকাঠি", "Jhalokathi", Division.BARISHAL, DeliveryTier.UNION_RELAY, 4, "শীতল পাটি ও পেয়ারা জেলি", "সদর, নলছিটি, রাজাপুর"),
        DistrictInfo("barguna", "বরগুনা", "Barguna", Division.BARISHAL, DeliveryTier.UNION_RELAY, 4, "ইলিশ ও চুইয়া পিঠা", "সদর, আমতলী, পাথরঘাটা"),

        // Rangpur Division (8)
        DistrictInfo("rangpur", "রংপুর", "Rangpur", Division.RANGPUR, DeliveryTier.EXPRESS_CITY, 15, "হাড়িভাঙ্গা আম ও সিদল ভর্তা", "জাহাজ কোম্পানি, সদর, পীরগঞ্জ"),
        DistrictInfo("dinajpur", "দিনাজপুর", "Dinajpur", Division.RANGPUR, DeliveryTier.DISTRICT_HUB, 9, "কাটারিভোগ চাল ও বেদানা লিচু", "সদর, বিরামপুর, পার্বতীপুর"),
        DistrictInfo("thakurgaon", "ঠাকুরগাঁও", "Thakurgaon", Division.RANGPUR, DeliveryTier.UNION_RELAY, 5, "সূর্যপুরী আম ও দই", "সদর, পীরগঞ্জ, রানীশংকৈল"),
        DistrictInfo("panchagarh", "পঞ্চগড়", "Panchagarh", Division.RANGPUR, DeliveryTier.UNION_RELAY, 5, "অর্গানিক চা ও আখের গুড়", "সদর, তেঁতুলিয়া, দেবীগঞ্জ"),
        DistrictInfo("nilphamari", "নীলফামারী", "Nilphamari", Division.RANGPUR, DeliveryTier.UNION_RELAY, 6, "সৈয়দপুরের মিষ্টি ও কলা", "সদর, সৈয়দপুর, ডোমার"),
        DistrictInfo("gaibandha", "গাইবান্ধা", "Gaibandha", Division.RANGPUR, DeliveryTier.UNION_RELAY, 5, "রসমঞ্জুরী মিষ্টি", "সদর, গোবিন্দগঞ্জ, সুন্দরগঞ্জ"),
        DistrictInfo("kurigram", "কুড়িগ্রাম", "Kurigram", Division.RANGPUR, DeliveryTier.UNION_RELAY, 5, "ক্ষীরমোহন ও নদীর মাছ", "সদর, উলিপুর, নাগেশ্বরী"),
        DistrictInfo("lalmonirhat", "লালমনিরহাট", "Lalmonirhat", Division.RANGPUR, DeliveryTier.UNION_RELAY, 4, "ভুট্টার পিঠা ও দেশী আলু", "সদর, হাতীবান্ধা, পাটগ্রাম"),

        // Mymensingh Division (4)
        DistrictInfo("mymensingh", "ময়মনসিংহ", "Mymensingh", Division.MYMENSINGH, DeliveryTier.EXPRESS_CITY, 15, "মুক্তাগাছার মণ্ডা", "গাঙ্গিনারপাড়, সদর, মুক্তাগাছা"),
        DistrictInfo("jamalpur", "জামালপুর", "Jamalpur", Division.MYMENSINGH, DeliveryTier.DISTRICT_HUB, 6, "হাতে কাটা সেমাই ও পিঠা", "সদর, সরিষাবাড়ী, ইসলামপুর"),
        DistrictInfo("sherpur", "শেরপুর", "Sherpur", Division.MYMENSINGH, DeliveryTier.UNION_RELAY, 5, "তুলসীমালা চাল ও ছানার পায়েস", "সদর, নকলা, নালিতাবাড়ী"),
        DistrictInfo("netrokona", "নেত্রকোণা", "Netrokona", Division.MYMENSINGH, DeliveryTier.UNION_RELAY, 5, "নেত্রকোণার বালিশ মিষ্টি", "সদর, মোহনগঞ্জ, দুর্গাপুর"),
    )

    val totalHubs: Int = all.sumOf { it.hubsCount }
    val defaultDistrict: DistrictInfo = all.first()

    fun byId(id: String): DistrictInfo = all.find { it.id == id } ?: defaultDistrict

    fun search(query: String, division: Division? = null): List<DistrictInfo> {
        val q = query.trim().lowercase()
        return all.filter { d ->
            val matchesDiv = division == null || d.division == division
            val matchesQuery = q.isEmpty() ||
                d.nameBn.contains(q) ||
                d.nameEn.lowercase().contains(q) ||
                d.division.nameBn.contains(q) ||
                d.famousFoodBn.contains(q) ||
                d.upazilaSampleBn.contains(q)
            matchesDiv && matchesQuery
        }
    }
}
