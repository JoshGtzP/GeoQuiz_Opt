package com.example.geoquizjetpack

import android.content.res.Configuration
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainQuizScreen()
        }
    }
}

@Composable
fun MainQuizScreen(){
    CheckDeviceOrientation()
}

@Composable
fun CheckDeviceOrientation(){
    val currentConfig = LocalConfiguration.current
    val isHorizontal = currentConfig.orientation == Configuration.ORIENTATION_LANDSCAPE
    QuizLogic(isHorizontal = isHorizontal)
}

@Composable
fun QuizLogic(isHorizontal: Boolean) {
    val currentContext = LocalContext.current
    val questionCatalogue = listOf(
        Question(R.string.question_australia, true),
        Question(R.string.question_asia, true),
        Question(R.string.question_africa, false),
        Question(R.string.question_americas, true),
        Question(R.string.question_mideast, false),
        Question(R.string.question_oceans, true)
    )

    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    val displayedQuestion = questionCatalogue[questionIndex]
    val onAnswerProvided: (Boolean) -> Unit = { userResponse ->
        val resultCorrect = userResponse == displayedQuestion.answer
        val resultMessage = if (resultCorrect) {
            currentContext.getString(R.string.toast_correct)
        } else {
            currentContext.getString(R.string.toast_incorrect)
        }
        Toast.makeText(currentContext, resultMessage, Toast.LENGTH_SHORT).show()
    }

    val advanceQuestion: () -> Unit = {
        questionIndex = (questionIndex + 1) % questionCatalogue.size
    }

    if (isHorizontal) {
        HorizontalQuizLayout(displayedQuestion, onAnswerProvided, advanceQuestion)
    } else {
        VerticalQuizLayout(displayedQuestion, onAnswerProvided, advanceQuestion)
    }
}

// --- Diseño Vertical ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerticalQuizLayout(
    currentQuestion: Question,
    onAnswerProvided: (Boolean) -> Unit,
    advanceQuestion: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("GeoQuiz") }) }
    ) { contentPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    stringResource(currentQuestion.textResId),
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    FilledTonalButton(onClick = { onAnswerProvided(true) }) {
                        Text(stringResource(R.string.btnTrue))
                    }
                    FilledTonalButton(onClick = { onAnswerProvided(false) }) {
                        Text(stringResource(R.string.btnFalse))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    FilledTonalButton(onClick = advanceQuestion) {
                        Text(text = stringResource(R.string.btnNext))
                    }
                }
            }
        }
    }
}

// --- Diseño Horizontal ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HorizontalQuizLayout(
    currentQuestion: Question,
    onAnswerProvided: (Boolean) -> Unit,
    advanceQuestion: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("GeoQuiz") }) }
    ) { layoutPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(layoutPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(2f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        stringResource(currentQuestion.textResId),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    FilledTonalButton(onClick = { onAnswerProvided(true) }) {
                        Text(stringResource(R.string.btnTrue))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    FilledTonalButton(onClick = { onAnswerProvided(false) }) {
                        Text(stringResource(R.string.btnFalse))
                    }
                }
            }
            FilledTonalButton(
                onClick = advanceQuestion,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 8.dp, end = 8.dp)
            ) {
                Text(text = stringResource(R.string.btnNext))
            }
        }
    }
}