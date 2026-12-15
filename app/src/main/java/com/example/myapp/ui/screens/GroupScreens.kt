@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.myapp.ui.screens

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapp.ui.navigation.LocalNav
import com.example.myapp.ui.navigation.Route
import com.example.myapp.ui.viewmodel.appViewModel
import com.example.myapp.domain.Catalog
import com.example.myapp.ui.viewmodel.GroupsViewModel
import com.example.myapp.ui.viewmodel.GroupDetailViewModel
import com.example.myapp.ui.viewmodel.AddGroupExpenseViewModel
import com.example.myapp.ui.viewmodel.AddGroupViewModel
import com.example.myapp.ui.viewmodel.JoinGroupViewModel
import com.example.myapp.ui.ListRow
import com.example.myapp.ui.SmallButton
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapp.data.SharedGroupsState
import com.example.myapp.data.vnd
import com.example.myapp.data.vndSigned
import com.example.myapp.ui.AppButton
import com.example.myapp.ui.AppCard
import com.example.myapp.ui.AppChip
import com.example.myapp.ui.AppField
import com.example.myapp.ui.AppFab
import com.example.myapp.ui.BtnStyle
import com.example.myapp.ui.SectionHeader
import com.example.myapp.ui.Tone
import com.example.myapp.ui.TopBar
import com.example.myapp.ui.theme.AppTheme
import com.example.myapp.ui.theme.AppType
import com.example.myapp.data.GroupInvite
import com.example.myapp.data.InviteInbox
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.myapp.ui.viewmodel.OnlineGroupDetailViewModel
import com.example.myapp.ui.viewmodel.OnlineDetailState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.myapp.data.ExpenseBook
import com.example.myapp.data.OnlineExpense
import com.example.myapp.ui.viewmodel.OnlineExpenseViewModel
import com.example.myapp.data.SharedGroup
import com.example.myapp.data.Transfer
import com.example.myapp.data.summary
import androidx.compose.runtime.remember

private val avatarTones = listOf(Tone.Primary, Tone.Accent, Tone.Warning, Tone.Info)

