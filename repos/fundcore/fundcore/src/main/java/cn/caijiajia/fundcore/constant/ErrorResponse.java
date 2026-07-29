package cn.caijiajia.fundcore.constant;

public class ErrorResponse {

    private ErrorResponse() {
    }

    public static final int JOB_EXECUTE_EXCEPTION_CODE = 12315;
    public static final String JOB_EXECUTE_EXCEPTION_MSG = "job执行异常";
    public static final int JOB_EXECUTE_UNDO_CODE = 12315;
    public static final String JOB_EXECUTE_UNDO_MSG = "还款计划未同步";
    public static final int OBTAIN_ERROR_CODE = 1010;
    public static final String OBTAIN_ERROR_MSG = "取数返回结果为空";

    public static final int SYSTEM_ERROR_CODE = 500;
    public static final String SYSTEM_ERROR_MSG = "系统异常";

    public static final int BANK_NOT_SUPPORTED_CODE = 1000;
    public static final String BANK_NOT_SUPPORTED_MSG = "不支持此银行";

    public static final int RATE_NOT_EXIT_CODE = 1001;
    public static final String RATE_NOT_EXIT_MSG = "利率未查到";

    public static final int BANK_MULTI_SUPPORTED_CODE = 1002;
    public static final String BANK_MULTI_SUPPORTED_MSG = "银行存在多个支持服务";

    public static final int REQ_PARAM_ERROR_CODE = 1003;
    public static final String REQ_PARAM_ERROR_MSG = "请求参数错误";

    public static final int RESPONSE_ERROR_CODE = 1005;
    public static final String RESPONSE_ERROR_MSG = "状态码异常";

    public static final int RESPONSE_BLANK_CODE = 1006;
    public static final String RESPONSE_BLANK_MSG = "%s报文内容为空";

    public static final int NOT_SUPPORTED_CODE = 1007;
    public static final String NOT_SUPPORTED_MSG = "不支持此业务处理";

    public static final int REPAY_ERROR_CODE = 1008;
    public static final String REPAY_ERROR_MSG = "试算失败";

    public static final int TRIAL_ALL_LIMIT_CODE = 1013;
    public static final String TRIAL_ALL_LIMIT_MSG = "当前资方仅支持满额借款，请调整借款金额后重试";

    public static final int NO_SUPPORT_CODE = 1009;
    public static final String NO_SUPPORT_MSG = "暂不支持";

    public static final int LEND_AMOUNT_ERROR_CODE = 1010;
    public static final String LEND_AMOUNT_ERROR_MSG = "借款金额请输入100的整数倍";

    public static final int BIND_CARD_MOBILE_ERROR_CODE = 1011;
    public static final String BIND_CARD_MOBILE_ERROR_MSG = "银行卡预留手机号有误";

    public static final int LIMIT_QUERY_ERROR_CODE = 1012;
    public static final String LIMIT_QUERY_ERROR_MSG = "同步资方额度异常";

    public static final int NOT_FOUND_STAGE_ORDER_CODE = 2004;
    public static final String NOT_FOUND_STAGE_ORDER_MSG = "找不到订单";
    public static final int ASSET_ID_NOT_SUPPORTED_CODE = 2005;
    public static final String ASSET_ID_NOT_SUPPORTED_MSG = "暂不支持的配置";
    public static final int PAY_DATE_NOT_SUPPORT_REPAY_CODE = 2006;
    public static final String PAY_DATE_NOT_SUPPORT_REPAY_MSG = "放款当天不支持还款";
    public static final int UNSUPPORT_MULIT_ORDER_REPAY_CODE = 2007;
    public static final String UNSUPPORT_MULIT_ORDER_REPAY_MSG = "不支持多笔订单同时还款";
    public static final int NOT_SUPPORT_MULTI_REPAY_STATUS_CODE = 2008;
    public static final String NOT_SUPPORT_MULTI_REPAY_STATUS_MASSAGE = "结清状态不一致";
    public static final int COMPENSATED_STAGE_NOT_REPAY_CODE = 2009;
    public static final String COMPENSATED_STAGE_NOT_REPAY_MASSAGE = "代偿分期未先还款";
    public static final int STAGE_PLAN_NOT_FOUND_CODE = 2010;
    public static final String STAGE_PLAN_NOT_FOUND_MASSAGE = "订单分期不存在";
    public static final int STAGE_PLAN_LOAN_ERROR_CODE = 2011;
    public static final String STAGE_PLAN_LOAN_ERROR_MASSAGE = "loan未入账";
    public static final int PROJECT_ALREADY_END_ERROR_CODE = 2012;
    public static final String PROJECT_ALREADY_END_ERROR_MASSAGE = "该项目已结束";

