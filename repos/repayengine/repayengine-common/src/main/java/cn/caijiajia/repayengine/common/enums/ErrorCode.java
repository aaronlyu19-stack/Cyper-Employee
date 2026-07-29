package cn.caijiajia.repayengine.common.enums;

/**
 * @author houjun
 * @date 2018/5/16 19:44
 */
public enum ErrorCode {
    /**
     * 通用错误码
     */
    ERROR(1000, "错误信息:%s"), COMMON_SERVER_ERROR(1001, "系统忙不过来啦，稍等一下"), COMMON_CLIENT_ERROR(1005, "您的操作有误，重新试试吧"),
    REQUEST_ERROR(1002, "输入信息有误，重新试试吧"), COMMON_BIZ_ERROR(1003, ""), SESSION_TIMEOUT_ERROR(1006, "发呆的时间太长，请先登录哦"),
    COMMON_SYSTEM_INVOKER_ERROR(1007, "系统交互发送异常:%s"), COMMON_MESSAGE_PRODUCER_ERROR(1003, "消息%s发送出错，请及时处理"),
    COMMON_MESSAGE_CONSUMER_ERROR(1004, "消息%s消费出错，请及时处理"), COMMON_TASK_SUBMIT_ERROR(1005, "系统忙不过来啦，排队中....."),
    COMMON_BIZFLOW_NOT_FOUND(1006, "没有找到与请求匹配的的业务处理流"), INNER_ERROR(2001, "内部错误"),

    COMMON_RPC_RESPONSE_ERROR(1010, "接口响应不符合设计，请检查"),


    REPAY_APPLY_DEDUCT_BILL_REPEAT(10001, "支付工具号(payInstrumentNo)重复，无需再次提交"),//此错误码表示数据回灌时（支付工具号作为deductBIllNo）支付工具号重复。调用方有依赖，禁止随意更改及使用。
    /**
     * 业务错误码
     */

    KUAIYU_MAGIC_QUERY_ERROR(3000, "快鱼分期获取魔方数据失败,订单号: %s"),

    KUAIYU_SERVICE_FEE_NOT_SETTLED(3001, "快鱼服务费未结清,订单号: %s"),

    REPAY_APPLY_NOT_DEDUCT_BILL(3002, "还款申请无对应的扣款单"),

    HEAVY_ASSET_ADJUSTMENT(3010, "重资产调额异常,repayApplyNo:%s,%s"),

    REPAY_TRIAL_BILL_REQ_NOT_NULL(4000, "还款试算分期制入参不能为空"),

    REPAY_TRIAL_BILL_PLAN_NOT_FOUND(4001, "未查询到订单信息"),

    REPAY_TRIAL_ERROR(4002, "还款试算出现错误 %s"),

    REPAY_TRIAL_BILL_ORDER_NOT_FOUND(4003, "未查询到有效的订单信息"),

    REPAY_TRIAL_COUPON_INFO_ERROR(4004, "优惠券信息有误"),

    DEBIT_CARD_NOT_FOUND(5001, "未找到可用的借记卡"),

    REPAY_AMOUNT_FAILURE(5002, "还款金额有误 %s"),

    REPAY_METHOD_NOT_FOUND(5003, "未找到还款支付方式 %s"),

    REPAY_DATABASE_CONFUSION(5004, "数据库出错，请重新提交"),

    THREE_PARTY_SPLIT_ACCOUNTS_AMOUNT_ERROR(7000, "三方分账金额返回错误: %s"),

    DEDUCT_BILL_BANK_ERROR(7001, "扣款单有多个资方: %s"),

    REPAYMENT_BILL_NOT_NULL_ERROR(7002, "还款单不能为空: %s"),

    THREE_PARTY_SPLIT_ACCOUNTS_NOT_CARD_ERROR(7003, "三方分账必须使用银行卡付款: %s"),

    REPAY_APPLY_REDUNDANCY(5005, "还款申请重复提交"),

