package cn.caijiajia.repayengine.common.msg;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author houjun
 * @date 2018/12/8 07:29
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class RepayApplyResultMsg extends BaseRepayEngineMsg {

    /**
     * 锁单序列号
     */
    private String lockSerial;

    /**
     * 成功扣款金额
     */
    private Integer successAmount;

    /**
     * 失败扣款金额
     */
    private Integer failureAmount;

    /**
     * 状态
     */
    private RepayStatus status;

    /**
     * 是否被拆分扣款
     */
    private Boolean repayApplySplit;

    /**
     * 还款处理完成时间
     */
    private Date finishedTime;

    /**
     * 订单列表
     */
    private List<String> stageOrderNoList;

    /**
     * 订单分期列表
     */
    private List<String> stagePlanNoList;

    /**
     * 扣款失败标准codelist，扣款单扣款失败时有值。
     */
    private List<String> standardCodeList;
    /**
     * 扣款失败标准话术，一笔扣款单对应一条话术，扣款失败时有值。
     */
    private List<String> standardMessageList;

    /**
     * 支付工具支付详情
     */
    private List<PayResultItem> payResultItemList;
    /**
     * 还款入账明细
     */
    private List<PlanRepayDetail> repayDetailList;

    /** 还款入账后客户账详情，以本次还款后的订单为维度 */
    private List<PlanRepayEnhanceDetail> repayEnhanceDetailList;

    /**
     * 消息
     */
    private String message;
    /**
     * 本次还款减免金额
     */
    private Integer reduceAmount;
    /**
     * 本次还款返现金额
     */
    private Integer rebackAmount;
    /**
     * 本次还款返现渠道
     * DEBIT_CARD 银行卡
     * DEBIT  溢缴款
     */
    private String rebackChannel;

    /**
     * 本次还款返现银行卡号（如有）
     */
    private String rebackCardNo;

    /**
     * 渠道
     */
    private String repayChannel;

    /**
     * 场景码
     */
    private String sceneCode;

    /**
     * 扩展信息，该字段不可随意传值，必须和repayengine进行业务约定
     */
    private Map<String, String> extInfoMap;
}
