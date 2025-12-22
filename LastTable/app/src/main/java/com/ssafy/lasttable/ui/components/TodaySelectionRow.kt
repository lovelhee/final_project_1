package com.ssafy.lasttable.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ssafy.lasttable.R
import com.ssafy.lasttable.base.ApplicationClass
import com.ssafy.lasttable.data.remote.model.ChefSelection
import com.ssafy.lasttable.ui.theme.MainBrown

@Composable
fun TodaySelectionRow(list: List<ChefSelection>) {
    LazyRow(
        modifier = Modifier.padding(horizontal = 18.dp)
    ) {
        if (list.isEmpty()) {
            item {
                Text("아직은 재료가 없어용")
            }

        } else {
            items(list) {
                Column(
                    modifier = Modifier.padding(end = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val imageUrl = "${ApplicationClass.SELECTION_IMG_URL}${it.img}"

                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        placeholder = painterResource(R.drawable.sample2),
                        error = painterResource(R.drawable.sample2)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = it.name,
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = MainBrown,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }
    }
}
