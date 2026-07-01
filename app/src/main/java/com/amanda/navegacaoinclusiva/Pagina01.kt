package com.amanda.navegacaoinclusiva

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class Pagina01 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_pagina01)


        val btnOpcao = findViewById<Button>(R.id.btnOpcao)


        btnOpcao.setOnClickListener {

            val intent = Intent(this, Pagina02::class.java)
            startActivity(intent)

        }
    }
}