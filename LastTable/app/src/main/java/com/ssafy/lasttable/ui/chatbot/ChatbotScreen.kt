package com.ssafy.lasttable.ui.chatbot

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ssafy.lasttable.R
import com.ssafy.lasttable.ui.theme.MainBrown
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(navController: NavController) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val isKeyboardVisible = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > 0.dp

    LaunchedEffect(isKeyboardVisible, listState.layoutInfo.totalItemsCount) {
        if (isKeyboardVisible && listState.layoutInfo.totalItemsCount > 0) {
            listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - 1)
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
            contentPadding = PaddingValues(top = 0.dp, bottom = 20.dp)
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

            item {
                ChatBubbleBot(
                    name = "챗봇",
                    time = "14:08",
                    message = "안녕하세요. 라스트테이블입니다 😊",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item { Spacer(Modifier.height(12.dp)) }
            item {
                ChatBubbleBot(
                    name = "챗봇",
                    time = "14:08",
                    message = "문의하실 내용을 간단히 입력하시거나,\n아래 버튼을 선택해 주세요.",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(start = 48.dp, end = 16.dp)
                ) {
                    items(listOf("재료 변경", "알레르기 정보", "코스 안내", "영업 시간", "예약 문의")) { option ->
                        ChatOptionButton(option)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            items(15) { index ->
                ChatBubbleUser(
                    time = "14:10",
                    message = "최신 메시지 확인용 테스트 $index",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
                if (index == 14) {
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            tonalElevation = 0.dp
        ) {
            ChatInputBar(
                value = inputText,
                onValueChange = { inputText = it },
                onSendClick = {
                    if (inputText.isNotBlank()) {
                        coroutineScope.launch {
                            val lastIndex = listState.layoutInfo.totalItemsCount - 1
                            if (lastIndex >= 0) {
                                listState.animateScrollToItem(lastIndex)
                            }
                        }
                        inputText = ""
                    }
                }
            )
        }
    }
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
        Text(time, color = Color(0xFFA18E85), fontSize = 11.sp, modifier = Modifier.padding(end = 6.dp))
        Surface(
            color = Color(0xFFF7F6F5),
            shape = RoundedCornerShape(topStart = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp),
            border = BorderStroke(1.dp, Color(0xFFE0D9D6))
        ) {
            Text(message, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), color = Color.Black, lineHeight = 20.sp)
        }
    }
}

@Composable
fun ChatBubbleBot(name: String, time: String, message: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(id = R.drawable.img_chatbot),
            contentDescription = "챗봇 프로필",
            modifier = Modifier.size(40.dp).clip(CircleShape)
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
                Text(message, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), color = Color.Black, lineHeight = 20.sp)
            }
        }
    }
}

@Composable
fun ChatOptionButton(text: String) {
    Surface(
        color = Color(0xFFF7F6F5),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color(0xFFE0D9D6))
    ) {
        Text(text, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 13.sp, color = Color.Black)
    }
}

@Composable
fun DateSeparator(date: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 0.dp, bottom = 10.dp),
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
    val navController = rememberNavController()
    ChatbotScreen(navController = navController)
}