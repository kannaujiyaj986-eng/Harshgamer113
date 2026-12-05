package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.HelpQuestionEntity
import com.example.ui.components.CommunityLinksCard
import com.example.ui.components.CyberSectionHeader
import com.example.ui.components.CyberStatusBadge
import com.example.ui.theme.HgRed

private data class FaqItem(val question: String, val answer: String)

private val HELP_FAQS = listOf(
    FaqItem(
        "How do I search players, send Friend Requests & Message?",
        "Open the Friends tab in the bottom bar, type any player's name, @username, or game in the search box, send a Friend Request, and tap Message to chat 1-on-1."
    ),
    FaqItem(
        "How do free Tournaments & Custom Rooms work?",
        "Tap the center Tournaments tab to join BGMI, PUBG Mobile, CODM, Valorant, Fortnite & other game rooms with your Name & IGN, or host your own tournament with custom room timings."
    ),
    FaqItem(
        "How do I claim a Free Redeem Code?",
        "Open the Redeem tab, claim public Creator Giveaway drops or submit your 1,000+ view YouTube video link for a free Redeem Code."
    ),
    FaqItem(
        "How do I edit my Profile & change app theme color?",
        "Open the Profile tab to upload your Photo & Cover Banner or edit your details. Open App Settings inside Profile to switch between White and Black theme."
    )
)

@Composable
fun HelpScreen(
    myQuestions: List<HelpQuestionEntity>,
    onAskQuestion: (String) -> Unit,
    onBack: () -> Unit,
    onOpenTournaments: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    var questionDraft by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("help_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("help_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to profile",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column {
                    Text(
                        text = "HELP CENTER",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Harshgamer113 App Guide & Support",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QuestionAnswer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Ask Squad 113 Support",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    OutlinedTextField(
                        value = questionDraft,
                        onValueChange = { questionDraft = it },
                        label = { Text("Type your question...") },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("help_question_input")
                    )
                    Button(
                        onClick = {
                            if (questionDraft.isNotBlank()) {
                                onAskQuestion(questionDraft)
                                questionDraft = ""
                            }
                        },
                        enabled = questionDraft.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("help_ask_submit_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SUBMIT QUESTION", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (myQuestions.isNotEmpty()) {
            item {
                CyberSectionHeader(
                    title = "My Questions",
                    subtitle = "Submitted support tickets"
                )
            }
            items(myQuestions, key = { it.id }) { q ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("help_question_card_${q.id}"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CyberStatusBadge(
                            label = if (q.answer.isNotBlank()) "ANSWERED" else "PENDING",
                            accentColor = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = q.question,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (q.answer.isNotBlank()) {
                            Text(
                                text = q.answer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (onOpenTournaments != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("help_middle_tournaments_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CyberStatusBadge(
                            label = "TOURNAMENT HUB",
                            accentColor = MaterialTheme.colorScheme.primary,
                            icon = Icons.Filled.EmojiEvents
                        )
                        Text(
                            text = "TOURNAMENTS & CUSTOM ROOMS",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Join BGMI, PUBG Mobile, CODM, Valorant & all other game custom tournaments with your Name or host your own match lobby.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onOpenTournaments,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("help_open_tournaments_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("OPEN TOURNAMENTS HUB", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item {
            CyberSectionHeader(
                title = "Frequently Asked Questions",
                subtitle = "Quick answers for Squad 113"
            )
        }

        items(HELP_FAQS) { faq ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.HelpOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = faq.question,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = faq.answer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            CommunityLinksCard()
        }
    }
}