    public static final int CREDIT_NOT_FOUND_CODE = 5001;
    public static final String CREDIT_NOT_FOUND_MSG = "用户授信信息不存在";
    public static final int CREDIT_DENIED_CODE = 5002;
    public static final String CREDIT_DENIED_MSG = "授信已拒绝";

    public static final int OBTAIN_DATA_ERROR_CODE = 6001;
    public static final String OBTAIN_DATA_ERROR_MSG = "体系化取数失败";

    public static final int ESIGN_SECOND_ERR_CODE = 7001;
    public static final String ESIGN_SECOND_ERR_MSG = "esign回灌失败";
    public static final int ESIGN_PARAM_ERR_CODE = 7002;
    public static final String ESIGN_PARAM_ERR_MSG = "esign参数有误";

    public static final int CALLBACK_ERROR_CODE = 8001;
    public static final String CALLBACK_ERROR_MSG = "回调处理失败";
    public static final int CALLBACK_MISS_ERROR_CODE = 8002;
    public static final String CALLBACK_MISS_ERROR_MSG = "未找到回调原始信息";

    public static final int FTP_UPLOAD_FILE_ERR_CODE = 11100;
    public static final String FTP_UPLOAD_FILE_ERR_MSG = "从ftp服务器下载文件出错";
    public static final int FTP_DOWNLOAD_FILE_ERR_CODE = 11101;
    public static final String FTP_DOWNLOAD_FILE_ERR_MSG = "从ftp服务器下载文件出错";
    public static final int S3_DOWNLOAD_FILE_ERR_CODE = 11102;
    public static final String S3_DOWNLOAD_FILE_ERR_MSG = "从s3服务器下载文件出错";
    public static final int PARSE_FILE_ERR_CODE = 11100;
    public static final String PARSE_FILE_ERR_MSG = "解析对账文件出错!";
    public static final int RECON_ERR_CODE = 11201;
    public static final String RECON_ERR_MSG = "对账出错";
    public static final int FILE_ERR_CODE = 11202;
    public static final String FILE_ERR_MSG = "解析文件出错";
    public static final int DOWNLOAD_FILE_ERR_CODE = 11203;
    public static final String DOWNLOAD_FILE_ERR_MSG = "资方文件下载出错";

    public static final int CONTRACT_UPLOAD_ERR_CODE = 12100;
    public static final String CONTRACT_UPLOAD_ERR_MSG = "合同文件上传失败";
    public static final int CONTRACT_GEN_ERR_CODE = 12101;
    public static final String CONTRACT_GEN_ERR_MSG = "合同文件生成失败";
    public static final int FILE_GET_ERR_CODE = 12102;
    public static final String FILE_GET_ERR_MSG = "未获取到文件";

    public static final int LPR_QUERY_ERROR_CODE = 12110;
    public static final String LPR_QUERY_ERROR_MSG = "LPR信息获取失败";
    public static final int LPR_NOT_EXIST_ERROR_CODE = 12111;
    public static final String LPR_NOT_EXIST_ERROR_MSG = "LPR信息不存在";

