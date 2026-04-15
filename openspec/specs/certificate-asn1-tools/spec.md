## ADDED Requirements

### Requirement: Certificate parsing workbench
插件 MUST 提供证书解析工作台，支持输入 Base64、Hex、Byte 三类编码内容，并输出证书基础信息、主体信息、公钥信息、签名信息和扩展信息。

#### Scenario: Parse certificate with local parser
- **WHEN** 用户输入证书内容并关闭 Windows 解析模式
- **THEN** 工作台解析证书并展示结构化文本结果

### Requirement: PEM and whitespace processing tools
证书解析工作台 MUST 提供去除 PEM、添加 PEM 和去除空白字符能力，且 PEM 头类型可配置。

#### Scenario: Add PEM header and footer
- **WHEN** 用户输入裸证书内容并选择 PEM 类型后执行“添加 PEM”
- **THEN** 输出区域生成对应头尾和换行格式的 PEM 文本

#### Scenario: Remove PEM and whitespace
- **WHEN** 用户执行“去除 PEM”或“去除空格和换行”
- **THEN** 输出区域返回清洗后的证书内容

### Requirement: Optional Windows certificate viewer integration
在 Windows 系统上，证书解析工作台 MUST 支持通过复选框切换为系统原生证书查看器打开证书内容；在非 Windows 系统上该入口应禁用。

#### Scenario: Windows viewer toggle
- **WHEN** 用户位于 Windows 系统并勾选 Windows 解析模式后执行解析
- **THEN** 插件调用系统原生证书查看器展示证书

### Requirement: ASN.1 parser workbench
插件 MUST 提供 ASN.1 解析工作台，支持 Base64 与 Hex 输入，并以树结构展示解析结果。

#### Scenario: Parse ASN.1 input
- **WHEN** 用户输入 ASN.1 数据并点击解析
- **THEN** 工作台显示树状解析结果
- **AND** 默认展开全部节点

### Requirement: ASN.1 structure identification and search
ASN.1 解析工作台 MUST 识别常见结构类型，并支持搜索树节点内容。

#### Scenario: Identify known structure
- **WHEN** 用户输入 X509 证书或 CSR 等常见 ASN.1 结构
- **THEN** 工作台识别并显示对应结构类型

#### Scenario: Search matching node
- **WHEN** 用户输入 OID 或节点文本并执行搜索
- **THEN** 工作台定位到第一个匹配节点并滚动到可见区域

### Requirement: ASN.1 node value copy utilities
ASN.1 解析工作台 MUST 支持复制选中节点值，并提供 byte 数组、Hex 和 Base64 三种导出形式。

#### Scenario: Copy node value in alternative formats
- **WHEN** 用户右键选中节点并选择一种复制格式
- **THEN** 对应值以目标格式写入系统剪贴板
