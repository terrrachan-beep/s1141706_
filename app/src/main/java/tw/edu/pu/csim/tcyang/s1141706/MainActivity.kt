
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ML Kit
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.recognition.Ink
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions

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

    // 選擇的動物
    var selectedAnimal by remember {
        mutableStateOf("fish")
    }

    // 儲存所有線條
    val allStrokes = remember {
        mutableStateListOf<SnapshotStateList<Offset>>()
    }

    // ML Kit 筆跡資料
    var inkBuilder by remember {
        mutableStateOf(Ink.builder())
    }

    // 辨識結果
    var recognizedText by remember {
        mutableStateOf("請在畫布塗鴉，再按「辨識」")
    }

    // 避免重複按辨識
    var isRecognizing by remember {
        mutableStateOf(false)
    }

    // AutoDraw 模型識別碼
    val modelIdentifier = remember {
        try {
            DigitalInkRecognitionModelIdentifier
                .fromLanguageTag("zxx-Zsym-x-autodraw")
        } catch (e: Exception) {
            null
        }
    }

    // 建立辨識模型
    val model = remember(modelIdentifier) {
        modelIdentifier?.let {
            DigitalInkRecognitionModel.builder(it).build()
        }
    }

    // 建立辨識器
    val recognizer = remember(model) {
        model?.let {
            DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(it).build()
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {

        // 上方標題與按鈕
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

            Spacer(modifier = Modifier.width(12.dp))

            // 辨識按鈕
            Button(
                enabled = !isRecognizing,
                onClick = {

                    val ink = inkBuilder.build()

                    if (ink.strokes.isEmpty()) {
                        recognizedText = "請先塗鴉"
                        return@Button
                    }

                    if (model == null || recognizer == null) {
                        recognizedText = "模型建立失敗"
                        return@Button
                    }

                    isRecognizing = true
                    recognizedText = "正在辨識中..."

                    // 下載模型
                    RemoteModelManager.getInstance()
                        .download(
                            model,
                            DownloadConditions.Builder().build()
                        )
                        .addOnSuccessListener {

                            // AI辨識
                            recognizer.recognize(ink)
                                .addOnSuccessListener { result ->

                                    if (result.candidates.isNotEmpty()) {

                                        val topCandidate =
                                            result.candidates[0].text

                                        if (
                                            topCandidate.equals(
                                                selectedAnimal,
                                                ignoreCase = true
                                            )
                                        ) {
                                            recognizedText =
                                                "辨識結果: $topCandidate，答對了！"
                                        } else {
                                            recognizedText =
                                                "辨識結果: $topCandidate，與題目不符！"
                                        }

                                    } else {
                                        recognizedText = "無法辨識"
                                    }

                                    isRecognizing = false
                                }
                                .addOnFailureListener { e ->

                                    recognizedText =
                                        "辨識失敗: ${e.message}"

                                    isRecognizing = false
                                }
                        }
                        .addOnFailureListener { e ->

                            recognizedText =
                                "模型下載失敗: ${e.message}"

                            isRecognizing = false
                        }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF66558F)
                )
            ) {
                Text("辨識")
            }

            Spacer(modifier = Modifier.width(8.dp))

            // 清除按鈕
            Button(
                onClick = {

                    // 清除所有畫線
                    allStrokes.clear()

                    // 重設AI筆跡資料
                    inkBuilder = Ink.builder()

                    // 重設結果
                    recognizedText =
                        "請在畫布塗鴉，再按「辨識」"
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF66558F)
                )
            ) {
                Text("清除")
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = recognizedText,
                fontSize = 14.sp
            )
        }

        // 左側動物清單與右側畫布
        Row(
            modifier = Modifier.fillMaxSize()
        ) {

            // 左側動物清單
            AnimalList(
                selectedAnimal = selectedAnimal,
                onAnimalClick = { animal ->

                    selectedAnimal = animal

                    recognizedText =
                        "請畫出 ${animalChineseName(animal)}"
                },
                modifier = Modifier
                    .width(220.dp)
                    .fillMaxHeight()
            )

            Spacer(modifier = Modifier.width(12.dp))

            // 右側畫布
            DrawingCanvas(
                allStrokes = allStrokes,

                onStrokeFinished = { stroke ->

                    // 將每一筆加入AI資料
                    inkBuilder.addStroke(stroke)
                },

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
    onStrokeFinished: (Ink.Stroke) -> Unit,
    modifier: Modifier = Modifier
) {

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {

                // 現在正在畫的線
                var currentStrokeBuilder: Ink.Stroke.Builder? = null

                detectDragGestures(

                    // 手指按下：新增一條線
                    onDragStart = { offset ->

                        // 建立新的線條資料
                        val newStroke =
                            mutableStateListOf<Offset>()

                        newStroke.add(offset)

                        // 加入線條清單
                        allStrokes.add(newStroke)

                        // 建立AI筆跡
                        currentStrokeBuilder = Ink.Stroke.builder()

                        currentStrokeBuilder?.addPoint(
                            Ink.Point.create(
                                offset.x,
                                offset.y,
                                System.currentTimeMillis()
                            )
                        )
                    },

                    // 手指移動：更新線條
                    onDrag = { change, _ ->

                        change.consume()

                        val position = change.position

                        // 更新畫面座標
                        allStrokes.lastOrNull()?.add(position)

                        // 更新AI筆跡座標
                        currentStrokeBuilder?.addPoint(
                            Ink.Point.create(
                                position.x,
                                position.y,
                                System.currentTimeMillis()
                            )
                        )
                    },

                    // 手指離開：保存一筆線條
                    onDragEnd = {

                        currentStrokeBuilder?.build()?.let { stroke ->
                            onStrokeFinished(stroke)
                        }

                        currentStrokeBuilder = null
                    },

                    // 手指操作取消
                    onDragCancel = {

                        currentStrokeBuilder = null
                    }
                )
            }
    ) {

        // 畫出所有線條
        allStrokes.forEach { stroke ->

            // 只有一個座標時，畫出一個點
            if (stroke.size == 1) {
                drawCircle(
                    color = Color.Black,
                    radius = 3.dp.toPx(),
                    center = stroke[0]
                )
            }

            // 將座標連接成線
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
