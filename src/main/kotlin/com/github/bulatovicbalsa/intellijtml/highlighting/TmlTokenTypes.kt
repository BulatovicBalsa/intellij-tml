package com.github.bulatovicbalsa.intellijtml.highlighting

import com.intellij.psi.tree.IElementType
import com.github.bulatovicbalsa.intellijtml.TmlLanguage

class TmlTokenType(debugName: String) : IElementType(debugName, TmlLanguage)

object TmlTokenTypes {
    val KEYWORD = TmlTokenType("KEYWORD")
    val TYPE = TmlTokenType("TYPE")
    val IO_KEYWORD = TmlTokenType("IO_KEYWORD")
    val COMMENT = TmlTokenType("COMMENT")
    val STRING = TmlTokenType("STRING")
    val NUMBER = TmlTokenType("NUMBER")
    val OPERATOR = TmlTokenType("OPERATOR")
    val IDENTIFIER = TmlTokenType("IDENTIFIER")
    val WHITESPACE = TmlTokenType("WHITESPACE")
    val BAD_CHAR = TmlTokenType("BAD_CHAR")
}