    REPAY_STAGE_PLAN_NOT_FOUND(5006, "未找到指定的分期订单：%s"),

    REPAY_DATA_TABLE_NOT_FOUND(5007, "还款提交失败，还款申请记录未生成：%s"),

    REPAY_DATA_TABLE_UPDATE_ERROR(5008, "数据表更新失败：%s"),

    REPAY_SPLIT_AMOUNT_NOT_EQUAL(5009, "扣款单金额拆分出错：%s"),

    REPAY_PAY_TOOL_ERROR(5010, "支付工具错误：%s"),

    REPAY_MULTIPLE_ORDER_UNSUPPORTED(5011, "暂不支持多笔订单还款"),

    REPAY_STAGE_PLAN_STATUS_ERROR(5012, "订单状态有误，如有分期计划在还款中状态，请稍后再试。"),

    REPAY_STAGE_PLAN_COUNT_ERROR(5013, "分期订单数量有误,uid=%s"),

    REPAY_APPLY_SUBMIT_AMOUNT_ERROR(5014, "还款请求金额检查未通过：repayAmount=%s actualAmount=%s"),

    REPAY_APPLY_SUBMIT_AMOUNT_CAN_NOT_BE_LESS_THAN_ZERO_(5015, "还款金额不正确：item=%s actualAmount=%s"),

    REPAY_WARRANTY_FEE_BILL_PAY_UNSUPPORTED(5016, "包含担保费的订单未找到有效的支付方式, bizSerial = %s"),

    REPAY_PAY_TOOL_AMOUNT_ERROR(5017, "支付金额与订单应还款金额存在错误，请确认"),

    REPAY_BILL_CREATOR_NOT_FOUND(5018, "未找到指定的订单创建器：%s"),

    REPAY_PERFORMER_NOT_FOUND(5019, "未找到指定的还款处理操作类"),

    REPAY_PAYMENT_CHANNEL_INTERCEPT(5020, "还款接口设计有误：%s"),

    REPAY_DEDUCT_BILL_STATUS_ERROR(5021, "扣款单状态有误"),

    REPAY_BANKGATEWAY_REPAY_ERROR(5022, "bankgateway还款状态错误"),

    REPAY_DEDUCT_BILL_SERIAL_REPEAT(5023, "DeductBill流水号重复"),

    REPAY_TRANS_STAGE_ORDER_TO_LOAN_ERROR(5024, "入账时透传分期订单信息出错"),

    REPAY_SUBMIT_ERROR_ABORT(5025, "还款申请出现异常，请检查后重试:%s"),

    TIME_FORMAT_PARSE_ERROR(5026, "时间字符串解析失败"),

    REPAY_EARLY_SETTLE_AMOUNT_NOT_ENOUGH(5027, "提前结清还款金额错误，s%"),

    COUPON_CAN_NOT_BE_USED(5029, "优惠券不存在或处于不可用状态,请检查%s"),

    OVER_ACCOUNT_CAN_NOT_BE_USED(5030, "溢缴款账户不可用，不存在或处于不可用状态"),

    OVER_ACCOUNT_CAN_NOT_BE_USED_WITH_ARGUMENTS(5030, "溢缴款账户不可用，不存在或处于不可用状态,uid=%s,accountNo=%s"),

    REPAY_AMOUNT_CAN_NOT_BE_LESS_THAN_ZERO(5031, "还款金额必须大于0"),

    REPAY_APPLY_SUBMIT_TYPE_ERROR(5032, "还款类型[repayType/repayCatalog]不正确"),

    REPAY_PAY_TYPE_COUPON_ONLY_NOT_SUPPORT(5035, "非常抱歉，暂不支持仅用优惠券还款，请您取消勾选优惠券后重试"),

    LIGHT_ASSET_STAGE_ORDER_NOT_NULL(5036, "轻资产订单信息为空"),

    LIGHT_ASSET_CONFIG_NOT_NULL(5037, "轻重资产配置信息不能为空"),

