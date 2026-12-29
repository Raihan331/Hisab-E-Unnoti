package com.peerless.hisabeunnoti

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AccountDetailActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private var accountId: Long = -1
    private var currentAccount: Account? = null
    private lateinit var toolbar: MaterialToolbar
    private lateinit var tvGiven: TextView
    private lateinit var tvDue: TextView
    private lateinit var tvDueLabel: TextView
    private lateinit var tvDeposited: TextView
    private lateinit var btnDate: Button
    private lateinit var btnTime: Button
    private lateinit var adapter: TransactionAdapter
    private val calendar = Calendar.getInstance()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applySettings(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        db = DatabaseHelper(this)
        accountId = intent.getLongExtra("account_id", -1)

        toolbar = findViewById(R.id.toolbarDetail)
        toolbar.inflateMenu(R.menu.menu_detail)
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_edit -> { showEditDialog(); true }
                R.id.action_pause -> {
                    currentAccount?.let {
                        db.togglePauseAccount(it.id, !it.isPaused)
                        refresh()
                    }
                    true
                }
                R.id.action_delete -> {
                    db.deleteAccount(accountId)
                    finish()
                    true
                }
                else -> false
            }
        }

        tvGiven = findViewById(R.id.tvDetailGiven)
        tvDue = findViewById(R.id.tvDetailDue)
        tvDueLabel = findViewById(R.id.tvDetailDueLabel)
        tvDeposited = findViewById(R.id.tvDetailDeposited)
        btnDate = findViewById(R.id.btnDate)
        btnTime = findViewById(R.id.btnTime)

        val etGave = findViewById<EditText>(R.id.etGave)
        val etGot = findViewById<EditText>(R.id.etGot)
        val etNote = findViewById<EditText>(R.id.etNote)

        val rv = findViewById<RecyclerView>(R.id.rvTransactions)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = TransactionAdapter(
            emptyList(),
            onEdit = { trx -> showEditTransactionDialog(trx) },
            onDelete = { trx -> showDeleteTransactionDialog(trx) }
        )
        rv.adapter = adapter

        updateDateTimeButtons()
        btnDate.setOnClickListener {
            DatePickerDialog(this, { _, y, m, d ->
                calendar.set(y, m, d)
                updateDateTimeButtons()
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnTime.setOnClickListener {
            TimePickerDialog(this, { _, h, min ->
                calendar.set(Calendar.HOUR_OF_DAY, h)
                calendar.set(Calendar.MINUTE, min)
                updateDateTimeButtons()
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show()
        }

        findViewById<Button>(R.id.btnSaveEntry).setOnClickListener {
            val gave = parseAmount(etGave.text.toString())
            val got = parseAmount(etGot.text.toString())
            val note = etNote.text.toString().trim()
            if (gave > 0 || got > 0) {
                db.addTransaction(accountId, gave, got, btnDate.text.toString(), btnTime.text.toString(), note)
                etGave.text.clear()
                etGot.text.clear()
                etNote.text.clear()
                refresh()
            }
        }

        findViewById<Button>(R.id.btnDownloadTxt).setOnClickListener {
            exportToTxt()
        }

        refresh()
    }

    // বাংলা বা আরবি সংখ্যা থাকলেও সেটিকে ইংরেজি Double-এ কনভার্ট করবে
    private fun parseAmount(raw: String): Double {
        val bn = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val ar = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        val sb = StringBuilder()
        for (ch in raw.trim()) {
            val bnIdx = bn.indexOf(ch)
            val arIdx = ar.indexOf(ch)
            when {
                bnIdx != -1 -> sb.append(bnIdx)
                arIdx != -1 -> sb.append(arIdx)
                else -> sb.append(ch)
            }
        }
        return sb.toString().toDoubleOrNull() ?: 0.0
    }

    private fun updateDateTimeButtons() {
        btnDate.text = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(calendar.time)
        btnTime.text = SimpleDateFormat("hh:mm a", Locale.US).format(calendar.time)
    }

    private fun refresh() {
        currentAccount = db.getAccountById(accountId)
        val acc = currentAccount ?: return
        toolbar.title = acc.name
        toolbar.menu.findItem(R.id.action_pause)?.title =
            getString(if (acc.isPaused) R.string.resume else R.string.pause)
        tvGiven.text = String.format("%.0f", acc.totalGave)
        tvDeposited.text = String.format("%.0f", acc.totalGot)
        tvDue.text = String.format("%.0f", acc.due)

        val dueColor = ContextCompat.getColor(
            this,
            if (acc.due > 0) R.color.red_due else R.color.green_received
        )
        tvDue.setTextColor(dueColor)
        tvDueLabel.setTextColor(dueColor)

        adapter.update(db.getTransactions(accountId))
    }

    private fun showEditDialog() {
        val acc = currentAccount ?: return
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_account, null)
        val etName = view.findViewById<EditText>(R.id.etAccName).apply { setText(acc.name) }
        val etPhone = view.findViewById<EditText>(R.id.etAccPhone).apply { setText(acc.phone) }

        AlertDialog.Builder(this)
            .setTitle(R.string.edit)
            .setView(view)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                db.updateAccount(acc.id, etName.text.toString().trim(), etPhone.text.toString().trim())
                refresh()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showEditTransactionDialog(trx: Transaction) {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_transaction, null)
        val etGave = view.findViewById<EditText>(R.id.etEditGave).apply {
            if (trx.gave > 0) setText(String.format(Locale.US, "%.0f", trx.gave))
        }
        val etGot = view.findViewById<EditText>(R.id.etEditGot).apply {
            if (trx.got > 0) setText(String.format(Locale.US, "%.0f", trx.got))
        }
        val etNote = view.findViewById<EditText>(R.id.etEditNote).apply {
            setText(trx.note)
        }
        val btnEditDate = view.findViewById<Button>(R.id.btnEditDate)
        val btnEditTime = view.findViewById<Button>(R.id.btnEditTime)

        var selectedDate = trx.date
        var selectedTime = trx.time
        btnEditDate.text = selectedDate
        btnEditTime.text = selectedTime

        val editCal = Calendar.getInstance()
        try {
            val dParts = selectedDate.split("/")
            if (dParts.size == 3) {
                editCal.set(dParts[2].toInt(), dParts[1].toInt() - 1, dParts[0].toInt())
            }
        } catch (_: Exception) {}

        btnEditDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, y, m, d ->
                    editCal.set(y, m, d)
                    selectedDate = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(editCal.time)
                    btnEditDate.text = selectedDate
                },
                editCal.get(Calendar.YEAR),
                editCal.get(Calendar.MONTH),
                editCal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        btnTimeDialogSetup(btnEditTime, editCal) { newTime ->
            selectedTime = newTime
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.edit)
            .setView(view)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val newGave = parseAmount(etGave.text.toString())
                val newGot = parseAmount(etGot.text.toString())
                val newNote = etNote.text.toString().trim()
                db.updateTransaction(trx.id, newGave, newGot, selectedDate, selectedTime, newNote)
                refresh()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun btnTimeDialogSetup(btn: Button, cal: Calendar, onSelected: (String) -> Unit) {
        btn.setOnClickListener {
            TimePickerDialog(
                this,
                { _, h, min ->
                    cal.set(Calendar.HOUR_OF_DAY, h)
                    cal.set(Calendar.MINUTE, min)
                    val formatted = SimpleDateFormat("hh:mm a", Locale.US).format(cal.time)
                    btn.text = formatted
                    onSelected(formatted)
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
            ).show()
        }
    }

    private fun showDeleteTransactionDialog(trx: Transaction) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete)
            .setMessage("এই হিসাবটি কি মুছে ফেলতে চান?")
            .setPositiveButton(R.string.delete) { _, _ ->
                db.deleteTransaction(trx.id)
                refresh()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun exportToTxt() {
        val acc = currentAccount ?: return
        val transactions = db.getTransactions(accountId)
        val sb = StringBuilder()
        sb.append("Hisab E Unnoti - Build by PEERLESS\n")
        sb.append("==================================\n")
        sb.append("Name: ${acc.name}\nPhone: ${acc.phone}\n")
        sb.append("Total Given: ${acc.totalGave}\nDeposited (Got): ${acc.totalGot}\nReceivable (Due): ${acc.due}\n")
        sb.append("----------------------------------\n")
        transactions.forEach {
            sb.append("${it.date} ${it.time} | Gave: ${it.gave} | Got: ${it.got} | Note: ${it.note}\n")
        }
        try {
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "HisabEUnnoti")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "${acc.name.replace(" ", "_")}_report.txt")
            file.writeText(sb.toString())
            Toast.makeText(this, "Saved: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
