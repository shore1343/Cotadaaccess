package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalCotadaColors
import com.example.ui.theme.UfpelDarkBlue
import com.example.ui.theme.UfpelLightBlueBright
import com.example.ui.theme.WarningAmberLight

@Composable
fun CotadaTopBar(
  isDarkMode: Boolean,
  isAdminLoggedIn: Boolean,
  onAdminLoginClick: () -> Unit,
  onAdminLogoutClick: () -> Unit,
  onChangeAdminPasswordClick: () -> Unit,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cotadaColors = LocalCotadaColors.current

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    shadowElevation = 2.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          // Official UFPel Logo Image
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(Color.White)
              .border(2.dp, cotadaColors.accentBlue, CircleShape)
              .padding(2.dp),
            contentAlignment = Alignment.Center
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_ufpel_logo),
              contentDescription = "Logo Oficial da UFPel",
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape),
              contentScale = ContentScale.Fit
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "CotadaAccess",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Black,
                  letterSpacing = 0.2.sp
                ),
                color = cotadaColors.headingPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Spacer(modifier = Modifier.width(6.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(cotadaColors.chipSelectedBg)
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = "CEng/UFPel",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                  ),
                  color = cotadaColors.chipSelectedText
                )
              }
            }
            Text(
              text = "Prédio Cotada • Gestão de Acesso & Salas",
              style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
              ),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        // Action controls
        Row(verticalAlignment = Alignment.CenterVertically) {
          // Admin Status Badge / Login Button
          if (isAdminLoggedIn) {
            Row(
              modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(UfpelDarkBlue)
                .padding(start = 8.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.AdminPanelSettings,
                contentDescription = "Administrador conectado",
                tint = UfpelLightBlueBright,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Admin",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  fontSize = 10.sp
                )
              )
              IconButton(
                onClick = onChangeAdminPasswordClick,
                modifier = Modifier
                  .size(34.dp)
                  .testTag("change_admin_password_button")
              ) {
                Icon(
                  imageVector = Icons.Default.Key,
                  contentDescription = "Alterar senha do Administrador",
                  tint = UfpelLightBlueBright,
                  modifier = Modifier.size(16.dp)
                )
              }
              IconButton(
                onClick = onAdminLogoutClick,
                modifier = Modifier
                  .size(34.dp)
                  .testTag("admin_logout_button")
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Logout,
                  contentDescription = "Sair do modo Admin",
                  tint = Color.White.copy(alpha = 0.85f),
                  modifier = Modifier.size(16.dp)
                )
              }
            }
          } else {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(cotadaColors.softSurface)
                .border(1.dp, cotadaColors.border, RoundedCornerShape(20.dp))
                .clickable(onClick = onAdminLoginClick)
                .padding(horizontal = 12.dp, vertical = 9.dp)
                .testTag("admin_login_button"),
              contentAlignment = Alignment.Center
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Lock,
                  contentDescription = null,
                  tint = cotadaColors.headingPrimary,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Admin",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = cotadaColors.headingPrimary,
                    fontSize = 11.sp
                  )
                )
              }
            }
          }

          Spacer(modifier = Modifier.width(4.dp))

          IconButton(
            onClick = onToggleTheme,
            modifier = Modifier
              .size(40.dp)
              .testTag("theme_toggle_button")
          ) {
            Icon(
              imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
              contentDescription = "Alternar Tema",
              tint = if (isDarkMode) WarningAmberLight else cotadaColors.headingPrimary
            )
          }
        }
      }
    }
  }
}