    public static final int REPAY_DETAIL_LOG_ERROR_CODE = 12112;
    public static final String REPAY_DETAIL_LOG_ERROR_MSG = "未找到核心入账信息";

    /**
     * 订单置结果
     */
    public static final int NOT_SUPPORT_OPERATE_CODE = 14001;
    public static final String NOT_SUPPORT_OPERATE_MSG = "操作类型错误";
    public static final int NOT_SUPPORT_BANK_CODE = 14002;
    public static final String NOT_SUPPORT_BANK_MSG = "资方信息为空或暂不支持该资方";
    public static final int LOAN_APPLY_TIME_ERROR_CODE = 14003;
    public static final String LOAN_APPLY_TIME_ERROR_MSG = "借款申请时间未填全或格式错误，两个日期应小于等于一个月";
    public static final int ORDER_NO_EMPTY_CODE = 14004;
    public static final String ORDER_NO_EMPTY_MSG = "订单号不得为空";
    public static final int STATUS_ILLEGAL_CODE = 14005;
    public static final String STATUS_ILLEGAL_MSG = "置结果状态应为成功或失败";
    public static final int SOME_ORDER_PROCESSING_FAILED_CODE = 14006;
    public static final String SOME_ORDER_PROCESSING_FAILED_MSG = "部分订单置结果失败";
    public static final int ALL_ORDER_PROCESSING_FAILED_CODE = 14007;
    public static final String ALL_ORDER_PROCESSING_FAILED_MSG = "全部订单置结果失败";
    public static final int SQL_ERROR_CODE = 14008;
    public static final String SQL_ERROR_MSG = "数据库查询错误,请检查数据源是否配置正确";
    public static final int UNKNOWN_ERROR_CODE = 14010;
    public static final String UNKNOWN_ERROR_MSG = "异常错误";

    /**
     * 数据库更新
     */
    public static final int DB_INSERT_ERR_CODE = 13100;
    public static final String DB_INSERT_ERROR_MSG = "新增数据失败";
    public static final int DB_UPDATE_ERR_CODE = 13101;
    public static final String DB_UPDATE_ERROR_MSG = "更新数据失败";
    public static final int DB_DELETE_ERR_CODE = 13101;
    public static final String DB_DELETE_ERROR_MSG = "删除数据失败";

    /**
     * 提前还款校验
     */
    public static final int PART_REPAY_CODE = 20008;
    public static final String PART_REPAY_MSG = "不支持提前部分还款";

    public static final int REPAY_ADVANCE_CODE = 20005;
    public static final String REPAY_ADVANCE_MSG = "不支持提前还款";


    /**
     * 提前结清校验
     */
    public static final int SETTLE_ADVANCE_CODE = 20006;
    public static final String SETTLE_ADVANCE_MSG = "不支持提前结清";

    public static final int DUE_SETTLE_CODE = 20010;
    public static final String DUE_SETTLE_MSG = "还款日当天不支持结清";

    public static final int EARLY_SETTLE_AFTER_REPAY_ADVANCE_CODE = 20031;
    public static final String EARLY_SETTLE_AFTER_REPAY_ADVANCE_MSG = "不允许提前还当期后提前结清";

    public static final int EARLY_SETTLE_ON_LAST_PLAN_CODE = 20032;
    public static final String EARLY_SETTLE_ON_LAST_PLAN_MSG = "最后一期不允许提前结清";


    /**
     * 逾期还款校验
     */
    public static final int SETTLE_ALL_OVERDUE_STAGE_CODE = 20013;
    public static final String SETTLE_ALL_OVERDUE_STAGE_MSG = "不支持逾期多期时单期还款";

    public static final int OVER_DUE_SETTLE_CODE = 20011;
    public static final String OVER_DUE_SETTLE_MSG = "订单已逾期，不允许结清";

    public static final int SETTLE_MIX_OVER_DUE_CODE = 20013;
    public static final String SETTLE_MIX_OVER_DUE_MSG = "结清不允许包含逾期分期";

