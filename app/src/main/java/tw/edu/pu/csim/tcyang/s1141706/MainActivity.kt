
package tw.edu.pu.csim.tcyang.s1141706

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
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

    var selectedAnimal by remember {
        mutableStateOf("fish")
    }

    // 儲存所有畫過的線
    val allStrokes = remember {
        mutableStateListOf<SnapshotStateList<Offset>>()
    }

    // 清除後顯示的提示文字
    var message by remember {
        mutableStateOf("")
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
                onClick = {
                    // 第五題再加入辨識功能
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF66558F)
                )
            ) {
                Text("辨識")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    allStrokes.clear()
                    message = "請在畫布塗鴉，再按「辨識」"
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF66558F)
                )
            ) {
                Text("清除")
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = if (message.isNotEmpty()) {
                    message
                } else {
                    "請畫出 ${animalChineseName(selectedAnimal)}"
                },
                fontSize = 16.sp
            )
        }

        // 左側動物、右側畫布
        Row(
            modifier = Modifier.fillMaxSize()
        ) {

            AnimalList(
                selectedAnimal = selectedAnimal,
                onAnimalClick = { animal ->
                    selectedAnimal = animal
                    message = ""
                },
                modifier = Modifier
                    .width(220.dp)
                    .fillMaxHeight()
            )

            Spacer(modifier = Modifier.width(12.dp))

            // 右側畫布
            DrawingCanvas(
                allStrokes = allStrokes,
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
                .height(180.dp),
            contentScale = ContentScale.Fit
        )
    }
}

// 右側自由塗鴉畫布
@Composable
fun DrawingCanvas(
    allStrokes: SnapshotStateList<SnapshotStateList<Offset>>,
    modifier: Modifier = Modifier
) {

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {

                detectDragGestures(
                    onDragStart = { offset ->

                        // 開始一條新的線
                        val newStroke = mutableStateListOf<Offset>()
                        newStroke.add(offset)
                        allStrokes.add(newStroke)
                    },

                    onDrag = { change, _ ->

                        // 儲存手指移動的位置
                        val lastStroke = allStrokes.lastOrNull()

                        lastStroke?.add(change.position)
                    }
                )
            }
    ) {

        // 畫出所有線條
        allStrokes.forEach { stroke ->

            if (stroke.size == 1) {
                drawCircle(
                    color = Color.Black,
                    radius = 4.dp.toPx(),
                    center = stroke[0]
                )
            }

            for (i in 0 until stroke.size - 1) {
                drawLine(
                    color = Color.Black,
                    start = stroke[i],
                    end = stroke[i + 1],
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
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
