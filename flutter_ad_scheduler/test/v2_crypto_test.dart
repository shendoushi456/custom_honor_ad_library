import 'dart:convert';
import 'dart:typed_data';

import 'package:flutter_ad_scheduler/src/v2_crypto.dart';
import 'package:flutter_test/flutter_test.dart';

// 以下向量由 Java 参照实现生成，用于双向核对算法一致性。
const _secret =
    '0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef';
const _encKey =
    'c0c7f4a5d53c1609974f984425f9afedd39b3d17537af3248a0bc4f949b1e7ea';
const _macKey =
    'e52be0ac6ab301bed9f474462adbff3ab71ddca8ddc112432ae94c7fff67e00a';
const _plain =
    r'{"action":"config","from":"from_delay","name":"天气 sunny \u2600","n":7}';
const _iv = '000102030405060708090a0b';
const _respIv = '0a0b0c0d0e0f101112131415';
const _payload =
    'AAECAwQFBgcICQoLUvYCb3n9tQCMU54bs9/uZJTI28/BuuxpanMTSNHDF7GWoedpbvCCRcey8XtPvSY7NTTGXEeh2/zIBLJGKlLE6tLmZkdJfmNx2wwfEcwgjlnC0PT+ANGNgs1q';
const _payloadEmpty = 'AAECAwQFBgcICQoL7P3YIS3rRvXYLWtz/1qOKZSX';
const _sign =
    'bf79bc4de912270daa6462c020fe35a97acfa81b0f0f91dd36812f9095f386c0';
const _respPlain = '{"code":0,"msg":"ok","data":{"strategy":{"key":"common"}}}';
const _respPayload =
    'CgsMDQ4PEBESExQVmMxFIC+xlky75l61pBu8qmA3lRoUfUPt5BaNS1kTel3reSgVFxq/qehHYY4DBzCbM4U4EcNUFGTv26b/kve+x2ryQvMJ/rWcDds=';
const _respSign =
    'f8fcee7726b108d3f77e028ed912a34ea9752dd17c1c3a709073afc6579b56cc';

