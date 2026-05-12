package com.vitalflow.app.data.api

object SessionManager {

    private var handler: SessionExpiredHandler? = null

    fun register(handler: SessionExpiredHandler) {
        this.handler = handler
    }

    fun unregister() {
        handler = null
    }

    fun forceLogout() {
        handler?.onSessionExpired()
    }
}

