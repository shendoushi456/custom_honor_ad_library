import 'dart:convert';
import 'dart:math';
import 'dart:typed_data';

/// 协议 V2 的纯 Dart 密码学实现：SHA-256、HMAC-SHA256、HKDF-SHA256、AES-256-GCM。
/// 仅使用标准库，算法、密文布局和签名格式与原生参照实现保持一致。

// ------------------------- SHA-256 -------------------------

const _k = <int>[
  0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, //
  0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5, //
  0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, //
  0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174, //
  0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, //
  0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da, //
  0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, //
  0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967, //
  0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, //
  0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85, //
  0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, //
  0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070, //
  0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, //
  0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3, //
  0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, //
  0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2,
];

int _rotr(int x, int n) => (x >> n) | (x << (32 - n));

/// SHA-256 摘要，多段输入按顺序拼接后计算。
Uint8List sha256(List<Uint8List> parts) {
  var length = 0;
  for (final part in parts) {
    length += part.length;
  }
  // 末尾附加 1 比特、补零和 64 位大端比特长度。
  final padded = Uint8List(((length + 9 + 63) ~/ 64) * 64);
  var offset = 0;
  for (final part in parts) {
    padded.setRange(offset, offset + part.length, part);
    offset += part.length;
  }
  padded[length] = 0x80;
  ByteData.sublistView(padded).setUint64(padded.length - 8, length * 8);

  final h = <int>[
    0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a, //
    0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19,
  ];
  final w = Uint32List(64);
  for (var block = 0; block < padded.length; block += 64) {
    final view = ByteData.sublistView(padded, block, block + 64);
    for (var t = 0; t < 16; t++) {
      w[t] = view.getUint32(t * 4);
    }
    for (var t = 16; t < 64; t++) {
      final s0 = _rotr(w[t - 15], 7) ^ _rotr(w[t - 15], 18) ^ (w[t - 15] >> 3);
      final s1 = _rotr(w[t - 2], 17) ^ _rotr(w[t - 2], 19) ^ (w[t - 2] >> 10);
      w[t] = (w[t - 16] + s0 + w[t - 7] + s1) & 0xffffffff;
    }
    var a = h[0], b = h[1], c = h[2], d = h[3];
    var e = h[4], f = h[5], g = h[6], hh = h[7];
    for (var t = 0; t < 64; t++) {
      final s1 = _rotr(e, 6) ^ _rotr(e, 11) ^ _rotr(e, 25);
      final ch = (e & f) ^ (~e & g);
      final t1 = hh + s1 + ch + _k[t] + w[t];
      final s0 = _rotr(a, 2) ^ _rotr(a, 13) ^ _rotr(a, 22);
      final maj = (a & b) ^ (a & c) ^ (b & c);
      final t2 = s0 + maj;
      hh = g;
      g = f;
      f = e;
      e = (d + t1) & 0xffffffff;
      d = c;
      c = b;
      b = a;
      a = (t1 + t2) & 0xffffffff;
    }
    h[0] = (h[0] + a) & 0xffffffff;
    h[1] = (h[1] + b) & 0xffffffff;
    h[2] = (h[2] + c) & 0xffffffff;
    h[3] = (h[3] + d) & 0xffffffff;
    h[4] = (h[4] + e) & 0xffffffff;
    h[5] = (h[5] + f) & 0xffffffff;
    h[6] = (h[6] + g) & 0xffffffff;
    h[7] = (h[7] + hh) & 0xffffffff;
  }
  final out = Uint8List(32);
  final outView = ByteData.sublistView(out);
  for (var i = 0; i < 8; i++) {
    outView.setUint32(i * 4, h[i]);
  }
  return out;
}

// ------------------------- HMAC 与 HKDF -------------------------

