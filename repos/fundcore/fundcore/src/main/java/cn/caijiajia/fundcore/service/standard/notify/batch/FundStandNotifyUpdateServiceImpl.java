package cn.caijiajia.fundcore.service.standard.notify.batch;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayPlanChangeContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.CreditChangeService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.ZyxfbankRepayLogService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.ZyxfbankOrderQueryService;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
@SupportBank(value = BankEnum.ZYXJBANK)
public class FundStandNotifyUpdateServiceImpl implements FundStandNotifyUpdateService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;
    @Autowired
    private ZyxfbankOrderQueryService zyxfbankOrderQueryService;
    @Autowired
    private ZyxfbankRepayLogService zyxfbankRepayLogService;
    @Autowired
    private CreditChangeService creditChangeService;

    @Override
    public boolean handleStagePlanAndPayPlan(NotifyResultBo notifyResult, StageOrder stageOrder) {
        boolean dealFlag = true;
        try {
            //还款计划
            sysUpdateStagePlan(stageOrder);
            log.info("二清更新还款计划开始stageOrder:{}", notifyResult.getLoanNo());
            // 二清
            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_PLAN_CHANGE).handle(ClearingRepayPlanChangeContext.builder()
                    .bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId())
                    .uid(stageOrder.getUid())
                    .orderNo(stageOrder.getStageOrderNo())
                    .build());
            //调用资方额度接口，刷新额度并发送消息
            creditChangeService.syncCreditLimitByRepay(stageOrder.getUid(),stageOrder.getFund(), stageOrder.getAssetId());
        } catch (Exception e) {
            dealFlag = false;
            log.warn("还款计划更新失败，{},{}", e.getMessage(), JSONObject.toJSONString(stageOrder.getStageOrderNo()));
        }
        return dealFlag;
    }

    //更新还款计划
    private void sysUpdateStagePlan(StageOrder stageOrder) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
        RepayPlanStoreResult stagePlansResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);
        if (stagePlansResult != null
                && StatusEnum.SUCCESS == stagePlansResult.getStatus()
                && CollectionUtils.isNotEmpty(stagePlansResult.getPlans())) {
            List<Integer> zyxfPlanNos = Lists.transform(stagePlansResult.getPlans(), RepayPlanStoreResult.RepayPlan::getStageNo);
            boolean isSettle = zyxfbankRepayLogService.checkFundIsSettle(stagePlansResult.getPlans());
            stagePlans.forEach(stagePlan -> {
                        if (zyxfPlanNos.contains(stagePlan.getStageNo())) {
                            zyxfbankRepayLogService.sysStagePlan(stageOrder, stagePlansResult.getPlans(), stagePlan, isSettle);
                        } else {
                            //缩期处理
                            zyxfbankRepayLogService.sysStagePlan(stageOrder, stagePlan, isSettle);
                        }
                    }
            );
        }
    }
}
