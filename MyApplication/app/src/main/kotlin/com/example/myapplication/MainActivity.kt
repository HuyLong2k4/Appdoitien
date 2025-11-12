package com.example.myapplication

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity // Import ViewBinding
import com.example.myapplication.databinding.ActivityMainBinding
import java.text.NumberFormat

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var isUpdating = false

    private val rates = mapOf(
        "USD" to 1.0,
        "VND" to 25445.0,
        "JPY" to 148.35,
        "EUR" to 0.92,
        "GBP" to 0.79,
        "AUD" to 1.52,
        "CAD" to 1.37,
        "CHF" to 0.88,
        "CNY" to 7.22,
        "KRW" to 1332.50
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()
        setupTextWatchers()
    }

    private fun setupSpinners() {
        val currencies = resources.getStringArray(R.array.currencies)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.spinnerFrom.adapter = adapter
        binding.spinnerTo.adapter = adapter

        binding.spinnerFrom.setSelection(adapter.getPosition("VND"))
        binding.spinnerTo.setSelection(adapter.getPosition("USD"))

        val spinnerListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                convertCurrency(true)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.spinnerFrom.onItemSelectedListener = spinnerListener
        binding.spinnerTo.onItemSelectedListener = spinnerListener
    }

    private fun setupTextWatchers() {
        binding.editTextFrom.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (!isUpdating) {
                    convertCurrency(true)
                }
            }
        })

        // Yêu cầu 5: Khi thay đổi EditText này thì EditText còn lại tự động cập nhật
        binding.editTextTo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (!isUpdating) { // Chỉ thực thi nếu không phải là đang tự cập nhật
                    convertCurrency(false) // false = Cập nhật "đến" -> "từ"
                }
            }
        })
    }

    private fun convertCurrency(convertFromTo: Boolean) {
        // Đặt cờ isUpdating để tránh vòng lặp
        isUpdating = true

        try {
            // Lấy thông tin tiền tệ
            val fromCurrency = binding.spinnerFrom.selectedItem.toString()
            val toCurrency = binding.spinnerTo.selectedItem.toString()

            // Lấy tỷ giá
            val fromRate = rates[fromCurrency] ?: 0.0
            val toRate = rates[toCurrency] ?: 0.0

            if (convertFromTo) {
                // Chuyển từ "From" -> "To"
                val amountFrom = binding.editTextFrom.text.toString().toDoubleOrNull() ?: 0.0
                val amountInBase = amountFrom / fromRate // Chuyển về đơn vị cơ sở (USD)
                val result = amountInBase * toRate

                // Định dạng số cho đẹp (2 chữ số thập phân)
                binding.editTextTo.setText(String.format("%.2f", result))
            } else {
                // Chuyển từ "To" -> "From" (tính ngược lại)
                val amountTo = binding.editTextTo.text.toString().toDoubleOrNull() ?: 0.0
                val amountInBase = amountTo / toRate // Chuyển về đơn vị cơ sở (USD)
                val result = amountInBase * fromRate

                binding.editTextFrom.setText(String.format("%.2f", result))
            }
        } catch (e: Exception) {
            // Xử lý lỗi (ví dụ: người dùng nhập input không hợp lệ)
            // Trong trường hợp này, chúng ta có thể làm rỗng ô còn lại
            if (convertFromTo) {
                binding.editTextTo.text.clear()
            } else {
                binding.editTextFrom.text.clear()
            }
        }

        // Hoàn thành cập nhật, hạ cờ
        isUpdating = false
    }
}