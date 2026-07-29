package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy;

import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductEntranceEnum;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoySubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoyTrailReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyTrailResp;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.Builder.Default;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * bizflow流程参数对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyManualDeductContext {

    /**
     * 还享花-试算请求req
     */
    private EnjoyTrailReq trailReq;

    /**
     * 还享花-试算返回
     */
    @Default
    private List<EnjoyTrailBO> enjoyTrailRespList = new ArrayList<>();

    /**
     * 还享花-试算返回结果对象(最终显示到前端展示)
     */
    private EnjoyTrailResp trailResp;

    /**
     * 还享花-提交扣款请求req
     */
    private EnjoySubmitReq submitReq;

    private String uid;

    /**
     * 订单列表
     */
    private List<String> orderNoList;

    /**
     * 账单,数组格式：["202105","202106"]
     */
    private List<String> stmtNoList;

    /**
     * 获取（用户、系统、业务）还呗默认还款卡
     */
    private Map<String, DefaultDebitCardResp> orderDefaultCardMap;

    /**
     * 订单支持的卡列表（还享花）
     */
    private Map<String, List<CardBo>> orderSupportCardMap;

    /**
     * RE返回结果对象
     */
    private RepayApplySubmitResp repayApplySubmitResp;

    /**
     * 页面一次发起唯一标示号
     */
    private String deductNo;

    /**
     * RE流水号
     */
    private String deductExecNo;

    /**
     * RE还款申请结果查询返回对象
     */
    private RepayApplyResultResp repayApplyResultResp;

    /**
     * 场景码
     */
    private String sceneCode;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 是否部分还款
     */
    private Boolean partRepay;

    /**
     * true-已更新扣款结果
     */
    private Boolean hasDeductUpdate;

    /**
     * 发起方
     */
    private String entrance;

    /**
     * 交易类型
     */
    private TradeTypeEnum tradeType;

    /**
     * 扣款标识 A-结清查询，O-逾期查询
     */
    private String deductTag;


    /**
     * 试算订单分期信息
     */
    private List<TrailOrderInfo> requestOrderInfoList;

    /**
     * 业务流水号
     */
    private String bizserial;

    // 提交RE参数
    @Default
    private RepayApplySubmitReq repayApplySubmitReq = new RepayApplySubmitReq();

    /**
     * 扣款类型
     */
    private String deductQueryType;

    /**
     * 订单分期信息
     */
    private List<LoanInfoNewItemFeign> orderNoInfoTnqBill;

    /**
     * 当前状态
     */
    @Default
    private ManualDeductResultEnum currentManualDeductResultEnum = ManualDeductResultEnum.PREPARE_FAILURE;
}
