package com.soliman.ktoob.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.soliman.ktoob.data.Account
import com.soliman.ktoob.data.Book
import com.soliman.ktoob.ui.components.GlassCard
import com.soliman.ktoob.ui.components.KtoobBackdrop
import com.soliman.ktoob.ui.components.KtoobBackButton
import com.soliman.ktoob.ui.components.RowChevron
import com.soliman.ktoob.ui.components.tapSurface
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette

/**
 * The account tab. Signing in is optional: everything here can be ignored and the
 * app keeps working exactly as it does without an account, so the signed-out state
 * is an invitation, never a wall.
 */
@Composable
fun AccountScreen(
    account: Account?,
    syncing: Boolean,
    message: String?,
    lastSync: Long,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onProfile: () -> Unit,
    onLibrary: () -> Unit,
    onActivity: () -> Unit,
    onSettings: () -> Unit,
    onShare: () -> Unit,
) {
    val c = KtoobPalette.colors
    KtoobBackdrop {
        LazyColumn(
            contentPadding = PaddingValues(top = 18.dp, bottom = 150.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    "الحساب",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    color = c.text,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }

            item { ProfileCard(account, syncing, message, lastSync, onSignIn) }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    padding = 8.dp,
                    corner = 24.dp,
                ) {
                    Column {
                        AccountRow(
                            icon = Icons.Rounded.Person,
                            title = "الملف الشخصي",
                            subtitle = "اسمك وتقدمك في القراءة والاستماع",
                            onClick = onProfile,
                        )
                        RowDivider()
                        AccountRow(
                            icon = Icons.Rounded.Bookmark,
                            title = "مكتبتي",
                            subtitle = "الكتب اللي حفظتها وبتقراها",
                            onClick = onLibrary,
                        )
                        RowDivider()
                        AccountRow(
                            icon = Icons.Rounded.History,
                            title = "الأنشطة السابقة",
                            subtitle = "آخر الكتب اللي فتحتها",
                            onClick = onActivity,
                        )
                        RowDivider()
                        AccountRow(
                            icon = Icons.Rounded.Settings,
                            title = "الإعدادات",
                            subtitle = "المظهر، حجم الخط، والصوت",
                            onClick = onSettings,
                        )
                    }
                }
            }

            item { ShareBanner(onShare) }

            if (account != null) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        padding = 6.dp,
                        corner = 22.dp,
                    ) {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).tapSurface(onSignOut)
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.Logout,
                                contentDescription = null,
                                tint = c.muted,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "تسجيل الخروج",
                                fontFamily = Cairo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = c.muted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(
    account: Account?,
    syncing: Boolean,
    message: String?,
    lastSync: Long,
    onSignIn: () -> Unit,
) {
    val c = KtoobPalette.colors
    GlassCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        padding = 18.dp,
        corner = 26.dp,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(account, 64.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        account?.name?.ifBlank { null } ?: if (account == null) "مش مسجل دخول" else "حسابك",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = c.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (account != null) {
                        Text(
                            account.email,
                            fontFamily = Cairo,
                            fontSize = 12.sp,
                            color = c.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Text(
                            "سجّل دخول عشان تقدمك يرجع لك على أي موبايل",
                            fontFamily = Cairo,
                            fontSize = 12.sp,
                            lineHeight = 19.sp,
                            color = c.muted,
                        )
                    }
                }
            }

            if (account == null) {
                Spacer(Modifier.height(14.dp))
                Text(
                    "التطبيق شغال عادي من غير حساب، وكل حاجة بتتحفظ على موبايلك.",
                    fontFamily = Cairo,
                    fontSize = 12.sp,
                    lineHeight = 20.sp,
                    color = c.muted,
                )
                Spacer(Modifier.height(14.dp))
                GoogleButton(enabled = !syncing, onClick = onSignIn)
            } else {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = c.yellow,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (syncing) "بيتم الحفظ…" else "محفوظ على حسابك · ${clockLabel(lastSync)}",
                        fontFamily = Cairo,
                        fontSize = 11.sp,
                        color = c.muted,
                    )
                }
            }

            if (message != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    message,
                    fontFamily = Cairo,
                    fontSize = 11.sp,
                    lineHeight = 18.sp,
                    color = c.muted,
                )
            }
        }
    }
}

