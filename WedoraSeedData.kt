package com.example.data

import com.example.R
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusConfirmed
import com.example.ui.theme.StatusPending

object WedoraSeedData {
    val venues: List<VenueItem> = listOf(
        VenueItem(
            id = "nile_pearl",
            name = "قاعة لؤلؤة النيل الملكية",
            shortLocation = "كورنيش المحمودية، كفر الدوار · 450 ضيف",
            fullAddress = "كورنيش المحمودية، وسط كفر الدوار، البحيرة",
            badgeText = "معتمد من WEDORA",
            badgeIsVerified = true,
            capacityGuests = 450,
            styleLabel = "مغلقة + تراس",
            availabilityLabel = "متاحة قريباً",
            rating = 4.9,
            reviewCount = 128,
            goldPrice = 45000,
            royalPrice = 68000,
            goldInclusions = listOf(
                "تجهيز القاعة والكوشة والإضاءة المعمارية الكاملة",
                "بوفيه ضيافة لـ 300 ضيف مع طاقم خدمة معتمد",
                "منسق ميداني من WEDORA طوال يوم الحفل"
            ),
            royalInclusions = listOf(
                "تجهيز ملكي فاخر مع كوشة مخصصة وزينة ورد طبيعي",
                "تصوير فوتوغرافي وفيديو سينمائي مع استوديو عدسة النخبة",
                "بوفيه فاخر لـ 450 ضيف ومنسق ميداني مخصص طوال اليوم"
            ),
            previewDates = listOf(
                "الخميس 24 ديسمبر · 6:00 م",
                "السبت 26 ديسمبر · 4:30 م",
                "الأحد 27 ديسمبر · 7:30 م"
            ),
            imageRes = R.drawable.img_venue_grand_hall_1797971119645
        ),
        VenueItem(
            id = "palace_garden",
            name = "حديقة ليالي القصر المفتوحة",
            shortLocation = "طريق الإسكندرية الزراعي · 320 ضيف",
            fullAddress = "طريق الإسكندرية الزراعي، مدخل كفر الدوار",
            badgeText = "أوبن إير",
            badgeIsVerified = false,
            capacityGuests = 320,
            styleLabel = "حديقة مفتوحة",
            availabilityLabel = "متاحة هذا الشهر",
            rating = 4.8,
            reviewCount = 86,
            goldPrice = 34500,
            royalPrice = 52000,
            goldInclusions = listOf(
                "تجهيز الحديقة المفتوحة وإضاءة الفييري لايت الكاملة",
                "برجولا زفاف بيضاء مكسوة بالورود الطبيعية",
                "طاقم ضيافة وتنظيم مداخل ومواقف السيارات"
            ),
            royalInclusions = listOf(
                "تجهيز الحديقة مع جلسات لاونج VIP وعشاء مفتوح",
                "تغطية تصوير سينمائي ليلية + درع إضاءة خارجي",
                "منسق ميداني من WEDORA من الساعة 3 عصراً حتى الختام"
            ),
            previewDates = listOf(
                "الجمعة 25 ديسمبر · 4:30 م",
                "الثلاثاء 29 ديسمبر · 6:00 م"
            ),
            imageRes = R.drawable.img_venue_garden_outdoor_1797971121435
        )
    )

    val photographer = PhotoServiceItem(
        id = "elite_lens",
        switchLabel = "استوديو عدسة النخبة",
        title = "استوديو عدسة النخبة",
        subtitle = "فوتو + فيديو سينمائي",
        description = "تغطية فوتوغرافية وسينمائية متكاملة لحفلات الزفاف وجلسات ما قبل الزفاف في كفر الدوار والإسكندرية.",
        badgeText = "فريق تصوير معتمد",
        rating = 4.9,
        reviewCount = 94,
        priceLabelShort = "تبدأ من 8,500 ج.م",
        price = 8500,
        attr1Label = "الفريق",
        attr1Value = "2 مصور + فيديو",
        attr2Label = "التسليم",
        attr2Value = "ألبوم + رقمي",
        attr3Label = "التغطية",
        attr3Value = "يوم كامل",
        inclusions = listOf(
            "150 صورة معدلة باحترافية + تسليم النسخة الرقمية",
            "فيديو سينمائي قصير (Reels) + برومو الزفاف",
            "ألبوم طباعة فاخرة مقاس 30×40 سم"
        ),
        isLocation = false,
        imageRes = R.drawable.img_photographer_editorial_1797971122494
    )

    val shootLocation = PhotoServiceItem(
        id = "jasmine_villa",
        switchLabel = "فيلا الياسمين (لوكيشن)",
        title = "فيلا الياسمين للتصوير",
        subtitle = "جلسات تصوير قبل الزفاف",
        description = "حديقة كلاسيكية وأقواس حجرية بإضاءة طبيعية مثالية لجلسات التصوير الخاصة والسيشن قبل الزفاف.",
        badgeText = "لوكيشن تصوير خارجي",
        rating = 4.8,
        reviewCount = 67,
        priceLabelShort = "2,200 ج.م / ساعتين",
        price = 2200,
        attr1Label = "الطراز",
        attr1Value = "حديقة + قصر",
        attr2Label = "المرافق",
        attr2Value = "غرفة تجهيز",
        attr3Label = "المدة",
        attr3Value = "ساعتان",
        inclusions = listOf(
            "تصريح تصوير خاص لمدة ساعتين مع الخصوصية الكاملة",
            "غرفة مكيفة لتجهيز العروسين وتبديل الملابس",
            "إضاءة مسائية وإمكانية التصوير في 6 زوايا مختلفة"
        ),
        isLocation = true,
        imageRes = R.drawable.img_photoshoot_villa_1797971122316
    )

