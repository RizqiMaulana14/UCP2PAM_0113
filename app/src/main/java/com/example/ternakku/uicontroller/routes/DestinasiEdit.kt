package com.example.ternakku.uicontroller.routes

import com.example.ternakku.R

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit_hewan"
    override val titleRes = R.string.edit_hewan_title
    const val hewanIdArg = "hewanId"
    val routeWithArgs = "$route/{$hewanIdArg}"
}