    public static final int NOT_PERIOD_MIX_CODE = 20018;
    public static final String NOT_PERIOD_MIX_MSG = "超过宽限期的分期与未超过的不能一起还";

    public static final int OVER_DUE_SINGLE_REPAY_CODE = 20033;
    public static final String OVER_DUE_SINGLE_REPAY_MSG = "不支持逾期单期还款";

    public static final int MULTI_OVER_DUE_REPAY_IN_ONE_CODE = 20034;
    public static final String MULTI_OVER_DUE_REPAY_IN_ONE_MSG = "不支持逾期多期一笔还";

    public static final int PART_OVER_DUE_REPAY_CODE = 20035;
    public static final String PART_OVER_DUE_REPAY_MSG = "逾期部分还款";

    public static final int OVER_DUE_NORMAL_REPAY_IN_ONE_CODE = 20036;
    public static final String OVER_DUE_NORMAL_REPAY_IN_ONE_MSG = "不支持逾期非逾期一笔还";



    /**
     * 正常还款校验
     */
    public static final int DUE_PART_REPAY_CODE = 20029;
    public static final String DUE_PART_REPAY_MSG = "到期日还款不允许部分还款";

    public static final int DUE_REPAY_CODE = 20030;
    public static final String DUE_REPAY_MSG = "不允许到期日还款";




    /**
     * 多期正常还款校验
     */
    public static final int REPAY_MULTIPLE_CODE = 20001;
    public static final String REPAY_MULTIPLE_MSG = "当前不支持多期还款";

    /**
     * 其他还款校验
     */

    public static final int FLEXIBLE_REPAY_MIN_AMOUNT_CODE = 20037;
    public static final String FLEXIBLE_REPAY_MIN_AMOUNT_MSG = "灵活还款-剩余本金不符合要求";

    public static final int FLEXIBLE_REPAY_REMAIN_PRINCIPAL_MIN_AMOUNT_CODE = 20038;
    public static final String FLEXIBLE_REPAY_REMAIN_PRINCIPAL_MIN_AMOUNT_MSG = "灵活还款-还款最小金额小于配置";

    public static final int REPAY_INFO_ERR_CODE = 20002;
    public static final String REPAY_INFO_ERR_MSG = "还款信息错误";

    public static final int CUT_DEDUCT_DAYS_CODE = 20003;
    public static final String CUT_DEDUCT_DAYS_MSG = "已过切扣时间，还款失败";

    public static final int RE_PAY_OVERDUE_CODE = 20004;
    public static final String RE_PAY_OVERDUE_MSG = "当前账户存在未还账单";

    public static final int REPAY_ERR_CODE = 20009;
    public static final String REPAY_ERR_MSG = "还款金额小于当前期的本息";

    public static final int OVERDUE_MARGINED_MIX_CODE = 20007;
    public static final String OVERDUE_MARGINED_MIX_MSG = "请先把宽限期内的订单分期还清";

    public static final int FUND_STATUS_IS_PAY_OFF_CODE = 20012;
    public static final String FUND_STATUS_IS_PAY_OFF_MSG = "包含对资结清分期";

    public static final int SKIP_PLAN_ERROR_CODE = 20015;
    public static final String SKIP_PLAN_ERROR_MSG = "资方不允许跳期还款";

    public static final int EXIST_UNSYNC_REPAY_ERROR_CODE = 20016;
    public static final String EXIST_UNSYNC_REPAY_ERROR_MSG = "存在未同步给资方的还款信息";

    public static final int BANK_AMOUNT_GT_REPAY_AMOUNT_ERROR_CODE = 20017;
    public static final String BANK_AMOUNT_GT_REPAY_AMOUNT_ERROR_MSG = "三方分账金额大于用户还款金额";

    public static final int ORDER_IS_REPAYING_CODE = 20019;
    public static final String ORDER_IS_REPAYING_MSG = "该订单暂时无法提交还款，系统正在自动扣款中，请确保在还呗绑定的银行卡余额充足";


