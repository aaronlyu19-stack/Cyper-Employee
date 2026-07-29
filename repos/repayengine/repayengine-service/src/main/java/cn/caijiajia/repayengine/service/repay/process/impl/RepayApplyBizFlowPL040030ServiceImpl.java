package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.task.factory.RepayBatchRunnableFactory;
import cn.caijiajia.standingbook.common.utils.CollectUtils;
import com.alibaba.fastjson.JSON;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @description: 轻资产还款试算
 * @author: wuqingwu
 * @create: 2021/07/30 11:00
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPL040030ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ThreadPoolTaskExecutor lightAssetSyncProcessExecutor;

    @Autowired
    private RepayBatchRunnableFactory repayBatchRunnableFactory;
    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL040030;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<BaseRepaymentBill> repaymentBillList = repayContext.getBo().getRepaymentBillList();
        CountDownLatch countDownLatch = new CountDownLatch(repaymentBillList.size());
        CopyOnWriteArrayList<BaseRepaymentBill> baseRepaymentBillList = new CopyOnWriteArrayList<>(repaymentBillList);
        try {
            baseRepaymentBillList.forEach(item -> {
                lightAssetSyncProcessExecutor.execute(repayBatchRunnableFactory.getBatchLightAssetTrialTask(repayContext,item,countDownLatch));
            });
            boolean await = countDownLatch.await(configs.getLqueryDeductBillWaitMilliSeconds(), TimeUnit.MILLISECONDS);
            if (countDownLatch.getCount() > 0) {
                if(repayContext.getBo().getStagePlanItemList().stream().map(StagePlanItem::getStageOrderNo).distinct().count() <= 1){
                    return createErrorProcessResult(String.format("还款试算异常：bank=%s", repayContext.getBo().getStagePlanItemList().get(0).getAssetBank()));
                }
                return createErrorProcessResult(String.format(ErrorCode.REPAY_LIGHT_ASSET_ORDER_ERROR.getMsg(),"试算超时"));
            }
            List<BaseRepaymentBill> finishedRepaymentBillList = baseRepaymentBillList.stream().filter(BaseRepaymentBill::getLightAssetFinishedflag).collect(Collectors.toList());
            if(CollectUtils.isEmpty(finishedRepaymentBillList)){
                List<DeductBillExtInfo> billExtInfos = baseRepaymentBillList.stream().map(BaseRepaymentBill::getDeductBillExtInfo).collect(Collectors.toList());
                int trialAmt = billExtInfos.stream().filter(item -> item.getPlansAmount() != null).map(DeductBillExtInfo::getPlansAmount).mapToInt(Integer::intValue).sum();
                if(trialAmt > 0 ){
                    return createErrorProcessResult(String.format(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT.getMsg(),
                            repayContext.getReq().getRepayAmount(),trialAmt));
                }
                return createErrorProcessResult(String.format(ErrorCode.REPAY_LIGHT_ASSET_ORDER_ERROR.getMsg(),"试算异常"));
            }
            repayContext.getBo().setRepaymentBillList(baseRepaymentBillList);
        } catch (Exception e) {
            log.warn(String.format("还款试算异常：%s", JSON.toJSONString(repaymentBillList.get(0).getRepayApplyNo())), e);
            return createErrorProcessResult(String.format("还款试算异常：bizSerial=%s", repayContext.getBizSerial()));
        }
        return createSuccessProcessResult();
    }


}