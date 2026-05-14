package com.example.nammaplatform

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nammaplatform.ui.theme.NammaPlatformTheme
import com.example.nammaplatform.ui.theme.RailwayBlue
import com.example.nammaplatform.ui.theme.RailwayYellow
import kotlinx.coroutines.delay
import org.json.JSONArray
import java.util.*

data class Train(
    val name: String,
    val number: String,
    val platform: String,
    val time: String,
    val coaches: List<String>,
    val announcement: String
)

enum class Screen {
    Splash, Login, Main
}

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private var isTtsReady by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        tts = TextToSpeech(this, this)

        val trains = loadTrainsFromAssets()

        setContent {
            var currentScreen by remember { mutableStateOf(Screen.Splash) }

            NammaPlatformTheme {
                when (currentScreen) {
                    Screen.Splash -> SplashScreen { currentScreen = Screen.Login }
                    Screen.Login -> LoginScreen { currentScreen = Screen.Main }
                    Screen.Main -> MainScreen(trains, onSpeak = { text ->
                        if (isTtsReady) {
                            tts.language = Locale.forLanguageTag("kn-IN")
                            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
                        }
                    })
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsReady = true
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }

    private fun loadTrainsFromAssets(): List<Train> {
        val trains = mutableListOf<Train>()
        try {
            val inputStream = assets.open("trains.json")
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            val jsonString = String(buffer, Charsets.UTF_8)
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val coachesJson = obj.getJSONArray("coaches")
                val coaches = mutableListOf<String>()
                for (j in 0 until coachesJson.length()) {
                    coaches.add(coachesJson.getString(j))
                }
                trains.add(
                    Train(
                        obj.getString("trainName"),
                        obj.getString("trainNumber"),
                        obj.getString("platform"),
                        obj.getString("time"),
                        coaches,
                        obj.getString("announcement")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return trains
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RailwayBlue),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "ನಮ್ಮ ಪ್ಲಾಟ್‌ಫಾರ್ಮ್",
                color = RailwayYellow,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Namma Platform",
                color = RailwayYellow,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RailwayYellow),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            border = androidx.compose.foundation.BorderStroke(2.dp, RailwayBlue)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ಲಾಗಿನ್ (Login)",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = RailwayBlue
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; showError = false },
                    label = { Text("ಬಳಕೆದಾರರ ಹೆಸರು (Username)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RailwayBlue,
                        focusedLabelColor = RailwayBlue
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; showError = false },
                    label = { Text("ಪಾಸ್‌ವರ್ಡ್ (Password)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RailwayBlue,
                        focusedLabelColor = RailwayBlue
                    )
                )
                
                if (showError) {
                    Text(
                        text = "Invalid username or password",
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = {
                        if (username == "Arjun" && password == "123456") {
                            onLoginSuccess()
                        } else {
                            showError = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RailwayBlue,
                        contentColor = RailwayYellow
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("ಪ್ರವೇಶಿಸಿ (Login)", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(trains: List<Train>, onSpeak: (String) -> Unit) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ನಮ್ಮ ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ (Namma Platform)", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RailwayBlue,
                    titleContentColor = RailwayYellow
                )
            )
        },
        containerColor = RailwayYellow
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Station Selector (Simulated)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = RailwayBlue,
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("ನಿಲ್ದಾಣ (Station):", color = RailwayYellow, fontSize = 12.sp)
                        Text("ದೊಡ್ಡಬಳ್ಳಾಪುರ (Doddaballapur)", color = RailwayYellow, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("ಪರಿಶೀಲಿಸಿ ▾", color = RailwayYellow)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "ಮುಂದಿನ 3 ರೈಲುಗಳು (Next 3 Trains)",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = RailwayBlue,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (trains.isEmpty()) {
                Text("No trains found in schedule.", color = RailwayBlue)
            } else {
                trains.take(3).forEach { train ->
                    TrainCard(train, onSpeak)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun TrainCard(train: Train, onSpeak: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, RailwayBlue)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(train.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RailwayBlue)
                    Text("ರೈಲು ಸಂಖ್ಯೆ: ${train.number}", fontSize = 14.sp, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("ಪ್ಲಾಟ್‌ಫಾರ್ಮ್", fontSize = 12.sp, color = RailwayBlue)
                    Text(train.platform, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = RailwayBlue)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("ಸಮಯ (Time): ${train.time}", fontWeight = FontWeight.Medium, color = RailwayBlue)
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text("ಬೋಗಿಗಳ ಜೋಡಣೆ (Coach Layout):", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RailwayBlue)
            
            Spacer(modifier = Modifier.height(4.dp))
            
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.LightGray.copy(alpha = 0.2f))
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(train.coaches) { coach ->
                    CoachItem(coach)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { onSpeak(train.announcement) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = RailwayBlue, contentColor = RailwayYellow),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("ಸಹಾಯ ಮಾಡಿ / Help Me (Speak)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CoachItem(name: String) {
    val bgColor = when {
        name == "Engine" -> Color.Black
        name.contains("General") -> Color(0xFFFFA500) // Orange for General
        name.contains("Ladies") -> Color(0xFFFFC0CB) // Pink for Ladies
        else -> RailwayBlue
    }
    
    val textColor = if (name == "Engine") Color.White else RailwayYellow
    
    Box(
        modifier = Modifier
            .width(60.dp)
            .height(40.dp)
            .background(bgColor, RoundedCornerShape(4.dp))
            .border(1.dp, Color.Black, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
