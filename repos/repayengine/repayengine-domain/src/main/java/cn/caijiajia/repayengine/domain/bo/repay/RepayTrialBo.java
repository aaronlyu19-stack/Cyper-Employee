package cn.caijiajia.repayengine.domain.bo.repay;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @desc: TODO
 * @date: 2019-08-21 11:07
 * @author: lizhenjie
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayTrialBo {

    /**
     * 用户UID
     */
    private String uid;

    /**
     * 请求方流⽔号，需保证唯一
     */
    private String bizSerial;

    /**
     * 已选择的优惠券的Id
     */
    private String selectedCouponId;

    /**
     * 已指定的溢缴款金额
     */
    private Integer selectedOverPayAmount;

    /**
     * 优惠券列表
     */
    private List<CouponWrapper> couponList;

    /**
     * 待还总金额
     */
    private Integer totalAmount;

    /**
     * 本次还款金额
     */
    private Integer repayAmount;

    /**
     * 待还总本金
     */
    private Integer totalPrincipal;

    /**
     * 待还总手续费
     */
    private Integer totalFee;

    /**
     * 待还总担保费
     */
    private Integer totalWarrantyFee;

    /**
     * 待还总滞纳金
     */
    private Integer totalLateFee;

    /**
     * 待还总罚息
     */
    private Integer totalInterest;

    /**
     * 待还提前结清手续费
     */
    private Integer earlySettleFee;

    /**
     * 用户溢缴款余额
     */
    private Integer overPayAmount;

    /**
     * 用户溢缴款账户
     */
    private String overPayAccount;

    /**
     * 还款类型 账单制分期制
     */
    private RepayCategory repayCategory;
    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * 分期信息
     */
    private List<StageOrderWrapper> stageOrderWrapperList;

    /**
     * 资方分期维度还款计划
     */
    private List<StagePlanRepayComponent> bgStagePlanRepayInfoList;

    /**
     * 当前订单信息
     */
    private StageOrderWrapper currentStageOrderWrapper;

    /**
     * 当前还款单
     */
    private BaseRepaymentBill currentRepaymentBill;

    /**
     * 是否采用还款试算v3策略
     */
    private Boolean repayTrialV3StrategyUsedFlag;


    /**
     * fc试算v3后转换为re的数据结构
     */
    private Object repayTrialV3Result;

    /**
     * 还款申请日
     */
    private LocalDateTime repayDate;

    /**
     * 场景码,暂只用于埋点日志
     */
    private String sceneCode;

}
