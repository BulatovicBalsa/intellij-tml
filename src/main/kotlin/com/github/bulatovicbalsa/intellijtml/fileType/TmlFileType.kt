package com.github.bulatovicbalsa.intellijtml.fileType

import com.github.bulatovicbalsa.intellijtml.TmlLanguage
import com.intellij.icons.AllIcons
import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

object TmlFileType : LanguageFileType(TmlLanguage) {
    override fun getName() = "TML"
    override fun getDescription() = "Typhoon modeling language file"
    override fun getDefaultExtension() = "tml"
    override fun getIcon(): Icon = AllIcons.Actions.Lightning
}