void main() {
  final keys = V2Keys.derive(_secret);

  group('密钥派生', () {
    test('HKDF 以 t-app-v2 为盐分别派生加密与签名密钥', () {
      expect(hexEncode(keys.encKey), _encKey);
      expect(hexEncode(keys.macKey), _macKey);
    });

    test('SHA-256 与 HMAC-SHA256 符合标准向量', () {
      expect(
        hexEncode(sha256([utf8.encode('abc')])),
        'ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad',
      );
      expect(
        hexEncode(
          hmacSha256(utf8.encode('key'), [
            utf8.encode('The quick brown fox jumps over the lazy dog'),
          ]),
        ),
        'f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8',
      );
    });
  });

  group('AES-256-GCM', () {
    test('固定 IV 加密结果与参照一致，含中文与转义字符', () {
      expect(
        encryptV2(utf8.encode(_plain), keys.encKey, iv: hexDecode(_iv)),
        _payload,
      );
      expect(
        encryptV2(utf8.encode('{}'), keys.encKey, iv: hexDecode(_iv)),
        _payloadEmpty,
      );
    });

    test('能解密参照实现生成的请求与响应密文，固定 IV 下与参照逐字节一致', () {
      final plain = decryptV2(_payload, keys.encKey);
      expect(plain, isNotNull);
      expect(utf8.decode(plain!), _plain);
      final respPlain = decryptV2(_respPayload, keys.encKey);
      expect(respPlain, isNotNull);
      expect(utf8.decode(respPlain!), _respPlain);
      expect(
        encryptV2(utf8.encode(_respPlain), keys.encKey, iv: hexDecode(_respIv)),
        _respPayload,
      );
      // 每次随机 IV 不同，但都能还原。
      final live = encryptV2(utf8.encode(_respPlain), keys.encKey);
      expect(live, isNot(_respPayload));
      expect(utf8.decode(decryptV2(live, keys.encKey)!), _respPlain);
    });

    test('IV 长度不是 12 字节时拒绝加解密', () {
      expect(
        () => encryptV2(utf8.encode('x'), keys.encKey, iv: Uint8List(16)),
        throwsArgumentError,
      );
    });

    test('密文被篡改、长度不足或 Base64 非法时解密失败', () {
      expect(decryptV2(_payload, keys.encKey), isNotNull);
      final bytes = base64Decode(_payload);
      final tampered = Uint8List.fromList(bytes)..[bytes.length - 1] ^= 1;
      expect(decryptV2(base64Encode(tampered), keys.encKey), isNull);
      // 只有 IV 与 TAG，没有密文，长度恰好等于下限。
      expect(
        decryptV2(
          base64Encode(
            Uint8List.fromList([...hexDecode(_iv), ...Uint8List(16)]),
          ),
          keys.encKey,
        ),
        isNull,
      );
      expect(decryptV2('not base64 ##', keys.encKey), isNull);
    });
  });

  group('签名与验签', () {
    test('请求签名与参照一致，不受参数顺序影响', () {
      final params = {
        'appid': 'test-app-id',
        'timestamp': '1700000000',
        'nonce': 'a1b2c3d4e5f60718293a4b5c6d7e8f90',
        'payload': _payload,
      };
      expect(signV2(params, keys.macKey), _sign);
      expect(
        signV2({
          'payload': _payload,
          'nonce': 'a1b2c3d4e5f60718293a4b5c6d7e8f90',
          'timestamp': '1700000000',
          'appid': 'test-app-id',
          'sign': 'ignored',
        }, keys.macKey),
        _sign,
      );
    });

    test('响应验签通过，并对大写签名做小写归一化', () {
      final params = {
        'code': '0',
        'msg': 'ok',
        'nonce': '00112233445566778899aabbccddeeff',
        'payload': _respPayload,
      };
      expect(verifyV2(params, keys.macKey, _respSign), isTrue);
      expect(verifyV2(params, keys.macKey, _respSign.toUpperCase()), isTrue);
    });

    test('篡改任一字段后验签失败', () {
      for (final key in ['code', 'msg', 'nonce', 'payload']) {
        const original = {
          'code': '0',
          'msg': 'ok',
          'nonce': '00112233445566778899aabbccddeeff',
          'payload': _respPayload,
        };
        final tampered = {...original}..[key] = '${original[key]}x';
        expect(
          verifyV2(tampered, keys.macKey, _respSign),
          isFalse,
          reason: key,
        );
      }
      expect(
        verifyV2(
          {
            'code': '0',
            'msg': 'ok',
            'nonce': '00112233445566778899aabbccddeeff',
            'payload': _respPayload,
          },
          keys.macKey,
          '',
        ),
        isFalse,
      );
    });
  });

  test('明文超过 4064 字节且计数器回绕时与 Java 一致', () {
    // 第 254 块起计数块末 32 位需要向前进位，IV 全 0xff 使进位逐字节回绕。
    final plain = Uint8List.fromList(
      List.generate(5000, (i) => (i * 31 + 7) & 0xff),
    );
    final iv = Uint8List(12)..fillRange(0, 12, 0xff);
    const expected =
        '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'
        'YCmzm5pPDhRkoaWc43DXz29YMw98m8CAgLS0x3V3topHeoJGdYoq8BGSv2hbSix/RX3Q8XIshGHc0JU5kUSBYJuPM9SBIvId'
        'mGrG8cL61LBfsleR45fkvH9UE1N8D7wQ3325kkTfaSH2z7qn4kXwZExD2Ug+IyaKW/fgfKO34weZFGyON09WwkuqOTWfjerG'
        'nAZo64PUgAvVMT9QAQ4Xlt7paXPE8AU0eXku3CWl6AohWeZz1VTbecll3M4snC6kU5HJAOmdnPt+o1b7KMtsmKe2hSI109OC'
        'HDCpGJKpb1Oc/GjwCYwU/CxUQNZgZ7dXJmijARMlT5CqzT9bFMJi3Nkiq87kBgV43qNbAzgoxlD7xKkPR7g/99+98kEMC/wh'
        'wSRVsJUAKn1ix4Y/4CsiAtjTiAhScLazmYzRN0TWlHLt8wAAsDmgjrWQtpfXjsXI3J6EPSKbXN6/xYl9cc4xiyt0RY0acONZ'
        'hkCcc4vsjcuAaR9U0VQhVldP0OrLQzN4CFkQm4yJtton5DdJ7ljZmkJ0HLbJLOvKweBofIFtgZ6t/LN1skTsTT0jT0PBCxZ6'
        'INuyvGgmK41kq4U9PO1iAcqoiI7yzayJ4pm6cYqT8ij+43qqalq0jrEnciWvqsfdbk973+rFs0D6Y4+aFk3aeV3eYTP5VKxO'
        'ZPViTFiHfK6BLDDf0mtlR/xpC1umt4w+PKinQLRQcKCbNFcIuYBU2ZFmhCbfdyrLQsLAVFsrDFf7869jclDYeMV/ZSmTmRhH'
        'Y26Wx0qGK+wNzVHKZHfQFjk5SQ7H0YPy7OJBH9ikA/tXODeoekQTNaPY5Jq98H5+DCcDd8a0TMn9D/D/+o0PFMDF0UWjfwLU'
        'zDdyDEZ74zJrOQyd1lJDZsNsk3R7+ZlaTGp9nsWkVPpGtZsG7g3mXxWTjyf83vJrhJXp5lv5IaSE65xa8rreJc8rpa7LHl/1'
        '4EKP9fAVPdcNQ3Y0yxr3cYqaDRib74ZKoYI+hI3hqH91pOKLSNyJB2WF+aU7Wm0cIH+mn8PiMD/2Y7FSZC//kSjwzFUhiD6p'
        'MuZ+QypdPoYGVirbU9eFsTk5K8LESDzyQLxderouLVKw1MP9Is6Hhh98hk0IWfLcpnQ/2yzzt2k1oxz0F8VDX1k70Pnw78qZ'
        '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';
    final actual = encryptV2(plain, keys.encKey, iv: iv);
    expect(actual, expected);
    expect(decryptV2(actual, keys.encKey), plain);
    // 任一字节被改动都会导致认证失败。
    final raw = base64Decode(actual);
    raw[raw.length - 1] ^= 1;
    expect(decryptV2(base64Encode(raw), keys.encKey), isNull);
  });

  group('随机数', () {
    test('nonce 为 32 位小写十六进制且每次不同', () {
      final a = newNonce();
      final b = newNonce();
      expect(RegExp(r'^[0-9a-f]{32}$').hasMatch(a), isTrue);
      expect(a, isNot(b));
    });
  });
}
