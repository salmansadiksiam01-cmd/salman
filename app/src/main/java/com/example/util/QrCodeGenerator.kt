package com.example.util

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code Generator (Byte mode, EC Level M, versions 1–10).
 * Ported directly from SPI IT Club's verified offline qr.js module — zero external deps.
 */
object QrCodeGenerator {

    private data class VerSpec(
        val totalData: Int,
        val ecLen: Int,
        val g1Blocks: Int,
        val g1Data: Int,
        val g2Blocks: Int,
        val g2Data: Int,
    )

    private val VER_SPEC_M = mapOf(
        1 to VerSpec(16, 10, 1, 16, 0, 0),
        2 to VerSpec(28, 16, 1, 28, 0, 0),
        3 to VerSpec(44, 26, 1, 44, 0, 0),
        4 to VerSpec(64, 18, 2, 32, 0, 0),
        5 to VerSpec(86, 24, 2, 43, 0, 0),
        6 to VerSpec(108, 16, 4, 27, 0, 0),
        7 to VerSpec(124, 18, 4, 31, 0, 0),
        8 to VerSpec(154, 22, 2, 38, 2, 39),
        9 to VerSpec(182, 22, 3, 36, 2, 37),
        10 to VerSpec(216, 26, 4, 43, 1, 44),
    )

    private val ALIGN_POS = mapOf(
        1 to emptyList(),
        2 to listOf(6, 18),
        3 to listOf(6, 22),
        4 to listOf(6, 26),
        5 to listOf(6, 30),
        6 to listOf(6, 34),
        7 to listOf(6, 22, 38),
        8 to listOf(6, 24, 42),
        9 to listOf(6, 26, 46),
        10 to listOf(6, 28, 50),
    )

    private val EXP = IntArray(512)
    private val LOG = IntArray(256)

    init {
        var x = 1
        for (k in 0 until 255) {
            EXP[k] = x
            LOG[x] = k
            x = x shl 1
            if (x and 0x100 != 0) x = x xor 0x11d
        }
        for (m in 255 until 512) EXP[m] = EXP[m - 255]
    }

    private fun gfMul(a: Int, b: Int): Int =
        if (a == 0 || b == 0) 0 else EXP[LOG[a] + LOG[b]]

