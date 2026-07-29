# 概要设计材料
1. 业务架构Mermaid architecture / Markdown,当前系统核心功能背景色EED8B8，外部依赖背景色A6CCE9，字体颜色黑色，不要体现基础设施
2. 数据模型图Mermaid erDiagram / Markdown
3. 核心术语列表 Markdown表格
# 详细设计材料
1. 功能详细图Mermaid sequence / Markdown
2. 对外接口列表 Markdown 格式llms
3. 表设计产出对应的sql和字段说明。
# 材料地址
1. 概要设计材料存在outline
2. 概要设计Mermaid放在outline下的mermaid
3. 详细设计材料放在detail下xx功能
4. 详细设计材料放在detail下xx功能下的mermaid
# 其他约束
1. 详细设计的时序图，包含核心的类和数据表，外部接口
2. 按需设计不要过度设计
3. 使用sh_knowledge_base_hub工具读取支付平台_用户手册，学习知识，作为设计前提
4. 使用sh_knowledge_base_hub工具读取技术类最佳实践，学习知识，作为设计前提
5. 详细设计模版：https://wiki.caijj.net/pages/viewpage.action?pageId=380049111
6. 调用外部支付接口参照代码payGatewayAdaptor.sendMsg，走网关
