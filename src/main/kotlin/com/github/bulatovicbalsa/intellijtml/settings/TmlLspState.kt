package com.github.bulatovicbalsa.intellijtml.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@State(
    name = "TmlLspSettings",
    storages = [Storage("tml-lsp-settings.xml")]
)
@Service(Service.Level.APP)
class TmlLspState : PersistentStateComponent<TmlLspState.State> {

    data class State(
        var activeVersion: String = "",
        var installedVersions: MutableList<String> = mutableListOf()
    )

    private var myState = State()

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
    }

    var activeVersion: String
        get() = myState.activeVersion
        set(value) { myState.activeVersion = value }

    var installedVersions: MutableList<String>
        get() = myState.installedVersions
        set(value) { myState.installedVersions = value }

    fun isInstalled(version: String): Boolean = installedVersions.contains(version)

    fun addVersion(version: String) {
        if (!installedVersions.contains(version)) {
            installedVersions.add(version)
        }
    }

    fun removeVersion(version: String) {
        installedVersions.remove(version)
        if (activeVersion == version) {
            activeVersion = installedVersions.lastOrNull() ?: ""
        }
    }

    companion object {
        fun getInstance(): TmlLspState =
            ApplicationManager.getApplication().getService(TmlLspState::class.java)
    }
}
