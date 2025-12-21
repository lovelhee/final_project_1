package com.ssafy.lasttable.feature.reservation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.lasttable.R
import com.ssafy.lasttable.core.component.MySpacer
import com.ssafy.lasttable.ui.theme.MainBrown

@Composable
fun ReservationScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Image(
                painter = painterResource(R.drawable.sample2),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth()
            )
            MySpacer(30.dp)
        }
        item {
            Text(
                text = "메뉴",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MainBrown
                ),
                modifier = Modifier.padding(start = 34.dp)
            )

            MySpacer(12.dp)

            MenuTabRow()
        }
    }
}
