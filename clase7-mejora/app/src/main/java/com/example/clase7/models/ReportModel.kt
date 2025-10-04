package com.example.clase7.models

data class ReportModel(

    val curso: String = "",

    val anio: Int = 0,

    val semestre: Int = 1,

    val fecha: String = "",

    val comentarios: String = "",

    val archivoUrl: String? = null,

    val createdByUid: String = "",

    val createdAtMillis: Long = System.currentTimeMillis()

)