    ILLEGAL_VERSION_UPDATE(4006, "实体%s 版本号与预期不符"),

    REPAY_TRIAL_ERROR_ABORT(6000, "还款试算出现错误，s%，请稍后重试"),

    ERROR_STAGE_PLAN_DISCONTINUOUS_CODE(6001, "还款分期不连续"),

    CONFIG_NOT_NULL_ERROR(8000, "配置信息不能为空"),

    DEDUCT_TERMINATED_FOR_MILLIS_INTERVAL(8001, "超过%s秒没有从渠道方获取扣款结果，系统自动结束扣款"),

    LOAN_STAGE_PLAN_ADJUST_FAILED(8002, "调整失败，请联系客服处理:%s"),

    COUPON_WRITE_OFF_ERROR(5031, "优惠券核销失败:%s,%s"),

    STAGE_CAN_NOT_BE_UNLOCKED_DUE_TO_UNFINISHED_REPAY_STATUS(5032, "还款申请状态有误，暂不能释放锁定,localSerial= %s"),

    STAGE_CAN_NOT_BE_UNLOCKED_DUE_TO_UNKNOWN_EXCEPTION(5033, "订单解锁异常:%s,localSerial= %s"),

    REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT(5040, "还款金额和试算金额不一致，还款金额= %s，试算金额= %s"),

    REPAY_TRIAL_RESULT_NOT_NULL(5041, "docking试算错误,%s"),

    REPAY_AND_TRIAL_AMOUNT_NOT_EQUAL(5042, "还款和试算金额不一致，试算金额为 %s，还款金额为 %s"),

    REPAY_SUBMIT_ERROR(5043, "%s"),

    DEDUCT_BILL_SQL_NO_NOT_NULL(5044, "扣款单扣款顺序不能为空，repayApplyNo = %s"),

    SPLIT_DEDCUT_BILL_NOT_BYAMOUNT(5050, "拆分扣款单，目前只支持分期制"),

    REPAYMENT_BILL_NOT_NULL(5051, "拆分扣款单时，还款单不能为空，repayApllyNo = %s"),

    DOCKING_DEDUCT_ONLY_SUPPORT_DEBIT_CARD(5052, "docking 扣款只支持银行卡"),

    REPAYCAHNNEL_NOT_NULL(5053, "支付渠道不能为空，assetID = %s"),

    REPAY_TRIAL_PERFORMER_NOT_FOUND(5054, "未找到指定的还款试算处理操作类，订单号 = %s"),

    REPAY_FUND_CONF_ACCOUNTING_PROCESS_MUL_REFUND_CONFIG_ERROR(5055, "资金配置中心退款配置有误"),

    REPAY_LOAN_INCOME_EXCEPTION(5056, "还款入账异常，请检查核心入账反馈"),

    DEDUCT_BILL_SEQUENCES_EXCEPTION(5057, "当前扣款单扣款顺序异常:deductBillNo=%s"),

    SHARE_AMOUNT_TRIAL_ERROR(5058, "三方分账金额返回错误: %s"),

    PAY_OFF_STAGE_ORDER_NOT_FOUND_BY_REPAY(5058, "当前还款行为没有产生PAY_OFF订单"),

    PAY_OFF_STAGE_ORDER_NOT_FOUND_FOR_REFUND(5059, "核心没有找到满足条件的PAY_OFF订单进行退款"),

    STAGE_ORDER_NOT_PAYED_BY_CURRENT_REPAY(5060, "该订单不属于当前还款行为"),

    STAGE_ORDER_CAN_NOT_REFUND_REPEATED(5061, "该订单已存在退款记录，不允许重复退款"),

    STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY(5061, "系统没有找到合适的订单"),

    STAGE_ORDER_DETAILS_CAN_NOT_BE_EMPTY(5062, "没有从资方获取到还款订单的相关信息[assetId]，请检查"),

    NO_TRANSACTION_FOUND_IN_ACCOUNT_BALANCE(5063, "accountbalance 没有找到该笔交易记录"),

