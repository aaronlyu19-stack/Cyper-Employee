package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 业务流上下文facts对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum BizFact {

    /**
     * 业务流结束标识
     */
    END_FLAG("endFlag"),
    /**
     * 业务流异常码
     */
    ERROR_CODE("errorCode"),

    /**
     * 业务流异常信息
     */
    ERROR_MSG("errorMsg"),

    // == 撞库 ==
    /**
     * 撞库结果
     */
    ACCESS_RESULT("accessResult"),
    /**
     * 撞库失败码
     */
    ACCESS_REFUSE_CODE("accessRefuseCode"),
    /**
     * 撞库类型
     */
    ACCESS_TYPE("accessType"),
    /**
     * 只撞轻资产
     */
    ACCESS_LIGHT_ONLY("accessLightOnly"),
    /**
     * 只撞重资产
     */
    ACCESS_HEAVY_ONLY("accessHeavyOnly"),
    /**
     * 执行撞库策略
     */
    ACCESS_STRATEGY("accessStrategy"),

    // == 授信 ==
    /**
     * 授信提交结果
     */
    CREDIT_SUBMIT_RESULT("creditSubmitResult"),
    /**
     * 授信失败码
     */
    CREDIT_REFUSE_CODE("creditRefuseCode"),
    /**
     * 执行进件策略
     */
    CREDIT_STRATEGY("creditStrategy"),
    /**
     * 授信提交处理中
     */
    CREDIT_SUBMIT("creditSubmit"),
    /**
     * 授信提交标识
     */
    CREDIT_RESULT("creditResult"),
    /**
     * 授信回调结果
     */
    CREDIT_RESULT_REQUEST("creditResultRequest"),

    // == 绑卡 ==
    /**
     * 是否签约
     */
    BIND_CARD_SIGNING("bindCardSigning"),
    /**
     * 签约入参对象
     */
    CARD_SIGNING_IN_BO("cardSigningInBo"),
    /**
     * 绑卡结果
     */
    BIND_CARD_RESULT("bindCardResult"),
    /**
     * 绑卡签约结果
     */
    BIND_CARD_SIGN_RESULT("bindCardSignResult"),
    /**
     * 绑卡签约错误
     */
    BIND_CARD_SIGN_ERROR("bindCardSignError"),
    /**
     * 是否立即绑卡
     */
    BIND_CARD_IMMEDIATELY("bindCardImmediately"),
    /**
     * 渠道
     */
    CHANNEL("channel"),
    /**
     * 还款方式
     */
    REPAY_MODE("repayMode"),
    /**
     * 放款结果
     */
    LEND_RESULT_RABBIT_MQ_REQUEST("lendResultRabbitMqRequest"),
    /**
     * 借款状态
     */
    REAL_LEND_STATUS("realLendStatus"),

    /**
     * 渠道
     */
    UID("uid"),

    /**
     * 还款结果
     */
    REPAY_RESULT_RABBIT_MQ_REQUEST("repayResultRabbitMqRequest"),
    /**
     * 提交失败标识
     */
    SUBMIT_FAIL("submitFail"),

    /**
     * 需要绑卡
     */
    NEED_BIND_CARD("needBindCard"),

    /**
     * 绑卡场景
     */
    BIND_CARD_SCENE("bindCardScene"),

    /**
     * 异步处理触发
     */
    ASYN_HANDLE("asynHandle"),

    /**
     * 流程触发来源
     */
    PROCESS_HANDLE_SOURCE("processHandleSource"),

    /**
     * 业务场景
     */
    BIZ_SCENE("bizScene"),

    /**
     * 借款提交次数
     */
    LEND_SUBMIT_TIMES("lendSubmitTimes"),

    /**
     * 授信提交次数
     */
    CREDIT_APPLY_TIMES("creditApplyTimes"),

    /**
     * 订单号 billNo
     */
    ORDER_NO("billNo"),

    /**
     * 订单详情
     */
    ORDER_INFO_RESP("orderInfoResp"),

    /**
     * api订单
     */
    LEND_ORDER("lendOrder"),
    ;

    private final String code;
}
