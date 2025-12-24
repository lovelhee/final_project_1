package com.ssafy.lasttable.ui.reservation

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
import com.ssafy.lasttable.data.remote.model.Menu
import com.ssafy.lasttable.ui.components.CircleTextBox
import com.ssafy.lasttable.ui.theme.MainBrown


@Composable
fun MenuItem(
    menu: Menu,
    onItemClick: (menuId: Long) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
            .clickable { onItemClick(menu.menuId) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = "${ApplicationClass.MENU_IMG_URL}${menu.img}",
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
            placeholder = painterResource(R.drawable.sample2),
            error = painterResource(R.drawable.sample2)
        )

        Column(
            modifier = Modifier.padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = menu.name,
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MainBrown
                )
            )

            Text(
                text = menu.description,
                style = TextStyle(fontSize = 12.sp, color = MainBrown)
            )

            CircleTextBox(menu.sushiPieces)
        }

    }

}