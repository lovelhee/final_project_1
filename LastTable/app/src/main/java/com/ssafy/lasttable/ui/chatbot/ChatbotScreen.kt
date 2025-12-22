package com.ssafy.lasttable.ui.chatbot

import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ssafy.lasttable.R
import com.ssafy.lasttable.ui.components.TopBar // 공유해주신 TopBar 임포트
import com.ssafy.lasttable.ui.theme.MainBrown
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(navController: NavController) {
    var inputText by remember { mutableStateOf("") }

    // 스크롤 상태 관리를 위한 state
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopBar(navController = navController) },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth().imePadding(), // 키보드 올라올 때 입력창도 같이 올라오도록 설정
                color = Color.White
            ) {
                ChatInputBar(
                    value = inputText,
                    onValueChange = { inputText = it },
                    onSendClick = {
                        // 메시지 전송 시 최하단으로 스크롤 이동 로직 (예시)
                        coroutineScope.launch {
                            // 아이템 개수가 늘어났을 때 마지막 인덱스로 이동
                            listState.animateScrollToItem(Int.MAX_VALUE)
                        }
                        inputText = ""
                    }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                state = listState, // 스크롤 상태 연결
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // 상단 고정 영역을 item으로 넣어 스크롤 시 같이 올라가게 설정
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DateSeparator("오늘")
                        Image(
                            painter = painterResource(id = R.drawable.img_sushi),
                            contentDescription = "초밥 캐릭터",
                            modifier = Modifier.size(150.dp).padding(top = 20.dp)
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

                // 채팅 메시지들 (메시지가 길어져도 자동 줄바꿈 및 스크롤 지원)
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ChatBubbleBot(
                            name = "챗봇",
                            time = "14:08",
                            message = "안녕하세요. 라스트테이블입니다 😊 문의하실 내용을 입력해주세요."
                        )
                        Spacer(Modifier.height(12.dp))

                        ChatBubbleBot(
                            name = "챗봇",
                            time = "14:08",
                            message = "문의하실 내용을 간단히 입력하시거나,\n아래 버튼을 선택해 주세요."
                        )

                        // 복구된 옵션 버튼들
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.padding(start = 48.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ChatOptionButton("재료 변경")
                            ChatOptionButton("알레르기 정보")
                            ChatOptionButton("Today’s Course")
                        }

                        Spacer(Modifier.height(24.dp))

                        ChatBubbleUser(
                            time = "14:09",
                            message = "이 메시지는 아주 길게 작성된 테스트 메시지입니다. 메시지가 길어지면 말풍선 너비가 조절되며 자동으로 다음 줄로 넘어가게 됩니다. 레이아웃이 깨지지 않는지 확인해보세요!"
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatInputBar(value: String, onValueChange: (String) -> Unit, onSendClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        color = Color(0xFFE0D9D6),
        shape = RoundedCornerShape(30.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Add, "파일", tint = MainBrown, modifier = Modifier.size(24.dp))
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("메시지를 입력해주세요.", color = Color(0xFF757575)) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MainBrown
                )
            )
            IconButton(onClick = onSendClick) { // 전송 버튼 클릭 이벤트 연결
                Icon(Icons.Default.Send, "전송", tint = MainBrown, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
fun ChatBubbleUser(time: String, message: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = time,
            color = Color(0xFFA18E85),
            fontSize = 11.sp,
            modifier = Modifier.padding(end = 6.dp)
        )
        Surface(
            color = Color(0xFFF7F6F5), // 배경색 #F7F6F5
            shape = RoundedCornerShape(topStart = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp),
            modifier = Modifier.border(1.dp, Color(0xFFE0D9D6), RoundedCornerShape(topStart = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp)) // 테두리 #E0D9D6
        ) {
            Text(
                text = message,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                color = Color.Black,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun ChatBubbleBot(name: String, time: String, message: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        // 2. 챗봇 프로필 이미지 (img_chatbot.png)
        Image(
            painter = painterResource(id = R.drawable.img_chatbot),
            contentDescription = "챗봇 프로필",
            modifier = Modifier.size(40.dp).clip(CircleShape)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Row(verticalAlignment = Alignment.Bottom) {
                // 6. 이름색 MainBrown, 시간색 #A18E85
                Text(name, color = MainBrown, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.width(6.dp))
                Text(time, color = Color(0xFFA18E85), fontSize = 11.sp)
            }
            Spacer(Modifier.height(4.dp))
            // 3. 챗봇 말풍선 배경색 #E0D9D6, 7. 텍스트색 검정
            Surface(
                color = Color(0xFFE0D9D6),
                shape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp)
            ) {
                Text(
                    text = message,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    color = Color.Black,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun ChatOptionButton(text: String) {
    Surface(
        color = Color(0xFFF7F6F5),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.border(1.dp, Color(0xFFE0D9D6), RoundedCornerShape(20.dp))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            fontSize = 13.sp,
            color = Color.Black
        )
    }
}

@Composable
fun DateSeparator(date: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f).padding(start = 24.dp), color = Color.LightGray)
        Text(date, modifier = Modifier.padding(horizontal = 16.dp), color = Color.Gray, fontSize = 12.sp)
        HorizontalDivider(modifier = Modifier.weight(1f).padding(end = 24.dp), color = Color.LightGray)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatbotScreenPreview() {
    // 미리보기를 위한 가상 NavController 생성
    val navController = rememberNavController()

    // 프로젝트 테마가 있다면 적용 (예: LastTableTheme)
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        // navController를 인자로 전달
        ChatbotScreen(navController = navController)
    }
}