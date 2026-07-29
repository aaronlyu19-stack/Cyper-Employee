package cn.caijiajia.channelcoreapi.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务流决策上下文facts
 *
 * @author 黄士民
 * @date 2025/1/6 16:46
 */
@Getter
@AllArgsConstructor
public enum BizFactConstant {

    // ===========================撞库流程常量=====================================
    /**
     * 流程结束标识
     */
    END_FLAG("endFlag"),
    /**
     * 执行撞库策略
     */
    ACCESS_STRATEGY("accessStrategy"),
    
    // ===========================授信流程常量=====================================
    /**
     * 融担进件准入状态
     */
    RD_CREDIT_APPLY_ACCESS_STATUS("rdCredityAccessStatus"),
    
    /**
     * 身份证OCR识别状态
     */
    RD_CREDIT_APPLY_OCR_STATUS("rdCredityOcrStatus"),
    
    // ==========================借款流程常量=====================================
    /**
     * 融担借款准入状态
     */
    RD_LEND_APPLY_ACCESS_STATUS("rdLendApplyAccessStatus"),


    // ===========================绑卡流程常量=====================================
    /**
     * 是否为绑卡确认流程
     */
    BIND_CARD_CONFIRM("bindCardConfirm"),

    /**
     * 绑卡确认入参对象
     */
    BIND_CARD_CONFIRM_IN_BO("bindCardConfirmInBo"),

    /**
     * 绑卡确认状态
     */
    BIND_CARD_CONFIRM_STATUS("bindCardConfirmStatus"),

    /**
     * 是否需要二次绑卡
     */
    NEED_RE_BIND_CARD("needReBindCard"),

    /**
     * 借款结果通知消息对象
     */
    LEND_NOTIFY_MESSAGE("lendNotifyMessage"),
    /**
     * 授信审核同步结果
     */
    SYNC_CREDIT_RESULT("syncCreditResult"),
    /**
     * 放款结果同步
     */
    SYNC_LEND_RESULT("syncLendResult"),
    /**
     * 绑卡场景
     */
    BIND_CARD_SCENE("bindCardScene"),
    /**
     * 渠道
     */
    CHANNEL("channel"),
    ;


    private final String code;

}
