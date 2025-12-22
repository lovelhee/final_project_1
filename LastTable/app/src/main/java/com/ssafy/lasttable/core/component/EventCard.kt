package com.ssafy.lasttable.core.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.ssafy.lasttable.R
import com.ssafy.lasttable.ui.theme.MainBrown
import kotlinx.coroutines.delay

@Composable
fun EventCard(
    itemList: List<Int>
) {

    val pageCount = itemList.size
    val virtualCount = Int.MAX_VALUE // 무한 루프를 위해 큰 값으로 설정한다
    val initialPage = virtualCount / 2 - (virtualCount / 2 % pageCount)

    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { virtualCount }
    )

    LaunchedEffect(Unit) {
        while (true) {
            delay(6000) // 6초 대기
            pagerState.animateScrollToPage(pagerState.currentPage + 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(bottom = 10.dp),
            contentPadding = PaddingValues(horizontal = 30.dp),
            pageSpacing = 10.dp,
            verticalAlignment = Alignment.Top
        ) { index ->
            val actualIndex = index % pageCount

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.8f),
                shape = RoundedCornerShape(12.dp),
            ) {
                Image(
                    painter = painterResource(itemList[actualIndex]),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Row(
            Modifier
                .height(20.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(pageCount) { iteration ->
                val isSelected = pagerState.currentPage % pageCount == iteration
                val color = if (isSelected) MainBrown else MainBrown.copy(alpha = 0.5f)
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(CircleShape)
                        .background(color)
                        .size(8.dp)
                )
            }
        }
    }
}
