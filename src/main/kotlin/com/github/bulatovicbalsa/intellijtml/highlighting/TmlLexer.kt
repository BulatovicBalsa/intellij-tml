package com.github.bulatovicbalsa.intellijtml.highlighting

import com.intellij.lexer.LexerBase
import com.intellij.psi.tree.IElementType

class TmlLexer : LexerBase() {
    private var buffer: CharSequence = ""
    private var startOffset = 0
    private var endOffset = 0
    private var position = 0
    private var tokenStart = 0
    private var tokenEnd = 0
    private var tokenType: IElementType? = null

    private val rules: List<Pair<Regex, IElementType>> = listOf(
        Regex("^#.*")                                           to TmlTokenTypes.COMMENT,
        Regex("""^("([^"\\]|\\.)*"|'([^'\\]|\\.)*')""")       to TmlTokenTypes.STRING,
        Regex("""^\b(if|else|elseif|for|while|break|continue|return|exists|fn|end|pass|macro|narrow)\b""") to TmlTokenTypes.KEYWORD,
        Regex("""^\b(int|uint|real|bool|str|char|tensor)\b""") to TmlTokenTypes.TYPE,
        Regex("""^\b(in|out|dma|hil|ao|abs|shared|ext|sink|feedthrough|input)\b""") to TmlTokenTypes.IO_KEYWORD,
        Regex("""^\b(true|false)\b""")                         to TmlTokenTypes.NUMBER,
        Regex("""^0[xX][0-9a-fA-F]+[uU]?""")                 to TmlTokenTypes.NUMBER,
        Regex("""^0[bB][01]+[uU]?""")                         to TmlTokenTypes.NUMBER,
        Regex("""^\d+\.\d+([eE][+-]?\d+)?""")                 to TmlTokenTypes.NUMBER,
        Regex("""^\d+[uU]?""")                                 to TmlTokenTypes.NUMBER,
        Regex("""^(\*=|/=|\+=|-=|%=|&=|\^=|\|=|<<=|>>=|<-|<=|>=|==|!=|&&|\|\||<<|>>|\.\*|\*\*|//|[+\-*/%^&|<>=!~?:,;.()\[\]{}'])""") to TmlTokenTypes.OPERATOR,
        Regex("""^[_a-zA-Z][_a-zA-Z0-9]*""")                  to TmlTokenTypes.IDENTIFIER,
        Regex("""^\s+""")                                      to TmlTokenTypes.WHITESPACE,
    )

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        this.buffer = buffer
        this.startOffset = startOffset
        this.endOffset = endOffset
        this.position = startOffset
        advance()
    }

    override fun advance() {
        tokenStart = position
        if (position >= endOffset) { tokenType = null; return }

        val slice = buffer.subSequence(position, endOffset)
        for ((regex, type) in rules) {
            val match = regex.find(slice) ?: continue
            tokenType = type
            tokenEnd = position + match.value.length
            position = tokenEnd
            return
        }
        // Unknown character
        tokenType = TmlTokenTypes.BAD_CHAR
        tokenEnd = position + 1
        position = tokenEnd
    }

    override fun getState() = 0
    override fun getTokenType() = tokenType
    override fun getTokenStart() = tokenStart
    override fun getTokenEnd() = tokenEnd
    override fun getBufferSequence() = buffer
    override fun getBufferEnd() = endOffset
}