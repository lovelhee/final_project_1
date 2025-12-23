package com.ssafy.lasttable.ui.reservation

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ssafy.lasttable.R
import com.ssafy.lasttable.base.ApplicationClass
import com.ssafy.lasttable.data.remote.model.LastTable
import com.ssafy.lasttable.ui.components.CircleTextBox
import com.ssafy.lasttable.ui.lasttable.LastTableUiModel
import com.ssafy.lasttable.ui.theme.MainBrown


@Composable
fun LastTableItemRow(
    item: LastTableUiModel,
    onItemClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
            .clickable { onItemClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = "${ApplicationClass.SELECTION_IMG_URL}${item.menuImg}",
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(16.dp)),
            placeholder = painterResource(R.drawable.sample2),
            error = painterResource(R.drawable.sample2)
        )

        Column(
            modifier = Modifier.padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = item.menuName,
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MainBrown
                )
            )

            Text(
                text = item.menuDescription,
                style = TextStyle(fontSize = 12.sp, color = MainBrown)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CircleTextBox(item.dDayText)
                CircleTextBox(item.peopleText)
                CircleTextBox(item.timeText)
            }
        }
    }
}
