/// 按应用包名集中存放的接入参数，是新增或修改应用配置的唯一位置。
///
/// 每个应用对应一个 case，返回的 Map 包含：
/// - host、appid、ssk：V2 配置与统计接口的主机名、应用编号和密钥；
/// - gmAppid：穿山甲融合 SDK 的应用编号；
/// - umId：友盟统计的应用 key。
/// 未列出的包名使用 default 分支。这里的字符串必须是普通字面量，不能写成 const。
Map<String, String> switchInfo(String package) {
  switch (package) {
    case 'com.shylly.wujitianqi':
      return {
        'host': 'api.hunanxinyutong.top',
        'appid': '91b450fd1afd6453cdb7e246f4aff1cc',
        'ssk':
            '0652d38ee762f500ff9e5b07b44b34771dfeb2a6350d2657e3701e12eaea239d',
        'gmAppid': '5952259',
        'umId': '6b2a1766275dbc56a3fb708b',
      };
    case 'com.xhq.shuqingdafanyi':
      return {
        'host': 'api.xinghanqing.com',
        'appid': 'ba97e024c3f58094e3fa6e88809868ff',
        'ssk':
            '2f7d26581d51d934a937b9cc0ba46d234b058428ace09c3ead0d58574dc75a71',
        'gmAppid': '5946033',
        'umId': '6b1a1db292fe314c186c6605',
      };
    default:
      return {
        'host': 'api.nunpingli.cn',
        'appid': '1111111',
        'ssk': '222222',
        'gmAppid': '3333',
        'umId': '44444',
      };
  }
}

/// V2 协议的接入参数，未匹配的包名使用默认值。
Map<String, String> v2Credentials(String package) => switchInfo(package);

/// 原生 SDK 初始化所需的接入参数。
Map<String, String> sdkCredentials(String package) => {
  'gmAppid': switchInfo(package)['gmAppid']!,
  'umId': switchInfo(package)['umId']!,
};
