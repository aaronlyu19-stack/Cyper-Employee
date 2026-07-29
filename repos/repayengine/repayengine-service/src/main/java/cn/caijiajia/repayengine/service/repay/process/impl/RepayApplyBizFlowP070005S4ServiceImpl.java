package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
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
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.task.RepayBatchIncomeBizTask;
import cn.caijiajia.repayengine.service.repay.task.RepayNewBizFlowTask;
import com.alibaba.fastjson.JSON;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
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
 * 重资产还款异步拉起
 */
@Builder
@Getter
@Setter
@Slf4j
public class RepayApplyBizFlowP070005S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private ThreadPoolTaskExecutor repayBatchIncomeProcessExecutor;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070005S4;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<BaseDeductBill> deductBillList = deductBillService.getDeductBillList(repayContext.getBo().getRepayApplyNo(), null);
        List<String> repaymentBillNoList = deductBillList.stream()
                //TODO 状态待细化
                .filter(deductBill -> DeductStatus.INIT.equals(deductBill.getDeductStatus()) || DeductStatus.PRE_DEDUCT.equals(deductBill.getDeductStatus()))
                .map(BaseDeductBill::getRepaymentBillNo)
                .distinct().collect(Collectors.toList());

        AtomicInteger taskCounter = new AtomicInteger(0);
        repaymentBillNoList.forEach(repaymentBillNo -> {
                    try {

                        List<BaseRepaymentBill> repaymentBillList = repayContext.getBo().getRepaymentBillList().stream()
                                .filter(repaymentBill -> repaymentBill.getRepaymentBillNo().equals(repaymentBillNo))
                                .distinct()
                                .collect(Collectors.toList());

                        //获取本次还款单对应的所有的还款单编号
                        List<String> stageOrderNoList = repaymentBillList.stream()
                                .map(BaseRepaymentBill::getStageOrderItemList)
                                .flatMap(Collection::stream)
                                .map(StageOrderItem::getStageOrderNo)
                                .distinct()
                                .collect(Collectors.toList());

                        //初始化子流程业务对象
                        RepayApplyContext subRepayContext = initSubRepayApplyContext(repaymentBillNo, stageOrderNoList, repayContext);
                        //入账试算走V2或者V3接口标记
                        subRepayContext.setRepayTrialV3StrategyUsedFlag(repaymentBillList.get(0).fetchExtInfo().getRepayTrialV3StrategyUsedFlag());
                        //初始化子流程异步任务

                        //新流程
                        RepayNewBizFlowTask repayBatchIncomeBizTask = RepayNewBizFlowTask.builder()
                                .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_HEAVY_V3_0_1_INCOME))
                                .bizSerial(repaymentBillNo)
                                .repayTaskContext(subRepayContext)
                                .bizSystemTriggerService(bizSystemTriggerService)
                                .build();
                        repayBatchIncomeProcessExecutor.submit(repayBatchIncomeBizTask);

                        taskCounter.addAndGet(1);
                    } catch (CjjServerException e) {
                        //TODO 如果任务启动卡顿，部分任务没有启动成功，需要反复重试
                        log.error(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                                ToStringBuilder.reflectionToString(repayBatchIncomeProcessExecutor), ToStringBuilder.reflectionToString(repayContext));
                    }
                }
        );
        if (CollectionUtil.isNotEmpty(repaymentBillNoList) && taskCounter.get() != repaymentBillNoList.size()) {
            return createPausedProcessResult("批量入账任务启动失败");
        }
        return createSuccessProcessResult();
    }

    private RepayApplyContext initSubRepayApplyContext(String repaymentBillNo, List<String> stageOrderNoList, RepayApplyContext repayContext) {

        List<StagePlanItem> stagePlanItemList = repayContext.getBo().getStagePlanItemList().stream().filter(stagePlanItem -> stageOrderNoList.contains(stagePlanItem.getStageOrderNo()))
                .collect(Collectors.toList());
        RepayApplyBo repayApplyBo = RepayApplyBo.builder().build();
        BeanUtils.copyProperties(repayContext.getBo(), repayApplyBo);
        repayApplyBo.setStagePlanItemList(stagePlanItemList);
        repayApplyBo.setCurrentRepaymentBillNo(repaymentBillNo);
        repayApplyBo.setCurrentDeductBillList(repayContext.getBo().getCurrentDeductBillList());
        repayApplyBo.setRepaymentBillList(repayContext.getBo().getRepaymentBillList());
        repayApplyBo.setPayToolItemList(repayContext.getBo().getPayToolItemList());

        RepayApplyContext subRepayContext = RepayApplyContext.builder()
                .req(repayContext.getReq())
                .bo(repayApplyBo)
                .uid(repayContext.getUid())
                .bizSerial(repayContext.getBizSerial())
                .repayTrialRespV3(repayContext.getRepayTrialRespV3())
                .stageOrderContextMap(repayContext.getStageOrderContextMap())
                .stageOrderTrialResultList(repayContext.getStageOrderTrialResultList())
                .stageOrderWrapperList(repayContext.getStageOrderWrapperList())
                .repayTrialV3StrategyUsedFlag(repayContext.getRepayTrialV3StrategyUsedFlag())
                .subBizSerial(repaymentBillNo)
                .build();
        return subRepayContext;
    }

    private RepayBatchIncomeBizTask initRepayBatchIncomeBizTask(String repaymentBillNo, RepayApplyContext subRepayContext) {
        RepayBatchIncomeBizTask repayBatchIncomeBizTask = RepayBatchIncomeBizTask.builder()
                .bizType(Constant.REPAYENGINE_REPAYHANDLE_HEAVY_ASSET_BATCHINCOME_VH3_0_1)
                .bizSerial(repaymentBillNo)
                .repayContext(subRepayContext)
                .bizFlowClient(bizFlowClient)
                .build();
        return repayBatchIncomeBizTask;
    }

}