/// HMAC-SHA256，消息以多段字节按顺序传入，避免复制大块明文。
Uint8List hmacSha256(Uint8List key, List<Uint8List> chunks) {
  final padded = Uint8List(64);
  final short = key.length > 64 ? sha256([key]) : key;
  padded.setRange(0, short.length, short);
  final inner = Uint8List(64);
  final outer = Uint8List(64);
  for (var i = 0; i < 64; i++) {
    inner[i] = padded[i] ^ 0x36;
    outer[i] = padded[i] ^ 0x5c;
  }
  return sha256([
    outer,
    sha256([inner, ...chunks]),
  ]);
}

/// HKDF-SHA256，盐为协议固定值，info 区分加密密钥与签名密钥。
Uint8List hkdfSha256(Uint8List ikm, String salt, String info, int length) {
  final prk = hmacSha256(utf8.encode(salt), [ikm]);
  final okm = Uint8List(length);
  final infoBytes = utf8.encode(info);
  var previous = Uint8List(0);
  var counter = 1;
  for (var offset = 0; offset < length; offset += 32) {
    final block = hmacSha256(prk, [
      previous,
      infoBytes,
      Uint8List.fromList([counter++]),
    ]);
    okm.setRange(offset, offset + 32, block);
    previous = block;
  }
  return okm;
}

// ------------------------- 编码工具 -------------------------

String hexEncode(List<int> bytes) {
  final buffer = StringBuffer();
  for (final byte in bytes) {
    buffer.write(byte.toRadixString(16).padLeft(2, '0'));
  }
  return buffer.toString();
}

Uint8List hexDecode(String hex) {
  final out = Uint8List(hex.length ~/ 2);
  for (var i = 0; i < out.length; i++) {
    out[i] = int.parse(hex.substring(i * 2, i * 2 + 2), radix: 16);
  }
  return out;
}

/// 常量时间比较，用于签名核对，不因内容差异提前返回。
bool constantTimeEquals(List<int> a, List<int> b) {
  if (a.length != b.length) return false;
  var diff = 0;
  for (var i = 0; i < a.length; i++) {
    diff |= a[i] ^ b[i];
  }
  return diff == 0;
}

/// 协议密钥对：encKey 用于 AES-256-GCM，macKey 用于 HMAC-SHA256 签名。
class V2Keys {
  const V2Keys(this.encKey, this.macKey);

  final Uint8List encKey;
  final Uint8List macKey;

  /// 由十六进制形式的密钥字符串派生。
  factory V2Keys.derive(String secret) {
    final ikm = hexDecode(secret);
    return V2Keys(
      hkdfSha256(ikm, 't-app-v2', 'enc', 32),
      hkdfSha256(ikm, 't-app-v2', 'mac', 32),
    );
  }
}

// ------------------------- AES-256-GCM -------------------------

/// 密钥扩展用的轮常量。
const _rcon = <int>[0x01, 0x02, 0x04, 0x08, 0x10, 0x20, 0x40, 0x80, 0x1b, 0x36];

