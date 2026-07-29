package cn.caijiajia.payment.common.constant;

public abstract class BPMConstant {

    public static final String MERCHANT_CONFIG_PROCESS_KEY = "merchant_bpm_process";
    public static final String MERCHANT_ADD_SUMMARY = "新增加商户号配置";
    public static final String MERCHANT_ADD_DESCRIPTION = "新增加商户号配置";
    public static final String MERCHANT_ADD_ISSUE = "%s%s发起的[商户号配置新增]流程";
    public static final String ADD_OPERATION_TYPE = "新增";

    public static final String ADD_OPERATION_TYPE_CODE = "ADD";
    public static final String UPDATE_OPERATION_TYPE = "修改";
    public static final String UPDATE_OPERATION_TYPE_CODE = "UPDATE";
    public static final String MERCHANT_UPDATE_SUMMARY = "更新商户号配置";
    public static final String MERCHANT_UPDATE_DESCRIPTION = "更新商户号配置";
    public static final String MERCHANT_UPDATE_ISSUE = "%s%s发起的[商户号配置更新]流程";
    public static final String MERCHANT_ADD_BIZ_DIMENSION = "merchantConfigAdd";
    public static final String MERCHANT_UPDATE_BIZ_DIMENSION = "merchantConfigUpdate";


    public static final String BIZCODE_CONFIG_PROCESS_KEY = "bizCode_bpm_process";
    public static final String BIZCODE_ADD_BIZ_DIMENSION = "bizCodeConfigAdd";
    public static final String BIZCODE_ADD_SUMMARY = "新增支付策略码配置";
    public static final String BIZCODE_ADD_DESCRIPTION = "新增支付策略码配置";
    public static final String BIZCODE_ADD_ISSUE = "%s%s发起的[新增支付策略码配置]流程";

    public static final String BIZCODE_UPDATE_BIZ_DIMENSION = "bizCodeConfigUpdate";

    public static final String BIZCODE_UPDATE_SUMMARY = "更新支付策略码配置";
    public static final String BIZCODE_UPDATE_DESCRIPTION = "更新支付策略码配置";
    public static final String BIZCODE_UPDATE_ISSUE = "%s%s发起的[更新支付策略码配置]流程";

    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_PROCESS_KEY = "payment_trans_info_import_rule_process";
    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_ADD_DIMENSION = "transInfoImportRuleConfigAdd";

    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_DIMENSION = "transInfoImportRuleConfigUpdate";
    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_ADD_SUMMARY = "新增非标准交易明细导入规则配置";
    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_ADD_DESCRIPTION = "新增非标准交易明细导入规则配置";
    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_ADD_ISSUE = "%s%s发起的[新增非标准交易明细导入规则配置]流程";
    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_ISSUE = "%s%s发起的[更新非标准交易明细导入规则配置]流程";
    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_DESCRIPTION = "修改非标准交易明细导入规则配置";
    public static final String TRANS_INFO_IMPORT_RULE_CONFIG_UPDATE_SUMMARY = "新增非标准交易明细导入规则配置";

    public static final String EXPIRE_TIME = "9999-12-31";
    public static final String EXPIRE_TIME_TRANSLATE = "永久有效";

    public static final String ENCRYPT_STR = "****密文****";

    /**
     * 财务打款审批流，流程参数key{@link ApprovalProcessKeyEnum#ORACLE_MERCH_PAY}------------begin----------
     */
    // 审批主体
    public static final String SPZT_DATA_MAP_KEY_ORACLE_MERCH_PAY = "SPZT";
    // 每刻编号
    public static final String MKBH_DATA_MAP_KEY_ORACLE_MERCH_PAY = "MKBH";
    // 实际申请人
    public static final String MKBH_DATA_MAP_KEY_ORACLE_SJSQR = "SJSQR";
    // 实际申请部门
    public static final String MKBH_DATA_MAP_KEY_ORACLE_SJSQBM = "SJSQBM";
    // 付款账户
    public static final String MKBH_DATA_MAP_KEY_ORACLE_FKZH = "FKZH";
    // 触发原因
    public static final String MKBH_DATA_MAP_KEY_ORACLE_CFYY = "CFYY";
    // 收款账户名称
    public static final String SKZHMC_BO_EU_OS_DFMXB_KEY_ORACLE_MERCH_PAY = "SKZHMC";
    // 收款账号
    public static final String SKZH_BO_EU_OS_DFMXB_KEY_ORACLE_MERCH_PAY = "SKZH";
    // 付款金额
    public static final String FKJE_BO_EU_OS_DFMXB_KEY_ORACLE_MERCH_PAY = "FKJE";
    // 备注
    public static final String BZ_BO_EU_OS_DFMXB_KEY_ORACLE_MERCH_PAY = "BZ";
    /**
     * 财务打款审批流，流程参数key{@link ApprovalProcessKeyEnum#ORACLE_MERCH_PAY}------------end------------
     */

    /**
     * 审批流子表数据
     */
    public static final String ZDATA_PROCESS_INSTANCE_DATA_STRUCTURE = "zdata";

    /**
     * 审批流数据
     */
    public static final String DATAMAP_PROCESS_INSTANCE_DATA_STRUCTURE = "dataMap";

    /**
     * 审批流子表数据
     */
    public static final String ZDATA_BO_EU_OS_DFMXB_PROCESS_INSTANCE_DATA_STRUCTURE = "BO_EU_OS_DFMXB";


    /**
     * 开户申请流程，苏商对接添加
     */
    public static final String OPEN_ACCOUNT_FIRST_ISSUE = "首次开户";
    public static final String OPEN_ACCOUNT_SECOND_ISSUE = "二次开户";
    public static final String ACCOUNT_ENABLE = "账户启用";
    public static final String ACCOUNT_DISABLE = "账户停用";
    public static final String ACCOUNT_MODIFY = "账户修改";
    //表单类型
    public static final String ORDER_TYPE = "orderType";
    //开户类型
    public static final String OPEN_ACCOUNT_TYPE = "openAccountType";
    //账户名称
    public static final String ACCOUNT_NAME = "accountName";
    //账户渠道号
    public static final String ACCOUNT_NO = "accountNo";
    //账户类型
    public static final String ACCOUNT_TYPE = "accountType";
    //企业主体
    public static final String CORP_ENTITY = "corpEntity";
    //备注
    public static final String REMARK = "remark";


    //修改字段名称
    public static final String ACCOUNT_NAME_CN = "账户名称";
    public static final String CORPORATE_ACCOUNT_NAME_CN = "绑定对公账户名称";
    public static final String CORPORATE_ACCOUNT_CARD_NO_CN = "绑定对公账户号";
    public static final String BANK_NAME_CN = "开户行名";
    public static final String BANK_BRANCH_CODE_CN = "开户行号";


    public static final String CHILDREN = "children";
    public static final String UPDATE_INFO = "updateInfo";
    public static final String OLD_VALUE = "oldValue";
    public static final String NEW_VALUE = "newValue";
    public static final String COLUMN_NAME = "columnName";
    public static final String HIGH_LIGHT = "highLight";




}
