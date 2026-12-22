    private fun showEditTransactionDialog(trx: Transaction) {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_transaction, null)
        val etGave = view.findViewById<EditText>(R.id.etEditGave).apply {
            if (trx.gave > 0) setText(String.format("%.0f", trx.gave))
        }
        val etGot = view.findViewById<EditText>(R.id.etEditGot).apply {
            if (trx.got > 0) setText(String.format("%.0f", trx.got))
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

        btnEditTime.setOnClickListener {
            TimePickerDialog(
                this,
                { _, h, min ->
                    editCal.set(Calendar.HOUR_OF_DAY, h)
                    editCal.set(Calendar.MINUTE, min)
                    selectedTime = SimpleDateFormat("hh:mm a", Locale.US).format(editCal.time)
                    btnEditTime.text = selectedTime
                },
                editCal.get(Calendar.HOUR_OF_DAY),
                editCal.get(Calendar.MINUTE),
                false
            ).show()
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.edit)
            .setView(view)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val newGave = etGave.text.toString().toDoubleOrNull() ?: 0.0
                val newGot = etGot.text.toString().toDoubleOrNull() ?: 0.0
                val newNote = etNote.text.toString().trim()
                db.updateTransaction(trx.id, newGave, newGot, selectedDate, selectedTime, newNote)
                refresh()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
