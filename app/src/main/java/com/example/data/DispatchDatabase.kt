package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Database(
  entities = [DriverEntity::class, DispatchEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class DispatchDatabase : RoomDatabase() {
  abstract fun dispatchDao(): DispatchDao

  companion object {
    @Volatile private var instance: DispatchDatabase? = null

    fun getInstance(context: Context): DispatchDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                DispatchDatabase::class.java,
                "truck_dispatch.db",
              )
              .build()
              .also { instance = it }
        }
  }
}

object DateTimeUtils {
  private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.KOREA)
  private val timestampFormat = SimpleDateFormat("MM/dd HH:mm", Locale.KOREA)
  private val shortDateFormat = SimpleDateFormat("MM/dd (E)", Locale.KOREA)

  fun today(): String {
    return dateFormat.format(Calendar.getInstance().time)
  }

  fun offsetDays(days: Int): String {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, days)
    return dateFormat.format(calendar.time)
  }

  fun nowTimestamp(): String {
    return timestampFormat.format(Calendar.getInstance().time)
  }

  fun formatShortDate(dateString: String): String {
    return try {
      val parsed = dateFormat.parse(dateString) ?: return dateString
      shortDateFormat.format(parsed)
    } catch (_: Exception) {
      dateString
    }
  }

  fun formatMonthDay(dateString: String): String {
    return if (dateString.length >= 10) {
      "${dateString.substring(5, 7)}/${dateString.substring(8, 10)}"
    } else {
      dateString
    }
  }
}

object SeedData {
  val drivers: List<DriverEntity> =
    listOf(
      DriverEntity(
        name = "김철수",
        vehicleNumber = "경기82바 4120",
        phone = "010-2341-8890",
        truckType = "11톤 윙바디",
      ),
      DriverEntity(
        name = "이영호",
        vehicleNumber = "인천85사 7712",
        phone = "010-5512-3044",
        truckType = "5톤 카고",
      ),
      DriverEntity(
        name = "박민수",
        vehicleNumber = "부산91아 3058",
        phone = "010-8901-6621",
        truckType = "25톤 트레일러",
      ),
    )

  fun buildDispatches(): List<DispatchEntity> {
    val today = DateTimeUtils.today()
    val tomorrow = DateTimeUtils.offsetDays(1)
    val todayMd = DateTimeUtils.formatMonthDay(today)
    val now = System.currentTimeMillis()
    return listOf(
      DispatchEntity(
        date = today,
        vehicleNumber = "경기82바 4120",
        driverName = "김철수",
        origin = "인천항 제3부두",
        destination = "용인 물류센터",
        departureTime = "08:30",
        cargoNote = "전자부품 팔레트 12EA / 우천 시 방수포 점검 필수",
        status = DispatchStatus.PENDING.name,
        createdAt = now - 50000,
      ),
      DispatchEntity(
        date = today,
        vehicleNumber = "인천85사 7712",
        driverName = "이영호",
        origin = "화성 동탄 단지",
        destination = "천안 산업단지",
        departureTime = "11:30",
        cargoNote = "포장재 롤 18개 / 도착 30분 전 담당자 연락",
        status = DispatchStatus.PENDING.name,
        createdAt = now - 40000,
      ),
      DispatchEntity(
        date = today,
        vehicleNumber = "경기82바 4120",
        driverName = "김철수",
        origin = "평택 제2공장",
        destination = "대전 유성 창고",
        departureTime = "14:00",
        cargoNote = "자동차 금형 4.5톤 / 지게차 하차 대기",
        status = DispatchStatus.CONFIRMED.name,
        confirmedAt = "$todayMd 07:42",
        createdAt = now - 30000,
      ),
      DispatchEntity(
        date = today,
        vehicleNumber = "인천85사 7712",
        driverName = "이영호",
        origin = "서울 가락시장",
        destination = "수원 영통 냉장창고",
        departureTime = "06:00",
        cargoNote = "신선식품 냉장박스 80개 / 적재 온도 2℃ 유지",
        status = DispatchStatus.COMPLETED.name,
        confirmedAt = "$todayMd 05:20",
        completedAt = "$todayMd 07:55",
        createdAt = now - 20000,
      ),
      DispatchEntity(
        date = tomorrow,
        vehicleNumber = "부산91아 3058",
        driverName = "박민수",
        origin = "부산 신항 터미널",
        destination = "대구 달성 공단",
        departureTime = "09:00",
        cargoNote = "철강 코일 22톤 / 결속 체인 4조 체결 확인",
        status = DispatchStatus.PENDING.name,
        createdAt = now - 10000,
      ),
    )
  }
}
