package com.example.myapp.domain

import java.util.Calendar
import java.util.GregorianCalendar

enum class ReportPeriod(val label: String) {
    WEEK("Tuần"),
    MONTH("Tháng"),
    YEAR("Năm")
}

data class DateRange(
    val startDate: Int,
    val endDate: Int
) {

    init {
        require(FinanceDate.isValid(startDate)) {
            "Ngày bắt đầu không hợp lệ"
        }

        require(FinanceDate.isValid(endDate)) {
            "Ngày kết thúc không hợp lệ"
        }

        require(startDate <= endDate) {
            "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc"
        }
    }

    fun containsDate(date: Int): Boolean {
        return date in startDate..endDate
    }
}

object ReportDateUtils {

    // Chuyển Calendar sang YYYYMMDD
    private fun toDate(calendar: Calendar): Int {

        val year = calendar.get(Calendar.YEAR)

        val month = calendar.get(Calendar.MONTH) + 1

        val day = calendar.get(Calendar.DAY_OF_MONTH)

        return year * 10000 + month * 100 + day
    }

    // Chuyển YYYYMMDD sang Calendar
    private fun toCalendar(date: Int): Calendar {

        require(FinanceDate.isValid(date)) {
            "Ngày không hợp lệ"
        }

        return GregorianCalendar().apply {
            clear()

            set(
                FinanceDate.year(date),
                FinanceDate.month(date) - 1,
                FinanceDate.day(date),
                12,
                0
            )

            firstDayOfWeek = Calendar.MONDAY
        }
    }

    // Xác định khoảng thời gian báo cáo
    fun getRange(
        period: ReportPeriod,
        date: Int = FinanceDate.today(),
        offset: Int = 0
    ): DateRange {

        val calendar = toCalendar(date)

        when (period) {

            ReportPeriod.WEEK -> {

                val dayOfWeek = calendar.get(
                    Calendar.DAY_OF_WEEK
                )

                val daysFromMonday = (
                        dayOfWeek - Calendar.MONDAY + 7
                        ) % 7

                calendar.add(
                    Calendar.DAY_OF_MONTH,
                    -daysFromMonday
                )

                calendar.add(
                    Calendar.WEEK_OF_YEAR,
                    offset
                )
            }

            ReportPeriod.MONTH -> {

                calendar.set(
                    Calendar.DAY_OF_MONTH,
                    1
                )

                calendar.add(
                    Calendar.MONTH,
                    offset
                )
            }

            ReportPeriod.YEAR -> {

                calendar.set(
                    Calendar.DAY_OF_YEAR,
                    1
                )

                calendar.add(
                    Calendar.YEAR,
                    offset
                )
            }
        }

        val startDate = toDate(calendar)

        // Chuyển sang đầu kỳ tiếp theo
        when (period) {

            ReportPeriod.WEEK -> {
                calendar.add(Calendar.DAY_OF_MONTH, 7)
            }

            ReportPeriod.MONTH -> {
                calendar.add(Calendar.MONTH, 1)
            }

            ReportPeriod.YEAR -> {
                calendar.add(Calendar.YEAR, 1)
            }
        }

        // Lùi lại một ngày để lấy cuối kỳ hiện tại
        calendar.add(Calendar.DAY_OF_MONTH, -1)

        val endDate = toDate(calendar)

        return DateRange(
            startDate = startDate,
            endDate = endDate
        )
    }

    // Tạo tiêu đề báo cáo
    fun getTitle(
        period: ReportPeriod,
        range: DateRange
    ): String {

        return when (period) {

            ReportPeriod.WEEK -> {
                "${FinanceDate.format(range.startDate)}" +
                        " - ${FinanceDate.format(range.endDate)}"
            }

            ReportPeriod.MONTH -> {

                val month = FinanceDate.month(range.startDate)

                val year = FinanceDate.year(range.startDate)

                "Tháng $month/$year"
            }

            ReportPeriod.YEAR -> {
                "Năm ${FinanceDate.year(range.startDate)}"
            }
        }
    }
}