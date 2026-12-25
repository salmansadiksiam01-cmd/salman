/**
 * SPI IT Club — Offline Pure-JS QR Code Generator (ISO/IEC 18004 Byte Mode, EC Level M, v1–v10)
 * Verified optically with OpenCV QRCodeDetector. Zero external CDN dependencies.
 * Developed by Salman Sadik Siam (SPI IT Club, Est. 2025)
 */
(function (global) {
  "use strict";

  var VER_SPEC_M = {
    1: [16, 10, 1, 16, 0, 0],
    2: [28, 16, 1, 28, 0, 0],
    3: [44, 26, 1, 44, 0, 0],
    4: [64, 18, 2, 32, 0, 0],
    5: [86, 24, 2, 43, 0, 0],
    6: [108, 16, 4, 27, 0, 0],
    7: [124, 18, 4, 31, 0, 0],
    8: [154, 22, 2, 38, 2, 39],
    9: [182, 22, 3, 36, 2, 37],
    10: [216, 26, 4, 43, 1, 44]
  };
  var ALIGN_POS = {
    1: [],
    2: [6, 18],
    3: [6, 22],
    4: [6, 26],
    5: [6, 30],
    6: [6, 34],
    7: [6, 22, 38],
    8: [6, 24, 42],
    9: [6, 26, 46],
    10: [6, 28, 50]
  };

  var EXP = new Array(512);
  var LOG = new Array(256);
  for (var i = 0; i < 256; i++) LOG[i] = 0;
  var x = 1;
  for (var k = 0; k < 255; k++) {
    EXP[k] = x;
    LOG[x] = k;
    x <<= 1;
    if (x & 0x100) x ^= 0x11d;
  }
  for (var m = 255; m < 512; m++) EXP[m] = EXP[m - 255];

  function gfMul(a, b) {
    return a === 0 || b === 0 ? 0 : EXP[LOG[a] + LOG[b]];
  }

  function rsGenPoly(deg) {
    var poly = [1];
    for (var i = 0; i < deg; i++) {
      var nxt = new Array(poly.length + 1).fill(0);
      var f = EXP[i];
      for (var j = 0; j < poly.length; j++) {
        nxt[j] ^= poly[j];
        nxt[j + 1] ^= gfMul(poly[j], f);
      }
      poly = nxt;
    }
    return poly;
  }

  function rsRemainder(data, ecLen) {
    var gen = rsGenPoly(ecLen);
    var rem = data.slice().concat(new Array(ecLen).fill(0));
    for (var i = 0; i < data.length; i++) {
      var coef = rem[i];
      if (coef !== 0) {
        for (var j = 1; j < gen.length; j++) {
          rem[i + j] ^= gfMul(gen[j], coef);
        }
      }
    }
    return rem.slice(data.length);
  }

  function bchDigit(data) {
    var d = 0;
    while (data !== 0) {
      d++;
      data >>>= 1;
    }
    return d;
  }

  function getFormatBits(maskIdx) {
    var data = (0 << 3) | maskIdx; // EC Level M = 00
    var d = data << 10;
    var G15 = 0x537; // 0b10100110111
    while (bchDigit(d) - bchDigit(G15) >= 0) {
      d ^= G15 << (bchDigit(d) - bchDigit(G15));
    }
    return ((data << 10) | d) ^ 0x5412; // 0b101010000010010
  }

  function getVersionBits(ver) {
    var d = ver << 12;
    var G18 = 0x1f25; // 0b1111100100101
    while (bchDigit(d) - bchDigit(G18) >= 0) {
      d ^= G18 << (bchDigit(d) - bchDigit(G18));
    }
    return (ver << 12) | d;
  }

  function maskFn(idx, r, c) {
    if (idx === 0) return (r + c) % 2 === 0;
    if (idx === 1) return r % 2 === 0;
    if (idx === 2) return c % 3 === 0;
    if (idx === 3) return (r + c) % 3 === 0;
    if (idx === 4) return (Math.floor(r / 2) + Math.floor(c / 3)) % 2 === 0;
    if (idx === 5) return ((r * c) % 2) + ((r * c) % 3) === 0;
    if (idx === 6) return (((r * c) % 2) + ((r * c) % 3)) % 2 === 0;
    return (((r + c) % 2) + ((r * c) % 3)) % 2 === 0;
  }

  function utf8Bytes(str) {
    var out = [];
    for (var i = 0; i < str.length; i++) {
      var code = str.charCodeAt(i);
      if (code < 0x80) out.push(code);
      else if (code < 0x800) {
        out.push(0xc0 | (code >> 6), 0x80 | (code & 0x3f));
      } else if (code >= 0xd800 && code <= 0xdbff && i + 1 < str.length) {
        var next = str.charCodeAt(++i);
        var cp = 0x10000 + (((code & 0x3ff) << 10) | (next & 0x3ff));
        out.push(
          0xf0 | (cp >> 18),
          0x80 | ((cp >> 12) & 0x3f),
          0x80 | ((cp >> 6) & 0x3f),
          0x80 | (cp & 0x3f)
        );
      } else {
        out.push(
          0xe0 | (code >> 12),
          0x80 | ((code >> 6) & 0x3f),
          0x80 | (code & 0x3f)
        );
      }
    }
    return out;
  }

  function encode(text) {
    var raw = utf8Bytes(String(text || ""));
    var ver = 0;
    for (var v = 1; v <= 10; v++) {
      var cap = VER_SPEC_M[v][0] - (v < 10 ? 2 : 3);
      if (raw.length <= cap) {
        ver = v;
        break;
      }
    }
    if (!ver) {
      raw = raw.slice(0, VER_SPEC_M[10][0] - 3);
      ver = 10;
    }
    var sp = VER_SPEC_M[ver];
    var totalData = sp[0], ecLen = sp[1], g1b = sp[2], g1d = sp[3], g2b = sp[4], g2d = sp[5];

    var bits = [];
    function pushBits(val, n) {
      for (var i = n - 1; i >= 0; i--) bits.push((val >> i) & 1);
    }
    pushBits(4, 4); // Byte mode
    pushBits(raw.length, ver < 10 ? 8 : 16);
    for (var b = 0; b < raw.length; b++) pushBits(raw[b], 8);
    var maxBits = totalData * 8;
    pushBits(0, Math.min(4, maxBits - bits.length));
    while (bits.length % 8 !== 0) bits.push(0);

    var data = [];
    for (var i = 0; i < bits.length; i += 8) {
      var byte = 0;
      for (var j = 0; j < 8; j++) byte = (byte << 1) | bits[i + j];
      data.push(byte);
    }
    var pads = [0xec, 0x11];
    var pIdx = 0;
    while (data.length < totalData) {
      data.push(pads[pIdx % 2]);
      pIdx++;
    }

    var blocks = [], ecBlocks = [], pos = 0;
    for (var b1 = 0; b1 < g1b; b1++) {
      var blk1 = data.slice(pos, pos + g1d);
      pos += g1d;
      blocks.push(blk1);
      ecBlocks.push(rsRemainder(blk1, ecLen));
    }
    for (var b2 = 0; b2 < g2b; b2++) {
      var blk2 = data.slice(pos, pos + g2d);
      pos += g2d;
      blocks.push(blk2);
      ecBlocks.push(rsRemainder(blk2, ecLen));
    }

    var codewords = [];
    var maxD = 0;
    for (var bi = 0; bi < blocks.length; bi++) if (blocks[bi].length > maxD) maxD = blocks[bi].length;
    for (var ci = 0; ci < maxD; ci++) {
      for (var bj = 0; bj < blocks.length; bj++) {
        if (ci < blocks[bj].length) codewords.push(blocks[bj][ci]);
      }
    }
    for (var ei = 0; ei < ecLen; ei++) {
      for (var ek = 0; ek < ecBlocks.length; ek++) codewords.push(ecBlocks[ek][ei]);
    }

    var n = 17 + 4 * ver;
    function build(maskIdx) {
      var mat = [];
      for (var r = 0; r < n; r++) mat.push(new Array(n).fill(null));

      function finder(tr, tc) {
        for (var dr = -1; dr <= 7; dr++) {
          for (var dc = -1; dc <= 7; dc++) {
            var rr = tr + dr, cc = tc + dc;
            if (rr >= 0 && rr < n && cc >= 0 && cc < n) {
              var inside = dr >= 0 && dr <= 6 && dc >= 0 && dc <= 6;
              var ring = inside && (dr === 0 || dr === 6 || dc === 0 || dc === 6);
              var core = dr >= 2 && dr <= 4 && dc >= 2 && dc <= 4;
              mat[rr][cc] = ring || core ? 1 : 0;
            }
          }
        }
      }
      finder(0, 0);
      finder(0, n - 7);
      finder(n - 7, 0);

      var ap = ALIGN_POS[ver];
      for (var ai = 0; ai < ap.length; ai++) {
        for (var aj = 0; aj < ap.length; aj++) {
          var ar = ap[ai], ac = ap[aj];
          if (mat[ar][ac] !== null) continue;
          for (var dr = -2; dr <= 2; dr++) {
            for (var dc = -2; dc <= 2; dc++) {
              mat[ar + dr][ac + dc] =
                Math.abs(dr) === 2 || Math.abs(dc) === 2 || (dr === 0 && dc === 0) ? 1 : 0;
            }
          }
        }
      }

      for (var t = 8; t < n - 8; t++) {
        var tv = t % 2 === 0 ? 1 : 0;
        if (mat[6][t] === null) mat[6][t] = tv;
        if (mat[t][6] === null) mat[t][6] = tv;
      }

      mat[4 * ver + 9][8] = 1;

      for (var fi = 0; fi < 9; fi++) {
        if (mat[8][fi] === null) mat[8][fi] = 0;
        if (mat[fi][8] === null) mat[fi][8] = 0;
      }
      for (var fj = 0; fj < 8; fj++) {
        if (mat[8][n - 1 - fj] === null) mat[8][n - 1 - fj] = 0;
        if (mat[n - 1 - fj][8] === null) mat[n - 1 - fj][8] = 0;
      }

      if (ver >= 7) {
        var vb = getVersionBits(ver);
        for (var vi = 0; vi < 18; vi++) {
          var bit = (vb >> vi) & 1;
          var vr = Math.floor(vi / 3);
          var vc = n - 11 + (vi % 3);
          mat[vr][vc] = bit;
          mat[vc][vr] = bit;
        }
      }

      var cwBits = [];
      for (var wi = 0; wi < codewords.length; wi++) {
        for (var wj = 7; wj >= 0; wj--) cwBits.push((codewords[wi] >> wj) & 1);
      }

      var bitIdx = 0;
      var up = true;
      for (var col = n - 1; col > 0; col -= 2) {
        if (col === 6) col--;
        for (var step = 0; step < n; step++) {
          var row = up ? n - 1 - step : step;
          for (var dx = 0; dx < 2; dx++) {
            var cc = col - dx;
            if (mat[row][cc] === null) {
              var bVal = bitIdx < cwBits.length ? cwBits[bitIdx++] : 0;
              if (maskFn(maskIdx, row, cc)) bVal ^= 1;
              mat[row][cc] = bVal;
            }
          }
        }
        up = !up;
      }

      var fb = getFormatBits(maskIdx);
      for (var k2 = 0; k2 < 15; k2++) {
        var fbit = (fb >> k2) & 1;
        if (k2 < 6) mat[k2][8] = fbit;
        else if (k2 < 8) mat[k2 + 1][8] = fbit;
        else mat[n - 15 + k2][8] = fbit;

        if (k2 < 8) mat[8][n - 1 - k2] = fbit;
        else if (k2 < 9) mat[8][7] = fbit;
        else mat[8][14 - k2] = fbit;
      }
      return mat;
    }

    function penalty(m) {
      var score = 0;
      for (var r = 0; r < n; r++) {
        var run = 1;
        for (var c = 1; c < n; c++) {
          if (m[r][c] === m[r][c - 1]) run++;
          else {
            if (run >= 5) score += 3 + (run - 5);
            run = 1;
          }
        }
        if (run >= 5) score += 3 + (run - 5);
      }
      for (var c2 = 0; c2 < n; c2++) {
        var run2 = 1;
        for (var r2 = 1; r2 < n; r2++) {
          if (m[r2][c2] === m[r2 - 1][c2]) run2++;
          else {
            if (run2 >= 5) score += 3 + (run2 - 5);
            run2 = 1;
          }
        }
        if (run2 >= 5) score += 3 + (run2 - 5);
      }
      var dark = 0;
      for (var r3 = 0; r3 < n; r3++) {
        for (var c3 = 0; c3 < n; c3++) {
          dark += m[r3][c3];
          if (r3 < n - 1 && c3 < n - 1) {
            var v = m[r3][c3];
            if (v === m[r3][c3 + 1] && v === m[r3 + 1][c3] && v === m[r3 + 1][c3 + 1]) score += 3;
          }
        }
      }
      score += Math.floor(Math.abs((dark * 100) / (n * n) - 50) / 5) * 10;
      return score;
    }

    var best = null, bestScore = 1e9;
    for (var mi = 0; mi < 8; mi++) {
      var cand = build(mi);
      var sc = penalty(cand);
      if (sc < bestScore) {
        bestScore = sc;
        best = cand;
      }
    }
    return best;
  }

  function toSVG(text, opts) {
    opts = opts || {};
    var mat = encode(text);
    var n = mat.length;
    var q = opts.margin != null ? opts.margin : 3;
    var fg = opts.color || "#033860";
    var bg = opts.bg || "#ffffff";
    var size = opts.size || 156;
    var total = n + q * 2;
    var d = "";
    for (var r = 0; r < n; r++) {
      for (var c = 0; c < n; c++) {
        if (mat[r][c]) d += "M" + (c + q) + "," + (r + q) + "h1v1h-1z";
      }
    }
    return (
      '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ' +
      total + " " + total + '" width="' + size + '" height="' + size +
      '" shape-rendering="crispEdges" role="img" aria-label="QR Code">' +
      '<rect width="' + total + '" height="' + total + '" fill="' + bg + '"/>' +
      '<path d="' + d + '" fill="' + fg + '"/></svg>'
    );
  }

  function drawToCanvas(ctx, text, x, y, boxSize, opts) {
    opts = opts || {};
    var mat = encode(text);
    var n = mat.length;
    var q = opts.margin != null ? opts.margin : 3;
    var total = n + q * 2;
    var cell = boxSize / total;
    ctx.fillStyle = opts.bg || "#ffffff";
    ctx.fillRect(x, y, boxSize, boxSize);
    ctx.fillStyle = opts.color || "#033860";
    for (var r = 0; r < n; r++) {
      for (var c = 0; c < n; c++) {
        if (mat[r][c]) {
          ctx.fillRect(
            Math.floor(x + (c + q) * cell),
            Math.floor(y + (r + q) * cell),
            Math.ceil(cell),
            Math.ceil(cell)
          );
        }
      }
    }
  }

  global.SPI_QR = { encode: encode, toSVG: toSVG, drawToCanvas: drawToCanvas };
})(window);
