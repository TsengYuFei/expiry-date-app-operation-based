package tw.expirybook

import android.text.*
import android.widget.EditText

internal fun MainActivity.searchByText(search: EditText, render: ()->Unit) {
    search.addTextChangedListener(object: TextWatcher { override fun beforeTextChanged(s: CharSequence?,start: Int,count: Int,after: Int) {}; override fun onTextChanged(s: CharSequence?,start: Int,before: Int,count: Int) { filter=filter.copy(query=s.toString()); render() }; override fun afterTextChanged(s: Editable?) {} }); render()
}

internal fun matchesText(it: Stuff, f: Filter) = it.name.contains(f.query.trim(), true) || it.note.contains(f.query.trim(), true)
