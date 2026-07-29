package cn.caijiajia.accountingoperation.common.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 人工扣款结果消息
 *
 * @author GengZhuozhuo
 * @date 2019-05-07
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ManualDeductionResultMsg {

    /**
     * 业务类型中文名称
     */
    private String bizType_CN;
    private String product;

    /**
     * 业务类型
     */
    private String bizType;


    private String orderNo;

    /**
     * 扣款方式
     */
    private String deductType;

    /**
     * 还款金额
     */
    private Integer repayAmount;

    /**
     * 银行名称
     */
    private String bankName;

    private String orderBank;

    /**
     * 触达消息
     */
    private String trigger;

    /**
     * 卡号后四位
     */
    private String cardShortNo;

    private String uid;

    /**
     * 可用额度
     */
    private Integer availableLimit;

    /**
     * 总期数
     */
    private Integer totalStages;

    /**
     * 已还清期数
     */
    private String payOffStageCount;

    /**
     * 剩余金额
     */
    private Integer leftAmount;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 失败原因
     */
    private String failCause;
    /**
     *
     */
    private String apiChannel;
    /**
     *
     */
    private String channel;
}