/// AES S 盒。
const _sbox = <int>[
  0x63,
  0x7c,
  0x77,
  0x7b,
  0xf2,
  0x6b,
  0x6f,
  0xc5,
  0x30,
  0x01,
  0x67,
  0x2b,
  0xfe,
  0xd7,
  0xab,
  0x76,
  0xca,
  0x82,
  0xc9,
  0x7d,
  0xfa,
  0x59,
  0x47,
  0xf0,
  0xad,
  0xd4,
  0xa2,
  0xaf,
  0x9c,
  0xa4,
  0x72,
  0xc0,
  0xb7,
  0xfd,
  0x93,
  0x26,
  0x36,
  0x3f,
  0xf7,
  0xcc,
  0x34,
  0xa5,
  0xe5,
  0xf1,
  0x71,
  0xd8,
  0x31,
  0x15,
  0x04,
  0xc7,
  0x23,
  0xc3,
  0x18,
  0x96,
  0x05,
  0x9a,
  0x07,
  0x12,
  0x80,
  0xe2,
  0xeb,
  0x27,
  0xb2,
  0x75,
  0x09,
  0x83,
  0x2c,
  0x1a,
  0x1b,
  0x6e,
  0x5a,
  0xa0,
  0x52,
  0x3b,
  0xd6,
  0xb3,
  0x29,
  0xe3,
  0x2f,
  0x84,
  0x53,
  0xd1,
  0x00,
  0xed,
  0x20,
  0xfc,
  0xb1,
  0x5b,
  0x6a,
  0xcb,
  0xbe,
  0x39,
  0x4a,
  0x4c,
  0x58,
  0xcf,
  0xd0,
  0xef,
  0xaa,
  0xfb,
  0x43,
  0x4d,
  0x33,
  0x85,
  0x45,
  0xf9,
  0x02,
  0x7f,
  0x50,
  0x3c,
  0x9f,
  0xa8,
  0x51,
  0xa3,
  0x40,
  0x8f,
  0x92,
  0x9d,
  0x38,
  0xf5,
  0xbc,
  0xb6,
  0xda,
  0x21,
  0x10,
  0xff,
  0xf3,
  0xd2,
  0xcd,
  0x0c,
  0x13,
  0xec,
  0x5f,
  0x97,
  0x44,
  0x17,
  0xc4,
  0xa7,
  0x7e,
  0x3d,
  0x64,
  0x5d,
  0x19,
  0x73,
  0x60,
  0x81,
  0x4f,
  0xdc,
  0x22,
  0x2a,
  0x90,
  0x88,
  0x46,
  0xee,
  0xb8,
  0x14,
  0xde,
  0x5e,
  0x0b,
  0xdb,
  0xe0,
  0x32,
  0x3a,
  0x0a,
  0x49,
  0x06,
  0x24,
  0x5c,
  0xc2,
  0xd3,
  0xac,
  0x62,
  0x91,
  0x95,
  0xe4,
  0x79,
  0xe7,
  0xc8,
  0x37,
  0x6d,
  0x8d,
  0xd5,
  0x4e,
  0xa9,
  0x6c,
  0x56,
  0xf4,
  0xea,
  0x65,
  0x7a,
  0xae,
  0x08,
  0xba,
  0x78,
  0x25,
  0x2e,
  0x1c,
  0xa6,
  0xb4,
  0xc6,
  0xe8,
  0xdd,
  0x74,
  0x1f,
  0x4b,
  0xbd,
  0x8b,
  0x8a,
  0x70,
  0x3e,
  0xb5,
  0x66,
  0x48,
  0x03,
  0xf6,
  0x0e,
  0x61,
  0x35,
  0x57,
  0xb9,
  0x86,
  0xc1,
  0x1d,
  0x9e,
  0xe1,
  0xf8,
  0x98,
  0x11,
  0x69,
  0xd9,
  0x8e,
  0x94,
  0x9b,
  0x1e,
  0x87,
  0xe9,
  0xce,
  0x55,
  0x28,
  0xdf,
  0x8c,
  0xa1,
  0x89,
  0x0d,
  0xbf,
  0xe6,
  0x42,
  0x68,
  0x41,
  0x99,
  0x2d,
  0x0f,
  0xb0,
  0x54,
  0xbb,
  0x16,
];

/// AES-256 密钥扩展，返回 15 轮共 60 个 32 位字。
Uint32List _expandKey(Uint8List key) {
  final w = Uint32List(60);
  final view = ByteData.sublistView(key);
  for (var i = 0; i < 8; i++) {
    w[i] = view.getUint32(i * 4);
  }
  for (var i = 8; i < 60; i++) {
    var t = w[i - 1];
    if (i % 8 == 0) {
      t = ((t << 8) | (t >> 24)) & 0xffffffff;
      t = _wordSub(t);
      t ^= _rcon[i ~/ 8 - 1] << 24;
    } else if (i % 8 == 4) {
      t = _wordSub(t);
    }
    w[i] = w[i - 8] ^ t;
  }
  return w;
}