    public static final int PLAN_IS_PAY_OFF = 20020;
    public static final String PLAN_IS_PAY_OFF_MSG = "该笔订单已存在结清的分期";

    public static final int REPAY_AMOUNT_LESS_FUND_TRIAL_AMOUNT_CODE = 20021;
    public static final String REPAY_AMOUNT_LESS_FUND_TRIAL_AMOUNT_MSG = "还款提交金额小于资方试算金额";

    public static final int ULTRA_ORDER_FIX_ERROR_CODE = 20022;
    public static final String ULTRA_ORDER_FIX_ERROR_MSG = "超放流程处理资方，资方返回放款状态为失败";

    public static final int REPAY_AMOUNT_GREATER_FUND_TRIAL_AMOUNT_CODE = 20023;
    public static final String REPAY_AMOUNT_GREATER_FUND_TRIAL_AMOUNT_MSG = "还款提交金额大于资方试算金额";

    public static final int CUR_DATE_NO_SUPPORT_REPAY_CODE = 20024;
    public static final String CUR_DATE_NO_SUPPORT_REPAY_ERROR_MSG = "当前时间不支持还款";

    public static final int ABLE_PUSH_CHECK_FAILED = 20025;
    public static final String ABLE_PUSH_CHECK_FAILED_MSG = "入账推送检查失败";

    public static final int REPAY_AMOUNT_EQUAL_FUND_TRIAL_AMOUNT_CODE = 200245;
    public static final String REPAY_AMOUNT_EQUAL_FUND_TRIAL_AMOUNT_MSG = "还款提交金额等于资方试算金额";

    /**
     * 输入项参数
     */
    public static final int INPUT_ITEM_INFO_NOT_FOUND_CODE = 17009;
    public static final String INPUT_ITEM_INFO_NOT_FOUND_MSG = "输入项所需参数不足";

    public static final int REPAY_PLAN_SYNC_ERROR_CODE = 13100;
    public static final String REPAY_PLAN_SYNC_ERROR_MSG = "还款计划同步失败";

    public static final int NOT_FUND_BIND_CARD_CODE = 6000;
    public static final String NOT_FUND_BIND_CARD_MSG = "未发现绑卡信息";

    public static final int REPAY_PLAN_NOT_FOUND_CODE = 13101;
    public static final String REPAY_PLAN_NOT_FOUND_MSG = "未查询到还款计划";

    public static final int S3_ERR_CODE = 3001;
    public static final String S3_ERR_MSG = "调用S3服务异常";

    public static final int ONCE_CREDIT_PROCESSING_ERR_CODE = 40001;
    public static final String ONCE_CREDIT_PROCESSING_ERR_MSG = "非笔笔授信处理中";

    public static final int UNITE_RISK_AUDIT_RESULT_NO_FOUND_CODE = 41000;
    public static final String UNITE_RISK_AUDIT_RESULT_NO_FOUND_MSG = "未查询到还款计划";

    public static final String NOT_FOUND_CONFIG_MSG = "未查找到相关配置信息";

    public static final int NOT_FOUND_CREDIT_PORTRAIT_CODE = 30010;
    public static final String NOT_FOUND_CREDIT_PORTRAIT_MSG = "找不到人行记录信息";

    public static final String UPDATE_STAGE_PLAN_FAIL = "更新还款计划失败";
    public static final String UPLOAD_FILE_CONTENT_ERROR = "上传的文件内容存在问题";

    public static final int LEND_TRIAL_FAIL_CODE = 50001;
    public static final String LEND_TRIAL_FAIL_MSG = "放款订单试算失败";

    public static final int USER_EQUIPMENT_OBTAIN_FAIL_CODE = 50002;
    public static final String USER_EQUIPMENT_OBTAIN_FAIL_MSG = "获取用户ip、设备信息、app版本等信息失败";