@Composable
private fun Avatar(account: Account?, size: androidx.compose.ui.unit.Dp) {
    val c = KtoobPalette.colors
    val shape = CircleShape
    Box(
        Modifier
            .size(size)
            .clip(shape)
            .background(if (c.isDark) Color(0x1FFFFFFF) else Color(0xFFFFFFFF))
            .padding(1.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (account?.picture != null) {
            AsyncImage(
                model = account.picture,
                contentDescription = null,
                modifier = Modifier.size(size).clip(shape),
            )
        } else {
            Icon(
                Icons.Rounded.Person,
                contentDescription = null,
                tint = c.muted,
                modifier = Modifier.size(size * 0.5f),
            )
        }
    }
}

@Composable
private fun RowDivider() {
    val c = KtoobPalette.colors
    HorizontalDivider(
        modifier = Modifier.padding(start = 60.dp, end = 14.dp),
        thickness = 1.dp,
        color = if (c.isDark) Color(0x14FFFFFF) else Color(0x0F000000),
    )
}

@Composable
private fun AccountRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val c = KtoobPalette.colors
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).tapSurface(onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (c.isDark) Color(0x1FFFFFFF) else Color(0xFFF4F1E4)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = c.text, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                fontFamily = Cairo,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = c.text,
            )
            Text(
                subtitle,
                fontFamily = Cairo,
                fontSize = 11.sp,
                color = c.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(6.dp))
        RowChevron()
    }
}

@Composable
private fun ShareBanner(onShare: () -> Unit) {
    val c = KtoobPalette.colors
    GlassCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        padding = 16.dp,
        corner = 24.dp,
        onClick = onShare,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(c.yellow.copy(alpha = if (c.isDark) 0.20f else 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Share,
                    contentDescription = null,
                    tint = if (c.isDark) c.yellow else Color(0xFF7A5B00),
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "شارك التطبيق",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = c.text,
                )
                Text(
                    "ابعت ktoob لحد يحب يقرأ أو يسمع",
                    fontFamily = Cairo,
                    fontSize = 11.sp,
                    lineHeight = 18.sp,
                    color = c.muted,
                )
            }
            RowChevron()
        }
    }
}

/** The profile card's own page: who is signed in and how far along they are. */
@Composable
fun ProfileScreen(
    account: Account?,
    inProgress: Int,
    saved: Int,
    finished: Int,
    syncing: Boolean,
    message: String?,
    lastSync: Long,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
) {
    val c = KtoobPalette.colors
    KtoobBackdrop {
        LazyColumn(
            contentPadding = PaddingValues(top = 18.dp, bottom = 150.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KtoobBackButton(onBack)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "الملف الشخصي",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        color = c.text,
                    )
                }
            }
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    padding = 20.dp,
                    corner = 26.dp,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Avatar(account, 84.dp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            account?.name?.ifBlank { null } ?: "مش مسجل دخول",
                            fontFamily = Cairo,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = c.text,
                        )
                        if (account != null) {
                            Text(
                                account.email,
                                fontFamily = Cairo,
                                fontSize = 12.sp,
                                color = c.muted,
                            )
                        }
                    }
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatTile("قيد القراءة", inProgress, Modifier.weight(1f))
                    StatTile("محفوظة", saved, Modifier.weight(1f))
                    StatTile("خلصتها", finished, Modifier.weight(1f))
                }
            }
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    padding = 18.dp,
                    corner = 24.dp,
                ) {
                    Column {
                        if (account == null) {
                            Text(
                                "سجّل بحساب جوجل عشان نفس التقدم يبان على موبايل تاني. اختياري تمامًا.",
                                fontFamily = Cairo,
                                fontSize = 12.sp,
                                lineHeight = 20.sp,
                                color = c.muted,
                            )
                            Spacer(Modifier.height(14.dp))
                            GoogleButton(enabled = !syncing, onClick = onSignIn)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.CloudDone,
                                    contentDescription = null,
                                    tint = c.yellow,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (syncing) "بيتم الحفظ…" else "محفوظ على حسابك · ${clockLabel(lastSync)}",
                                    fontFamily = Cairo,
                                    fontSize = 11.sp,
                                    color = c.muted,
                                )
                            }
                            if (message != null) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    message,
                                    fontFamily = Cairo,
                                    fontSize = 11.sp,
                                    lineHeight = 18.sp,
                                    color = c.muted,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).tapSurface(onSignOut)
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.Logout,
                                    contentDescription = null,
                                    tint = c.muted,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "تسجيل الخروج",
                                    fontFamily = Cairo,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = c.muted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: Int, modifier: Modifier = Modifier) {
    val c = KtoobPalette.colors
    GlassCard(modifier = modifier, padding = 14.dp, corner = 22.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                value.toString(),
                fontFamily = Cairo,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = c.text,
            )
            Text(
                label,
                fontFamily = Cairo,
                fontSize = 11.sp,
                color = c.muted,
            )
        }
    }
}

