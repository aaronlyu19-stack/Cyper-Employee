package cn.caijiajia.fundcore.constant.yuecai;

/**
 * 业务常量
 *
 * @Author wangjingyuan
 * @Date 2019-04-18 16:10
 * @Version 1.0
 **/
public abstract class BizFlowConstant {

    /**
     * 还款方式代码
     */
    public static final String REPAY_TYPE_CODE = "SYS008";

    /**
     * 还款间隔
     */
    public static final String REPAY_FREQ = "1M";

    /**
     * 期限类型
     */
    public static final String APPLY_TERM_TYPE = "M";

    /**
     * 日期格式
     */
    public static final String DAY_FORMAT = "yyyy-MM-dd";

    /**
     * 资金用途-信用卡余额代偿
     */
    public static final String LOAN_USE = "BP";

    /**
     * 合同性质，默认使用1-普通投融资
     */
    public static final String CONTRACT_TYPE = "1";

    /**
     * 贷款分类，默认使用7-其他贷款
     */
    public static final String LOAN_TYPE = "7";

    /**
     * 征信贷款种类，如果是12期及以内的，就选19；超过12期，选29
     */
    public static final String ZXLOAN_KIND = "19";

    /**
     * 贷款产品类型，默认F0219-其它消费贷款
     */
    public static final String LOAN_PRODUCT_KIND = "F0219";

    /**
     * 五级分类，默认1-正常
     */
    public static final String ASSET_CLASS = "1";

    /**
     * 输入项-授信申请状态名称
     */
    public static final String FACT_CREDIT_APPLY_STATUS = "creditApplyStatus";

    /**
     * 输入项-授信检查状态名称
     */
    public static final String FACT_CREDIT_CHECK_STATUS = "creditCheckStatus";

    /**
     * 输入项-放款结果名称
     */
    public static final String FACT_LEND_STATUS = "lendStatus";

    /**
     * 输入项-放款结果更新名称
     */
    public static final String FACT_LEND_UPDATE_STATUS = "lendUpdateStatus";

    /**
     * 输入项-还款计划同步名称
     */
    public static final String FACT_STAGE_PLAN_UPDATE_STATUS = "stagePlanUpdateStatus";

    /**
     * 输入项-合同生成状态
     */
    public static final String FACT_CONTRACT_GEN_STATUS = "contractGenStatus";

    /**
     * 输入项-合同待上传
     */
    public static final String FACT_CONTRACT_TO_UPLOAD = "contractUploadTodo";

    /**
     * 输入项-还款名称
     */
    public static final String FACT_CREDIT_REPAY_STATUS = "creditRepayStatus";

    /**
     * 输入项-还款查询状态名称
     */
    public static final String FACT_CREDIT_CHECK_REPAY_STATUS = "creditCheckRepayStatus";

    /**
     * 输入项-默认卡状态名称
     */
    public static final String FACT_CREDIT_REPAY_CARD_STATUS = "creditRepayCardStatus";


    /**
     * 行业明细，默认o7910-家庭服务(小类)
     */
    public static final String INDUSTRY_DETAIL = "o7910";

    /**
     * 投入分类，默认406-实体其他
     */
    public static final String INVEST_TYPE = "406";

    /**
     * 还款来源，默认9-其他
     * 1|经营性现金流
     * 2|房地产项目销售收入
     * 3|信托资产转让或出售变现
     * 4|土地出让收入
     * 5|专项费用返还
     * 6|专项税收返还
     * 7|BOT或类似收入
     * 8|财政兜底
     * 9|其他
     */
    public static final String REPAY_SOURCE = "9";

    /**
     * 提前终止
     * 1|允许
     * 2|不允许
     * 3|附条件允许
     */
    public static final String ALLOW_TERMINATE = "1";

    /**
     * 抵质押提醒  默认1
     * 1|信用贷款
     * 2|放款前抵质押
     * 3|放款后抵质押
     * 4|担保提醒
     */
    public static final String COLLATERAL_WARN = "1";

    /**
     * 担保方式 默认D
     * A|质押贷款
     * B|抵押贷款
     * B01|房地产抵押贷款
     * B99|其他抵押贷款
     * C|保证贷款
     * C01|联保贷款
     * C99|其他保证贷款
     * D|信用/免担保贷款
     * E|组合担保
     * Z|其他
     */
    public static final String AGUARANEE_TYPE = "D";

