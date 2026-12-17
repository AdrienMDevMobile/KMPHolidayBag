package m.adrien.kmpholiday.data.impl

import m.adrien.kmpholiday.data.HolidayReminderFrameworkData
import m.adrien.kmpholiday.data.ItemInBagData
import m.adrien.kmpholiday.domain.HolidayCategory
import m.adrien.kmpholiday.view.holidayBag.component.ItemInBag

internal object StaticDatas {
    val listOfHolidayBagReminder = listOf(
        HolidayReminderFrameworkData(
            name = "Plage",
            id = "1",
            category = HolidayCategory.Beach,
            items = listOf(
                ItemInBagData(
                    name = "Crême solaire",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Serviette",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Maillot de bain",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Tongs",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Casquette",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "T shirt",
                    isDayIndependant = false,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Slips",
                    isDayIndependant = false,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Chaussettes",
                    isDayIndependant = false,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Short",
                    isDayIndependant = true,
                    quantity = 2,
                ),
                ItemInBagData(
                    name = "Pantalon",
                    isDayIndependant = true,
                    quantity = 2,
                ),
                ItemInBagData(
                    name = "Affaire de sport",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Chaussure supplementaire",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Gourde",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Belle tenue",
                    isDayIndependant = true,
                    quantity = 1,
                ),
            )
        ),
        HolidayReminderFrameworkData(
            name = "Week end Danse",
            id = "2",
            category = HolidayCategory.Dance,
            items = listOf(
                ItemInBagData(
                    name = "Chaussure danse",
                    isDayIndependant = false,
                    quantity = 2,
                ),
                ItemInBagData(
                    name = "Cahier danse",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Gourde",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "T shirt danse",
                    isDayIndependant = false,
                    quantity = 2,
                ),
                ItemInBagData(
                    name = "Casquette",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "T shirt visite",
                    isDayIndependant = false,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Slips",
                    isDayIndependant = false,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Chaussettes",
                    isDayIndependant = false,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Pantalon",
                    isDayIndependant = false,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Affaire de sport",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Belle tenue",
                    isDayIndependant = true,
                    quantity = 1,
                ),
            )
        ),
        HolidayReminderFrameworkData(
            name = "Ski",
            id = "3",
            category = HolidayCategory.Ski,
            items = listOf(
                ItemInBagData(
                    name = "Lunettes de ski",
                    isDayIndependant = false,
                    quantity = 2,
                ),
                ItemInBagData(
                    name = "Lunettes de soleil",
                    isDayIndependant = false,
                    quantity = 2,
                ),
                ItemInBagData(
                    name = "Vetements de ski",
                    isDayIndependant = false,
                    quantity = 2,
                ),
                ItemInBagData(
                    name = "Crême solaire",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Serviette",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Tenue pour douche",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Tongs",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Casquette",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "T shirt",
                    isDayIndependant = false,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Slips",
                    isDayIndependant = false,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Chaussettes",
                    isDayIndependant = false,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Pantalon",
                    isDayIndependant = true,
                    quantity = 2,
                ),
                ItemInBagData(
                    name = "Chaussure supplementaire",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Gourde",
                    isDayIndependant = true,
                    quantity = 1,
                ),
                ItemInBagData(
                    name = "Belle tenue",
                    isDayIndependant = true,
                    quantity = 1,
                ),
            )
        ),
    )
}