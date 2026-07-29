package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.performer.impl.BankGateWayRepayPerformerImpl;
import cn.caijiajia.repayengine.service.repay.task.RepayNotifyParentBizFlowTask;
import cn.caijiajia.repayengine.util.RELog;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 资方入账结果查询
 *
 * @author liMingLiang
 * @date 2020/4/2
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070999ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private BizFlowClient bizFlowClient;

    @Autowired
    private BankGateWayRepayPerformerImpl bankGateWayRepayPerformer;

    @Autowired
    private ThreadPoolTaskExecutor repayNotifyParentProcessExecutor;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070999;
    }

    @Override
    public void destroy() {
    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
        deductBillList = deductBillList.stream()
                .filter(deductBill -> deductBill.getRepaymentBillNo().equals(repayContext.getSubBizSerial()))
                .filter(deductBill -> deductBill.getDeductStatus().isRepayFinished())
                .collect(Collectors.toList());

        deductBillList.forEach(deductBill -> {
            DeductBillExtInfo deductBillExtInfo = deductBill.fetchExtInfo();
            deductBillExtInfo.setHandleFinished(true);
            deductBill.setDeductBillExtInfo(deductBillExtInfo);
            deductBillService.updateExtInfo(repayApplyBo.getRepayApplyNo(), deductBill.getDeductBillNo(), deductBill.getExtInfo(), "repayengine");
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
                if (repayApplyBo != null && StringUtils.isNotBlank(repayApplyBo.getParentBizKey()) && StringUtils.isNotBlank(repayApplyBo.getBizSerial())) {
                    RepayNotifyParentBizFlowTask notifyParentBizFlowTask = RepayNotifyParentBizFlowTask.builder()
                            .bizKey(repayApplyBo.getParentBizKey())
                            .bizSerial(repayApplyBo.getBizSerial())
                            .ignoreNextHandleTime(true)
                            .bizFlowClient(bizFlowClient)
                            .build();
                    log.debug(String.format("当前流程子 bizSerial=%s 唤醒父流程 bizKey=%s,bizSerial=%s", repayContext.getSubBizSerial(), repayApplyBo.getParentBizKey(), repayApplyBo.getBizSerial()));
                    repayNotifyParentProcessExecutor.execute(notifyParentBizFlowTask);
                }
            }
        } catch (Exception e) {
            log.warn("主动唤醒bizflow流程异常,{}", e.getMessage());
        }

    }

    @Override
    public void refreshProcessContext(ProcessContext<RepayContext> processContext) {
    }
}