int _wordSub(int word) {
  var out = 0;
  for (var i = 0; i < 4; i++) {
    out |= _sbox[(word >> (i * 8)) & 0xff] << (i * 8);
  }
  return out;
}

/// AES-256 单块加密，状态按列优先存放（下标 = 列 * 4 + 行）。
Uint8List _aesBlock(Uint32List w, Uint8List input) {
  final s = Uint8List(16);

  for (var i = 0; i < 16; i++) {
    s[i] = input[i] ^ ((w[i ~/ 4] >> (24 - (i % 4) * 8)) & 0xff);
  }
  for (var round = 1; round < 14; round++) {
    _shiftSub(s);
    _mixColumns(s);
    _addKey(s, w, round);
  }
  _shiftSub(s);
  _addKey(s, w, 14);
  return s;
}

void _addKey(Uint8List s, Uint32List w, int round) {
  for (var i = 0; i < 16; i++) {
    s[i] ^= (w[round * 4 + i ~/ 4] >> (24 - (i % 4) * 8)) & 0xff;
  }
}

/// 行移位与字节替换合并，状态的行 r 向左循环移动 r 个位置。
void _shiftSub(Uint8List s) {
  final out = Uint8List(16);
  for (var c = 0; c < 4; c++) {
    for (var r = 0; r < 4; r++) {
      out[c * 4 + r] = _sbox[s[((c + r) % 4) * 4 + r]];
    }
  }
  s.setAll(0, out);
}

/// 列混合，每列按固定矩阵变换。
void _mixColumns(Uint8List s) {
  for (var c = 0; c < 4; c++) {
    final a = s[c * 4], b = s[c * 4 + 1], cc = s[c * 4 + 2], d = s[c * 4 + 3];
    s[c * 4] = _xtime(a) ^ (_xtime(b) ^ b) ^ cc ^ d;
    s[c * 4 + 1] = a ^ _xtime(b) ^ (_xtime(cc) ^ cc) ^ d;
    s[c * 4 + 2] = a ^ b ^ _xtime(cc) ^ (_xtime(d) ^ d);
    s[c * 4 + 3] = (_xtime(a) ^ a) ^ b ^ cc ^ _xtime(d);
  }
}

int _xtime(int x) {
  final hi = x & 0x80;
  var y = (x << 1) & 0xff;
  if (hi != 0) y ^= 0x1b;
  return y;
}

/// GF(2^128) 上的乘法，用于 GCM 的 GHASH。x 为待乘的 16 字节块，h 为预计算的 H。
void _ghashMul(Uint8List x, List<int> h) {
  final z = List<int>.filled(16, 0);
  final y = List<int>.from(h);
  for (var i = 0; i < 128; i++) {
    if ((x[i ~/ 8] >> (7 - (i % 8))) & 1 != 0) {
      for (var j = 0; j < 16; j++) {
        z[j] ^= y[j];
      }
    }
    final lsb = y[15] & 1;
    var carry = 0;
    for (var j = 0; j < 16; j++) {
      final cur = y[j];
      y[j] = (cur >> 1) | carry;
      carry = (cur & 1) << 7;
    }
    if (lsb != 0) y[0] ^= 0xe1;
  }
  for (var i = 0; i < 16; i++) {
    x[i] = z[i];
  }
}

/// GCM 的初始计数块：12 字节 IV 时为 IV ‖ 0^31 ‖ 1。与参照实现一致只接受 12 字节。
Uint8List _gcmJ0(Uint8List iv) {
  if (iv.length != _ivLength) {
    throw ArgumentError('IV 长度必须为 $_ivLength 字节');
  }
  final j0 = Uint8List(16);
  j0.setRange(0, _ivLength, iv);
  j0[15] = 1;
  return j0;
}

