// Copyright (C) 2026  Henrique Almeida <me@h3nc4.com>
//
// This file is part of HyperGesture.
//
// This program is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program.  If not, see <https://www.gnu.org/licenses/>.

package com.rean.gesture.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.rean.gesture.R

@Composable
internal fun AboutScreen(model: AppModel) {
    val context = LocalContext.current
    val sourceUrl = stringResource(R.string.url_source)
    val licenseUrl = stringResource(R.string.url_license)
    val version = model.diagnostics.appVersionName ?: stringResource(R.string.diag_unknown)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                shadowElevation = 2.dp,
                modifier = Modifier.size(60.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_logo),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }

    SettingsGroup {
        ValueRow(
            label = stringResource(R.string.about_version),
            value = version,
            icon = R.drawable.ic_info,
        )
        GroupDivider()
        // Plain text until the site is live, so there is nothing to open yet.
        ValueRow(
            label = stringResource(R.string.about_website),
            value = stringResource(R.string.value_website),
            icon = R.drawable.ic_web,
        )
        GroupDivider()
        // A device with no browser throws ActivityNotFoundException, which startFirst absorbs.
        NavigationRow(
            title = stringResource(R.string.about_source),
            supporting = stringResource(R.string.value_source),
            icon = R.drawable.ic_code,
        ) { context.startFirst(Intent(Intent.ACTION_VIEW, sourceUrl.toUri())) }
        GroupDivider()
        NavigationRow(
            title = stringResource(R.string.diag_license),
            supporting = stringResource(R.string.value_license),
            icon = R.drawable.ic_license,
        ) { context.startFirst(Intent(Intent.ACTION_VIEW, licenseUrl.toUri())) }
    }

    SectionHeader(stringResource(R.string.section_credits))
    SettingsGroup {
        InfoRow(
            title = stringResource(R.string.credit_victor),
            supporting = stringResource(R.string.credit_victor_body),
            icon = R.drawable.ic_person,
        )
        GroupDivider()
        InfoRow(
            title = stringResource(R.string.credit_cts),
            supporting = stringResource(R.string.credit_cts_body),
            icon = R.drawable.ic_search_circle,
        )
        GroupDivider()
        InfoRow(
            title = stringResource(R.string.about_developed_by),
            supporting = stringResource(R.string.about_fixed_developer_body),
            icon = R.drawable.ic_person,
        )
        GroupDivider()
        NavigationRow(
            title = stringResource(R.string.about_whatsapp_title),
            supporting = stringResource(R.string.about_whatsapp_body),
            leading = {
                Icon(
                    painterResource(R.drawable.ic_whatsapp),
                    contentDescription = "WhatsApp",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(32.dp),
                )
            },
        ) { context.startFirst(Intent(Intent.ACTION_VIEW, "https://wa.me/8801411109007".toUri())) }
        GroupDivider()
        NavigationRow(
            title = stringResource(R.string.about_call_title),
            supporting = stringResource(R.string.about_call_body),
            leading = {
                Icon(
                    painterResource(R.drawable.ic_call),
                    contentDescription = "Call",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(32.dp),
                )
            },
        ) { context.startFirst(Intent(Intent.ACTION_DIAL, "tel:+8809649997742".toUri())) }
    }
}
