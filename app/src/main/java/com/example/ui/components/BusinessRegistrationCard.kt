package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BusinessRegistration
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.BuyGreenBg
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SignalBorder
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun BusinessRegistrationCard(
    registration: BusinessRegistration = BusinessRegistration(),
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    TerminalCard(
        borderColor = GoldBorderGlow.copy(alpha = 0.55f),
        modifier = modifier.testTag("business_registration_card"),
    ) {
        SectionHeader(
            title = "BUSINESS REGISTRATION",
            accentGold = true,
            trailing = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(BuyGreenBg)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "REGISTERED",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BuyGreen,
                    )
                }
            },
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Verified,
                contentDescription = "Registered business",
                tint = GoldHighlight,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = registration.businessName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = GoldHighlight,
                )
                Text(
                    text = "${registration.authority} • ${registration.actName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianElevated)
                .border(1.dp, SignalBorder, RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RegRow("Registration No", registration.registrationNumber, highlight = true)
            RegRow("Proprietor", registration.proprietor)
            RegRow("Registered", registration.registeredDate)
            RegRow("Expires", registration.expiresDate)
            RegRow("Compliance", registration.complianceStatus)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "ACTIVITY",
                style = MaterialTheme.typography.labelSmall,
                color = TextDim,
            )
            Text(
                text = registration.businessActivity,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
            )
            Text(
                text = registration.natureCodes,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "PRINCIPAL PLACE OF BUSINESS",
                style = MaterialTheme.typography.labelSmall,
                color = TextDim,
            )
            Text(
                text = registration.principalAddress,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(registration.verifyUrl))
                runCatching { context.startActivity(intent) }
            },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldHighlight),
            border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("verify_registration_button"),
        ) {
            Text(
                text = "VERIFY AT ORCJAMAICA.COM",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = GoldHighlight,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = "Open verification portal",
                tint = GoldHighlight,
                modifier = Modifier.size(16.dp),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Private tax & government IDs (TRN, NIS#) and signature are omitted from the public app for security.",
            style = MaterialTheme.typography.labelSmall,
            color = TextDim,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun RegRow(
    label: String,
    value: String,
    highlight: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (highlight) GoldHighlight else TextPrimary,
        )
    }
}