    val initialContracts = listOf(
        ContractEntity(
            code = "#CON-2026-114",
            title = "قاعة لؤلؤة النيل الملكية",
            clientName = "أحمد محمود",
            subtitle = "الباقة الذهبية · 300 ضيف",
            totalAmount = 45000,
            paidAmount = 12000,
            statusId = ContractStatus.CONFIRMED.id,
            targetEntityId = "nile_pearl",
            isPhotoService = false,
            eventDate = "15 يناير 2027",
            createdAt = 100L
        ),
        ContractEntity(
            code = "#CON-2026-119",
            title = "استوديو عدسة النخبة",
            clientName = "كريم عادل",
            subtitle = "تصوير زفاف + سيشن فيلا الياسمين",
            totalAmount = 8500,
            paidAmount = 3000,
            statusId = ContractStatus.IN_PROGRESS.id,
            targetEntityId = "elite_lens",
            isPhotoService = true,
            eventDate = "15 يناير 2027",
            createdAt = 90L
        ),
        ContractEntity(
            code = "#CON-2026-115",
            title = "الباقة الملكية — قاعة لؤلؤة النيل",
            clientName = "سارة خالد",
            subtitle = "الباقة الملكية + تصوير · 350 ضيف",
            totalAmount = 68000,
            paidAmount = 68000,
            statusId = ContractStatus.EXECUTING.id,
            targetEntityId = "nile_pearl",
            isPhotoService = false,
            eventDate = "22 ديسمبر 2026",
            createdAt = 80L
        )
    )

    val initialPayments = listOf(
        PaymentEntity(
            title = "دفعة عربون القاعة",
            meta = "18 ديسمبر 2026 · فوري / تحويل",
            amount = 12000,
            createdAt = 200L
        ),
        PaymentEntity(
            title = "دفعة عربون استوديو التصوير",
            meta = "12 ديسمبر 2026 · تحويل بنكي",
            amount = 3000,
            createdAt = 100L
        )
    )

    val initialProviderRequests = listOf(
        ProviderRequestEntity(
            code = "#WD-4092",
            clientAndPackage = "أحمد محمود · الباقة الذهبية",
            scheduleText = "معاينة: 24 ديسمبر · 6:00 م",
            guestText = "300 ضيف",
            priceText = null,
            noteText = null,
            statusId = RequestStatus.PENDING.id,
            sortOrder = 0
        ),
        ProviderRequestEntity(
            code = "#WD-4088",
            clientAndPackage = "سارة خالد · الباقة الملكية",
            scheduleText = "حفل زفاف: 15 يناير 2027",
            guestText = null,
            priceText = "68,000 ج.م",
            noteText = null,
            statusId = RequestStatus.CONFIRMED.id,
            sortOrder = 1
        ),
        ProviderRequestEntity(
            code = "#WD-4081",
            clientAndPackage = "كريم عادل · جلسة تصوير",
            scheduleText = "معاينة: 27 ديسمبر · 4:30 م",
            guestText = null,
            priceText = null,
            noteText = "بانتظار تأكيد توفر فريق الإضاءة الإضافي.",
            statusId = RequestStatus.ATTENTION.id,
            sortOrder = 2
        )
    )

    val initialFieldTasks = listOf(
        FieldTaskEntity(
            id = "task_1",
            title = "فحص الإضاءة والصوت والكوشة",
            subtitle = "تم التأكيد الساعة 4:15 م",
            isDone = true,
            sortOrder = 0
        ),
        FieldTaskEntity(
            id = "task_2",
            title = "وصول فريق استوديو عدسة النخبة",
            subtitle = "تم التأكيد الساعة 5:00 م",
            isDone = true,
            sortOrder = 1
        ),
        FieldTaskEntity(
            id = "task_3",
            title = "جاهزية بوفيه الضيافة لـ 350 ضيف",
            subtitle = "تم التأكيد الساعة 5:30 م",
            isDone = true,
            sortOrder = 2
        ),
        FieldTaskEntity(
            id = "task_4",
            title = "تسوية المستحقات الختامية وإغلاق الحفل",
            subtitle = "مجدولة الساعة 11:15 م",
            isDone = false,
            sortOrder = 3
        )
    )

    val notifications = listOf(
        NotificationItem(
            id = "n1",
            title = "تم تأكيد عقد قاعة لؤلؤة النيل",
            subtitle = "تم استلام دفعة العربون 12,000 ج.م وتوثيق العقد #CON-2026-114.",
            timeLabel = "منذ ساعة",
            isUnread = true,
            statusColor = StatusConfirmed
        ),
        NotificationItem(
            id = "n2",
            title = "تذكير بموعد المعاينة القريب",
            subtitle = "الخميس 24 ديسمبر الساعة 6:00 م مع المنسق كريم طارق.",
            timeLabel = "منذ 3 ساعات",
            isUnread = true,
            statusColor = StatusPending
        ),
        NotificationItem(
            id = "n3",
            title = "تحديث فريق استوديو عدسة النخبة",
            subtitle = "تم جدولة سيشن فيلا الياسمين ضمن باقة الزفاف الملكية.",
            timeLabel = "أمس",
            isUnread = true,
            statusColor = StatusCompleted
        )
    )

    val userContractCodes = setOf("#CON-2026-114", "#CON-2026-119")
}
