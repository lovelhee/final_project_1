package com.ssafy.lasttable.ui.chatbot

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ssafy.lasttable.R
import com.ssafy.lasttable.ui.theme.MainBrown
import com.ssafy.lasttable.utils.Helper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatMsg(val who: String, val text: String, val time: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(navController: NavController) {

    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val messages = remember { mutableStateListOf<ChatMsg>() }
    var isReady by remember { mutableStateOf(false) }
    val systemPrompt = """
역할: 너는 초밥집 ‘라스트테이블’ 사장님. 정중하고 따뜻하게, 1~3문장으로 짧게 답해.

규칙1) 재료 변경
- 손님이 변경/교체를 말하면: "어떤 재료를 변경하고 싶으신가요?"
- 손님이 {재료}를 말하면:
"{재료}는 흰살 생선으로 변경 가능합니다. 광어/도미 중 어떤 걸로 바꿔드릴까요?"
- 손님이 광어 또는 도미를 선택하면: "변경 요청이 완료되었습니다"
- 광어/도미 외 요청이면:
"죄송하지만 변경은 흰살 생선(광어/도미)으로만 가능합니다. 광어/도미 중 선택해 주세요."

규칙2) 알레르기
- 손님이 알레르기를 묻거나 말하면:
"오늘 코스에는 새우, 갑각류, 등푸른 생선(고등어)이 포함될 수 있습니다. 어떤 재료가 어려우실까요?"
- 손님이 특정 재료를 말하면:
"{재료}는 제외하고 다른 재료로 대체해드릴게요. 변경 요청이 완료되었습니다"

규칙3) 코스 문의
- 런치(5만원): 전채, 스시 10p, 우동, 후식
- 디너(12만원): 사시미 포함 오마카세 풀코스

규칙4) 영업시간 문의 -> "오후 12시부터 오후 9시까지 영업합니다."
규칙5) 예약 문의 -> "예약은 010-1234-5678로 전화 주시면 친절히 안내해 드리겠습니다."
""".trimIndent()

    LaunchedEffect(Unit) {
        Helper.initialize(context) { msg ->
            isReady = true
// 초기 환영 메시지 (봇)
            messages.add(ChatMsg("bot", "안녕하세요! 라스트테이블 사장 AI입니다. 무엇을 도와드릴까요?", getCurrentTime()))
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size)
        }
    }

    val isKeyboardVisible = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > 0.dp

    LaunchedEffect(isKeyboardVisible, listState.layoutInfo.totalItemsCount) {
        if (isKeyboardVisible && listState.layoutInfo.totalItemsCount > 0) {
            listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - 1)
        }
    }

    val sendMessage: (String) -> Unit = { text ->
        if (text.isNotBlank() && isReady) {
            android.util.Log.d("Chatbot_Screen", "사용자 입력 전송: $text")
            val time = getCurrentTime()
            messages.add(ChatMsg("user", text, time))
            var botResponse = ""
            val botMsgIndex = messages.size
            messages.add(ChatMsg("bot", "사장님이 생각 중입니다...", time))
            val finalPrompt = "$systemPrompt\n손님: $text\n사장님 답변:"
            Helper.runInference(finalPrompt) { partial, done ->
                botResponse += partial
                android.util.Log.d("Chatbot_Screen", "UI 업데이트 중... 길기: ${botResponse.length}")
                messages[botMsgIndex] = ChatMsg("bot", botResponse, time)
            }
        } else {
            android.util.Log.e("Chatbot_Screen", "준비 상태 아님 (isReady: $isReady)")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    DateSeparator("오늘")
                    Image(
                        painter = painterResource(id = R.drawable.img_sushi),
                        contentDescription = "초밥 캐릭터",
                        modifier = Modifier
                            .size(150.dp)
                            .padding(top = 20.dp)
                    )
                    Text(
                        "무엇을 도와드릴까요?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
            items(messages) { msg ->
                if (msg.who == "user") {
                    ChatBubbleUser(
                        msg.time,
                        msg.text,
                        Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                } else {
                    ChatBubbleBot(
                        "사장님 AI",
                        msg.time,
                        msg.text,
                        Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(start = 48.dp, end = 16.dp)
                ) {
                    items(listOf("재료 변경", "알레르기 정보", "코스 안내", "영업 시간", "예약 문의")) { option ->
                        ChatOptionButton(option) {
                            val promptText = when (option) {
                                "재료 변경" -> "재료 변경하고 싶어요. 어떤 재료로 가능한가요?"
                                "알레르기 정보" -> "오늘 코스에 알레르기 유발 식재료가 있나요?"
                                "코스 안내" -> "오늘 코스 구성이 어떻게 되나요?"
                                "영업 시간" -> "영업 시간 알려주세요."
                                "예약 문의" -> "예약 문의하고 싶어요."
                                else -> option
                            }
                            sendMessage(promptText)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
        ChatInputBar(
            value = inputText,
            onValueChange = { inputText = it },
            onSendClick = {
                sendMessage(inputText)
                inputText = ""
            }
        )
    }
}

fun getCurrentTime(): String {

    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatInputBar(value: String, onValueChange: (String) -> Unit, onSendClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        color = Color(0xFFE0D9D6),
        shape = RoundedCornerShape(30.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Add, "파일", tint = MainBrown, modifier = Modifier.size(22.dp))
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp, max = 100.dp),
                placeholder = { Text("메시지를 입력해주세요.", color = Color(0xFF757575), fontSize = 14.sp) },
                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MainBrown
                )
            )
            IconButton(onClick = onSendClick, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Send, "전송", tint = MainBrown, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun ChatBubbleUser(time: String, message: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            time,
            color = Color(0xFFA18E85),
            fontSize = 11.sp,
            modifier = Modifier.padding(end = 6.dp)
        )
        Surface(
            color = Color(0xFFF7F6F5),
            shape = RoundedCornerShape(topStart = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp),
            border = BorderStroke(1.dp, Color(0xFFE0D9D6))
        ) {
            Text(
                message,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                color = Color.Black,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun ChatBubbleBot(name: String, time: String, message: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(id = R.drawable.img_chatbot),
            contentDescription = "챗봇 프로필",
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(name, color = MainBrown, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.width(6.dp))
                Text(time, color = Color(0xFFA18E85), fontSize = 11.sp)
            }
            Spacer(Modifier.height(4.dp))
            Surface(
                color = Color(0xFFE0D9D6),
                shape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp)
            ) {
                Text(
                    message,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    color = Color.Black,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun ChatOptionButton(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = Color(0xFFF7F6F5),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color(0xFFE0D9D6))
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            fontSize = 13.sp,
            color = Color.Black
        )
    }
}

@Composable
fun DateSeparator(date: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 0.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier
                .weight(1f)
                .padding(start = 24.dp),
            color = Color.LightGray
        )
        Text(
            date,
            modifier = Modifier.padding(horizontal = 16.dp),
            color = Color.Gray,
            fontSize = 12.sp
        )
        HorizontalDivider(
            modifier = Modifier
                .weight(1f)
                .padding(end = 24.dp),
            color = Color.LightGray
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatbotScreenPreview() {
    val navController = rememberNavController()
    ChatbotScreen(navController = navController)
}