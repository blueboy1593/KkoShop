package com.kko.kkoshop.data.datasource

import android.graphics.Color
import com.kko.kkoshop.domain.model.Banner
import com.kko.kkoshop.domain.model.Product
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Hard-coded "remote" data. In a real app this would be a Retrofit service or a Room
 * DAO; here it is the single source of truth so the toy app runs fully offline.
 */
@Singleton
class ProductLocalDataSource @Inject constructor() {

    fun banners(): List<Banner> = listOf(
        Banner("b1", "로켓배송 새벽 특가", "오늘 밤 주문 → 내일 아침 도착", 0xFF2E7CF6.toInt(), 0xFF1B4FD0.toInt()),
        Banner("b2", "추석 선물 기획전", "온 가족이 좋아하는 선물 모음", 0xFFB23A48.toInt(), 0xFF7A1F2B.toInt()),
        Banner("b3", "와우 회원 단독", "쿠폰 받고 추가 할인까지", 0xFF14A06E.toInt(), 0xFF0B6E4B.toInt()),
        Banner("b4", "오늘의 골드박스", "하루 한정 초특가", 0xFFF6A623.toInt(), 0xFFC97E10.toInt()),
    )

    fun products(): List<Product> {
        val categories = listOf("생필품", "식품", "가전", "패션", "뷰티", "유아동")
        val names = listOf(
            "프리미엄 무항생제 계란 30구", "촉촉한 3겹 화장지 30롤", "스테인리스 텀블러 500ml",
            "데일리 코튼 라운드 티셔츠", "수분 진정 토너 300ml", "유기농 어린이 칫솔 4입",
            "급속충전 보조배터리 20000mAh", "곰탕 600g 10팩", "논슬립 요가매트 6mm",
            "블루투스 5.3 무선 이어폰", "향균 실리콘 도마 3종", "기모 안감 수면양말 5족",
        )
        return List(names.size) { i ->
            Product(
                id = "p${i + 1}",
                title = names[i],
                price = (4_900 + Random(i).nextInt(40) * 1_000),
                category = categories[i % categories.size],
                rating = (40 + Random(i + 7).nextInt(10)) / 10.0,
                reviewCount = 100 + Random(i + 3).nextInt(9_900),
                rocket = i % 3 != 0,
                accentColor = ACCENTS[i % ACCENTS.size],
            )
        }
    }

    private companion object {
        val ACCENTS = listOf(
            Color.parseColor("#FFE0B2"), Color.parseColor("#C8E6C9"),
            Color.parseColor("#BBDEFB"), Color.parseColor("#F8BBD0"),
            Color.parseColor("#D1C4E9"), Color.parseColor("#FFCCBC"),
        )
    }
}
