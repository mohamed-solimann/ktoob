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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.soliman.ktoob.data.Account
import com.soliman.ktoob.ui.components.GlassCard
import com.soliman.ktoob.ui.components.KtoobBackdrop
import com.soliman.ktoob.ui.components.tapSurface
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette

/**
 * Account screen. Signing in is optional: everything on it can be skipped and
 * the app keeps working exactly as it does without an account.
 */
@Composable
fun AccountScreen(
    account: Account?,
    syncing: Boolean,
    message: String?,
    lastSync: Long,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onPrivacy: () -> Unit,
    onBack: (() -> Unit)? = null,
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
                    Text(
                        "حسابك",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 30.sp,
                        color = c.text,
                        modifier = Modifier.weight(1f),
                    )
                    if (onBack != null) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .tapSurface(onBack),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = c.text,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    padding = 18.dp,
                    corner = 24.dp,
                ) {
                    if (account == null) {
                        Text(
                            "سجّل بحساب جوجل عشان تقدمك في القراءة يتحفظ ويرجع لك على أي موبايل.",
                            fontFamily = Cairo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = c.text,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "التطبيق شغال عادي من غير حساب، وكل حاجة بتتحفظ على موبايلك. الحساب بس بيخلي نفس التقدم يبان على موبايل تاني.",
                            fontFamily = Cairo,
                            fontSize = 12.sp,
                            lineHeight = 20.sp,
                            color = c.muted,
                        )
                        Spacer(Modifier.height(16.dp))
                        GoogleButton(enabled = !syncing, onClick = onSignIn)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "مش بناخد غير اسمك وبريدك وصورتك العامة. مفيش إعلانات ولا تتبع.",
                            fontFamily = Cairo,
                            fontSize = 11.sp,
                            color = c.muted,
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (account.picture != null) {
                                AsyncImage(
                                    model = account.picture,
                                    contentDescription = null,
                                    modifier = Modifier.size(52.dp).clip(CircleShape),
                                )
                            } else {
                                Box(
                                    Modifier.size(52.dp).clip(CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.AccountCircle,
                                        contentDescription = null,
                                        tint = c.muted,
                                        modifier = Modifier.size(52.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    account.name.ifBlank { account.email },
                                    fontFamily = Cairo,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = c.text,
                                )
                                Text(
                                    account.email,
                                    fontFamily = Cairo,
                                    fontSize = 12.sp,
                                    color = c.muted,
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = if (syncing) c.muted else c.yellow,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (syncing) "بيتزامن التقدم…" else "التقدم محفوظ على حسابك",
                                fontFamily = Cairo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = c.text,
                            )
                        }
                        if (lastSync > 0L) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "آخر مزامنة: ${clockLabel(lastSync)}",
                                fontFamily = Cairo,
                                fontSize = 11.sp,
                                color = c.muted,
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .tapSurface(onSignOut)
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                        ) {
                            Text(
                                "تسجيل الخروج",
                                fontFamily = Cairo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = c.muted,
                            )
                        }
                    }
                }
            }

            if (message != null) {
                item {
                    Text(
                        message,
                        fontFamily = Cairo,
                        fontSize = 12.sp,
                        color = c.muted,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
            }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    padding = 18.dp,
                    corner = 24.dp,
                ) {
                    Row(
                        Modifier.fillMaxWidth().tapSurface(onPrivacy),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "سياسة الخصوصية",
                                fontFamily = Cairo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = c.text,
                            )
                            Text(
                                "إيه اللي بنحفظه وليه، وإزاي تحذفه",
                                fontFamily = Cairo,
                                fontSize = 11.sp,
                                color = c.muted,
                            )
                        }
                        Icon(
                            Icons.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = c.muted,
                            modifier = Modifier.size(20.dp),
                        )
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
    val mins = ((System.currentTimeMillis() - epochMillis) / 60_000L).toInt()
    return when {
        mins < 1 -> "الآن"
        mins < 60 -> "قبل $mins دقيقة"
        mins < 60 * 24 -> "قبل ${mins / 60} ساعة"
        else -> java.text.SimpleDateFormat("d MMM", java.util.Locale("ar", "EG"))
            .format(java.util.Date(epochMillis))
    }
}
