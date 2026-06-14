package com.github.bulatovicbalsa.intellijtml.highlighting

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.psi.tree.IElementType

class TmlSyntaxHighlighter : SyntaxHighlighterBase() {
    companion object {
        val KEYWORD    = TextAttributesKey.createTextAttributesKey("TML_KEYWORD",    DefaultLanguageHighlighterColors.KEYWORD)
        val TYPE       = TextAttributesKey.createTextAttributesKey("TML_TYPE",       DefaultLanguageHighlighterColors.CLASS_NAME)
        val IO_KEYWORD = TextAttributesKey.createTextAttributesKey("TML_IO_KEYWORD", DefaultLanguageHighlighterColors.INSTANCE_METHOD)
        val COMMENT    = TextAttributesKey.createTextAttributesKey("TML_COMMENT",    DefaultLanguageHighlighterColors.LINE_COMMENT)
        val STRING     = TextAttributesKey.createTextAttributesKey("TML_STRING",     DefaultLanguageHighlighterColors.STRING)
        val NUMBER     = TextAttributesKey.createTextAttributesKey("TML_NUMBER",     DefaultLanguageHighlighterColors.NUMBER)
        val OPERATOR   = TextAttributesKey.createTextAttributesKey("TML_OPERATOR",   DefaultLanguageHighlighterColors.OPERATION_SIGN)
        val IDENTIFIER = TextAttributesKey.createTextAttributesKey("TML_IDENTIFIER", DefaultLanguageHighlighterColors.IDENTIFIER)
    }

    override fun getHighlightingLexer(): Lexer = TmlLexer()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> =
        when (tokenType) {
            TmlTokenTypes.KEYWORD    -> arrayOf(KEYWORD)
            TmlTokenTypes.TYPE       -> arrayOf(TYPE)
            TmlTokenTypes.IO_KEYWORD -> arrayOf(IO_KEYWORD)
            TmlTokenTypes.COMMENT    -> arrayOf(COMMENT)
            TmlTokenTypes.STRING     -> arrayOf(STRING)
            TmlTokenTypes.NUMBER     -> arrayOf(NUMBER)
            TmlTokenTypes.OPERATOR   -> arrayOf(OPERATOR)
            TmlTokenTypes.IDENTIFIER -> arrayOf(IDENTIFIER)
            else -> emptyArray()
        }
}