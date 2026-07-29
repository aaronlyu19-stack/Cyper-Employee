package cn.caijiajia.lendengine.service.trial.resolver;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.constant.RepayPlanWay;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.util.Args;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 18:04
 * @Description:
 */
@Data
public class TrialInput {
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;
    private BizTypeCode bizType;
    private LendTypeCode lendType;
    private String lendCardId;
    private String repayCardId;
    private String assetBank;
    private String assetProductId;
    private Integer lendAmount;
    private Integer stage;
    private Integer rewardAmount;
    private String couponId;
    private String bizTypeTag;
    private String trailReason;
    /**
     * 试算方式 EQUAL_PRINCIPAL_AND_FEE("等额本息"),EQUAL_PRINCIPAL_AND_EQUAL_FEE("等本等息")
     */
    private String calculationMethod;
    /**
     * 年化利率
     */
    private BigDecimal feeRate;

    /**
     * 还享花交易分期需传入
     */
    @Deprecated
    private String product;

    private String productCd;

    private String lendSource;
    private RepayPlanWay repayPlanWay;

    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String bizSerial;

    /**
     * 周期间隔数
     */
    private Integer cycleInterval;

    /**
     * 周期间隔类型，Y: '年', M: '月', D: '日'，cycleInterval 传值时生效，不传默认是:D
     */
    private String cycleType;

    /**
     * 用户使用端是否支持权益流程
     */
    private Boolean supportEquity;

    /**
     * 是否支持使用权益
     */
    private Boolean canUseEquity;

    /**
     * 是否已使用权益
     */
    private Boolean hasUsedEquity;

    /**
     * 24试算灰度
     */
    private boolean twentyFourTrialGray;

    public void validate() {
        Args.notNull(uid, "uid");
        Args.notNull(bizType, "bizType");
        Args.notNull(lendAmount, "lendAmount");
        Args.notNull(stage, "stage");
        if (LendTypeCode.isLightPreLoan(lendType)) {
            Args.notNull(repayPlanWay, "repayPlanWay");
        }
    }

}
