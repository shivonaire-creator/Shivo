package com.example.eventapp

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import java.net.URL
import java.net.URLEncoder
import kotlin.concurrent.thread

class DashboardActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var title: EditText
    private lateinit var desc: EditText
    private lateinit var streamUrl: EditText

    private val contents = ArrayList<Content>()
    private val selectedIds = HashSet<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        // BIND VIEWS (NO ERROR)
        listView = findViewById(R.id.contentList)
        title = findViewById(R.id.title)
        desc = findViewById(R.id.desc)
        streamUrl = findViewById(R.id.streamUrl)

        listView.choiceMode = ListView.CHOICE_MODE_MULTIPLE

        loadContent()

        listView.setOnItemClickListener { _, _, pos, _ ->
            val id = contents[pos].id
            if (!selectedIds.add(id)) selectedIds.remove(id)
        }

        findViewById<Button>(R.id.addBtn).setOnClickListener { addContent() }
        findViewById<Button>(R.id.updateBtn).setOnClickListener { updateContent() }
        findViewById<Button>(R.id.deleteBtn).setOnClickListener { deleteContent() }
        findViewById<Button>(R.id.watchBtn).setOnClickListener { watchContent() }
        findViewById<Button>(R.id.logoutBtn).setOnClickListener { logout() }
    }

    private fun loadContent() {
        thread {
            val res = URL(
                "http://10.0.2.2/Kazi/streaming_api1/index.php?page=content&action=list"
            ).readText()

            contents.clear()
            val arr = JSONArray(res)

            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                contents.add(
                    Content(
                        o.getInt("id"),
                        o.getInt("user_id"),
                        o.getString("title"),
                        o.getString("description"),
                        o.getString("stream_url"),
                        o.getString("created_at")
                    )
                )
            }

            runOnUiThread {
                listView.adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_list_item_multiple_choice,
                    contents.map {
                        "ID:${it.id}\n${it.title}\n${it.stream_url}"
                    }
                )
                selectedIds.clear()
            }
        }
    }

    private fun addContent() {
        thread {
            val url =
                "http://10.0.2.2/Kazi/streaming_api1/index.php?page=content&action=add" +
                        "&title=${URLEncoder.encode(title.text.toString(), "UTF-8")}" +
                        "&desc=${URLEncoder.encode(desc.text.toString(), "UTF-8")}" +
                        "&url=${URLEncoder.encode(streamUrl.text.toString(), "UTF-8")}"

            val res = URL(url).readText()
            runOnUiThread {
                toast(res)
                loadContent()
            }
        }
    }

    private fun updateContent() {
        if (selectedIds.size != 1) {
            toast("Chagua content moja")
            return
        }

        val id = selectedIds.first()
        thread {
            val url =
                "http://10.0.2.2/Kazi/streaming_api1/index.php?page=content&action=update" +
                        "&content_id=$id" +
                        "&title=${URLEncoder.encode(title.text.toString(), "UTF-8")}" +
                        "&desc=${URLEncoder.encode(desc.text.toString(), "UTF-8")}" +
                        "&url=${URLEncoder.encode(streamUrl.text.toString(), "UTF-8")}"

            val res = URL(url).readText()
            runOnUiThread {
                toast(res)
                loadContent()
            }
        }
    }

    private fun deleteContent() {
        if (selectedIds.isEmpty()) {
            toast("Chagua content kwanza")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Delete Content")
            .setMessage("Una uhakika?")
            .setPositiveButton("YES") { _, _ ->
                thread {
                    selectedIds.forEach {
                        URL(
                            "http://10.0.2.2/Kazi/streaming_api1/index.php?page=content&action=delete&content_id=$it"
                        ).readText()
                    }
                    runOnUiThread {
                        toast("Deleted")
                        loadContent()
                    }
                }
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun watchContent() {
        if (selectedIds.size != 1) {
            toast("Chagua content moja")
            return
        }

        val id = selectedIds.first()
        thread {
            val res = URL(
                "http://10.0.2.2/Kazi/streaming_api1/index.php?page=content&action=watch&content_id=$id"
            ).readText()
            runOnUiThread { toast(res) }
        }
    }

    private fun logout() {
        thread {
            URL(
                "http://10.0.2.2/Kazi/streaming_api1/index.php?page=auth&action=logout"
            ).readText()
            runOnUiThread {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
