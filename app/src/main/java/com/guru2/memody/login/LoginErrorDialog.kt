package com.guru2.memody.login

import android.app.Dialog
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.guru2.memody.R

class LoginErrorDialog : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val title = requireArguments().getString(ARG_TITLE).orEmpty()
        val message = requireArguments().getString(ARG_MESSAGE).orEmpty()

        val view = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_login_error, null, false)

        view.findViewById<TextView>(R.id.tvTitle).text = title
        view.findViewById<TextView>(R.id.tvMessage).text = message

        val dialog = AlertDialog.Builder(requireContext(), R.style.DimDialog)
            .setView(view)
            .create()

        // 재시도 버튼 클릭 시 dialog만 닫음
        view.findViewById<TextView>(R.id.btnRetry).setOnClickListener {
            dialog.dismiss()
        }

        // 배경 터치 및 뒤로가기 버튼으로 닫히지 않도록 제한
        dialog.setCanceledOnTouchOutside(false)
        isCancelable = false
        return dialog
    }

    override fun onStart() {
        super.onStart()

        // dialog 위치 및 크기
        dialog?.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(dp(258), WindowManager.LayoutParams.WRAP_CONTENT)
            attributes = attributes.apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                y = dp(316)
                dimAmount = 0.45f
            }
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }
    }

    // dp 단위를 실제 픽셀 값을 변환
    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val ARG_TITLE = "title"
        private const val ARG_MESSAGE = "message"

        // 제목과 메시지를 전달받아 dialog를 생성하기 위한 팩토리 메서드
        fun newInstance(title: String, message: String): LoginErrorDialog {
            return LoginErrorDialog().apply {
                arguments = Bundle().apply {
                    putString(ARG_TITLE, title)
                    putString(ARG_MESSAGE, message)
                }
            }
        }
    }
}
