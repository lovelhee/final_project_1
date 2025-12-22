package com.ssafy.lasttable.ui.reservation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ssafy.lasttable.R
import com.ssafy.lasttable.base.ApplicationClass
import com.ssafy.lasttable.ui.components.MySpacer
import com.ssafy.lasttable.ui.components.ReserveBottomBar
import com.ssafy.lasttable.ui.theme.MainBrown

@Composable
fun MenuDetailScreen(menuId: Long) {
    val viewModel: ReservationViewModel = viewModel()
    val menu by viewModel.menu.collectAsState()

    LaunchedEffect(menuId) {
        viewModel.getMenu(menuId)
    }

    Scaffold(
        modifier = Modifier.background(Color.White),
        bottomBar = { ReserveBottomBar() }
    ) {
        LazyColumn(
            modifier = Modifier
                .background(Color.White)
                .padding(it)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                MySpacer(30.dp)
                Text(
                    text = menu.name,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainBrown
                    )
                )
            }

            item {
                Text(
                    text = menu.longDescription,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = MainBrown.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.width(300.dp),
                )
            }

            item {
                MySpacer(20.dp)

                AsyncImage(
                    model = "${ApplicationClass.MENU_IMG_URL}${menu.img}",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.0f),
                    placeholder = painterResource(R.drawable.sample2),
                    error = painterResource(R.drawable.sample2)
                )

            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Text(
                        text = "이 코스를 할인된 가격으로 예약할 수 있어요",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MainBrown
                        ),
                        modifier = Modifier.padding(vertical = 18.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        LastTableItem({})
                        LastTableItem({})
                    }

                }
            }

        }
    }
}