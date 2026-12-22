
package tw.edu.pu.csim.tcyang.s1141706

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.edu.pu.csim.tcyang.s1141706.ui.theme.S1141706Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            S1141706Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    ExamScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {

    // 儲存目前選擇的動物
    var selectedAnimal by remember {
        mutableStateOf("fish")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {

        // 上方標題和按鈕
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "動物塗鴉 (寺崎七緒)",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF66558F)
                )
            ) {
                Text("辨識")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF66558F)
                )
            ) {
                Text("清除")
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "請畫出 ${animalChineseName(selectedAnimal)}"
            )
        }

        // 左側動物和右側畫布
        Row(
            modifier = Modifier.fillMaxSize()
        ) {

            AnimalList(
                selectedAnimal = selectedAnimal,
                onAnimalClick = { animal ->
                    selectedAnimal = animal
                },
                modifier = Modifier
                    .width(220.dp)
                    .fillMaxHeight()
            )

            Spacer(modifier = Modifier.width(12.dp))

            // 第四題再加入畫圖功能
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .border(2.dp, Color.Blue)
            )
        }
    }
}

// 左側動物清單
@Composable
fun AnimalList(
    selectedAnimal: String,
    onAnimalClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.verticalScroll(
            rememberScrollState()
        )
    ) {

        AnimalItem(
            name = "幸福魚 (fish)",
            animal = "fish",
            imageId = R.drawable.fish,
            selectedAnimal = selectedAnimal,
            onAnimalClick = onAnimalClick
        )

        AnimalItem(
            name = "喜樂羊 (sheep)",
            animal = "sheep",
            imageId = R.drawable.sheep,
            selectedAnimal = selectedAnimal,
            onAnimalClick = onAnimalClick
        )

        AnimalItem(
            name = "平安鴿 (dove)",
            animal = "dove",
            imageId = R.drawable.dove,
            selectedAnimal = selectedAnimal,
            onAnimalClick = onAnimalClick
        )
    }
}

// 單一動物項目
@Composable
fun AnimalItem(
    name: String,
    animal: String,
    imageId: Int,
    selectedAnimal: String,
    onAnimalClick: (String) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onAnimalClick(animal)
            }
            .padding(8.dp)
    ) {

        Text(
            text = "請畫出 $name",
            fontSize = 18.sp,
            fontWeight = if (selectedAnimal == animal) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Image(
            painter = painterResource(id = imageId),
            contentDescription = animal,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .border(
                    width = if (selectedAnimal == animal) 3.dp else 0.dp,
                    color = if (selectedAnimal == animal) {
                        Color.Blue
                    } else {
                        Color.Transparent
                    }
                ),
            contentScale = ContentScale.Fit
        )
    }
}

// 動物名稱轉換
fun animalChineseName(animal: String): String {
    return when (animal) {
        "fish" -> "幸福魚 (fish)"
        "sheep" -> "喜樂羊 (sheep)"
        "dove" -> "平安鴿 (dove)"
        else -> "幸福魚 (fish)"
    }
}
