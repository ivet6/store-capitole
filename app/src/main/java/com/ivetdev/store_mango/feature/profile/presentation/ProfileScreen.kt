package com.ivetdev.store_mango.feature.profile.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.ivetdev.store_mango.R
import com.ivetdev.store_mango.feature.profile.domain.model.User
import com.ivetdev.store_mango.ui.components.AppTopBar
import com.ivetdev.store_mango.ui.components.ErrorState
import com.ivetdev.store_mango.ui.components.Loading
import com.ivetdev.store_mango.ui.components.ProfileHeader
import com.ivetdev.store_mango.ui.theme.AppShapes
import com.ivetdev.store_mango.ui.theme.AppSpacing
import com.ivetdev.store_mango.ui.theme.StoremangoTheme

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    favoriteCount: Int,
    onFavoritesClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        ProfileUiState.Loading -> {
            Loading()
        }

        is ProfileUiState.Success -> {
            ProfileContent(
                user = state.user,
                favoriteCount = favoriteCount,
                onFavoritesClick = onFavoritesClick
            )
        }

        ProfileUiState.Error -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(AppSpacing.l),
                verticalArrangement = Arrangement.Center
            ) {
                ErrorState(
                    message = stringResource(R.string.profile_error),
                    onRetry = viewModel::loadProfile
                )
            }
        }
    }
}

@Composable
private fun ProfileContent(
    user: User,
    favoriteCount: Int,
    onFavoritesClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppTopBar(
            title = stringResource(R.string.profile_title)
        )

        Column(
            modifier = Modifier.padding(horizontal = AppSpacing.m),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.l)
        ) {
            ProfileHeader(
                name = user.fullName,
                email = user.email
            )

            Card(
                onClick = onFavoritesClick,
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.l,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.m),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = stringResource(R.string.profile_favorites),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
                    ) {
                        Text(
                            text = favoriteCount.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
            ) {
                Text(
                    text = stringResource(R.string.profile_personal_info),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                InfoCard {
                    ProfileInfoRow(
                        icon = Icons.Outlined.Person,
                        label = stringResource(R.string.profile_username),
                        value = user.username
                    )

                    ProfileInfoRow(
                        icon = Icons.Outlined.Email,
                        label = stringResource(R.string.profile_email),
                        value = user.email
                    )

                    ProfileInfoRow(
                        icon = Icons.Outlined.Phone,
                        label = stringResource(R.string.profile_phone),
                        value = user.phone
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
            ) {
                Text(
                    text = stringResource(R.string.profile_address),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                InfoCard {
                    ProfileInfoRow(
                        icon = Icons.Outlined.Home,
                        label = stringResource(R.string.profile_street),
                        value = "${user.street}, ${user.streetNumber}"
                    )

                    ProfileInfoRow(
                        icon = Icons.Outlined.LocationOn,
                        label = stringResource(R.string.profile_city),
                        value = user.city
                    )

                    ProfileInfoRow(
                        icon = Icons.Outlined.LocationOn,
                        label = stringResource(R.string.profile_zipcode),
                        value = user.zipcode
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.xs))
        }
    }
}

@Composable
private fun InfoCard(
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.l,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.m),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
        ) {
            content()
        }
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xxxs)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(name = "Profile - Light", showBackground = true)
@Composable
private fun ProfileLightPreview() {
    StoremangoTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileContent(
                user = previewUser(),
                favoriteCount = 12,
                onFavoritesClick = {}
            )
        }
    }
}

@Preview(
    name = "Profile - Dark",
    showBackground = true,
    backgroundColor = 0xFF1D2922
)
@Composable
private fun ProfileDarkPreview() {
    StoremangoTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileContent(
                user = previewUser(),
                favoriteCount = 6,
                onFavoritesClick = {}
            )
        }
    }
}

private fun previewUser() = User(
    id = 8,
    email = "alex.morgan@example.com",
    username = "alexmorgan",
    firstName = "Alex",
    lastName = "Morgan",
    phone = "123456789",
    city = "Barcelona",
    street = "Carrer Major",
    streetNumber = 25,
    zipcode = "08001"
)