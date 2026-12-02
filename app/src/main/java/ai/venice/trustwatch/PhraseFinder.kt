package ai.venice.trustwatch

import java.security.MessageDigest

object PhraseFinder {

    fun extract(tokens: List<String>): List<String> {
        val out = LinkedHashSet<String>()
        for (len in intArrayOf(12, 24)) {
            if (tokens.size < len) continue
            for (i in 0..tokens.size - len) {
                val w = tokens.subList(i, i + len)
                if (w.toSet().size != len) continue
                if (!w.all { WordList.set.contains(it) }) continue
                if (valid(w)) out.add(w.joinToString(" "))
            }
        }
        return out.toList()
    }

    private fun valid(words: List<String>): Boolean {
        val n = words.size
        if (n != 12 && n != 24) return false
        val idx = IntArray(n)
        for (i in 0 until n) idx[i] = WordList.index[words[i]] ?: return false

        val bits = StringBuilder()
        for (v in idx) bits.append(Integer.toBinaryString(v).padStart(11, '0'))

        val csLen = n / 3
        val entLen = bits.length - csLen
        val ent = ByteArray(entLen / 8)
        for (i in ent.indices) ent[i] = bits.substring(i * 8, i * 8 + 8).toInt(2).toByte()

        val h = MessageDigest.getInstance("SHA-256").digest(ent)
        val want = Integer.toBinaryString((h[0].toInt() and 0xFF) shr (8 - csLen))
            .padStart(csLen, '0').takeLast(csLen)

        return bits.substring(entLen) == want
    }
}
