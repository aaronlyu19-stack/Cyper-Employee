package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.task.RepayNewBizFlowTask;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @description: 开启异步子流程
 * @author: wuqingwu
 * @create: 2024/04/18 14:22
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170005V1)
public class RepayApplyBizFlowPH170005V1ServiceImpl extends AbstractRepayBizFlowServiceImpl {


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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170005V1;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        List<BaseRepaymentBill> repaymentBillList = repayContext.getBo().getRepaymentBillList();

        Map<String, List<BaseRepaymentBill>> repaymentBillMap = repaymentBillList.stream().collect(Collectors.groupingBy(BaseRepaymentBill::getRepaymentBillBaseNo));

        AtomicInteger taskCounter = new AtomicInteger(0);
        repaymentBillMap.forEach((repaymentBillBaseNo,subRepaymentBillList) -> {
            try {

                //初始化子流程业务对象
                RepayApplyContext subRepayContext = initSubRepayApplyContext(repaymentBillBaseNo, repayContext);
                //初始化子流程异步任务
                RepayNewBizFlowTask repayBatchIncomeBizTask = RepayNewBizFlowTask.builder()
                        .bizKey(BizFlowConstants.BIZFLOW_BIZ_KEY_HEAVY_V4_0_1_INCOME)
                        .bizSerial(repaymentBillBaseNo)
                        .repayTaskContext(subRepayContext)
                        .bizSystemTriggerService(bizSystemTriggerService)
                        .build();
                repayBatchIncomeProcessExecutor.submit(repayBatchIncomeBizTask);

                taskCounter.addAndGet(1);
            } catch (CjjServerException e) {
                log.error(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                        ToStringBuilder.reflectionToString(repayBatchIncomeProcessExecutor), ToStringBuilder.reflectionToString(repayContext));
            }
        });
        if (CollectionUtil.isNotEmpty(repaymentBillMap) && taskCounter.get() != repaymentBillMap.size()) {
            return createPausedProcessResult("批量入账任务启动失败");
        }
        return createSuccessProcessResult();
    }


    private RepayApplyContext initSubRepayApplyContext(String repaymentBillBaseNo, RepayApplyContext repayContext) {

        RepayApplyBo repayApplyBo = RepayApplyBo.builder().build();
        BeanUtils.copyProperties(repayContext.getBo(), repayApplyBo);
        repayApplyBo.setCurrentRepaymentBaseBillNo(repaymentBillBaseNo);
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