/// GCM 的认证标签：J0 依次经过密文与长度块的 GHASH，再与 E(K, J0) 异或。无 AAD。
Uint8List _gcmTag(Uint32List w, Uint8List iv, List<int> cipher) {
  final h = _aesBlock(w, Uint8List(16));
  final j0 = _gcmJ0(iv);
  final s = Uint8List(16);
  for (var offset = 0; offset < cipher.length; offset += 16) {
    for (var i = 0; i < 16; i++) {
      s[i] ^= offset + i < cipher.length ? cipher[offset + i] : 0;
    }
    _ghashMul(s, h);
  }
  final length = Uint8List(16);
  ByteData.sublistView(length).setUint64(8, cipher.length * 8);
  for (var i = 0; i < 16; i++) {
    s[i] ^= length[i];
  }
  _ghashMul(s, h);
  final tag = _aesBlock(w, j0);
  for (var i = 0; i < 16; i++) {
    tag[i] ^= s[i];
  }
  return tag;
}

/// AES-256-GCM 加密核心，无 AAD。计数器从 J0 加 1 起，每块递增。
Uint8List _gcmCore(Uint32List w, Uint8List iv, Uint8List input) {
  final counter = Uint8List.fromList(_gcmJ0(iv));
  _increment(counter);
  final out = Uint8List(input.length);
  for (var offset = 0; offset < input.length; offset += 16) {
    final stream = _aesBlock(w, counter);
    for (var i = 0; i < 16 && offset + i < input.length; i++) {
      out[offset + i] = input[offset + i] ^ stream[i];
    }
    _increment(counter);
  }
  return out;
}

/// 计数块末 32 位加一，逐字节回绕进位。
void _increment(Uint8List counter) {
  for (var c = 15; c >= 12; c--) {
    counter[c] = (counter[c] + 1) & 0xff;
    if (counter[c] != 0) break;
  }
}

const _ivLength = 12;
const _tagLength = 16;

/// 加密并按 IV ‖ TAG ‖ CIPHER 组装，再进行标准 Base64 编码。
String encryptV2(Uint8List plain, Uint8List key, {Uint8List? iv}) {
  final nonce = iv ?? _randomBytes(_ivLength);
  final w = _expandKey(key);
  final cipher = _gcmCore(w, nonce, plain);
  final tag = _gcmTag(w, nonce, cipher);
  return base64Encode(Uint8List.fromList([...nonce, ...tag, ...cipher]));
}

/// 解密 IV ‖ TAG ‖ CIPHER 布局的 Base64 密文，认证失败时返回 null。
Uint8List? decryptV2(String data, Uint8List key) {
  Uint8List raw;
  try {
    raw = base64Decode(data);
  } on FormatException {
    return null;
  }
  if (raw.length <= _ivLength + _tagLength) return null;
  final iv = raw.sublist(0, _ivLength);
  final tag = raw.sublist(_ivLength, _ivLength + _tagLength);
  final cipher = raw.sublist(_ivLength + _tagLength);
  final w = _expandKey(key);
  final expect = _gcmTag(w, iv, cipher);
  if (!constantTimeEquals(expect, tag)) return null;
  return _gcmCore(w, iv, cipher);
}

Uint8List _randomBytes(int length) {
  final random = Random.secure();
  return Uint8List.fromList(List.generate(length, (_) => random.nextInt(256)));
}

/// 32 位小写十六进制随机串，作为请求的 nonce。
String newNonce() => hexEncode(_randomBytes(16));

/// 请求或响应的参数签名：去掉 sign 后按 key 排序，拼接为 k=v&k=v。
String signV2(Map<String, String> params, Uint8List macKey) {
  final keys = params.keys.where((k) => k != 'sign').toList()..sort();
  final raw = keys.map((k) => '$k=${params[k]}').join('&');
  return hexEncode(hmacSha256(macKey, [utf8.encode(raw)]));
}

/// 响应验签，使用常量时间比较。
bool verifyV2(Map<String, String> params, Uint8List macKey, String sign) {
  final expect = signV2(params, macKey);
  return constantTimeEquals(
    utf8.encode(expect),
    utf8.encode(sign.toLowerCase()),
  );
}
