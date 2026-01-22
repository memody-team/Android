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

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvMessage = view.findViewById<TextView>(R.id.tvMessage)
        val btnRetry = view.findViewById<TextView>(R.id.btnRetry)

        tvTitle.text = title

        val cleanMessage = message
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .trim()

        tvMessage.text = cleanMessage

        val dialog = AlertDialog.Builder(requireContext(), R.style.DimDialog)
            .setView(view)
            .create()

        btnRetry.setOnClickListener { dialog.dismiss() }

        dialog.setCanceledOnTouchOutside(false)
        isCancelable = false
        return dialog
    }

    override fun onStart() {
        super.onStart()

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

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val ARG_TITLE = "title"
        private const val ARG_MESSAGE = "message"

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
