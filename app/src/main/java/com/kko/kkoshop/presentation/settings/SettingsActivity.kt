package com.kko.kkoshop.presentation.settings

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kko.kkoshop.databinding.ActivitySettingsBinding
import com.kko.kkoshop.launcher.IconAliasManager

/**
 * Hosts the dynamic app-icon switch. Toggles between the two launcher activity-alias
 * components via [IconAliasManager]. No Hilt needed here — kept deliberately plain.
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val iconManager by lazy { IconAliasManager(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backButton.setOnClickListener { finish() }
        binding.applyDefault.setOnClickListener { switchTo(IconAliasManager.IconStyle.DEFAULT) }
        binding.applyEvent.setOnClickListener { switchTo(IconAliasManager.IconStyle.EVENT) }

        renderCurrent()
    }

    private fun switchTo(style: IconAliasManager.IconStyle) {
        if (iconManager.currentStyle() == style) {
            Toast.makeText(this, "이미 적용된 아이콘이에요", Toast.LENGTH_SHORT).show()
            return
        }
        val ok = iconManager.apply(style)
        if (ok) {
            Toast.makeText(
                this,
                "런처 아이콘을 ${style.name}(으)로 전환했어요.\n런처에 반영되기까지 잠시 걸릴 수 있어요.",
                Toast.LENGTH_LONG,
            ).show()
        } else {
            Toast.makeText(this, "아이콘 전환에 실패했어요 (로그 확인)", Toast.LENGTH_SHORT).show()
        }
        renderCurrent()
    }

    private fun renderCurrent() {
        binding.currentIcon.text = "현재 런처 아이콘: ${iconManager.currentStyle().name}"
    }
}
