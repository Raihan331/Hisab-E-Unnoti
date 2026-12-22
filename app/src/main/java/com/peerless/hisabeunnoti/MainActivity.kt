package com.peerless.hisabeunnoti

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: AccountAdapter
    private lateinit var tvTotalReceived: TextView
    private lateinit var tvTotalDue: TextView
    private lateinit var etSearch: EditText

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applySettings(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DatabaseHelper(this)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarMain)
        toolbar.inflateMenu(R.menu.menu_main)
        toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_settings) {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            } else false
        }

        tvTotalReceived = findViewById(R.id.tvTotalReceived)
        tvTotalDue = findViewById(R.id.tvTotalDue)
        etSearch = findViewById(R.id.etSearch)

        val rv = findViewById<RecyclerView>(R.id.rvAccounts)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = AccountAdapter(emptyList()) { acc ->
            val i = Intent(this, AccountDetailActivity::class.java)
            i.putExtra("account_id", acc.id)
            startActivity(i)
        }
        rv.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                loadData(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<ExtendedFloatingActionButton>(R.id.fabNewAccount).setOnClickListener {
            showAddAccountDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        loadData(etSearch.text.toString())
    }

    private fun loadData(query: String) {
        val list = db.getAllAccounts(query)
        adapter.update(list)

        val allActive = db.getAllAccounts("").filter { !it.isPaused }
        val totalReceived = allActive.sumOf { it.totalGot }
        val totalDue = allActive.sumOf { it.due }

        tvTotalReceived.text = String.format("%.0f", totalReceived)
        tvTotalDue.text = String.format("%.0f", totalDue)
    }

    private fun showAddAccountDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_account, null)
        val etName = view.findViewById<EditText>(R.id.etAccName)
        val etPhone = view.findViewById<EditText>(R.id.etAccPhone)

        AlertDialog.Builder(this)
            .setTitle(R.string.new_account)
            .setView(view)
            .setPositiveButton(R.string.add) { _, _ ->
                val name = etName.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                if (name.isNotEmpty()) {
                    db.addAccount(name, phone)
                    loadData(etSearch.text.toString())
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
