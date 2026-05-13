package com.example.redoswas.Activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.redoswas.R

class ArticlesActivity : AppCompatActivity() {

    private fun initializeScreen() {
        setContentView(R.layout.activity_articles)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initializeScreen()
    }
}