# 设计约束
1. 使用工具mcp sh_knowledge_base_hub阅读技术类最佳实践知识库
2. 设计标准参照 design_rules.md

# 需求材料
1. 原始需求wiki：https://wiki.caijj.net/pages/viewpage.action?pageId=404535031
2. 银行接口描述
   1.返回的数据会按lastId之后的返回（不包含lastId）。
   2.limit为本次请求希望获取的条数，小于0则按0处理，不传则默认1000，最大10000。
   lastId	long	   Y	本地库中最大的联行号ID	0	查询起止ID，第一次查询请传0。返回结果不包含该ID
   limit	int	   N	本次希望同步的条数	1000	小于0按0处理，不传默认1000，大于10000按10000处理（限制 最大10000） 
    参数	参数类型	是否不为空	说明	备注
    id	long	Y	主键ID	该联行号在库中的主键
    bankCode	String(3)	Y	银行行别代码
    cityCode	String(6)	Y	6位城市码
    cnapsCode	String(30)	Y	联行号
    type	String(3)	Y	联行号类别
    expiredDate	Date	Y
    结束日期 	银行返回时间戳，网关转换为Date
    fullName	String(124)	Y	网点全名
    modifyDate	Date	Y	联行号更新时间	银行返回时间戳，网关转换为Date
    modifyType	String(1)	Y	变更类别	I-新增
    U-更新
    D-作废
    relateCode	String(30)	Y	关联联行号
    status	String(1)	Y	行号状态	A-正常，其他异常
    validDate	Long	Y	有效日期	时间戳
    cnapsCodeType	String	N	联行号类别	不返回值
    bankTypeName	String	Y	银行类型名称
    provinceCode	String（2）	Y	省份代码
    cityName	String（20）	Y	城市名称
    provinceName	String（20）	Y	省份名称

# 功能列表
## 同步外部数据job
1. 设计一个job，通用分页查询，查询外部渠道的数据，然后保存在本地数据，job失败返回失败，告警重新手动补偿。
2. 外部渠道是分页查询目前是用id过滤，其他渠道可能是用pageIndex模式。
3. 查询的结果保存到本地数据库，只存在新增和更新，不删除，删除的增加标记，后续手动清理。
## 对外提供同步数据的接口
1. 基于上一次的id，分页返回本地数据。

# 产出
1. 当前目录cbs_detail_design.md

