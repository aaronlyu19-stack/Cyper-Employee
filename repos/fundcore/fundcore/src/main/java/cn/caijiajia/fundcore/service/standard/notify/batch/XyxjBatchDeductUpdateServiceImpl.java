package cn.caijiajia.fundcore.service.standard.notify.batch;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.CreditChangeService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author liuchenglong
 * @date 2022/05/26/19:54
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XYXJ)
public class XyxjBatchDeductUpdateServiceImpl implements FundStandNotifyUpdateService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CreditChangeService creditChangeService;
    @Autowired
    private CreditLimitService creditLimitService;
    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;
    @Autowired
    private StageOrderService stageOrderService;


    @Override
    public boolean handleStagePlanAndPayPlan(NotifyResultBo notifyResult, StageOrder stageOrder) {
        boolean dealFlag = true;
        try {
            // 更新还款计划
            updateStagePlan(notifyResult, stageOrder);
            log.info("二清更新还款计划开始stageOrder:{}", notifyResult.getLoanNo());
            // 二清
            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS)
                    .handle(ClearingRepaySuccessContext.builder()
                            .repayTransBo(RepayTransBo.builder()
                                    .bank(stageOrder.getFund())
                                    .assetId(stageOrder.getAssetId())
                                    .orderNo(stageOrder.getStageOrderNo())
                                    .bizSerial(notifyResult.getTransLogBizSerial())
                                    .stageNoList(notifyResult.getPlanNos())
                                    .repayReq(RepayReq.builder().bizSerial(notifyResult.getTransLogBizSerial()).build())
                                    .build()).build())
            ;
            // 还款成功后 通过事件刷新可用额度
            creditLimitService.updateCreditLimitByEventListener(stageOrder.getFund(), stageOrder.getUid(), "handleFundSuccess", stageOrder.getAssetId());
            // 调用资方额度接口，刷新额度并发送消息
            creditChangeService.syncCreditLimitByRepay(stageOrder.getUid(), stageOrder.getFund(), stageOrder.getAssetId());
        } catch (Exception e) {
            dealFlag = false;
            log.warn("{}还款计划更新失败，{},{}", notifyResult.getBank(), e.getMessage(), JSONObject.toJSONString(stageOrder.getStageOrderNo()));
        }
        return dealFlag;
    }

    private void updateStagePlan(NotifyResultBo notifyResult, StageOrder stageOrder) {
        List<RepayResult.RepayStagePlan> repayStagePlanList = notifyResult.getRepayStagePlanList();
        Date repayDate = notifyResult.getRepayTime() != null ? notifyResult.getRepayTime() : new Date();
        repayStagePlanList.forEach(stagePlan -> {
            StagePlanExample example = new StagePlanExample();
            example.createCriteria().andStageOrderNoEqualTo(stageOrder.getStageOrderNo()).andStageNoEqualTo(stagePlan.getStageNo())
                    .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name());
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setFundRepaidTime(repayDate);
            updateStagePlan.setActualAmount(stagePlan.getStageRepayAmount());

            stagePlanService.updateStagePlanSelective(updateStagePlan, example);
        });
        // 订单对资结清
        stageOrderService.updateLendingOrderFundStatusToPayOff(stageOrder.getStageOrderNo(), repayDate);
    }
}
