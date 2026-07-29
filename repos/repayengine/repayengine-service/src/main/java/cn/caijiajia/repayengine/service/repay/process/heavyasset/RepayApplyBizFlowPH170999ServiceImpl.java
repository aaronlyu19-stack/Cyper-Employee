package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.task.RepayNotifyParentBizFlowTask;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 子流程结束节点
 * @author: wuqingwu
 * @create: 2023/09/13 19:09
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170999)
public class RepayApplyBizFlowPH170999ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private BizFlowClient bizFlowClient;


    @Autowired
    private ThreadPoolTaskExecutor repayNotifyParentProcessExecutor;
    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170999;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo());
        deductBillList = deductBillList.stream()
                .filter(deductBill -> deductBill.getDeductStatus().isRepayFinished())
                .collect(Collectors.toList());

        deductBillList.forEach(deductBill -> {
            DeductBillExtInfo deductBillExtInfo = deductBill.fetchExtInfo();
            deductBillExtInfo.setHandleFinished(true);
            deductBill.setDeductBillExtInfo(deductBillExtInfo);
            deductBillService.updateExtInfo(repayApplyBo.getRepayApplyNo(), deductBill.getDeductBillNo(), deductBill.getExtInfo(), CommonConst.REPAY_ENGINE);
        });

        //所有的扣款单打结束标记
        return createSuccessProcessResult();
    }

    @Override
    public void postProcess(RepayContext repayContext) {
        try {
            if (repayContext instanceof RepayApplyContext) {
                RepayApplyContext repayApplyContext = (RepayApplyContext) repayContext;
                RepayApplyBo repayApplyBo = repayApplyContext.getBo();
                if (repayApplyBo != null && StringUtils.isNotBlank(repayApplyContext.getParentBizKey()) && StringUtils.isNotBlank(repayApplyBo.getBizSerial())) {
                    RepayNotifyParentBizFlowTask notifyParentBizFlowTask = RepayNotifyParentBizFlowTask.builder()
                            .bizKey(repayApplyContext.getParentBizKey())
                            .bizSerial(repayApplyBo.getBizSerial())
                            .ignoreNextHandleTime(true)
                            .bizFlowClient(bizFlowClient)
                            .build();
                    log.info(String.format("当前子流程 bizSerial=%s 唤醒父流程 bizKey=%s,bizSerial=%s", repayApplyBo.getCurrentRepaymentBillNo(), repayApplyContext.getParentBizKey(), repayApplyBo.getBizSerial()));
                    repayNotifyParentProcessExecutor.execute(notifyParentBizFlowTask);
                }
            }
        } catch (Exception e) {
            log.warn("主动唤醒bizflow流程异常,{}", e.getMessage());
        }

    }
}