@Composable
private fun MemberAvatar(name: String, index: Int) {
    val c = AppTheme.colors
    val (bg, fg) = com.example.myapp.ui.toneColors(avatarTones[index % 4])
    Box(Modifier.size(40.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Text(name.first().uppercase(), style = AppType.titleCard, color = fg)
    }
}

// ---------------- S12 Danh sách nhóm ----------------
@Composable
fun GroupsScreen() {
    val c = AppTheme.colors

    val nav = LocalNav.current

    val vm = appViewModel {
        GroupsViewModel(
            finance,
            sharedGroups
        )
    }

    val data by vm.data.collectAsStateWithLifecycle()

    val onlineState by vm.onlineGroups
        .collectAsStateWithLifecycle(
            initialValue = SharedGroupsState.Loading
        )

    val inviteVm = appViewModel {
        JoinGroupViewModel(groupInvites)
    }

    val inbox by inviteVm.inbox
        .collectAsStateWithLifecycle(
            initialValue = InviteInbox()
        )

    val validGroups = data.groups.filter {
        it.dataError() == null
    }

    val invalidGroups = data.groups.filter {
        it.dataError() != null
    }

    Column(Modifier.fillMaxSize()) {
        TopBar("Nhóm")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeader("Nhóm trực tuyến")

            AppButton(
                text = "Tạo nhóm trực tuyến",
                onClick = vm::openOnlineGroupDialog,
                style = BtnStyle.Secondary
            )

            AppButton(
                text = "Tham gia bằng mã mời",
                onClick = {
                    nav.push(Route.JoinGroup)
                },
                style = BtnStyle.Secondary
            )

            inbox.error?.let {
                Text(
                    text = it,
                    color = c.expense
                )
            }

            inviteVm.message?.let {
                Text(
                    text = it,
                    color = c.text
                )
            }

            when (val state = onlineState) {
                SharedGroupsState.SignedOut -> {
                    Text(
                        "Vui lòng đăng nhập",
                        color = c.textMuted
                    )
                }

                SharedGroupsState.Loading -> {
                    Text(
                        "Đang tải nhóm...",
                        color = c.textMuted
                    )
                }

                SharedGroupsState.WaitingForServer -> {
                    Text(
                        "Đang chờ kết nối máy chủ...",
                        color = c.textMuted
                    )
                }

                is SharedGroupsState.Error -> {
                    Text(
                        state.message,
                        color = c.expense
                    )
                }

                is SharedGroupsState.Success -> {
                    if (state.groups.isEmpty()) {
                        Text(
                            "Chưa có nhóm trực tuyến",
                            color = c.textMuted
                        )
                    }

                    state.groups.forEach { group ->
                        AppCard {
                            Text(
                                group.name,
                                style = AppType.titleCard,
                                color = c.text
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                "${group.memberCount} thành viên",
                                style = AppType.body,
                                color = c.textMuted
                            )

                            TextButton(
                                onClick = {

                                    nav.push(
                                        Route.OnlineGroupDetail(group.id)
                                    )
                                }
                            ) {
                                Text("Xem thành viên")
                            }

                            if (group.isOwner(inbox.uid)) {
                                InviteActions(
                                    groupId = group.id,
                                    items = inbox.invites,
                                    vm = inviteVm
                                )
                            }
                        }
                    }
                }
            }

            SectionHeader("Nhóm trên thiết bị")
            if (validGroups.isNotEmpty()) {
                val all = validGroups.map {
                    it.balances()[Catalog.ME] ?: 0L
                }

                AppCard(fill = c.container) {
                    Text("Tổng hợp các nhóm", style = AppType.caption, color = c.textMuted)
                    Row {
                        Text("Được nhận ", style = AppType.bodyBold, color = c.text)
                        Text(all.filter { it > 0 }.sum().vnd(), style = AppType.bodyBold, color = c.primary)
                        Text(" · Cần trả ", style = AppType.bodyBold, color = c.text)
                        Text((-all.filter { it < 0 }.sum()).vnd(), style = AppType.bodyBold, color = c.expense)
                    }
                }
            }

            if (data.groups.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Groups, null, tint = c.outlineStrong, modifier = Modifier.size(48.dp))
                    Text("Chưa có nhóm trên thiết bị", style = AppType.titleCard, color = c.text)
                    Text("Tạo nhóm để chia tiền chuyến đi, nhà trọ, bữa ăn...", style = AppType.body, color = c.textMuted)
                }
            }

            for (invalidGroup in invalidGroups) {

                Text(
                    "${invalidGroup.name}: ${invalidGroup.dataError()}. " +
                            "Nhóm này chưa được tính vào tổng công nợ.",
                    style = AppType.body,
                    color = c.expense
                )
            }

            for (g in validGroups) {
                val mine = g.balances()[Catalog.ME] ?: 0L
                AppCard(Modifier.clip(RoundedCornerShape(16.dp)).clickable { nav.push(Route.GroupDetail(g.id)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(c.primaryDeep), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Groups, null, tint = c.onDeep)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(g.name, style = AppType.titleCard, color = c.text)
                            Text("${g.members.size} thành viên · tổng ${g.total.vnd()}", style = AppType.body, color = c.textMuted)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.textMuted)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f)) {
                            g.members.take(4).forEachIndexed { i, m ->
                                val (bg, fg) = com.example.myapp.ui.toneColors(avatarTones[i % 4])
                                Box(
                                    Modifier.padding(start = if (i == 0) 0.dp else 0.dp).offset(x = (-8 * i).dp).size(28.dp).clip(CircleShape).background(c.card).padding(2.dp).clip(CircleShape).background(bg),
                                    contentAlignment = Alignment.Center,
                                ) { Text(m.name.first().uppercase(), style = AppType.caption, color = fg) }
                            }
                        }

                        val (bg, fg, label) = when {
                            mine > 0 -> Triple(c.primaryDeep, c.onDeep, "Bạn được nhận ${mine.vnd()}")
                            mine < 0 -> Triple(c.errorContainer, c.onErrorContainer, "Bạn cần trả ${(-mine).vnd()}")
                            else -> Triple(c.containerHigh, c.textMuted, "Đã cân bằng")
                        }

                        Text(label, style = AppType.labelMedium, color = fg, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(bg).padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
    if (vm.onlineDialogOpen) {
        AlertDialog(
            onDismissRequest = vm::closeOnlineGroupDialog,
            title = {
                Text("Tạo nhóm trực tuyến")
            },
            text = {
                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    AppField(
                        label = "Tên nhóm",
                        value = vm.onlineGroupName,
                        onChange = vm::onOnlineGroupName,
                        placeholder = "Du lịch Đà Lạt",
                        error = vm.onlineGroupError
                    )

                    if (vm.isCreatingGroup) {
                        Text(
                            "Đang tạo nhóm trên máy chủ...",
                            style = AppType.body,
                            color = c.textMuted
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = vm::createOnlineGroup,
                    enabled = !vm.isCreatingGroup
                ) {
                    Text("Tạo nhóm")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = vm::closeOnlineGroupDialog,
                    enabled = !vm.isCreatingGroup
                ) {
                    Text("Hủy")
                }
            }
        )
    }
}

// ---------------- S13 Chi tiết nhóm ----------------
@Composable
fun GroupDetailScreen(id: String) {
    val c = AppTheme.colors
    val nav = LocalNav.current
    val vm = appViewModel { GroupDetailViewModel(finance, id) }
    val data by vm.data.collectAsStateWithLifecycle()
    val g = data.group(id) ?: return
    val groupError = g.dataError()
    if (groupError != null) {
        Column(
            Modifier.fillMaxSize()
        ) {
            TopBar(
                "Chi tiết nhóm",
                onBack = { nav.pop() }
            )

            Text(
                groupError,
                color = c.expense,
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }
    val balances = g.balances()
    val suggestions = g.suggestions()
    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.fillMaxSize()) {
            TopBar("", onBack = { nav.pop() })
            Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)) {
                Text(g.name, style = AppType.headline, color = c.text)
                Text(
                    "${g.members.size} thành viên · ${g.expenses.size} khoản chi",
                    style = AppType.body,
                    color = c.textMuted
                )
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppCard(Modifier.weight(1f), fill = c.primaryDeep) {
                        Text("Tổng chi nhóm", style = AppType.labelMedium, color = c.onDeep)
                        Text(g.total.vnd(), style = AppType.titleScreen, color = c.onDeep, maxLines = 1)
                    }
                    AppCard(Modifier.weight(1f)) {
                        Text(
                            "Phần của bạn",
                            style = AppType.labelMedium,
                            color = c.textMuted
                        )

                        Text(
                            g.shareOf(Catalog.ME).vnd(),
                            style = AppType.titleScreen,
                            color = c.text,
                            maxLines = 1
                        )
                    }
                }
                AppCard(fill = c.container) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.SwapHoriz, null, tint = c.primary)
                        Text("Gợi ý thanh toán", style = AppType.titleCard, color = c.text)
                    }
                    if (suggestions.isEmpty()) Text("Mọi người đã cân bằng, không cần chuyển thêm.", style = AppType.body, color = c.textMuted, modifier = Modifier.padding(top = 8.dp))
                    vm.paymentError?.let { error ->
                        Text(
                            error,
                            style = AppType.body,
                            color = c.expense,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        SmallButton(
                            "Đã hiểu",
                            { vm.clearPaymentError() }
                        )
                    }
                    for (t in suggestions) {
                        Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("${g.memberName(t.from)} trả ${g.memberName(t.to)} ${t.amount.vnd()}", style = AppType.body, color = c.text, modifier = Modifier.weight(1f))
                            SmallButton(
                                "Đã trả",
                                { vm.markPaid(g, t) },
                                icon = Icons.Rounded.Check
                            )
                        }
                    }
                }
                SectionHeader("Số dư thành viên")
                AppCard(padding = 0.dp) {
                    g.members.forEachIndexed { i, m ->
                        val b = balances[m.id] ?: 0L
                        Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            MemberAvatar(m.name, i)
                            Column(Modifier.weight(1f)) {
                                Text(if (m.id == Catalog.ME) "${m.name} (bạn)" else m.name, style = AppType.bodyStrong, color = c.text)
                                Text(when { b > 0 -> "Được nhận lại"; b < 0 -> "Còn nợ"; else -> "Đã cân bằng" }, style = AppType.body, color = c.textMuted)
                            }
                            Text(
                                when { b > 0 -> b.vndSigned(true); b < 0 -> (-b).vndSigned(false); else -> "0 đ" },
                                style = AppType.bodyBold, color = if (b > 0) c.primary else if (b < 0) c.expense else c.textMuted,
                            )
                        }
                    }
                }
                SectionHeader("Khoản chi")
                AppCard(padding = 0.dp) {
                    g.expenses.asReversed().forEach { e ->
                        ListRow(Icons.Rounded.Receipt, e.title, "${g.memberName(e.paidBy)} trả · chia ${e.participants.size} người", Tone.Info) {
                            Text(e.amount.vnd(), style = AppType.bodyBold, color = c.text)
                        }
                    }
                }
            }
        }
        AppFab({ nav.push(Route.AddGroupExpense(id)) }, Modifier.align(Alignment.BottomEnd).padding(16.dp), label = "Thêm khoản chi")
    }
}

