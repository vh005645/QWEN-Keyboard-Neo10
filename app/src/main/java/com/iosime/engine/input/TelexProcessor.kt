package com.iqoo.iosime.engine.input

class TelexProcessor {
    private val toneMarks = mapOf('s' to 1, 'f' to 2, 'r' to 3, 'x' to 4, 'j' to 5)
    
    fun process(input: String): String {
        if (input.length < 2) return input
        val last = input.last()
        
        if (input.endsWith("dd") || input.endsWith("DD")) {
            return input.dropLast(2) + if (input.last() == 'D') "Đ" else "đ"
        }
        
        if (toneMarks.containsKey(last)) {
            val base = input.dropLast(1)
            val lastChar = base.last()
            if (lastChar.lowercaseChar() in "aeiouy") {
                val newChar = applyTone(lastChar, toneMarks[last]!!)
                return base.dropLast(1) + newChar
            }
        }
        
        if (last == 'w' || last == 'W') {
            val base = input.dropLast(1)
            val prev = base.lastOrNull() ?: return input
            if (prev.lowercaseChar() == 'a') return base.dropLast(1) + if (last == 'w') "ă" else "Ă"
            if (prev.lowercaseChar() == 'u') return base.dropLast(1) + if (last == 'w') "ư" else "Ư"
            if (prev.lowercaseChar() == 'o') return base.dropLast(1) + if (last == 'w') "ô" else "Ô"
        }
        
        return input
    }
    
    private fun applyTone(c: Char, toneType: Int): Char {
        val map = mapOf(
            'a' to arrayOf('a', 'à', 'á', 'ả', 'ã', 'ạ'),
            'e' to arrayOf('e', 'è', 'é', 'ẻ', 'ẽ', 'ẹ'),
            'o' to arrayOf('o', 'ò', 'ó', 'ỏ', 'õ', 'ọ'),
            'u' to arrayOf('u', 'ù', 'ú', 'ủ', 'ũ', 'ụ'),
            'i' to arrayOf('i', 'ì', 'í', 'ỉ', 'ĩ', 'ị'),
            'y' to arrayOf('y', 'ỳ', 'ý', 'ỷ', 'ỹ', 'ỵ')
        )
        val base = c.lowercaseChar()
        val isUpper = c.isUpperCase()
        val result = map[base]?.getOrNull(toneType) ?: c
        return if (isUpper) result.uppercaseChar() else result
    }
}