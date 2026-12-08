package com.example.ternakku.uicontroller.routes

import com.example.ternakku.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_hewan"
    override val titleRes = R.string.detail_hewan_title
    const val hewanIdArg = "hewanId"
    val routeWithArgs = "$route/{$hewanIdArg}"
}
