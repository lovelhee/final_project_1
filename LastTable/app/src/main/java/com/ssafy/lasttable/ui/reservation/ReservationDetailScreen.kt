package com.ssafy.lasttable.ui.reservation

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ssafy.lasttable.R
import com.ssafy.lasttable.base.ApplicationClass
import com.ssafy.lasttable.data.remote.model.ReservationRequest
import com.ssafy.lasttable.navigation.Routes
import com.ssafy.lasttable.ui.components.MySpacer
import com.ssafy.lasttable.ui.components.ReserveBottomBar
import com.ssafy.lasttable.ui.lasttable.LastTableItemRow
import com.ssafy.lasttable.ui.lasttable.LastTableViewModel
import com.ssafy.lasttable.ui.theme.MainBrown
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuDetailScreen(
    navController: NavController,
    menuId: Long
) {
    val rViewModel: ReservationViewModel = viewModel()
    val lViewModel: LastTableViewModel = viewModel()

    val menu by rViewModel.menu.collectAsState()
    val selectionSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val confirmSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var showSelectionSheet by remember { mutableStateOf(false) }
    var showConfirmSheet by remember { mutableStateOf(false) }

    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var selectedCount by remember { mutableStateOf(1) }

    val context = LocalContext.current

    val lastTables by lViewModel.lastTables.collectAsState()

    LaunchedEffect(menuId) {
        rViewModel.getMenu(menuId)
        lViewModel.loadLastTablesByMenu(menuId)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = dateFormat.format(Date())

        rViewModel.fetchAvailableTimes(menuId, today)
    }

    Scaffold(
        modifier = Modifier.background(Color.White),
        bottomBar = {
            ReserveBottomBar(
                onReserveClick = {
                    showSelectionSheet = true
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .background(Color.White)
                .padding(paddingValues)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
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
                    modifier = Modifier.width(300.dp)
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        lastTables.forEach {


                            LastTableItemRow(
                                item = it,
                                onItemClick = { navController.navigate(Routes.lastTableWithId(it.reservationId)) })
                        }
                    }
                }
            }
        }
    }

    if (showSelectionSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSelectionSheet = false },
            sheetState = selectionSheetState,
            containerColor = Color.White,
            dragHandle = null
        ) {
            ReservationSelectionSheet(
                viewModel = rViewModel,
                menuId = menuId,
                onNextClick = { date, time, count ->
                    selectedDate = date
                    selectedTime = time
                    selectedCount = count
                    showSelectionSheet = false
                    showConfirmSheet = true
                },
            )
        }
    }

    if (showConfirmSheet) {
        ModalBottomSheet(
            onDismissRequest = { showConfirmSheet = false },
            sheetState = confirmSheetState,
            containerColor = Color.White,
            dragHandle = null
        ) {
            ReservationConfirmSheet(
                menu = menu,
                selectedDate = selectedDate,
                selectedTime = selectedTime,
                selectedCount = selectedCount,
                onConfirm = {
                    val reservedAt = "$selectedDate $selectedTime:00"
                    val request = ReservationRequest(
                        userId = ApplicationClass.getSavedUserId(),
                        menuId = menuId,
                        reservedAt = reservedAt,
                        depositAmount = menu.price * selectedCount,
                        peopleCount = selectedCount
                    )

                    rViewModel.createReservation(
                        request = request,
                        onSuccess = {
                            showConfirmSheet = false
                            Toast.makeText(context, "예약에 성공하였습니다.", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        },
                        onError = {
                            Toast.makeText(context, "예약에 실패하였습니다.", Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                onDismiss = {
                    scope.launch {
                        confirmSheetState.hide()
                        showConfirmSheet = false
                    }
                }
            )
        }
    }
}