
package com.amanda.navegacaoinclusiva.beacon

interface BeaconListener {

    fun onBeaconEncontrado(
        mac: String,
        rssi: Int
    )

}
