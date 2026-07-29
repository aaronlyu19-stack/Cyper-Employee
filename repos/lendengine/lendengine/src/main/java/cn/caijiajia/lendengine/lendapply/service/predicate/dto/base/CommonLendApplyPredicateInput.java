package cn.caijiajia.lendengine.lendapply.service.predicate.dto.base;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * @author liMingLiang
 */
@Getter
@Setter
public class CommonLendApplyPredicateInput {

    /**
     * uid
     */
    private String uid;

    /**
     * 业务流水号，借款全流程固定唯一流水号，借款流程中无变更
     */
    private String bizSerial;

    /**
     * 借款金额
     */
    private Integer lendAmount;

    /**
     * 分期
     */
    private Integer stage;

    /**
     * 借款来源
     */
   private String lendSource;

    /**
     * bizType
     */
    private BizTypeCode bizType;

    /**
     * 账户类型
     */
    private String accountType;

    /**
     * 放款方，后续业务流程中谨慎使用该字段
     */
    private String bank;

    /**
     * 资产包，后续业务流程中谨慎使用该字段
     */
    private String assetId;

    /**
     * 借款卡 Id
     */
    private String lendCardId;

    /**
     * 还款卡 Id
     */
    private String repayCardId;

    /**
     * 借款申请提交时间
     */
    private Date applyTime;

    /**
     * 借款订单号
     */
    private String stageOrderNo;

    /**
     * 真实年化利率
     */
    private String actualAnnualFeeRate;

    /**
     * 年化利率(定价)
     */
    private String annualFeeRate;

    /**
     * productCd
     */
    private String productCd;

    /**
     * bizTypeTag
     */
    private String bizTypeTag;

    /**
     * lendType
     */
    private LendTypeCode lendType;


    /**
     * 重选资方次数
     */
    private Integer reSelectBankCount;

    /**
     * 是否使用权益
     */
    private boolean hasUsedEquity;

    /**
     * 权益类型
     */
    private String equityProductClass;
}
