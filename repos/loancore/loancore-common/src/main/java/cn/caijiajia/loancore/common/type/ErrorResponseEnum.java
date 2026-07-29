package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * <pre>
 * 错误码
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Getter
@RequiredArgsConstructor
@AllArgsConstructor
public enum ErrorResponseEnum {

    /**
     * 通用
     */
    SUCCESS(0, "SUCCESS", HttpStatus.OK),
    SYS_ERR(100000, "系统异常", HttpStatus.INTERNAL_SERVER_ERROR),
    PARAM_CHECK_FAIL_NULL(100001, "参数校验失败", HttpStatus.BAD_REQUEST),
    PROCESSOR_CHECK_FAIL_NULL(100002, "执行器获取失败", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCOUNTING_CONFIG_NULL(100003, "账务配置不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    PRODUCT_CONFIG_NULL(100004, "产品配置不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    REPOSITORY_NULL(100005, "存储层实现不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    LOAN_NOT_EXIST(100006, "订单不存在", HttpStatus.BAD_REQUEST),
    DISTRIBUTED_LOCK_TIMEOUT(100007, "获取分布式锁超时", HttpStatus.INTERNAL_SERVER_ERROR),
    DATA_MODIFY_ERROR(100008, "数据更新异常", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 借款
     */
    LEND_CONFIG_NULL(200001, "借款配置不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    GUARANTEE_MUST_SUPPORT(200002, "担保费配置必须支持", HttpStatus.INTERNAL_SERVER_ERROR),
    CALCULATE_REPAY_DATE_ERROR(200003, "还款日计算失败", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_TRIAL_TERM_NULL(200004, "试算还款计划不存在", HttpStatus.BAD_REQUEST),
    LEND_TRIAL_ERROR(200005, "借款试算异常", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_PRINCIPAL_OVER_LIMIT(200006, "借款本金超限制", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_RATE_OVER_LIMIT(200007, "借款利率超限制", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_YEAR_OVER_LIMIT(200008, "借款年限超限制", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_TERM_OVER_LIMIT(200009, "借款期数超限制", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_ORDER_HAS_EXIST(200010, "借款订单已存在", HttpStatus.BAD_REQUEST),
    LEND_LOAN_NULL(200011, "借款订单不能为空,%s", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_TERM_NULL(200012, "借款分期不能为空,%s", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_LEDGER_NULL(200014, "借款台账不能为空,%s", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_ACCOUNTING_CODE_NULL(200015, "借款账务码不能为空,%s", HttpStatus.INTERNAL_SERVER_ERROR),


    LEND_JOINT_LOAN_CONFIG_ERROR(210001, "联合贷配置异常", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_JOINT_LOAN_DATA_ERROR(210002, "联合贷数据异常", HttpStatus.INTERNAL_SERVER_ERROR),
    LEND_JOINT_LOAN_SUB_INFO_ERROR(210003, "联合贷子借据请求信息异常", HttpStatus.BAD_REQUEST),

    /**
     * 账务码
     */
    ACCOUNTING_CODE_NULL(300001, "账务码不存在：%s", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCOUNTING_CODE_CONFIG_NULL(300002, "账务码配置不存在：%s", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCOUNTING_CODE_AMT_EXCEPTION(300003, "账务码金额异常：%s", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCOUNTING_CODE_REVERSE_EXCEPTION(300004, "账务码金额异常且对应反向码不存在：%s", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 信贷账户
     */
    ACCOUNT_MAPPING_NOT_EXIST(400001, "信贷账户映射不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCOUNT_SUFFIX_CONFIG_NOT_EXIST(400002, "信贷账户生成后缀配置不存在", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCOUNT_STMT_DAY_CONFIG_ERROR(400003, "账单制规则配置错误，%s", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCOUNT_NOT_EXIST(400004, "信贷账户不存在:%s", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCOUNT_CUSTOMER_NOT_EXIST(400005, "信贷客户统计不存在:%s", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 订单
     */
    LOAN_CHECK_ERROR(500001, "订单校验错误", HttpStatus.INTERNAL_SERVER_ERROR),
    LOAN_TERM_CHECK_ERROR(500002, "分期校验错误", HttpStatus.INTERNAL_SERVER_ERROR),
    Loan_TERM_COUNT_CHECK_ERROR(500003, "分期数校验错误,%s", HttpStatus.INTERNAL_SERVER_ERROR),
    Loan_TERM_DUE_DATE_CHECK_ERROR(500004, "分期应还款日校验错误,%s", HttpStatus.INTERNAL_SERVER_ERROR),
    LOAN_IS_JOURNEY(500005, "订单在途,不支持交易, %s", HttpStatus.BAD_REQUEST),


    /**
     * 还款
     */
    REPAY_AMT_ERROR(600001, "还款金额不足", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_LOAN_ERROR(600002, "还款订单非法", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_SCENE_UN_SUPPORT(600003, "不支持的还款场景", HttpStatus.BAD_REQUEST),
    REPAY_APPLY_ORDER_NULL(600004, "还款申请交易流水不能为空, %s", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_APPLY_TERM_NULL(600005, "还款申请分期不能为空, %s", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_APPLY_LOAN_NULL(600006, "还款申请订单不能为空, %s", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_APPLY_NULL(600007, "还款申请不能为空, %s", HttpStatus.INTERNAL_SERVER_ERROR),
    COMPENSATE_CHECK_NULL(600008, "回购信息校验错误, %s", HttpStatus.INTERNAL_SERVER_ERROR),


    REPAY_LOCK_DATA_ERROR(600100, "还款锁单记录异常，还款流水号 %s", HttpStatus.BAD_REQUEST),
    REPAY_INCOME_REPEAT(600101, "重复入账，%s", HttpStatus.BAD_REQUEST),
    REPAY_TERM_NOT_LOCK(600102, "还款分期未锁定", HttpStatus.INTERNAL_SERVER_ERROR),
    REPAY_INCOME_INCOME_ERROR(600103, "还款入账处理数据缺失，%s", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 日切
     */
    CUT_DAY_ORDER_NULL(700001, "日切订单不能为空", HttpStatus.INTERNAL_SERVER_ERROR),
    CUT_DAY_TERM_NULL(700002, "日切分期不能为空,订单号:%s", HttpStatus.INTERNAL_SERVER_ERROR),
    CUT_DAY_LEDGER_SEQ_NULL(700003, "日切订单序列号不能为空,订单号:%s", HttpStatus.INTERNAL_SERVER_ERROR),
    CUT_DAY_TERM_LOG_NULL(700004, "日切分期Log不能为空,订单号:%s", HttpStatus.INTERNAL_SERVER_ERROR),
    CUT_DAY_LOAN_CODE_NULL(700005, "日切交易码不能为空,订单号:%s", HttpStatus.INTERNAL_SERVER_ERROR),
    CUT_DAY_SYSTEM_STATUS_ERROR(700006, "获取系统时间异常", HttpStatus.INTERNAL_SERVER_ERROR),


    PEN_CONFIG_UN_SUPPORT(80001, "不支持的罚息配置", HttpStatus.INTERNAL_SERVER_ERROR),
    /**
     * 打标
     */
    TAG_INCOME_ERROR(800002, "打标入账处理数据缺失，%s", HttpStatus.INTERNAL_SERVER_ERROR),

    /**
     * 文件入账
     */
    FILE_TOTAL_COUNT_ERROR(90001, "文件总数不一致", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_DETAIL_SAVE_ERROR(90002, "%s文件明细保存失败", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_DATA_NOT_EXIST(90003, "%s文件数据缺失", HttpStatus.INTERNAL_SERVER_ERROR),


    ;

    private final int code;

    private final String msg;

    private final HttpStatus httpStatus;

    private ErrorResponseEnum supperError;
}
