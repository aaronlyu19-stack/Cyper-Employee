package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.task.RepayNewBizFlowTask;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @description: 开启子流程
 * @author: wuqingwu
 * @create: 2023/09/07 17:14
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170005)
public class RepayApplyBizFlowPH170005ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private ThreadPoolTaskExecutor repayBatchIncomeProcessExecutor;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170005;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        List<BaseRepaymentBill> repaymentBillList = repayContext.getBo().getRepaymentBillList();

        AtomicInteger taskCounter = new AtomicInteger(0);
        repaymentBillList.forEach(repaymentBill -> {
                    try {

                        //初始化子流程业务对象
                        RepayApplyContext subRepayContext = initSubRepayApplyContext(repaymentBill.getRepaymentBillNo(), repayContext);
                        //初始化子流程异步任务
                        RepayNewBizFlowTask repayBatchIncomeBizTask = RepayNewBizFlowTask.builder()
                                .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_HEAVY_V4_0_0_INCOME))
                                .bizSerial(repaymentBill.getRepaymentBillNo())
                                .repayTaskContext(subRepayContext)
                                .bizSystemTriggerService(bizSystemTriggerService)
                                .build();
                        repayBatchIncomeProcessExecutor.submit(repayBatchIncomeBizTask);

                        taskCounter.addAndGet(1);
                    } catch (CjjServerException e) {
                        log.error(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                                ToStringBuilder.reflectionToString(repayBatchIncomeProcessExecutor), ToStringBuilder.reflectionToString(repayContext));
                    }
                }
        );
        if (CollectionUtil.isNotEmpty(repaymentBillList) && taskCounter.get() != repaymentBillList.size()) {
            return createPausedProcessResult("批量入账任务启动失败");
        }
        return createSuccessProcessResult();
    }



    private RepayApplyContext initSubRepayApplyContext(String repaymentBillNo, RepayApplyContext repayContext) {

        RepayApplyBo repayApplyBo = RepayApplyBo.builder().build();
        BeanUtils.copyProperties(repayContext.getBo(), repayApplyBo);
        repayApplyBo.setCurrentRepaymentBillNo(repaymentBillNo);
        repayApplyBo.setRepaymentBillList(repayContext.getBo().getRepaymentBillList());
        repayApplyBo.setPayToolItemList(repayContext.getBo().getPayToolItemList());

        return RepayApplyContext.builder()
                .req(repayContext.getReq())
                .bo(repayApplyBo)
                .uid(repayContext.getUid())
                .bizSerial(repayContext.getBizSerial())
                .build();
    }

}
