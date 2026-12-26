package com.example.data

enum class DispatchStatus(val label: String) {
  PENDING("대기"),
  CONFIRMED("확인완료"),
  COMPLETED("운행완료");

  companion object {
    fun fromName(value: String): DispatchStatus =
      entries.firstOrNull { it.name == value } ?: PENDING
  }
}

enum class AppMode(val label: String) {
  ADMIN("사무실 관리자 모드"),
  DRIVER("기사 모드"),
}

enum class AdminStatusFilter(val label: String) {
  ALL("전체"),
  UNCONFIRMED("미확인만 보기"),
}
