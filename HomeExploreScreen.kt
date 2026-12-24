package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Deck
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PackageTier
import com.example.data.PhotoServiceItem
import com.example.data.ServiceCategory
import com.example.data.UserRole
import com.example.data.VenueItem
import com.example.data.WedoraSeedData
import com.example.data.formatEgp
import com.example.ui.components.WedoraBottomBar
import com.example.ui.components.WedoraBrandTopBar
import com.example.ui.components.WedoraMonoCode
import com.example.ui.components.WedoraNavItem
import com.example.ui.components.WedoraStatusPill
import com.example.ui.theme.Champagne
import com.example.ui.theme.Gold
import com.example.ui.theme.StatusConfirmed

val customerNavItems = listOf(
    WedoraNavItem("home", "الرئيسية", Icons.Outlined.Home, Icons.Rounded.Home),
    WedoraNavItem("explore", "استكشف", Icons.Outlined.Explore, Icons.Rounded.Explore),
    WedoraNavItem("bookings", "حجوزاتي", Icons.Outlined.EventNote, Icons.Rounded.EventNote),
    WedoraNavItem("account", "حسابي", Icons.Outlined.Person, Icons.Rounded.Person)
)

@Composable
fun HomeExploreScreen(
    role: UserRole,
    selectedCategory: ServiceCategory,
    searchQuery: String,
    unreadNotificationsCount: Int,
    onRoleClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onCategorySelected: (ServiceCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenVenue: (String, PackageTier) -> Unit,
    onOpenPhotographerOrLocation: (Boolean) -> Unit,
    onNavigateBookings: () -> Unit,
    onNavigateAccount: () -> Unit
) {
    val q = searchQuery.trim()
    val filteredVenues = WedoraSeedData.venues.filter {
        q.isEmpty() || it.name.contains(q, ignoreCase = true) || it.shortLocation.contains(q, ignoreCase = true)
    }
    val showBanner = selectedCategory == ServiceCategory.ALL && q.isEmpty()
    val showHalls = selectedCategory == ServiceCategory.ALL || selectedCategory == ServiceCategory.HALLS
    val showPhotoSection = selectedCategory == ServiceCategory.ALL ||
        selectedCategory == ServiceCategory.PHOTOGRAPHERS ||
        selectedCategory == ServiceCategory.LOCATIONS

    val photographerVisible = (selectedCategory == ServiceCategory.ALL || selectedCategory == ServiceCategory.PHOTOGRAPHERS) &&
        (q.isEmpty() || WedoraSeedData.photographer.title.contains(q, ignoreCase = true) || WedoraSeedData.photographer.subtitle.contains(q, ignoreCase = true))
    val locationVisible = (selectedCategory == ServiceCategory.ALL || selectedCategory == ServiceCategory.LOCATIONS) &&
        (q.isEmpty() || WedoraSeedData.shootLocation.title.contains(q, ignoreCase = true) || WedoraSeedData.shootLocation.subtitle.contains(q, ignoreCase = true))

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            WedoraBrandTopBar(
                subtitle = "منسق زفافك المتكامل · البحيرة",
                role = role,
                badgeCount = unreadNotificationsCount,
                onRoleClick = onRoleClick,
                onNotificationsClick = onNotificationsClick
            )
        },
        bottomBar = {
            WedoraBottomBar(
                items = customerNavItems,
                selectedId = "home",
                onSelect = { id ->
                    when (id) {
                        "explore" -> onOpenPhotographerOrLocation(false)
                        "bookings" -> onNavigateBookings()
                        "account" -> onNavigateAccount()
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Greeting, Search & Category Chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "خطط ليوم زفافك في كفر الدوار",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "قاعات مختارة، مصورون محترفون، وأماكن تصوير بإشراف كامل من WEDORA.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Search Bar
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "بحث",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "ابحث عن قاعة، مصور، أو لوكيشن تصوير...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = onSearchQueryChange,
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("home_search_input")
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "مسح البحث",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                            .clickable { onCategorySelected(ServiceCategory.ALL) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Tune,
                                            contentDescription = "تصفية النتائج",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Filter Chips Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterPillChip(
                                label = ServiceCategory.ALL.labelAr,
                                icon = null,
                                selected = selectedCategory == ServiceCategory.ALL,
                                onClick = { onCategorySelected(ServiceCategory.ALL) },
                                testTag = "chip_all"
                            )
                            FilterPillChip(
                                label = ServiceCategory.HALLS.labelAr,
                                icon = Icons.Rounded.AccountBalance,
                                selected = selectedCategory == ServiceCategory.HALLS,
                                onClick = { onCategorySelected(ServiceCategory.HALLS) },
                                testTag = "chip_halls"
                            )
                            FilterPillChip(
                                label = ServiceCategory.PHOTOGRAPHERS.labelAr,
                                icon = Icons.Rounded.PhotoCamera,
                                selected = selectedCategory == ServiceCategory.PHOTOGRAPHERS,
                                onClick = { onCategorySelected(ServiceCategory.PHOTOGRAPHERS) },
                                testTag = "chip_photographers"
                            )
                            FilterPillChip(
                                label = ServiceCategory.LOCATIONS.labelAr,
                                icon = Icons.Rounded.Park,
                                selected = selectedCategory == ServiceCategory.LOCATIONS,
                                onClick = { onCategorySelected(ServiceCategory.LOCATIONS) },
                                testTag = "chip_locations"
                            )
                        }
                    }
                }

                // Royal Managed Package Banner
                if (showBanner) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            border = BorderStroke(1.dp, Gold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    WedoraStatusPill(
                                        label = "تنسيق متكامل",
                                        icon = Icons.Rounded.WorkspacePremium,
                                        iconTint = MaterialTheme.colorScheme.secondary,
                                        textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        backgroundColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                    WedoraMonoCode(code = "PKG-2026", color = Champagne)
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "باقة الزفاف الملكية من WEDORA",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Text(
                                        text = "قاعة + تصوير فوتوغرافي وفيديو سينمائي + منسق ميداني ليوم الزفاف بعقد واحد مضمون.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Champagne
                                    )
                                }

                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                    thickness = 1.dp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "تبدأ من",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Champagne
                                        )
                                        Text(
                                            text = "68,000 ج.م",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }

                                    Button(
                                        onClick = { onOpenVenue("nile_pearl", PackageTier.ROYAL) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("royal_package_cta")
                                    ) {
                                        Text(
                                            text = "استعرض الباقة",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Venues & Halls
                if (showHalls && filteredVenues.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "قاعات وأماكن أفراح",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "عرض الكل",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenVenue("nile_pearl", PackageTier.GOLD) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }

                            filteredVenues.forEach { venue ->
                                VenueExploreCard(
                                    venue = venue,
                                    onClick = { onOpenVenue(venue.id, PackageTier.GOLD) }
                                )
                            }
                        }
                    }
                }

                // Photographers & Outdoor Shoot Locations
                if (showPhotoSection && (photographerVisible || locationVisible)) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "المصورون وأماكن التصوير",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "١٤ خياراً متاحاً",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (photographerVisible) {
                                    PhotoServiceCard(
                                        item = WedoraSeedData.photographer,
                                        onClick = { onOpenPhotographerOrLocation(false) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (locationVisible) {
                                    PhotoServiceCard(
                                        item = WedoraSeedData.shootLocation,
                                        onClick = { onOpenPhotographerOrLocation(true) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (photographerVisible != locationVisible) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                if ((showHalls && filteredVenues.isEmpty()) && !(showPhotoSection && (photographerVisible || locationVisible))) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "لا توجد نتائج مطابقة",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "جرّب البحث باسم مختلف مثل لؤلؤة النيل أو عدسة النخبة.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    icon: ImageVector?,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .height(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) Champagne else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VenueExploreCard(
    venue: VenueItem,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("venue_card_${venue.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                Image(
                    painter = painterResource(id = venue.imageRes),
                    contentDescription = venue.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.padding(12.dp).align(Alignment.TopStart)) {
                    WedoraStatusPill(
                        label = venue.badgeText,
                        icon = if (venue.badgeIsVerified) Icons.Rounded.Verified else Icons.Rounded.Deck,
                        iconTint = if (venue.badgeIsVerified) StatusConfirmed else MaterialTheme.colorScheme.secondary,
                        textColor = MaterialTheme.colorScheme.primary,
                        backgroundColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        borderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = venue.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = venue.shortLocation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = venue.rating.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer, thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatEgp(venue.goldPrice),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "متاح للمعاينة",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoServiceCard(
    item: PhotoServiceItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("photo_card_${item.id}")
    ) {
        Column {
            Image(
                painter = painterResource(id = item.imageRes),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
            )
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (item.isLocation) "فيلا الياسمين (لوكيشن)" else item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.priceLabelShort,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
