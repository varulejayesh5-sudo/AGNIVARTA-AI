package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TermsPrivacyScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPrivacy = title.contains("Privacy", ignoreCase = true)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("terms_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            if (isPrivacy) {
                Text(
                    text = "Aganivatra AI Privacy Policy",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = """Last updated: August 2026

1. Information We Collect
We collect information you provide directly to us when creating an account, interacting with our conversational models, uploading images or documents, and using VijraCode™ sandbox environments.

2. How We Use Information
We use your information to:
• Provide, maintain, and optimize our artificial intelligence workspace.
• Generate accurate responses and process code execution requests.
• Sync conversation histories across authenticated devices.
• Detect, investigate, and prevent fraudulent transactions and unauthorized usage.

3. Data Isolation & Memory Management
When you activate 'Project-only Memory', custom instructions and conversational attachments remain strictly isolated to the specified project boundary.

4. Data Retention & Deletion
You can permanently erase your local conversation database and library files at any time via the Settings menu.

5. Security
We employ industry-standard encryption protocols in transit and at rest to protect your communications and personal data.""",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            } else {
                Text(
                    text = "Aganivatra AI Terms of Service",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = """Last updated: August 2026

1. Acceptance of Terms
By accessing or using Aganivatra AI, you agree to be bound by these Terms of Service. If you do not agree to these terms, do not use the application.

2. Permitted Use & Code Execution
Aganivatra AI provides code generation and execution tools powered by the VijraCode™ engine. You are responsible for any software or scripts you run or deploy.

3. Limitations on AI Accuracy
Artificial intelligence models may occasionally produce inaccurate, incomplete, or misleading outputs. Always independently verify critical technical or legal decisions.

4. Intellectual Property
You retain full ownership of the prompts, input documents, and content you supply. Content generated by Aganivatra AI is licensed to you in accordance with standard generative AI guidelines.

5. Modifications to Service
We reserve the right to modify or discontinue features, introduce new model tiers, or update rate limits to maintain optimal system performance for all users.""",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        }
    }
}
