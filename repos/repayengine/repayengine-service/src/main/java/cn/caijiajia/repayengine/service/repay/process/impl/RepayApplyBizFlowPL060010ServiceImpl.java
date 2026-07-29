package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.RedisConstant;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 轻资产锁单
 * @author: wuqingwu
 * @create: 2021/08/02 15:55
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPL060010ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IRepayDataService repayDataService;
    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private RepayEngineProducer repayEngineProducer;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private RedisService redisService;
    @Autowired
    private GrayApiConfigs grayApiConfigs;
    @Autowired
    private BankGateWayClient bankGateWayClient;


    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL060010;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<String> stagePlanList = repayContext.getBo().getRepaymentBillList().stream().filter(BaseRepaymentBill::getLightAssetFinishedflag)
                .map(BaseRepaymentBill::getStagePlanItemList).flatMap(Collection::stream).map(RepaymentStagePlanItem::getStagePlanNo).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(stagePlanList)) {
            repayContext.setMessage(String.format(ErrorCode.REPAY_STAGE_PLAN_COUNT_ERROR.getMsg(), repayContext.getUid()));
            return createErrorProcessResult(repayContext.getMessage());
        }

        try {
            tryLockRepayApply(repayContext);
            repayDataService.updateForProcessing(repayContext.getBo().getRepayApplyNo());
        } catch (CjjClientException | CjjServerException | HttpClientException e) {
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), e.getLocalizedMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void tryLockRepayApply(RepayApplyContext repayContext) {
        Map<String, List<StagePlanItem>> byOrderNoMap = repayContext.getBo().getStagePlanItemList().stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo, Collectors.toList()));
        byOrderNoMap.forEach((orderNo,stagePlanItemList) -> {
            GetStageOrderReq stageOrderReq = GetStageOrderReq.builder()
                    .orderNo(orderNo)
                    .uid(repayContext.getUid())
                    .bank(stagePlanItemList.get(0).getAssetBank().name())
                    .build();
            BankStageOrderBo bankStageOrderBo = bankGateWayClient.getStageOrder(stageOrderReq);
            if (bankStageOrderBo == null || CollectionUtils.isEmpty(bankStageOrderBo.getStagePlans())) {
                throw REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
            }
            boolean flag = bankStageOrderBo.getStagePlans().stream().anyMatch(stagePlanBo -> TransResultStatus.PROCESSING.name().equals(stagePlanBo.getDeductStatus()));
            //如果有THIRD_PAYING的状态订单，不允许提交
            if (flag) {
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR);
            }
        });

    }

    @Override
    public void postMonitor(RepayApplyContext repayContext) {
        try {
            if (repayEngineProducer.canSenderMsg(repayContext.getBo().getRepayWay().name())) {
                List<BaseDeductBill> deductBillList = deductBillService.getDeductBillList(repayContext.getBo().getRepayApplyNo(), null);

                deductBillList.stream()
                        .filter(deductBill -> DeductStatus.PRE_DEDUCT.equals(deductBill.getDeductStatus())
                                || DeductStatus.INIT.equals(deductBill.getDeductStatus()))
                        .forEach(deductBill -> {
                            String deductStartTimekey = RedisConstant.REPAYENGNE_REPAY_DEDUCTBILL_START_TIME + "_" + deductBill.getDeductBillNo();
                            String deductStartTime = DateUtil.convert2Str(deductBill.getUpdateAt(), DateUtil.ALL);
                            redisService.setDeductBillOperationTime(deductStartTimekey, deductStartTime, configs.getDeductOperationSaveTime().longValue());
                        });
            }
        } catch (Exception e) {
            log.warn("还款监控消息发送异常,repayApplyNo=" + repayContext.getBo().getRepayApplyNo(), e);
        }
    }

}