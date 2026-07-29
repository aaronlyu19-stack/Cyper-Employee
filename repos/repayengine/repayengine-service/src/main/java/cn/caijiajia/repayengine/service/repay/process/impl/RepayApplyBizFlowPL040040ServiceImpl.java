package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.repay.task.factory.RepayBatchRunnableFactory;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.standingbook.common.utils.CollectUtils;
import com.alibaba.fastjson.JSON;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @description: 预检拆分扣款单
 * @author: wuqingwu
 * @create: 2021/07/30 15:43
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPL040040ServiceImpl extends AbstractRepayBizFlowServiceImpl {



    @Autowired
    private RepayBatchRunnableFactory repayBatchRunnableFactory;
    @Autowired
    private PayToolsHandler payToolsHandler;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL040040;
    }

    @Autowired
    private ThreadPoolTaskExecutor lightAssetSyncProcessExecutor;

    @Override
    public void destroy() {

    }

    /**
     * 本息费信息初始化
     */
    @Override
    public ProcessResult process(RepayApplyContext repayApplyContext) {
        RepayApplyBo repayApplyBo = repayApplyContext.getBo();
        try {
            List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
            List<PayToolItem> reservedPayToolList = payToolsHandler.getPayToolsByPayType(payToolItemList, PayType.DEBIT_CARD);
            // 如果没有银行卡支付，直接返回，待后续拆单处理
            if (CollectionUtils.isEmpty(reservedPayToolList)) {
                return createSuccessProcessResult();
            }
            // 有银行卡的情况下，需调用docking获取支付渠道以及是否可拆单，提前结清，三方分账等信息
            PayToolItem debitCardPay = reservedPayToolList.get(0);
            List<BaseRepaymentBill> repaymentBillList = repayApplyBo.getRepaymentBillList();

            CopyOnWriteArrayList<BaseRepaymentBill> baseRepaymentBillList = new CopyOnWriteArrayList<>(repaymentBillList);
            CopyOnWriteArrayList<String> errorMsgList = new CopyOnWriteArrayList<>();
            CountDownLatch countDownLatch = new CountDownLatch((int) baseRepaymentBillList.stream().filter(BaseRepaymentBill::getLightAssetFinishedflag).count());
            RepayBatchRunnableFactory runnableFactory = new RepayBatchRunnableFactory();
            baseRepaymentBillList.stream().filter(BaseRepaymentBill::getLightAssetFinishedflag).forEach(item -> {
                lightAssetSyncProcessExecutor.execute(repayBatchRunnableFactory.getBatchCheckPreRepayTask(item, debitCardPay, errorMsgList, countDownLatch,repayApplyBo.getRepayWay()));
            });
            boolean await = countDownLatch.await(configs.getLqueryDeductBillWaitMilliSeconds(), TimeUnit.MILLISECONDS);
            if (countDownLatch.getCount() > 0) {
                return createErrorProcessResult(String.format(ErrorCode.REPAY_LIGHT_ASSET_ORDER_ERROR.getMsg(),"资方preRepay校验超时"));
            }
            List<BaseRepaymentBill> finishRepaymentBills = baseRepaymentBillList.stream().filter(BaseRepaymentBill::getLightAssetFinishedflag).collect(Collectors.toList());
            if(CollectUtils.isEmpty(finishRepaymentBills)){
                return createErrorProcessResult(buildMsg(errorMsgList));
            }
            repayApplyBo.setRepaymentBillList(baseRepaymentBillList);
        } catch (Exception e) {
            return createPausedProcessResult(REUtils.mappingResultDesc(e.getMessage()));
        }

        return createSuccessProcessResult();
    }

    private String buildMsg(CopyOnWriteArrayList<String> errorMsgList) {
        if(CollectionUtils.isEmpty(errorMsgList)){
            return "资方preRepay校验异常";
        }
        return String.join(",", errorMsgList);
    }

}