// ---------------- S14 Thêm chi chung ----------------
@Composable
fun AddGroupExpenseScreen(id: String) {
    val c = AppTheme.colors
    val nav = LocalNav.current
    val vm = appViewModel { AddGroupExpenseViewModel(finance, id) }
    val g = vm.group ?: return
    if (g.dataError() != null) {
        Column(Modifier.fillMaxSize()) {

            TopBar(
                "Thêm khoản chi",
                onBack = { nav.pop() }
            )

            Text(
                "Dữ liệu nhóm không hợp lệ",
                color = c.expense,
                modifier = Modifier.padding(16.dp)
            )
        }

        return
    }
    val sel = vm.selected
    val amountVal = vm.amountValue
    Column(Modifier.fillMaxSize().background(c.surface)) {
        TopBar("Thêm khoản chi", onBack = { nav.pop() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppField("Nội dung", vm.title, { vm.title = it }, placeholder = "Ví dụ: Tiền khách sạn", error = vm.titleError)
            AppField("Số tiền (đ)", vm.amount, vm::onAmount, placeholder = "0", keyboardType = KeyboardType.Number,
                error = vm.amountError)
            Text("Ai trả?", style = AppType.label, color = c.textMuted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { g.members.forEach { AppChip(it.name, vm.paidBy == it.id) { vm.paidBy = it.id } } }
            Text("Chia cho", style = AppType.label, color = c.textMuted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                g.members.forEach { m ->
                    AppChip(m.name, m.id in sel) { vm.toggle(m.id) }
                }
            }
            if (vm.selectionError) Text("Chọn ít nhất một người", style = AppType.caption, color = c.expense)
            if (sel.isNotEmpty() && amountVal > 0L) {
                val shares = g.splitAmount(
                    amount = amountVal,
                    participants = sel
                )

                AppCard(
                    fill = c.primaryTint,
                    border = false,
                    radius = 16.dp,
                    padding = 12.dp
                ) {

                    Text(
                        "Chi tiết chia tiền",
                        style = AppType.bodyStrong,
                        color = c.onTint
                    )

                    Spacer(Modifier.height(8.dp))

                    shares.forEach { (memberId, share) ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            Text(
                                g.memberName(memberId),
                                style = AppType.body,
                                color = c.onTint
                            )

                            Text(
                                share.vnd(),
                                style = AppType.bodyStrong,
                                color = c.onTint
                            )
                        }
                    }
                }
            }
        }
        Column(Modifier.padding(20.dp)) {
            vm.saveError?.let { error ->

                Text(
                    error,
                    style = AppType.body,
                    color = c.expense,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            AppButton("Lưu khoản chi", { if (vm.save()) nav.pop() })
        }
    }
}

// ---------------- Tạo nhóm ----------------
@Composable
fun AddGroupScreen() {
    val c = AppTheme.colors
    val nav = LocalNav.current

    val vm = appViewModel {
        AddGroupViewModel(finance, auth)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(c.surface)
    ) {

        TopBar(
            "Tạo nhóm",
            onBack = { nav.pop() }
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            AppField(
                label = "Tên nhóm",
                value = vm.name,
                onChange = vm::onName,
                placeholder = "Ví dụ: Đi Sapa",
                error = vm.nameError
            )

            Text(
                "Người tạo: ${vm.ownerName}",
                style = AppType.bodyBold,
                color = c.text
            )

            AppField(
                label = "Thành viên",
                value = vm.members,
                onChange = vm::onMembers,
                placeholder = "Bình, Chi, Dũng",
                helper = "Ngăn cách bằng dấu phẩy. Bạn đã được thêm tự động."
            )

            Text(
                "Tổng số thành viên: ${vm.parseMembers().size + 1}",
                style = AppType.body,
                color = c.textMuted
            )

            vm.saveError?.let { error ->

                Text(
                    error,
                    style = AppType.body,
                    color = c.expense
                )
            }
        }

        Column(
            Modifier.padding(20.dp)
        ) {

            AppButton(
                "Tạo nhóm",
                {
                    if (vm.save()) {
                        nav.pop()
                    }
                }
            )
        }
    }
}

// ---------------- S15 Tham gia nhóm ----------------
@Composable
fun JoinGroupScreen() {
    val c = AppTheme.colors

    val nav = LocalNav.current

    val vm = appViewModel {
        JoinGroupViewModel(groupInvites)
    }

    Column(
        Modifier.fillMaxSize()
            .background(c.surface)
    ) {
        TopBar(
            "Tham gia nhóm",
            onBack = { nav.pop() }
        )

        Column(
            Modifier.padding(16.dp).verticalScroll(rememberScrollState()),

            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (!vm.sent) {

                Text(
                    "Gửi yêu cầu trong 10 phút kể từ khi chủ nhóm tạo mã. Chủ nhóm sẽ thấy tên và UID của bạn.",
                    color = c.text
                )

                AppField(
                    "Mã mời",
                    vm.code,
                    vm::onCode,
                    placeholder = "DALA72",
                    error = vm.codeError
                )

                AppButton(
                    "Gửi yêu cầu",
                    vm::requestJoin,
                    enabled = !vm.busy
                )
            }

            vm.message?.let {
                Text(
                    it,
                    color = if (vm.sent) {
                        c.primary
                    } else {
                        c.expense
                    }
                )
            }

            if (vm.sent) {
                val info by vm.inbox
                    .collectAsStateWithLifecycle(
                        initialValue = InviteInbox()
                    )

                if (info.uid.isNotBlank()) {
                    SelectionContainer {
                        Text(
                            "UID của bạn: ${info.uid}\nGửi UID cho chủ nhóm qua kênh riêng để đối chiếu.",
                            color = c.text
                        )
                    }
                }

                AppButton(
                    "Về danh sách nhóm",
                    { nav.pop() }
                )
            }
        }
    }
}

@Composable
private fun InviteActions(
    groupId: String,
    items: List<GroupInvite>,
    vm: JoinGroupViewModel
) {
    val c = AppTheme.colors

    TextButton(
        onClick = {
            vm.issue(groupId)
        },
        enabled = !vm.busy
    ) {
        Text("Tạo mã mời")
    }

    items.filter {
        it.groupId == groupId
    }.forEach { invite ->
        val expires = java.text.SimpleDateFormat(
            "dd/MM HH:mm:ss",
            LocalLocale.current.platformLocale
        ).format(
            java.util.Date(
                invite.createdAt.toDate().time + 600_000L
            )
        )

        Text(
            "Mã ${invite.code} · Hết hạn $expires",
            color = c.text
        )

        if (invite.requesterUid != null) {
            Text(
                "${invite.requesterName} xin vào nhóm",
                style = AppType.bodyBold,
                color = c.text
            )

            Text(
                "UID: ${invite.requesterUid}",
                style = AppType.caption,
                color = c.textMuted
            )

            Text(
                "Xác nhận đúng người trước khi duyệt. Tên hiển thị có thể trùng.",
                color = c.textMuted
            )
        }

        Row {
            if (invite.requesterUid != null) {
                TextButton(
                    onClick = {
                        vm.decide(invite, true)
                    },
                    enabled = !vm.busy
                ) { Text("Duyệt") }
            }

            TextButton(
                onClick = {
                    vm.decide(invite, false)
                },
                enabled = !vm.busy
            ) {

                Text(
                    if (invite.requesterUid == null) {
                        "Hủy mã"
                    } else {
                        "Từ chối"
                    },
                    color = c.expense
                )
            }
        }
    }
}

@Composable
fun OnlineGroupDetailScreen(id: String) {
    val nav = LocalNav.current

    val c = AppTheme.colors

    val vm = appViewModel {
        OnlineGroupDetailViewModel(
            id,
            sharedGroups,
            auth
        )
    }

    val detail by vm.detail
        .collectAsStateWithLifecycle(
            initialValue = OnlineDetailState.Loading
        )

    Column(Modifier.fillMaxSize()) {
        TopBar(
            "Chi tiết nhóm",
            onBack = { nav.pop() }
        )

        when (val state = detail) {
            OnlineDetailState.Loading -> {
                Text(
                    "Đang tải nhóm…",
                    Modifier.padding(16.dp),
                    color = c.textMuted
                )
            }

            OnlineDetailState.SignedOut -> {
                Text(
                    "Vui lòng đăng nhập lại.",
                    Modifier.padding(16.dp),
                    color = c.text
                )
            }

            OnlineDetailState.Unavailable -> {
                Text(
                    "Nhóm không còn tồn tại hoặc bạn không còn là thành viên.",
                    Modifier.padding(16.dp),
                    color = c.text
                )
            }

            OnlineDetailState.Waiting,
            is OnlineDetailState.Error -> {
                val hint =
                    if (state is OnlineDetailState.Error) {
                        state.message

                    } else {
                        "Đang chờ kết nối máy chủ…"
                    }

                Column(Modifier.padding(16.dp)) {
                    Text(
                        hint,
                        color = c.textMuted
                    )

                    TextButton(
                        onClick = vm::retry
                    ) {

                        Text("Thử lại")
                    }
                }
            }

            is OnlineDetailState.Ready -> {
                val group = state.group
                val expenseVm = appViewModel {
                    OnlineExpenseViewModel(
                        id,
                        onlineExpenses,
                        auth
                    )
                }

                val book by expenseVm.book.collectAsStateWithLifecycle(initialValue = ExpenseBook())
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)

                ) {
                    item {
                        Text(
                            group.name,
                            style = AppType.headline,
                            color = c.text
                        )

                        Text(
                            "${group.memberCount} thành viên",
                            style = AppType.body,
                            color = c.textMuted
                        )
                    }

                    if (group.isOwner(state.viewerUid)) {
                        item {
                            val inviteVm = appViewModel {

                                JoinGroupViewModel(groupInvites)
                            }

                            val inbox by inviteVm.inbox
                                .collectAsStateWithLifecycle(
                                    initialValue = InviteInbox()
                                )

                            AppCard {
                                Text(
                                    "Mời thành viên",
                                    style = AppType.titleCard,
                                    color = c.text
                                )

                                inbox.error?.let {

                                    Text(
                                        it,
                                        color = c.expense
                                    )
                                }

                                inviteVm.message?.let {

                                    Text(
                                        it,
                                        color = c.text
                                    )
                                }

                                if (inbox.uid == state.viewerUid) {

                                    InviteActions(
                                        group.id,
                                        inbox.invites,
                                        inviteVm
                                    )
                                }
                            }
                        }
                    }

                    if (book.error != null) {
                        item {
                            Text(
                                book.error.orEmpty(),
                                color = c.expense
                            )

                            TextButton(
                                onClick = expenseVm::retry
                            ) {
                                Text("Thử lại")
                            }
                        }

                    } else if (book.uid != state.viewerUid) {
                        item {
                            Text(
                                "Đang tải khoản chi…",
                                color = c.textMuted
                            )
                        }

                    } else {
                        item {
                            ExpenseForm(
                                state,
                                book,
                                expenseVm
                            )
                        }

                        item {
                            DebtPanel(
                                group,
                                book,
                                expenseVm
                            )
                        }

                        item {
                            SectionHeader(
                                "Khoản chi (${book.rows.size})"
                            )
                        }

                        items(
                            book.rows,
                            key = { "expense:${it.id}" }
                        ) { row ->
                            AppCard {
                                Text(
                                    row.title,
                                    style = AppType.titleCard,
                                    color = c.text
                                )

                                Text(
                                    row.amount.vnd(),
                                    color = c.primary
                                )

                                Text(
                                    "Trả tiền: ${book.label(row.paidBy)}",
                                    color = c.text
                                )

                                Text(
                                    "Chia cho: " +
                                            row.participants.joinToString {
                                                book.label(it)
                                            },
                                    color = c.text
                                )

                                Text(
                                    "Người ghi: ${book.label(row.author)}",
                                    color = c.textMuted
                                )
                            }
                        }
                    }

                    item {
                        SectionHeader("Thành viên")
                    }

                    items(
                        state.members,
                        key = { it }
                    ) { uid ->

                        val owner = group.isOwner(uid)

                        val me = uid == state.viewerUid

                        val role = if (owner) {
                            "Chủ nhóm"
                        } else {
                            "Thành viên"
                        }

                        AppCard {
                            Text(
                                if (me) {
                                    "$role · Bạn"
                                } else {
                                    role
                                },

                                style = AppType.titleCard,

                                color = if (me) {
                                    c.primary
                                } else {
                                    c.text
                                }
                            )

                            SelectionContainer {
                                Text(
                                    if (book.uid == state.viewerUid) {
                                        "${book.names[uid].orEmpty()}  UID: $uid"
                                    } else {
                                        "UID: $uid"
                                    },
                                    style = AppType.body,
                                    color = c.textMuted
                                )
                            }
                        }
                    }

                    item {
                        Spacer(
                            Modifier.height(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseForm(
    state: OnlineDetailState.Ready,
    book: ExpenseBook,
    vm: OnlineExpenseViewModel
) {
    val uid = state.viewerUid

    val c = AppTheme.colors

    var name by rememberSaveable(
        state.group.id,
        uid,
        book.names[uid]
    ) {
        mutableStateOf(book.names[uid].orEmpty())
    }

    AppCard {
        AppField(
            "Tên của bạn trong nhóm",
            name,
            { name = it }
        )

        TextButton(
            onClick = { vm.rename(uid, name) },
            enabled = !vm.busy
        ) { Text("Lưu tên") }

        val row = vm.draft?.takeIf { it.author == uid }

        if (row == null) {
            AppButton(
                "Thêm khoản chi",
                {
                    vm.edit(
                        OnlineExpense(
                            paidBy = uid,
                            participants = state.group.memberUids,
                            author = uid
                        )
                    )
                },
                enabled = !vm.busy
            )
        } else {
            AppField(
                "Nội dung",
                row.title,
                {
                    vm.edit(row.copy(title = it))
                }
            )

            AppField(
                "Số tiền (đ)",
                if (row.amount == 0L) {
                    ""
                } else {
                    row.amount.toString()
                },
                {
                    if (
                        it.isEmpty() ||
                        it.matches(Regex("[0-9]{1,12}"))
                    ) {
                        vm.edit(
                            row.copy(
                                amount = it.toLongOrNull() ?: 0L
                            )
                        )
                    }
                },
                keyboardType = KeyboardType.Number
            )

            SectionHeader("Người trả")

            FlowRow {
                state.members.forEach { who ->
                    AppChip(
                        book.label(who),
                        row.paidBy == who
                    ) {
                        vm.edit(
                            row.copy(paidBy = who)
                        )
                    }
                }
            }

            SectionHeader("Người cùng chia")

            FlowRow {
                state.members.forEach { who ->
                    val selected = who in row.participants

                    AppChip(
                        book.label(who),
                        selected
                    ) {
                        val ids = if (selected) {
                            row.participants - who
                        } else {
                            row.participants + who
                        }
                        vm.edit(
                            row.copy(participants = ids)
                        )
                    }
                }
            }

            AppButton(
                "Lưu khoản chi",
                {
                    vm.save(
                        state.group,
                        uid
                    )
                },
                enabled = !vm.busy
            )
            TextButton(
                onClick = { vm.edit(null) },
                enabled = !vm.busy
            ) {
                Text("Hủy")
            }
        }

        if (vm.message.isNotBlank()) {
            Text(
                vm.message,
                color = c.text
            )
        }

    }
}

@Composable
private fun PaymentButton(
    title: String,
    t: Transfer,
    vm: OnlineExpenseViewModel,
    action: () -> Unit
) {
    var open by remember(t, title) {
        mutableStateOf(false)
    }

    TextButton(
        onClick = { open = true },
        enabled = !vm.busy
    ) {
        Text(title)
    }

    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = {
                Text(title)
            },

            text = {
                Text(
                    "Từ UID ${t.from}\n" + "Đến UID ${t.to}\n" + "Số tiền ${t.amount.vnd()}\n" +
                            "Chỉ ghi sổ. Hãy đối chiếu giao dịch thực tế trước khi xác nhận."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        open = false
                        action()
                    },
                    enabled = !vm.busy

                ) {
                    Text("Xác nhận")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { open = false }
                ) {
                    Text("Quay lại")
                }
            }
        )
    }
}

@Composable
private fun DebtPanel(
    group: SharedGroup,
    book: ExpenseBook,
    vm: OnlineExpenseViewModel
) {
    val c = AppTheme.colors

    val debt = remember(group, book) {
        book.summary(group)
    }

    if (debt == null) {
        Text(
            "Chưa khớp dữ liệu nhóm. Vui lòng tải lại.",
            color = c.expense
        )

        return
    }

    fun line(t: Transfer) = "${book.label(t.from)} → " + "${book.label(t.to)} · " + t.amount.vnd()

    AppCard {
        SectionHeader("Công nợ")

        debt.balances.forEach { (uid, amount) ->
            val text = when {
                amount > 0 -> "được nhận ${amount.vnd()}"

                amount < 0 -> "còn nợ ${(-amount).vnd()}"

                else -> "đã cân bằng"
            }

            Text(
                "${book.label(uid)} · $text",
                color = c.text
            )
        }

        val pending = book.payments.filter { it.status == "pending" }

        val waiting = pending.flatMap {
            listOf(
                it.transfer.from,
                it.transfer.to
            )
        }.toSet()

        val available = debt.plan.filter {
            it.from !in waiting && it.to !in waiting
        }

        if (available.isNotEmpty() || pending.isEmpty()) {
            SectionHeader("Gợi ý thanh toán")

            if (debt.plan.isEmpty()) {
                Text(
                    "Không còn công nợ.",
                    color = c.text
                )
            }

            available.forEach { step ->
                val t = step.copy(
                    amount = step.amount.coerceAtMost(999_999_999_999L)
                )

                Text(
                    line(t),
                    color = c.text
                )

                if (t.from == book.uid) {
                    PaymentButton(
                        "Tôi đã chuyển",
                        t,
                        vm
                    ) {
                        vm.report(book, t)
                    }
                }
            }
        }

        if (pending.isNotEmpty()) {
            SectionHeader("Chờ xác nhận")

            pending.forEach { p ->
                val t = p.transfer
                Text(
                    line(t),
                    color = c.text
                )

                if (book.uid == t.to) {
                    PaymentButton(
                        "Đã nhận đủ",
                        t,
                        vm
                    ) {
                        vm.resolve(
                            book,
                            p,
                            "confirmed"
                        )
                    }

                    PaymentButton(
                        "Từ chối",
                        t,
                        vm
                    ) {
                        vm.resolve(
                            book,
                            p,
                            "rejected"
                        )
                    }
                }

                if (book.uid == t.from) {
                    PaymentButton(
                        "Hủy báo chuyển",
                        t,
                        vm
                    ) {
                        vm.resolve(
                            book,
                            p,
                            "cancelled"
                        )
                    }
                }
            }
        }

        val done = book.payments.filter { it.status != "pending" }

        if (done.isNotEmpty()) {
            SectionHeader("Lịch sử gần đây")
        }

        done.take(5).forEach { p ->
            val status = when (p.status) {
                "confirmed" -> "Đã nhận"

                "rejected" -> "Đã từ chối"

                else -> "Đã hủy"
            }

            Text(
                "$status · ${line(p.transfer)}",
                color = c.textMuted
            )
        }
    }
}
