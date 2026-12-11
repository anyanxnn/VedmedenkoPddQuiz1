package com.example.vedmedenkopddquiz.data

import com.example.vedmedenkopddquiz.model.Sign
import com.example.vedmedenkopddquiz.model.SignCategory

/**
 * Встроенный набор знаков. Он используется, когда нет доступа к сети,
 * и служит основой для вопросов викторины.
 */
object SignCatalog {

    val signs: List<Sign> = listOf(
        Sign(
            code = "no_entry",
            number = "3.1",
            name = "Въезд запрещён",
            category = SignCategory.PROHIBITING,
            description = "Запрещает въезд всех транспортных средств. Действует со стороны дороги, перед которой установлен.",
            drawableName = "sign_no_entry",
        ),
        Sign(
            code = "give_way",
            number = "2.4",
            name = "Уступите дорогу",
            category = SignCategory.PRIORITY,
            description = "Водитель должен уступить дорогу транспорту, движущемуся по пересекаемой дороге.",
            drawableName = "sign_give_way",
        ),
        Sign(
            code = "main_road",
            number = "2.1",
            name = "Главная дорога",
            category = SignCategory.PRIORITY,
            description = "Обозначает дорогу, на которой предоставлено право преимущественного проезда нерегулируемых перекрёстков.",
            drawableName = "sign_main_road",
        ),
        Sign(
            code = "crossing",
            number = "5.19.1",
            name = "Пешеходный переход",
            category = SignCategory.SPECIAL,
            description = "Обозначает место перехода дороги. Водитель обязан уступить дорогу пешеходам, переходящим проезжую часть.",
            drawableName = "sign_crossing",
        ),
        Sign(
            code = "no_traffic",
            number = "3.2",
            name = "Движение запрещено",
            category = SignCategory.PROHIBITING,
            description = "Запрещает движение всех транспортных средств на участке дороги или территории.",
            drawableName = "sign_no_traffic",
        ),
        Sign(
            code = "straight",
            number = "4.1.1",
            name = "Движение прямо",
            category = SignCategory.MANDATORY,
            description = "Разрешает движение только прямо. Поворот направо или налево запрещён.",
            drawableName = "sign_straight",
        ),
        Sign(
            code = "right",
            number = "4.1.2",
            name = "Движение направо",
            category = SignCategory.MANDATORY,
            description = "Предписывает двигаться только направо.",
            drawableName = "sign_right",
        ),
        Sign(
            code = "danger",
            number = "1.33",
            name = "Прочие опасности",
            category = SignCategory.WARNING,
            description = "Предупреждает об участке дороги с опасностью, не обозначенной другими знаками.",
            drawableName = "sign_danger",
        ),
        Sign(
            code = "parking",
            number = "6.4",
            name = "Парковка",
            category = SignCategory.INFO,
            description = "Обозначает место, где разрешена стоянка транспортных средств.",
            drawableName = "sign_parking",
        ),
        Sign(
            code = "no_parking",
            number = "3.28",
            name = "Стоянка запрещена",
            category = SignCategory.PROHIBITING,
            description = "Запрещает стоянку транспортных средств на указанном участке дороги.",
            drawableName = "sign_no_parking",
        ),
        Sign(
            code = "speed_60",
            number = "3.24",
            name = "Ограничение максимальной скорости",
            category = SignCategory.PROHIBITING,
            description = "Запрещает движение со скоростью выше той, что указана на знаке.",
            drawableName = "sign_speed_60",
        ),
        Sign(
            code = "children",
            number = "1.23",
            name = "Дети",
            category = SignCategory.WARNING,
            description = "Предупреждает о возможном появлении детей на проезжей части.",
            drawableName = "sign_children",
        ),
        Sign(
            code = "bus_stop",
            number = "5.16",
            name = "Место остановки автобуса",
            category = SignCategory.SPECIAL,
            description = "Обозначает остановку автобуса и (или) троллейбуса.",
            drawableName = "sign_bus_stop",
        ),
        Sign(
            code = "pedestrian_path",
            number = "4.5.1",
            name = "Пешеходная дорожка",
            category = SignCategory.MANDATORY,
            description = "Разрешает движение только пешеходам.",
            drawableName = "sign_pedestrian_path",
        ),
        Sign(
            code = "roundabout",
            number = "4.3",
            name = "Круговое движение",
            category = SignCategory.MANDATORY,
            description = "Предписывает движение по кругу в указанном направлении.",
            drawableName = "sign_roundabout",
        ),
        Sign(
            code = "road_works",
            number = "1.25",
            name = "Дорожные работы",
            category = SignCategory.WARNING,
            description = "Предупреждает о дорожных работах на участке дороги.",
            drawableName = "sign_road_works",
        ),
    )

    val byCode: Map<String, Sign> = signs.associateBy { it.code }
    val byNumber: Map<String, Sign> = signs.associateBy { it.number }
}
