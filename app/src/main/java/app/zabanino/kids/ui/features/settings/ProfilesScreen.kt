package app.zabanino.kids.ui.features.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.data.database.LearnerProfileEntity
import app.zabanino.kids.data.model.LearnerAgePolicy
import app.zabanino.kids.ui.components.ChildAvatarCircle
import app.zabanino.kids.ui.components.ChildAvatarPickerGrid
import app.zabanino.kids.ui.components.PetalCard
import app.zabanino.kids.ui.components.PetalTopBar
import app.zabanino.kids.ui.components.PipEmotion
import app.zabanino.kids.ui.components.PipMascot
import app.zabanino.kids.ui.components.PrimaryPillButton
import app.zabanino.kids.ui.components.TagPill
import app.zabanino.kids.ui.state.AppUiState
import app.zabanino.kids.ui.state.ProfileSummaryStats

/**
 * Dedicated kid & family Multi-Profile Hub.
 * Allows switching between completely isolated child profiles, adding new profiles,
 * editing name/age/avatar, and safely deleting non-last profiles.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfilesScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onCreateProfile: (name: String, avatarId: Int, age: Int, createdByParent: Boolean, switchImmediately: Boolean) -> Unit,
    onUpdateProfile: (profileId: Long, name: String, age: Int, avatarId: Int) -> Unit,
    onSwitchProfile: (Long) -> Unit,
    onDeleteProfile: (LearnerProfileEntity) -> Unit,
) {
    var newName by remember { mutableStateOf("") }
    var newAge by remember { mutableIntStateOf(9) }
    var newAvatarId by remember { mutableIntStateOf((state.profiles.size) % 6) }
    var editingProfile by remember { mutableStateOf<LearnerProfileEntity?>(null) }
    var deletingProfile by remember { mutableStateOf<LearnerProfileEntity?>(null) }
    val createHeading = tr("افزودن پروفایل جدید", "Add a New Profile")
    val createSubtitle = tr(
        "پروفایل جدید با ستاره، درس‌ها و مسیر کاملاً مجزا ساخته می‌شود.",
        "Creates a brand-new profile with completely separate stars, lessons & progress.",
    )
    val createSubmitLabel = tr("ساخت و انتخاب پروفایل جدید", "Create & Switch to Profile")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PetalTopBar(
            title = tr("مدیریت پروفایل‌ها", "Learner Profiles"),
            subtitle = tr(
                "${state.profiles.size} پروفایل کاملاً مجزا روی این دستگاه",
                "${state.profiles.size} completely separate profiles on this device",
            ),
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .testTag("profiles_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PetalColors.SkyBlueLight.copy(alpha = 0.65f),
                    borderColor = PetalColors.Teal.copy(alpha = 0.35f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PipMascot(emotion = PipEmotion.HAPPY, size = 66.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                tr("هر کودک، دنیای یادگیری خودش!", "Every Child Gets Their Own Space!"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                tr(
                                    "ستاره‌ها، واژگان، درس‌ها، بازی‌ها و مدال‌های هر پروفایل ۱۰۰٪ از پروفایل‌های دیگر جداست.",
                                    "Stars, words, lessons, games & badges for each profile are 100% isolated from other profiles.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            items(state.profiles, key = { it.id }) { prof ->
                val isActive = prof.id == state.activeProfile?.id
                val summary = state.summaryFor(prof.id)
                IsolatedProfileCard(
                    profile = prof,
                    summary = summary,
                    isActive = isActive,
                    canDelete = state.profiles.size > 1,
                    showResetButton = false,
                    onSwitch = { onSwitchProfile(prof.id) },
                    onEdit = { editingProfile = prof },
                    onResetProgress = {},
                    onRequestDelete = { deletingProfile = prof },
                )
            }

            createProfileFormItems(
                heading = createHeading,
                subtitle = createSubtitle,
                name = newName,
                onNameChange = { if (it.length <= 24) newName = it },
                age = newAge,
                onAgeChange = { newAge = it },
                avatarId = newAvatarId,
                onAvatarChange = { newAvatarId = it },
                nameInputTag = "profile_new_name_input",
                submitButtonTag = "profile_create_button",
                submitLabel = createSubmitLabel,
                onSubmit = {
                    if (newName.isNotBlank()) {
                        onCreateProfile(newName.trim(), newAvatarId, newAge, false, true)
                        newName = ""
                        newAvatarId = (newAvatarId + 1) % 6
                    }
                },
            )
        }
    }

    editingProfile?.let { target ->
        ProfileEditDialog(
            profile = target,
            onDismiss = { editingProfile = null },
            onSave = { name, age, avatar ->
                onUpdateProfile(target.id, name, age, avatar)
                editingProfile = null
            },
        )
    }

    deletingProfile?.let { target ->
        ProfileDeleteConfirmDialog(
            profile = target,
            isParentAction = false,
            onDismiss = { deletingProfile = null },
            onConfirmDelete = {
                onDeleteProfile(target)
                deletingProfile = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun IsolatedProfileCard(
    profile: LearnerProfileEntity,
    summary: ProfileSummaryStats,
    isActive: Boolean,
    canDelete: Boolean,
    showResetButton: Boolean,
    onSwitch: () -> Unit,
    onEdit: () -> Unit,
    onResetProgress: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    PetalCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_card_${profile.id}"),
        containerColor = if (isActive) {
            PetalColors.TealLight.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        borderColor = if (isActive) {
            PetalColors.Teal.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ChildAvatarCircle(
                avatarId = profile.avatarId,
                name = profile.nickname,
                sizeDp = 54,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = profile.nickname,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isActive) {
                        TagPill(
                            text = tr("فعال", "Active"),
                            color = PetalColors.MeadowGreen,
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    TagPill(
                        text = tr("${profile.age} سال", "Age ${profile.age}"),
                        color = PetalColors.SkyBlue,
                    )
                    TagPill(
                        text = if (profile.createdByParent) {
                            tr("ساخته‌شده توسط والدین", "Parent-created")
                        } else {
                            tr("ساخته‌شده توسط کودک", "Child-created")
                        },
                        color = if (profile.createdByParent) PetalColors.Teal else PetalColors.WarmOrange,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Isolated per-profile progress stats strip
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TagPill(
                text = tr("⭐ ${profile.totalStars} ستاره", "⭐ ${profile.totalStars} stars"),
                color = PetalColors.SunnyGold,
            )
            TagPill(
                text = tr("${summary.masteredWords} واژه مسلط", "${summary.masteredWords} mastered"),
                color = PetalColors.MeadowGreen,
            )
            TagPill(
                text = tr("${summary.completedLessons} درس", "${summary.completedLessons} lessons"),
                color = PetalColors.Purple,
            )
            TagPill(
                text = tr("${summary.badgeCount} مدال", "${summary.badgeCount} badges"),
                color = PetalColors.BerryPink,
            )
        }

        Spacer(Modifier.height(10.dp))

        // Action bar: Switch / Edit / Reset (Parent) / Delete
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!isActive) {
                OutlinedButton(
                    onClick = onSwitch,
                    modifier = Modifier.testTag("profile_switch_${profile.id}"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(tr("انتخاب", "Switch"))
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = PetalColors.MeadowGreen,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        tr("پروفایل فعال فعلی", "Currently active"),
                        style = MaterialTheme.typography.labelMedium,
                        color = PetalColors.MeadowGreen,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("profile_edit_${profile.id}"),
            ) {
                Icon(
                    Icons.Rounded.Edit,
                    contentDescription = tr("ویرایش پروفایل", "Edit Profile"),
                    tint = PetalColors.Teal,
                )
            }

            if (showResetButton) {
                IconButton(
                    onClick = onResetProgress,
                    modifier = Modifier.testTag("profile_reset_${profile.id}"),
                ) {
                    Icon(
                        Icons.Rounded.RestartAlt,
                        contentDescription = tr("بازنشانی پیشرفت", "Reset Progress"),
                        tint = PetalColors.WarmOrange,
                    )
                }
            }

            if (canDelete) {
                IconButton(
                    onClick = onRequestDelete,
                    modifier = Modifier.testTag("profile_delete_${profile.id}"),
                ) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = tr("حذف پروفایل ${profile.nickname}", "Delete Profile ${profile.nickname}"),
                        tint = PetalColors.Coral,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
internal fun LazyListScope.createProfileFormItems(
    heading: String,
    subtitle: String,
    name: String,
    onNameChange: (String) -> Unit,
    age: Int,
    onAgeChange: (Int) -> Unit,
    avatarId: Int,
    onAvatarChange: (Int) -> Unit,
    nameInputTag: String,
    submitButtonTag: String,
    submitLabel: String,
    extraContent: (@Composable () -> Unit)? = null,
    onSubmit: () -> Unit,
) {
    item(key = "${nameInputTag}_inputs") {
        PetalCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.People, contentDescription = null, tint = PetalColors.Teal)
                Text(heading, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(nameInputTag),
                singleLine = true,
                label = { Text(tr("نام کودک", "Child Name")) },
                placeholder = { Text(tr("مثلاً: سارا، علی، مریم...", "e.g., Sara, Ali, Mia...")) },
                shape = RoundedCornerShape(16.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                tr("سن کودک:", "Child Age:"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LearnerAgePolicy.supportedAges.forEach { y ->
                    FilterChip(
                        modifier = Modifier.testTag("${nameInputTag}_age_$y"),
                        selected = age == y,
                        onClick = { onAgeChange(y) },
                        label = { Text(tr("$y سال", "$y")) },
                    )
                }
            }
        }
    }

    item(key = "${nameInputTag}_avatar") {
        PetalCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                tr("انتخاب آواتار حیوان:", "Pick Animal Avatar:"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            ChildAvatarPickerGrid(
                selectedAvatarId = avatarId,
                onSelect = onAvatarChange,
            )
            if (extraContent != null) {
                Spacer(Modifier.height(8.dp))
                extraContent()
            }
        }
    }

    item(key = "${submitButtonTag}_action") {
        PrimaryPillButton(
            text = submitLabel,
            icon = Icons.Rounded.Add,
            enabled = name.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(submitButtonTag),
            onClick = onSubmit,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileEditDialog(
    profile: LearnerProfileEntity,
    onDismiss: () -> Unit,
    onSave: (name: String, age: Int, avatarId: Int) -> Unit,
) {
    var editName by remember(profile.id) { mutableStateOf(profile.nickname) }
    var editAge by remember(profile.id) { mutableIntStateOf(profile.age) }
    var editAvatar by remember(profile.id) { mutableIntStateOf(profile.avatarId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("ویرایش پروفایل", "Edit Profile"), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { if (it.length <= 24) editName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(tr("نام", "Name")) },
                    shape = RoundedCornerShape(14.dp),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    LearnerAgePolicy.supportedAges.forEach { y ->
                        FilterChip(
                            modifier = Modifier.testTag("profile_edit_age_$y"),
                            selected = editAge == y,
                            onClick = { editAge = y },
                            label = { Text(tr("$y سال", "$y")) },
                        )
                    }
                }
                ChildAvatarPickerGrid(
                    selectedAvatarId = editAvatar,
                    onSelect = { editAvatar = it },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (editName.isNotBlank()) {
                        onSave(editName.trim(), editAge, editAvatar)
                    }
                },
            ) {
                Text(tr("ذخیره تغییرات", "Save Changes"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("انصراف", "Cancel"))
            }
        },
    )
}

@Composable
internal fun ProfileDeleteConfirmDialog(
    profile: LearnerProfileEntity,
    isParentAction: Boolean,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                tr("حذف کامل پروفایل «${profile.nickname}»؟", "Delete Profile \"${profile.nickname}\"?"),
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            val originNote = if (isParentAction && !profile.createdByParent) {
                tr(
                    "\nاین پروفایل توسط کودک ساخته شده است و از پنل والدین قابل حذف کامل است.",
                    "\nThis profile was created by a child and will be permanently removed from Parental Controls.",
                )
            } else {
                ""
            }
            Text(
                tr(
                    "تمام ستاره‌ها، واژگان، درس‌ها، بازی‌ها و مدال‌های اختصاصی «${profile.nickname}» برای همیشه حذف می‌شوند. پیشرفت سایر پروفایل‌ها هیچ تغییری نمی‌کند.$originNote",
                    "All stars, words, lessons, game scores, and badges belonging to \"${profile.nickname}\" will be permanently erased. All other profiles stay 100% untouched.$originNote",
                ),
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmDelete,
                modifier = Modifier.testTag("confirm_delete_profile_btn"),
            ) {
                Text(tr("بله، حذف کامل شود", "Yes, Delete Profile"), color = PetalColors.Coral, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("انصراف", "Cancel"))
            }
        },
    )
}