    /**
     * 投向行业 默认9
     * 1|基础产业
     * 2|房地产
     * 3|证券
     * 4|金融机构
     * 5|工商企业
     * 9|其他
     */
    public static final String INVEST_INDUSTRY = "9";

    /**
     * 利息计算方式 默认1
     * 1	按年(A/360)
     * 2	按年(A/365)
     * 3	按月(30/360)
     * 4	按日(A/A)
     * 5	按年(A/366)
     */
    public static final String INTEREST_TYPE = "1";

    /**
     * 业务种类细分 默认81
     * 11|个人住房贷款
     * 12|个人商用房(包括商住两用)贷款
     * 13|个人住房公积金贷款
     * 21|个人汽车消费贷款
     * 31|个人助学贷款
     * 41|个人经营性贷款
     * 51|农户贷款
     * 71|准贷记卡
     * 81|贷记卡
     * 91|个人消费贷款
     * 99|其他
     */
    public static final String BUSINESSDE_TAIL = "81";

    /**
     * 还款方式选项 默认02
     * 01-	随借随还
     * 02-	分期
     */
    public static final String REPAY_MODE = "02";

    /**
     * 还款方式 默认SYS008
     * SYS008 等本等息
     * SYS002 等额本息
     */
    public static final String REPAY_TYPE = "SYS008";

    /**
     * 居住情况 默认9
     * 1-自置；
     * 2-按揭；
     * 3-亲属楼宇；
     * 4-集体宿舍；
     * 5-租房；
     * 6-共有住宅；
     * 7-其他；
     * 9-未知。
     */
    public static final String LIVE_STATUS = "9";

    /**
     * 身份类型 默认值20
     * 20身份证
     * 22 护照
     * 23军官证
     * 24士兵证
     * 25港澳居民来往内地通行证
     * 26台湾居民来往大陆通行证
     */
    public static final String CERT_TYPE = "20";

    /**
     * 直接授信5w-还呗最大授信额度
     */
    public static final String APPLY_AMT = "50000";

    /**
     * 角色 默认值 1
     * 1|借款人
     * 2|交易对手
     * 3|抵质押人、担保人（贷款类）
     * 4|抵质押人/担保人
     * 5|委托人
     * 6|托管人
     * 7|付费对象
     * 8|债务人
     */
    public static final String RIVAL_ROLES = "1";

    /**
     * 职业 默认8
     * 1|政府部门
     * 2|教科文
     * 3|金融
     * 4|商贸
     * 5|房地产
     * 6|制造业
     * 7|自由职业
     * 8|其他
     */
    public static final String JOB_TYPE = "8";

    /**
     * 职务 默认9
     * 1|高级领导
     * 2|中级领导
     * 3|一般员工
     * 4|其他
     * 9|未知
     */
    public static final String JOB = "9";

    /**
     * 职称 默认9
     * 0|无
     * 1|高级
     * 2|中级
     * 3|初级
     * 9|未知
     */
    public static final String TITLES = "9";

    /**
     * 最高学历 未知-99
     */
    public static final String HIGHEST_EDU = "99";


    /**
     * 账户类型默认01
     * 01个人账户，02对公账户
     */
    public static final String ACCOUNT_TYPE = "01";

    /**
     * 每期还款类型 默认1
     * <p>
     * 1 放款日对日
     * 2 固定日
     */
    public static final String DUE_DAY_OPT = "1";

    /**
     * 当前额度状态 默认00
     * 00-	可用
     * 01-	冻结
     */
    public static final String LIMIT_STATUS = "00";

    /**
     * 还款类型
     * 1-本方收款
     * 3-合作方代收（入本方账号）
     * 5-合作方代收（入对方账号）
     */
    public static final String REPAY_WAY = "1";

    /**
     * 还款类型
     * 1-本方收款
     * 3-合作方代收（入本方账号）
     * 5-合作方代收（入对方账号）
     */
    public static final String REPAY_OFFLINE = "3";

    /**
     * 城市银行代码
     */
    public static final String BANK_CITY_CODE = "440100";
}
