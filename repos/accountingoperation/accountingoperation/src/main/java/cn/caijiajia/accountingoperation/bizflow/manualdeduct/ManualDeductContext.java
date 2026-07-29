package cn.caijiajia.accountingoperation.bizflow.manualdeduct;

import cn.caijiajia.accountingoperation.bo.manualdeduct.DefaultCardBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.SplitFactBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductEntranceEnum;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionSubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionTrailReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionTrailResp;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import lombok.*;
import lombok.Builder.Default;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2021-08-02 15:09
 **/

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManualDeductContext {

    private ManualDeductionTrailReq trailReq;

    private ManualDeductionTrailResp trailResp;

    /**
     * 页面提交的请求参数
     */
    private ManualDeductionSubmitReq submitReq;

    private String uid;
    // 试算日期
    private Date trailDate;

    private List<String> orderNoList;

    private List<OrdersInfo> ordersInfoList;
    //分期号--分期信息map
    private Map<String, OrdersInfo.PlanInfo> planInfoMap;
    //订单号 -- 订单信息 map
    private Map<String, OrdersInfo> ordersInfoMap;

    //试算后逾期或者到期分期
    private List<TrailOrderInfo> overDueOrderInfoList;
    //试算后未到期分期
    private List<TrailOrderInfo> unDueOrderInfoList;

   //订单支持默认卡
    private Map<String, DefaultCardBo> orderDefaultCardMap;
    //订单支持的卡列表
    private Map<String, List<CardBo>> orderSupportCardMap;


    //实际提交到RE的订单分期
    private List<TrailOrderInfo> acutalOrderInfoList;
    // 试算结果
    private List<TrailPlanInfoBo> trailPlanInfoBos;
    // 提交RE参数
    @Default
    private RepayApplySubmitReq repayApplySubmitReq = new RepayApplySubmitReq();
    // RE返回结果
    private RepayApplySubmitResp repayApplySubmitResp;
    //页面一次发起唯一标示号
    private String deductNo;
    // 扣款流水号，传给RE的标识
    private String deductExecNo;
    // 批次号, 贷后提交的批处理数据才有批次号，页面提交的不会有
    private String batchNo;
    /**
     * 批次号的主键id, 用于区分当前处理的哪条数据
     */
    private Long batchId;

    private RepayApplyResultResp repayApplyResultResp;

    private String sceneCode;

    Boolean partRepay;

    // 是否继续结清扣款
    private String continueDeduct = "N";

    private List<TrailOrderInfo> requestOrderInfoList;

    /**
     * 扣款卡号是否可以为空
     */
    private Boolean cardNumberBeEmpty;

    private boolean isHasDeductUpdate= true;

    private List<String> tcjrSubmitList;

    private String firstVisit = "Y";

    private boolean grayMutipleOrderDeduct = false;

    /**
     * 是否结清分期，在拆单时结清部分分期调用repayfront会用到
     */
    private Boolean isSettlePlan = false;

    /**
     * 发起方
     */
    @Default
    private String entrance = ManualDeductEntranceEnum.O.name();

    private String bizserial;

    /**
     * 当前状态
     */
    @Default
    private ManualDeductResultEnum currentManualDeductResultEnum = ManualDeductResultEnum.PREPARE_FAILURE;

    /**
     * 外部拆单信息
     */
    private SplitFactBo splitFactBo;

    /**
     * 当前拆单信息
     */
    private SplitFactBo currentSplitFactBo;

    /**
     * 操作人
     * 用于人工扣款操作的人员标识
     */
    private String operator;

}