/** The books this phone has opened, newest first. */
@Composable
fun ActivitiesScreen(
    books: List<Book>,
    recent: List<Pair<String, Long>>,
    onOpenBook: (String) -> Unit,
    onBack: () -> Unit,
) {
    val c = KtoobPalette.colors
    val items = recent.mapNotNull { (id, at) -> books.firstOrNull { it.id == id }?.let { it to at } }
    KtoobBackdrop {
        LazyColumn(
            contentPadding = PaddingValues(top = 18.dp, bottom = 150.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KtoobBackButton(onBack)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "الأنشطة السابقة",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        color = c.text,
                    )
                }
            }
            if (items.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        padding = 20.dp,
                        corner = 24.dp,
                    ) {
                        Text(
                            "لسه مفتحتش أي كتاب. أول ما تفتح كتاب هيظهر هنا.",
                            fontFamily = Cairo,
                            fontSize = 13.sp,
                            lineHeight = 22.sp,
                            color = c.muted,
                        )
                    }
                }
            } else {
                items(items) { pair ->
                    val (book, at) = pair
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        padding = 12.dp,
                        corner = 20.dp,
                        onClick = { onOpenBook(book.id) },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(width = 40.dp, height = 54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Brush.linearGradient(listOf(Color(book.colorStart), Color(book.colorEnd)))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    book.title.take(1),
                                    fontFamily = Cairo,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = Color.White,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    book.title,
                                    fontFamily = Cairo,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = c.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    book.author,
                                    fontFamily = Cairo,
                                    fontSize = 11.sp,
                                    color = c.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    clockLabel(at),
                                    fontFamily = Cairo,
                                    fontSize = 10.sp,
                                    color = c.muted,
                                )
                            }
                            RowChevron()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoogleButton(enabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(Color(0xFFFFFFFF))
            .then(if (enabled) Modifier.tapSurface(onClick) else Modifier)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GoogleMark()
        Spacer(Modifier.width(10.dp))
        Text(
            "المتابعة بحساب جوجل",
            fontFamily = Cairo,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFF1F1F1F),
        )
    }
}

/** The four-colour G, drawn rather than shipped as an asset. */
@Composable
private fun GoogleMark() {
    androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
        val stroke = size.minDimension * 0.24f
        val r = (size.minDimension - stroke) / 2f
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        fun arc(start: Float, sweep: Float, color: Color) {
            drawArc(
                color = color,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(center.x - r, center.y - r),
                size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Butt,
                ),
            )
        }
        arc(8f, 52f, Color(0xFF4285F4))
        arc(60f, 120f, Color(0xFF34A853))
        arc(180f, 60f, Color(0xFFFBBC05))
        arc(240f, 110f, Color(0xFFEA4335))
        drawRect(
            color = Color(0xFF4285F4),
            topLeft = androidx.compose.ui.geometry.Offset(center.x - stroke * 0.1f, center.y - stroke / 2f),
            size = androidx.compose.ui.geometry.Size(r + stroke * 0.1f, stroke),
        )
    }
}

private fun clockLabel(epochMillis: Long): String {
    if (epochMillis <= 0L) return "لسه"
    val mins = ((System.currentTimeMillis() - epochMillis) / 60_000L).toInt()
    return when {
        mins < 1 -> "الآن"
        mins < 60 -> "قبل $mins دقيقة"
        mins < 60 * 24 -> "قبل ${mins / 60} ساعة"
        mins < 60 * 24 * 7 -> "قبل ${mins / (60 * 24)} يوم"
        else -> java.text.SimpleDateFormat("d MMM", java.util.Locale("ar", "EG"))
            .format(java.util.Date(epochMillis))
    }
}
