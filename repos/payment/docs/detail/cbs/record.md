#步骤0-准备-人
1. 申请mcp服务【sh_wiki sh_knowledge_base_hub sh_database_search】 http://moka.dmz.prod.caijj.net/registryui/#/apiKeyManage?_shMenuId=menu_P0242_api_key_manage
2. 安装shuhe写设计&代码插件,http://gitlab.caijj.net/claude-code/claude-code-marketplace/-/blob/master/README.md?ref_type=heads
3. 申请知识库【技术类最佳实践】http://moka.dmz.prod.caijj.net/aiassistantui/#/knowledgebaseList?_shMenuId=menu_P0242_knowledgebase_list_new
4. 现状分析shuhe:java 参照系统现状.md 完成业务架构 数据模型图 核心术语列表
5. 准备需求背景、设计要求、功能要求

#步骤1-AI
shuhe:java 根据cbs需求.md 完成详细设计任务，产出cbs_detail_design

#步骤2-人
设计确认评审
修改点 去除source_id  详细设计有乱码  参照payGatewayAdaptor.sendMsg，修改外部接口调用

#步骤3-暂存设计

#步骤4-写代码-AI
shuhe:java 根据cbs代码.md 完成代码

#步骤5-人 review代码

#步骤6-修改代码-AI
shuhe:java 我增加了代码约束和检查结果1 根据约定和修改项 调整代码  

#步骤7-执行测试-AI-执行太慢转手工

#步骤8-基于代码更新设计-AI-保证代码设计强一致