    DATABASE_SELECT_MULTI_RECORD_ERROR(5064, "在数据表中找到了多条记录，业务设计有误"),

    ENUM_CAST_EXCEPTION(5065, "枚举类型转换出现错误"),

    DADI_ASSET_REPAY_TRIAL_ORDER_COUNT_ERROR(5066, "借款订单必须均为大地保险方式试算的订单"),

    REPAYMENT_BILL_AMOUNT_ERROR(5067, "还款单金额为0，请确认入参各分期金额是否正确"),

    MULTI_SHARE_ERROR(5068, "多方分账业务逻辑有误，请检查设计是否合理"),

    BILLS_NOT_EXIST_OR_NOT_SUPPORT(5069, "账期不存在或不支持跨账期还款：%s"),

    BG_RESP_BUSINESS_NOT_FOUND(5070, "BG返回的业务类型为空，需排查业务逻辑是否合理"),

    REPAY_TRIAL_PLAN_NOT_FOUND(5071, "还款试算后未找到指定的还款订单分期"),

    DARK_PERIOD_BLOCK(5072, "当前正处于还款黑暗期，请稍后再次提交还款"),

    ACCOUNT_SETTLEMENT_CALL_ERROR(5073, "结算系统调用出现异常"),

    REPAY_AMOUNT_ERROR(5074, "还款金额有误，还款提交无法继续处理"),

    LOAN_INCOME_TRIAL_RESP_DEAL_ERROR(5075, "客户账入账试算响应处理发生异常，请尽快处理"),

    REPAY_SUBMIT_MULTI_BIZ_TYPE_WITH_ENJOY_PAY_ERROR(5076, "分期制订单和账期制订单不可以同时提交还款"),

    REPAY_BILL_AMOUNT_ERROR(5077, "还款各类单据金额计算有误，请排查"),

    INCOME_NOTIFY_REQUEST_ERROR(5078, "bg-incomeNotifyList接口调用发生异常"),

    DEDUCT_BILL_FAILED_ERROR(5079, "此类型的扣款单必须扣款成功，当前未成功请检查业务是否正确"),

    REPAY_FUND_CONF_ACCOUNTING_ERROR(5074, "资金配置中心配置有误"),

    REPAY_YIDUN_CONF_ERROR(5075, "扣款渠道策略配置出参有误:%s"),

    FOCUS_LOAN_CORE_REQUEST_ERROR(5080, "focusloancore接口调用发生异常"),

    BIZ_CODE_FETCH_ERROR(5081, "无法获取到满足条件的bizCode"),

    COMPENSATE_HANDLER_NOT_FOUND(5082, "无法找到指定的CompensateHandler"),

    RPC_RESPONSE_ERROR(5083, "远程接口调用发生异常:%s"),

    TRIAL_BILL_NOT_FOUND(5084, "未能找到指定的试算单:%s"),

    REPAYMENT_BILL_NO_ILLEGAL(5085, "还款单号格式不合法，请检查:%s"),

    TEMP_GRAY_LIMIT_FOCUS_LOAN_CORE(5086, "灰度期间暂不支持小贷+担保的订单与其他资产包订单打包还款"),

    BATCH_REPAY_LIMITED_BY_ASSET_DURING_GRAY(5087, "您存在不允许批量还款(试算)的订单，请重新选择订单后提交"),

    DEDUCT_STRATEGY_RESULT_DEAL_ERROR(5088, "扣款决策结果处理出错，请排查是否正确"),

    DOWNGRADING_DECISION_RESULT_NOT_FOUND(5089, "决策引擎降级，未能获取到默认决策结果"),

    WECHAT_PAY_TOOL_NOT_FOUND(5090, "未获取到三方支付工具参数"),

    WECHAT_PAY_PARAMS_ERROR(5091, "三方支付获取支付参数返回数据异常"),

    REPAY_COMPONENT_ERROR(5092, "还款分期不匹配或分期成分金额错误"),

