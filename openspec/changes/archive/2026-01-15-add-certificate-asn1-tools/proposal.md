## Why

密码学方向是项目的重要场景，需要在 IDE 内直接处理证书内容与 ASN.1 数据，减少依赖外部解析工具的成本。

## What Changes

- 新增证书解析工作台，支持多种输入编码、PEM 处理、空白清理、结构化展示和 Windows 原生查看器集成。
- 新增 ASN.1 解析工作台，支持 Base64/Hex 输入、树形展示、结构识别、搜索与节点值复制。
- 将证书工具纳入“密码学实验室”分组。

## Capabilities

### New Capabilities
- `certificate-asn1-tools`: 证书解析与 ASN.1 解析能力。

## Impact

- 受影响模块：`CertificateParseWorkbench`、`Asn1ParserWorkbench`、`Asn1Parser`、证书辅助工具
- 用户价值：在 IDE 内完成证书和 ASN.1 数据检查、转换和导出
