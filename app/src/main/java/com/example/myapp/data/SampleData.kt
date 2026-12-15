package com.example.myapp.data

import com.example.myapp.domain.FinanceData

/** Dữ liệu mẫu cho tài khoản mới. */
val SampleData = FinanceData(
    wallets = listOf(
        Wallet("cash", "Tiền mặt", 2_350_000, "cash"),
        Wallet("vcb", "Vietcombank", 14_100_000, "bank"),
        Wallet("momo", "MoMo", 2_000_000, "wallet"),
    ),
    txns = listOf(
        Txn(1, "Bún chả Hàng Mành", "food", "cash", amount = 65_000, type = TxType.EXPENSE, day = 20261207),
        Txn(2, "Highlands Coffee", "food", "momo", amount = 59_000, type = TxType.EXPENSE, day = 20261207),
        Txn(3, "Lương tháng 12", "salary", "vcb", amount = 12_000_000, type = TxType.INCOME, day = 20261205),
        Txn(4, "Grab đi làm", "transport", "momo", amount = 42_000, type = TxType.EXPENSE, day = 20261205),
        Txn(5, "Chuyển sang MoMo", "transfer", "vcb", toWalletId = "momo", amount = 500_000, type = TxType.TRANSFER, day = 20261205),
        Txn(6, "Ăn tối cùng nhóm", "food", "vcb", amount = 1_126_000, type = TxType.EXPENSE, day = 20261204),
        Txn(7, "Tiền điện tháng 11", "bills", "vcb", amount = 850_000, type = TxType.EXPENSE, day = 20261203),
        Txn(8, "Đổ xăng", "transport", "cash", amount = 358_000, type = TxType.EXPENSE, day = 20261203),
        Txn(9, "Uniqlo", "shopping", "vcb", amount = 400_000, type = TxType.EXPENSE, day = 20261203),
        Txn(10, "Giày thể thao", "shopping", "vcb", amount = 2_100_000, type = TxType.EXPENSE, day = 20261202),
        Txn(11, "Đi chợ tuần", "food", "cash", amount = 800_000, type = TxType.EXPENSE, day = 20261202),
        Txn(12, "Vé tháng xe buýt", "transport", "cash", amount = 400_000, type = TxType.EXPENSE, day = 20261201),
        Txn(13, "Siêu thị", "food", "momo", amount = 500_000, type = TxType.EXPENSE, day = 20261201),
        Txn(14, "Internet", "bills", "vcb", amount = 130_000, type = TxType.EXPENSE, day = 20261201),
    ),
    budgets = listOf(
        Budget("food", 3_000_000),
        Budget("transport", 2_000_000),
        Budget("shopping", 2_000_000),
    ),
    goals = listOf(
        Goal("Quỹ du lịch Nhật", 20_000_000, 7_500_000),
        Goal("Mua laptop", 25_000_000, 11_000_000),
    ),
    groups = listOf(
        Group(
            "dalat", "Đi Đà Lạt",
            listOf(Member("m1", "An"), Member("m2", "Bình"), Member("m3", "Chi")),
            listOf(
                GroupExpense(1, "Tiền xe", "m1", 600_000, listOf("m1", "m2", "m3")),
                GroupExpense(2, "Ăn trưa", "m2", 300_000, listOf("m1", "m2", "m3")),
            ),
        ),
        Group(
            "tro", "Nhà trọ",
            listOf(Member("m1", "An"), Member("m4", "Dũng")),
            listOf(GroupExpense(3, "Tiền điện nước", "m4", 420_000, listOf("m1", "m4"))),
        ),
    ),
)