    PARAMS_SIZE_LIMIT_ERROR(5092, "请求入参%s大小超过限制,最大值：%s"),

    TIME_OUT_ERROR(5093, "查询超时"),

    UNFINISHED_REPAY_OR_DEDUCT_STATUS(5094, "还款申请状态或扣款单状态不为终态"),

    REPAY_SUBMIT_MULTI_BIZ_ASSET_TYPE(5095, "多种资产类型（轻/重资产）的订单不允许同时发起还款"),

    LOAN_PAY_OFF_STAGE_PLAN_NOT_FOUND_FOR_REBATE(5094, "核心没有找到满足条件的PAY_OFF分期进行优惠券提现"),

    PAY_OFF_STAGE_ORDER_PLAN_NOT_FOUND_FOR_REBATE(5095, "当前还款行为没有产生PAY_OFF的分期"),

    STAGE_PLAN_CAN_NOT_REBATE_REPEATED(5096, "该分期已存在退款记录，不允许重复退款"),

    STAGE_PLAN_NOT_FOUND_FOR_REBATE_BILL(5097, "没有找到满足条件的分期进行优惠返现"),

    REPAY_ORDER_NO_NEED_REBATE(5098, "当前还款结清分期不存在满足优惠返现单"),

    REPAY_ORDER_REBATE_BILLS_IS_NULL_NO_NEED_REBATE(5099, "当前还款订单 rebateBills 为空，无需返现"),

    REPAY_LIGHT_ASSET_NOTIFY_LIMITS_ERROR(5060, "轻资产同步通知额度恢复异常,uid:%s,bank:%s"),

    REPAY_LIGHT_ASSET_ORDER_ERROR(5061, "多订单数据异常,请尝试进行单订单还款。%s"),

    REPAY_SUBMIT_ORDER_NUM_OVER_LIMIT_ERROR(5062, "订单数量超过限制,请尝试减少订单数量进行还款"),

    REPAY_QUERY_LOANCORE_INCOME_DETAIL_ERROR(5063, "获取核心入账明细异常，repayApplyNo:%s"),

    REPAY_DEDUCT_BILL_SPLIT_ERROR(5064, "当前支付方式不允许拆分多个扣款单"),

    DEDUCT_SUCCESS_AMOUNT_ERROR(5065, "渠道返回扣款成功金额异常:扣款单金额:%s,返回扣款成功金额:%s"),

    LLHK_ORDER_PACK_REPAY_ERROR(5066, "灵活还款订单请选择单订单进行还款"),

    QUERY_INCOME_NOTIFY_DETAIL_ERROR(5066, "bg-incomeNotifyDetail接口调用发生异常,%s"),

    INCOME_BILL_SEQ_ERROR(5067, "入账单获取顺序号错误,未知还款场景:%s"),

    INCOME_BILL_STATUS_ERROR(5068, "入账单异常,请排查"),

    RECHARGE_TYPE_STATUS_ERROR(5069, "同场景下回灌类型错误,请排查:%s"),

    INCOME_BILL_SIZE_ERROR(5069, "资方扣存在多场景入账单,请排查:%s"),

    REPAY_MANAGE_PARAM_ERROR(5070, "uid和bizSerial不能同时为空"),

    REPAY_APPLY_NOT_FOUND(5071, "未找到还款申请记录"),

    LIGHT_ASSET_SYNC_STATUS_ERROR(5072, "轻资产同步还款状态校验失败: %s"),

    REPAY_APPLY_SUBMIT_FAILED(5073, "还款申请提交失败"),

    REFUND_AMOUNT_MISMATCH(5074, "退款金额不一致"),

    REFUND_TRIAL_FAILED(5075, "退款试算失败"),

    REFUND_INCOME_FAILED(5076, "退款记账失败"),

    REFUND_AMOUNT_ERROR(5077, "退款金额异常"),

    ;


    private int code;
    private String msg;

    ErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
