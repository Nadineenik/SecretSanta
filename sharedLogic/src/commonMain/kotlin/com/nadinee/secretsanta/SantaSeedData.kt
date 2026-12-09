package com.nadinee.secretsanta

object SantaSeedData {
    val initialEvents: List<SantaEvent> = listOf(
        SantaEvent(
            id = "office-design",
            title = "Офисный Санта · Дизайн",
            shortDate = "25 дек",
            fullDate = "25 декабря 2026",
            budget = 2000,
            status = EventStatus.DRAWN,
            isFeatured = true,
            currentUserId = "me-office",
            inviteCode = "DESIGN-2026",
            participants = listOf(
                Participant(
                    id = "anya-sokolova",
                    name = "Аня Соколова",
                    initials = "АС",
                    role = "Продуктовый дизайнер",
                    isOrganizer = true,
                    wishlistFilled = true,
                    wishes = listOf(
                        "Термокружка тёмно-зелёного цвета (350 мл)",
                        "Настольная лампа с тёплым светом",
                        "Книга по типографике или блокнот в точку",
                    ),
                    avoidNote = "Не дарить: сладкое с орехами",
                    avatarToneIndex = 0,
                ),
                Participant(
                    id = "me-office",
                    name = "Вы (Организатор)",
                    initials = "Я",
                    role = "UI/UX дизайнер",
                    wishlistFilled = true,
                    wishes = listOf("Термокружка для кофе", "Книга «Живая типографика»"),
                    avatarToneIndex = 1,
                ),
                Participant("o-3", "Дима Ковалёв", "ДК", wishlistFilled = true, wishes = listOf("Кофе в зёрнах"), avatarToneIndex = 2),
                Participant("o-4", "Лена Морозова", "ЛМ", wishlistFilled = true, wishes = listOf("Скетчбук А5"), avatarToneIndex = 3),
            ),
            assignments = listOf(
                Assignment(giverId = "me-office", receiverId = "anya-sokolova"),
                Assignment(giverId = "anya-sokolova", receiverId = "o-3"),
                Assignment(giverId = "o-3", receiverId = "o-4"),
                Assignment(giverId = "o-4", receiverId = "me-office"),
            ),
        ),
        SantaEvent(
            id = "uni-friends",
            title = "Друзья с универа",
            shortDate = "28 дек",
            fullDate = "28 декабря 2026",
            budget = 1500,
            status = EventStatus.COLLECTING,
            currentUserId = "u-1",
            inviteCode = "UNI-2026",
            participants = listOf(
                Participant("u-1", "Аня Соколова", "АС", role = "Организатор", isOrganizer = true, wishlistFilled = true, wishes = listOf("Термокружка", "Носки", "Книга"), avatarToneIndex = 0),
                Participant("u-2", "Дима Ковалёв", "ДК", wishlistFilled = true, wishes = listOf("Кофе", "Настолка", "Плед"), avatarToneIndex = 1),
                Participant("u-3", "Лена Морозова", "ЛМ", wishlistFilled = true, wishes = listOf("Скетчбук", "Улун"), avatarToneIndex = 2),
                Participant("u-4", "Маша Волкова", "МВ", wishlistFilled = true, wishes = listOf("Гуаша", "Бомбочки", "Тарелка", "Чехов"), avatarToneIndex = 3),
                Participant("u-5", "Илья Петров", "ИП", wishlistFilled = false, avatarToneIndex = 4),
                Participant("u-6", "Оля Соловьёва", "ОС", wishlistFilled = true, wishes = listOf("Варежки", "Пряник"), avatarToneIndex = 1),
                Participant("u-7", "Максим Орлов", "МО", wishlistFilled = true, wishes = listOf("Лампа", "Бутылка", "Шоколад"), avatarToneIndex = 2),
                Participant("u-8", "Кирилл Зайцев", "КЗ", wishlistFilled = false, avatarToneIndex = 4),
            ),
            exclusions = listOf(
                PairExclusion(id = "ex-1", participantAId = "u-1", participantBId = "u-2"),
            ),
        ),
        SantaEvent(
            id = "family-ny",
            title = "Семья на Новый год",
            shortDate = "31 дек",
            fullDate = "31 декабря 2026",
            budget = 3000,
            status = EventStatus.DRAWN,
            currentUserId = "f-1",
            giftPurchased = true,
            inviteCode = "FAMILY-2026",
            participants = listOf(
                Participant("f-1", "Вы", "Я", isOrganizer = true, wishlistFilled = true, wishes = listOf("Книга"), avatarToneIndex = 0),
                Participant("f-2", "Мама (Елена)", "МЕ", role = "Любительница уютного чаепития", wishlistFilled = true, wishes = listOf("Льняная скатерть", "Травяной чай", "Плед"), avoidNote = "Не дарить: духи", avatarToneIndex = 1),
                Participant("f-3", "Папа (Андрей)", "ПА", wishlistFilled = true, wishes = listOf("Термос"), avatarToneIndex = 2),
            ),
            assignments = listOf(
                Assignment("f-1", "f-2"),
                Assignment("f-2", "f-3"),
                Assignment("f-3", "f-1"),
            ),
        ),
        SantaEvent(
            id = "book-club",
            title = "Книжный клуб",
            shortDate = "29 дек",
            fullDate = "29 декабря 2026",
            budget = 1200,
            status = EventStatus.COLLECTING,
            currentUserId = "b-1",
            inviteCode = "BOOKS-2026",
            participants = listOf(
                Participant("b-1", "Вы", "Я", role = "Организатор", isOrganizer = true, wishlistFilled = true, wishes = listOf("Книга"), avatarToneIndex = 0),
                Participant("b-2", "София Лебедева", "СЛ", wishlistFilled = true, wishes = listOf("Латунная закладка", "Роман"), avatarToneIndex = 1),
                Participant("b-3", "Артём Громов", "АГ", wishlistFilled = true, wishes = listOf("Лампа для чтения"), avatarToneIndex = 2),
                Participant("b-4", "Полина Новикова", "ПН", wishlistFilled = true, wishes = listOf("Шоппер"), avatarToneIndex = 3),
                Participant("b-5", "Егор Власов", "ЕВ", wishlistFilled = false, avatarToneIndex = 4),
            ),
        ),
    )

    val initialWishlist: List<WishlistItem> = listOf(
        WishlistItem("w-1", "Термокружка для кофе", "Матовая, желательно тёмно-зелёная или чёрная, 350 мл", 1400),
        WishlistItem("w-2", "Книга «Живая типографика»", "Можно в мягкой обложке или подарочное издание", 1800),
        WishlistItem("w-3", "Тёплые шерстяные носки", "Размер 42, с зимним узором", 800),
    )

    const val INITIAL_AVOID_NOTE: String = "Сладкое с орехами и ароматические свечи"
}