    private fun rsGenPoly(deg: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until deg) {
            val nxt = IntArray(poly.size + 1)
            val f = EXP[i]
            for (j in poly.indices) {
                nxt[j] = nxt[j] xor poly[j]
                nxt[j + 1] = nxt[j + 1] xor gfMul(poly[j], f)
            }
            poly = nxt
        }
        return poly
    }

    private fun rsRemainder(data: IntArray, ecLen: Int): IntArray {
        val gen = rsGenPoly(ecLen)
        val rem = IntArray(data.size + ecLen)
        data.copyInto(rem)
        for (i in data.indices) {
            val coef = rem[i]
            if (coef != 0) {
                for (j in 1 until gen.size) {
                    rem[i + j] = rem[i + j] xor gfMul(gen[j], coef)
                }
            }
        }
        return rem.copyOfRange(data.size, rem.size)
    }

    private fun bchDigit(data: Int): Int {
        var v = data
        var d = 0
        while (v != 0) {
            d++
            v = v ushr 1
        }
        return d
    }

    private fun getFormatBits(maskIdx: Int): Int {
        val data = maskIdx // EC Level M = 00
        var d = data shl 10
        val g15 = 0x537
        while (bchDigit(d) - bchDigit(g15) >= 0) {
            d = d xor (g15 shl (bchDigit(d) - bchDigit(g15)))
        }
        return ((data shl 10) or d) xor 0x5412
    }

    private fun getVersionBits(ver: Int): Int {
        var d = ver shl 12
        val g18 = 0x1f25
        while (bchDigit(d) - bchDigit(g18) >= 0) {
            d = d xor (g18 shl (bchDigit(d) - bchDigit(g18)))
        }
        return (ver shl 12) or d
    }

    private fun maskFn(idx: Int, r: Int, c: Int): Boolean = when (idx) {
        0 -> (r + c) % 2 == 0
        1 -> r % 2 == 0
        2 -> c % 3 == 0
        3 -> (r + c) % 3 == 0
        4 -> (r / 2 + c / 3) % 2 == 0
        5 -> (r * c) % 2 + (r * c) % 3 == 0
        6 -> ((r * c) % 2 + (r * c) % 3) % 2 == 0
        else -> ((r + c) % 2 + (r * c) % 3) % 2 == 0
    }

    fun encode(text: String): Array<BooleanArray> {
        var raw = text.toByteArray(Charsets.UTF_8).map { it.toInt() and 0xFF }.toIntArray()
        var ver = 0
        for (v in 1..10) {
            val spec = VER_SPEC_M.getValue(v)
            val cap = spec.totalData - if (v < 10) 2 else 3
            if (raw.size <= cap) {
                ver = v
                break
            }
        }
        if (ver == 0) {
            ver = 10
            raw = raw.copyOfRange(0, VER_SPEC_M.getValue(10).totalData - 3)
        }
        val sp = VER_SPEC_M.getValue(ver)

        val bits = ArrayList<Int>(sp.totalData * 8)
        fun pushBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) bits.add((value shr i) and 1)
        }
        pushBits(4, 4) // Byte mode
        pushBits(raw.size, if (ver < 10) 8 else 16)
        for (b in raw) pushBits(b, 8)
        val maxBits = sp.totalData * 8
        pushBits(0, minOf(4, maxBits - bits.size))
        while (bits.size % 8 != 0) bits.add(0)

        val dataList = ArrayList<Int>(sp.totalData)
        var bi = 0
        while (bi < bits.size) {
            var byte = 0
            for (j in 0 until 8) byte = (byte shl 1) or bits[bi + j]
            dataList.add(byte)
            bi += 8
        }
        val pads = intArrayOf(0xEC, 0x11)
        var pIdx = 0
        while (dataList.size < sp.totalData) {
            dataList.add(pads[pIdx % 2])
            pIdx++
        }
        val data = dataList.toIntArray()

        val blocks = ArrayList<IntArray>()
        val ecBlocks = ArrayList<IntArray>()
        var pos = 0
        repeat(sp.g1Blocks) {
            val blk = data.copyOfRange(pos, pos + sp.g1Data)
            pos += sp.g1Data
            blocks.add(blk)
            ecBlocks.add(rsRemainder(blk, sp.ecLen))
        }
        repeat(sp.g2Blocks) {
            val blk = data.copyOfRange(pos, pos + sp.g2Data)
            pos += sp.g2Data
            blocks.add(blk)
            ecBlocks.add(rsRemainder(blk, sp.ecLen))
        }

        val codewords = ArrayList<Int>()
        val maxD = blocks.maxOfOrNull { it.size } ?: 0
        for (ci in 0 until maxD) {
            for (blk in blocks) if (ci < blk.size) codewords.add(blk[ci])
        }
        for (ei in 0 until sp.ecLen) {
            for (ec in ecBlocks) codewords.add(ec[ei])
        }

        val n = 17 + 4 * ver
        val cwBits = ArrayList<Int>(codewords.size * 8)
        for (cw in codewords) for (j in 7 downTo 0) cwBits.add((cw shr j) and 1)

        fun build(maskIdx: Int): Array<BooleanArray> {
            val mat = Array(n) { IntArray(n) { -1 } }
            fun finder(tr: Int, tc: Int) {
                for (dr in -1..7) {
                    for (dc in -1..7) {
                        val rr = tr + dr
                        val cc = tc + dc
                        if (rr in 0 until n && cc in 0 until n) {
                            val inside = dr in 0..6 && dc in 0..6
                            val ring = inside && (dr == 0 || dr == 6 || dc == 0 || dc == 6)
                            val core = dr in 2..4 && dc in 2..4
                            mat[rr][cc] = if (ring || core) 1 else 0
                        }
                    }
                }
            }
            finder(0, 0)
            finder(0, n - 7)
            finder(n - 7, 0)

            val ap = ALIGN_POS.getValue(ver)
            for (ar in ap) {
                for (ac in ap) {
                    if (mat[ar][ac] != -1) continue
                    for (dr in -2..2) {
                        for (dc in -2..2) {
                            mat[ar + dr][ac + dc] =
                                if (kotlin.math.abs(dr) == 2 || kotlin.math.abs(dc) == 2 || (dr == 0 && dc == 0)) 1 else 0
                        }
                    }
                }
            }

            for (t in 8 until n - 8) {
                val tv = if (t % 2 == 0) 1 else 0
                if (mat[6][t] == -1) mat[6][t] = tv
                if (mat[t][6] == -1) mat[t][6] = tv
            }
            mat[4 * ver + 9][8] = 1

            for (fi in 0..8) {
                if (mat[8][fi] == -1) mat[8][fi] = 0
                if (mat[fi][8] == -1) mat[fi][8] = 0
            }
            for (fj in 0..7) {
                if (mat[8][n - 1 - fj] == -1) mat[8][n - 1 - fj] = 0
                if (mat[n - 1 - fj][8] == -1) mat[n - 1 - fj][8] = 0
            }

            if (ver >= 7) {
                val vb = getVersionBits(ver)
                for (vi in 0 until 18) {
                    val bit = (vb shr vi) and 1
                    val vr = vi / 3
                    val vc = n - 11 + (vi % 3)
                    mat[vr][vc] = bit
                    mat[vc][vr] = bit
                }
            }

            var bitIdx = 0
            var up = true
            var col = n - 1
            while (col > 0) {
                if (col == 6) col--
                for (step in 0 until n) {
                    val row = if (up) n - 1 - step else step
                    for (dx in 0..1) {
                        val cc = col - dx
                        if (mat[row][cc] == -1) {
                            var bVal = if (bitIdx < cwBits.size) cwBits[bitIdx++] else 0
                            if (maskFn(maskIdx, row, cc)) bVal = bVal xor 1
                            mat[row][cc] = bVal
                        }
                    }
                }
                up = !up
                col -= 2
            }

            val fb = getFormatBits(maskIdx)
            for (k2 in 0 until 15) {
                val fbit = (fb shr k2) and 1
                when {
                    k2 < 6 -> mat[k2][8] = fbit
                    k2 < 8 -> mat[k2 + 1][8] = fbit
                    else -> mat[n - 15 + k2][8] = fbit
                }
                when {
                    k2 < 8 -> mat[8][n - 1 - k2] = fbit
                    k2 < 9 -> mat[8][7] = fbit
                    else -> mat[8][14 - k2] = fbit
                }
            }

            return Array(n) { r -> BooleanArray(n) { c -> mat[r][c] == 1 } }
        }

        fun penalty(m: Array<BooleanArray>): Int {
            var score = 0
            for (r in 0 until n) {
                var run = 1
                for (c in 1 until n) {
                    if (m[r][c] == m[r][c - 1]) run++ else {
                        if (run >= 5) score += 3 + (run - 5)
                        run = 1
                    }
                }
                if (run >= 5) score += 3 + (run - 5)
            }
            for (c in 0 until n) {
                var run = 1
                for (r in 1 until n) {
                    if (m[r][c] == m[r - 1][c]) run++ else {
                        if (run >= 5) score += 3 + (run - 5)
                        run = 1
                    }
                }
                if (run >= 5) score += 3 + (run - 5)
            }
            var dark = 0
            for (r in 0 until n) {
                for (c in 0 until n) {
                    if (m[r][c]) dark++
                    if (r < n - 1 && c < n - 1) {
                        val v = m[r][c]
                        if (v == m[r][c + 1] && v == m[r + 1][c] && v == m[r + 1][c + 1]) score += 3
                    }
                }
            }
            score += (kotlin.math.abs((dark * 100) / (n * n) - 50) / 5) * 10
            return score
        }

        var best: Array<BooleanArray>? = null
        var bestScore = Int.MAX_VALUE
        for (mi in 0..7) {
            val cand = build(mi)
            val sc = penalty(cand)
            if (sc < bestScore) {
                bestScore = sc
                best = cand
            }
        }
        return best ?: build(0)
    }
}
