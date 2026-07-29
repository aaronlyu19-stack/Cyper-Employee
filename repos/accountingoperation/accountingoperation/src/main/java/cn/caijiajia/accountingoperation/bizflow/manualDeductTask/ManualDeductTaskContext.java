package cn.caijiajia.accountingoperation.bizflow.manualDeductTask;

import cn.caijiajia.accountingoperation.bo.manualdeduct.DeductDetailBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskDetailBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskRequestBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.SplitFactBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.BillTrialItem;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.OrderTrialItem;
import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfo;
import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfoOutResult;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductRequestTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionAresSubmitResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionAresTrailResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionSubmitResp;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/7 13:59
 */

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManualDeductTaskContext {

    private ManualDeductTaskRequestBo manualDeductTaskRequestBo;

    private ManualDeductTaskBo manualDeductTaskBo;

    private ManualDeductTaskStatus manualDeductTaskStatus;

    /**
     * uid
     */
    private String uid;

    /**
     * 请求流水号
     */
    private String requestSerial;

    /**
     * 扣款号
     */
    private String deductNo;

    /**
     * 请求类型
     */
    private ManualDeductRequestTypeEnum requestType;

    /**
     * 订单试算信息
     */
    private List<OrderTrialItem> orderTrialItems;

    /**
     * 账单试算信息
     */
    private BillTrialItem billTrialItem;

    /**
     * 一键扣款提交响应
     */
    private ManualDeductionAresSubmitResp manualDeductionAresSubmitResp;

    /**
     * 卡列表信息
     */
    private List<CardInfo> cardInfos;

    /**
     * 扣款组列表
     */
    private List<CardInfoOutResult.ManualDeductGroup> manualDeductList;

    /**
     * 当前扣款组
     */
    private CardInfoOutResult.ManualDeductGroup currentDeductGroup;

    /**
     * 当前扣款组详情
     */
    private ManualDeductTaskDetailBo currentManualDeductTaskDetailBo;

    /**
     * 当前交易类型
     */
    private TradeTypeEnum currentTradeType;

    /**
     * 当前提交的扣款单号
     */
    private String currentSubmitDeductNo;

    /**
     * 扣款提交结果
     */
    private ManualDeductionSubmitResp manualDeductionSubmitResp;

    /**
     * 当前任务详情状态
     */
    private ManualDeductTaskStatus currentTaskDetailStatus;

    /**
     * 已经返回给调用方
     */
    @Builder.Default
    private Boolean hasReturned = Boolean.FALSE;

    /**
     * 开始时间
     */
    private long startTime;

    /**
     * 策略开始时间
     */
    private long callStrategyStartTime;

    /**
     * 试算结果
     */
    private ManualDeductionAresTrailResp manualDeductionAresTrailResp;

    /**
     * 分批扣款明细
     */
    private List<DeductDetailBo> splitDeductDetails;

    /**
     * 扣款类型
     */
    private DeductTagEnum currentDeductTag;

    /**
     * 当前扣款明细
     */
    private DeductDetailBo currentDeductDetailBo;

    /**
     * 分批扣款信息
     */
    private Map<String, SplitFactBo> splitFactBoMap;
}
