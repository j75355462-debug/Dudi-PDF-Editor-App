package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ToolCategory
import com.example.model.ToolItem

/**
 * Beautiful, serene tool card inspired by iLovePDF.
 * Clean white surface, soothing pastel category accents, peaceful typography,
 * and instant responsive touch feedback.
 */
@Composable
fun ToolCard(
    tool: ToolItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    language: com.example.util.AppLanguage = com.example.util.AppLanguage.EN
) {
    val displayTitle = com.example.model.ToolRegistry.getLocalizedTitle(tool, language)
    val displayDesc = com.example.model.ToolRegistry.getLocalizedShortDesc(tool, language)

    // Elegant pastel palette matching iLovePDF category styling
    val (iconBgColor, iconTint, badgeBg, badgeText) = when (tool.category) {
        ToolCategory.CONVERT -> {
            Tuple4(Color(0xFFEFF6FF), Color(0xFF2563EB), Color(0xFFDBEAFE), Color(0xFF1D4ED8))
        }
        ToolCategory.ORGANIZE -> {
            Tuple4(Color(0xFFFFF7ED), Color(0xFFEA580C), Color(0xFFFFEDD5), Color(0xFFC2410C))
        }
        ToolCategory.EDIT_SECURE -> {
            Tuple4(Color(0xFFFFF1F2), Color(0xFFE5322D), Color(0xFFFFE4E6), Color(0xFFBE123C))
        }
        ToolCategory.OPTIMIZE -> {
            Tuple4(Color(0xFFF0FDF4), Color(0xFF16A34A), Color(0xFFDCFCE7), Color(0xFF15803D))
        }
        ToolCategory.UTILITIES -> {
            Tuple4(Color(0xFFFAF5FF), Color(0xFF9333EA), Color(0xFFF3E8FF), Color(0xFF7E22CE))
        }
        else -> {
            Tuple4(Color(0xFFFFF1F2), Color(0xFFE5322D), Color(0xFFFFE4E6), Color(0xFFBE123C))
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp,
            pressedElevation = 4.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(184.dp)
            .bouncyTouch(onClick = onClick)
            .border(
                width = 1.dp,
                color = Color(0xFFE2E8F0),
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .testTag("tool_card_${tool.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Peaceful Pastel Icon + Subtle Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Category Tinted Icon Box (iLovePDF Style)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBgColor)
                ) {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = tool.title,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Badge (e.g. DOCX, FAST, 60MB)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tool.badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Middle: Clear, Crisp Title & Gentle Description
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = displayDesc,
                    fontSize = 11.5.sp,
                    color = Color(0xFF64748B),
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Bottom: Subtle Offline Tag + Clean Arrow Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                Text(
                    text = tool.category.getLocalizedTitle(language),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B)
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(iconBgColor)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open ${tool.title}",
                        tint = iconTint,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
