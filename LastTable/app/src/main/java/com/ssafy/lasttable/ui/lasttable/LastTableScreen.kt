package com.ssafy.lasttable.ui.lasttable

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ssafy.lasttable.R
import com.ssafy.lasttable.ui.components.MySpacer
import com.ssafy.lasttable.ui.reservation.LastTableItemRow

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun LastTableScreen() {

    val viewModel: LastTableViewModel = viewModel()
    val list by viewModel.lastTables.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadLastTables()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // 상단 배너
        Image(
            painter = painterResource(R.drawable.sample4),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth(),
            contentScale = ContentScale.FillWidth
        )
        MySpacer(20.dp)

        // 리스트
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(list) {
                LastTableItemRow(
                    item = it,
                    onItemClick = { /* 다음 단계 */ }
                )
            }
        }
    }
}