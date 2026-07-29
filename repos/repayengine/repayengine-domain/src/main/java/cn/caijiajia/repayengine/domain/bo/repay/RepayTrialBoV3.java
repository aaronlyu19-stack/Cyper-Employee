package cn.caijiajia.repayengine.domain.bo.repay;

import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.StageOrderTrialResult;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @desc: V3 版本还款试算处理对象
 * @date: 2020-12-15 15:19:37
 * @author: lizhenjie
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayTrialBoV3 {
    /**
     * 用户UID
     */
    private String uid;
    /**
     * 请求方流⽔号，需保证唯一
     */
    private String bizSerial;
    /**
     * 还款申请号，可空
     */
    private String repayApplyNo;
    /**
     * 用户选择使用的优惠券Key
     */
    private String repayCouponKey;
    /**
     * 还款申请日
     */
    private LocalDateTime repayDate;
    /**
     * 还款金额:上游传入或者按照分期剩余应还款金额累加得出的还款金额
     */
    private Integer repayReqAmount;
    /**
     * 本次试算涉及的订单剩余总金额
     */
    private Integer totalLeftAmount;
    /**
     * 本次试算总后的总应还款金额，计算结果不大于用户请求的 repayReqAmount
     */
    private Integer repayRespAmount;
    /**
     * 本次试算总后的总优惠返现金额
     */
    private Integer rebateRespAmount;
    /**
     * 本次试算总后的总结清返现金额
     */
    private Integer refundRespAmount;
    /**
     * 还款类型
     */
    private RepayCategory repayCategory;
    /**
     * 还款类型
     */
    private RepayWay repayWay;
    /**
     * 试算场景
     * TRIAL
     * INCOME
     */
    private String trialScene;
    /**
     * 还款试算规则-透传使用
     */
    private JSONObject repayTrialConfig;
    /**
     * 账期制-账期号
     */
    @Deprecated
    private String billNo;
    /**
     * 扩展信息
     */
    private Map<String, String> extraMap;
    /**
     * 账期制-账期号列表
     */
    private List<String> billNoList;
    /**
     * 本次试算涉及的订单号列表
     */
    List<String> stageOrderNoList;
    /**
     * 本次试算涉及的分期号列表
     */
    List<String> stagePlanNoList;
    /**
     * 本次试算涉及的业务类型列表
     */
    List<BusinessTypeEnum> businessTypeList;
    /**
     * 本次试算涉及的分期状态
     */
    List<StageOrderStatus> stageOrderStatusList;
    /**
     * 订单信息
     */
    private List<StageOrderWrapper> stageOrderWrapperList;

    /**
     * 扣款单列表(本次试算需要入账的扣款单列表)
     */
    private List<DeductBill> deductBillList;

    /**
     * 溢缴款信息列表
     */
    private AccountWrapper accountWrapper;

    /**
     * 优惠券信息列表(不使用优惠券时需要抽象出一种 NONE 类型的券)
     */
    private List<CouponWrapper> couponWrapperList;

    /**
     * 订单/分期维度的试算结果
     */
    private List<OrderRepayTrial> orderRepayTrialList;

    /**
     * 订单/分期维度的试算结果-支付方式
     */
    private List<StageOrderTrialResult> stageOrderTrialResultList;

    /**
     * 算费还款试算完整报文，用于入账透传
     */
    private List<RepaymentDetailByDeduct> repayDetailByDeductList;

    /**
     * 本次还款交易各成分金额，仅用于中原消金
     * 1、批扣、线下还款回灌数据，还款试算、入账试算都传此值。
     * 2、主动还款、人工扣款只在入账试算时传此值。
     */
    private List<StagePlanRepayComponent> stagePlanRepayComponentList;


    /**
     * 场景码,暂只用于埋点日志
     */
    private String sceneCode;

    /**
     * 还款试算子类型,针对灵活还款订单添加该参数，理论上只有灵活还款订单该值有效
     * 只在单独试算场景时，该参数可能有值
     */
    private String trialSubType;

}
