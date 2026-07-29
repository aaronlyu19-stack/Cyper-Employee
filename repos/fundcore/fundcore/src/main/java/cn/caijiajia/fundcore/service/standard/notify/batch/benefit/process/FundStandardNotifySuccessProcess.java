package cn.caijiajia.fundcore.service.standard.notify.batch.benefit.process;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.repay.BatchDeductAmountItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingFundRepayAdjustService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 推送修改后，更改相关状态
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardNotifySuccessProcess extends AbstractStandardBizFlowProcess<NotifyResultBo> {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ClearingFundRepayAdjustService clearingFundRepayAdjustService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<NotifyResultBo> processContext, NotifyResultBo notifyResult) {
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(notifyResult.getLoanNo());
        log.info("更新还款计划及二清处理,{}", JSONObject.toJSONString(notifyResult));
        if (stageOrder == null) {
            log.info("还款明细查询订单失败stageOrder:{}", notifyResult.getLoanNo());
            return createSuccessProcessResult();
        }
        clearingFundRepayAdjustService.changeFundStatus(buildRepayPlanItemMap(notifyResult), stageOrder,notifyResult);
        return createSuccessProcessResult();
    }

    private Map<Integer, RepayPlanItemBo> buildRepayPlanItemMap(NotifyResultBo notifyResult) {
        List<BatchDeductAmountItemBo> batchDeductAmountItemBoList = notifyResult.getBatchDeductAmountItemBoList();
        if (CollectionUtils.isEmpty(batchDeductAmountItemBoList)) {
            return null;
        }
        return batchDeductAmountItemBoList.stream().map(v -> {
                    RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
                    repayPlanItemBo.setStageNo(v.getStageNo());
                    repayPlanItemBo.setFundStatus(setFundStatus(v));
                    repayPlanItemBo.setFundRepaidTime(Optional.ofNullable(v.getTransDate()).orElse(new Date()));
                    return repayPlanItemBo;
                }).filter(v -> v.getFundStatus() != null && ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() != v.getFundStatus())
                .collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
    }

    private Byte setFundStatus(BatchDeductAmountItemBo v) {
        BatchDeductAmountItemBo.AmountItemBo actualAmountItem = v.getActualAmountItem();
        Integer actTotalAmount = Optional.ofNullable(actualAmountItem.getTotalAmount()).orElse(0);
        return StagePlanStatusEnum.PAY_OFF.equals(v.getStagePlanStatusEnum()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : (actTotalAmount > 0 ? ClearingRepayPlanStatusEnum.PART_REPAY.getCode() : null);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