    public static final int NOT_FOUND_FACE_DETECT_CODE = 30012;
    public static final String NOT_FOUND_FACE_DETECT_MSG = "未查询到是否需要增验人脸照片";

    public static final int CONTRACT_NO_SYNC_FAIL_CODE = 70000;
    public static final String CONTRACT_NO_SYNC_FAIL_MSG = "签约号同步失败";

    public static final int QUERY_BIND_CARD_ERROR_CODE = 500;
    public static final String QUERY_BIND_CARD_ERROR_MSG = "查询已绑卡信息异常!";

    public static final int QUERY_CREDITAPPLYNO_ERROR_CODE = 201;
    public static final String QUERY_CREDITAPPLYNO_ERROR_MSG = "查询授信申请号失败!";

    public static final int QUERY_BIND_CARD_NULL_CODE = 202;
    public static final String QUERY_BIND_CARD_NULL_MSG = "资方返回已绑卡信息为空";

    public static final int NOT_BIND_REPAY_CARD_CODE = 6001;
    public static final String NOT_BIND_REPAY_CARD_MSG = "非银行默认还款卡，未做协议支付签约";

    public static final int REPAY_TRIAL_FAIL_CODE = 6002;
    public static final String REPAY_TRIAL_FAIL_MSG = "试算失败";

    public static final int CERT_ISSUE_STATUS_NOT_ALLOW_DELETE_CODE = 300001;
    public static final String CERT_ISSUE_STATUS_NOT_ALLOW_DELETE_MSG = "证明开具状态不允许删除";

    public static final int CERT_UPLOAD_NOT_EXIST_CODE = 300002;
    public static final String CERT_UPLOAD_NOT_EXIST_MSG = "凭证上送文件不存在";

    public static final int CERT_ISSUE_FAILED_CODE = 300003;
    public static final String CERT_ISSUE_FAILED_MSG = "凭证开具状态失败";

    public static final int CERT_UPLOAD_CHANNEL_NOT_EXIST_CODE = 300002;
    public static final String CERT_UPLOAD_CHANNEL_NOT_EXIST_MSG = "凭证上送渠道信息不存在";

    public static final int CERT_ISSUED_FAILED_CODE = 300004;
    public static final String CERT_ISSUED_FAILED_MSG = "凭证已开具，不能重复申请";

    public static final int GUARANTEE_SPLIT_AMOUNT_ERROR_CODE = 200250;
    public static final String GUARANTEE_SPLIT_AMOUNT_ERROR_MSG = "获取融担拆分金额出错";

    public static final int DEBT_CONFIG_IS_NULL_ERROR_CODE = 200251;
    public static final String DEBT_CONFIG_IS_NULL_ERROR_MSG = "债转配置信息为空";

    public static final int DEBT_TRANSFER_CHECK_ERROR_CODE = 200252;
    public static final String DEBT_TRANSFER_CHECK_ERROR_MSG = "订单已债转或已经开始债转处理";


    public static final int DEBT_TRANSFER_QUERY_BALANCE_ERROR_CODE = 200253;
    public static final String DEBT_TRANSFER_QUERY_BALANCE_ERROR_MSG = "债转余额查询为空";

    public static final int DEBT_TRANSFER_CONFIRM_FILE_IS_EMPTY_CODE = 200254;

    public static final String DEBT_TRANSFER_CONFIRM_FILE_IS_EMPTY_MSG = "债转确认文件为空";

    public static final int WORK_ORDER_CREATE_FAILED_CODE = 50003;
    public static final String WORK_ORDER_CREATE_FAILED_MSG = "创建工单失败";

    public static final int ADJUST_WHILE_LENDING_FAILED_CODE = 50004;
    public static final String ADJUST_WHILE_LENDING_FAILED_MSG = "借款前调额失败";

    public static final int REPAY_APPLY_ERROR_CODE = 50005;
    public static final String REPAY_APPLY_ERROR_MSG = "还款申请失败，请稍后重试";

}
