## Test Coverage

### Manual Verification

- 在证书解析工作台分别输入 Base64、Hex、Byte 编码内容，确认可以成功解析
- 执行“添加 PEM”“去除 PEM”“去除空格和换行”，确认输出符合预期
- 在 Windows 环境下勾选 Windows 解析模式并执行解析，确认可调用系统证书查看器
- 在非 Windows 环境下确认 Windows 解析入口被禁用
- 在 ASN.1 解析工作台输入 Base64 与 Hex 数据，确认树结构结果可正常展示
- 搜索 OID 或节点文本，确认树能定位并滚动到匹配节点
- 右键复制节点值、byte 数组、Hex、Base64，确认剪贴板内容正确

### Regression Focus

- 未知 ASN.1 结构是否仍能以原始树节点方式展示
- 证书扩展解析失败时是否输出明确错误而不是直接中断
- 结构类型切换、搜索和复制操作组合使用时是否稳定
