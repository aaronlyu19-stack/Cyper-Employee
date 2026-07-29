package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.repay.LockPlanReq;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.constant.RedisConstant;
import cn.caijiajia.repayengine.common.enums.DeductProcessEnum;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.DeductProcessMonitorMsg;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyStagePlanItem;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2020/09/10 18:38
 */

@Slf4j
@Builder
@Getter
@Setter
@Deprecated
public class RepayApplyBizFlowP060010S2ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanClient loanClient;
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
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P060010S2;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<String> stagePlanList = repayContext.getBo().getStagePlanItemList().stream().map(StagePlanItem::getStagePlanNo).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(stagePlanList)) {
            RepayApply repayApplyAll = repayApplyService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo(), true);
            List<RepayApplyStagePlanItem> stagePlanItemList = repayApplyAll.getStagePlanItemList();
            if (stagePlanItemList != null) {
                stagePlanList = stagePlanItemList.stream().map(RepayApplyStagePlanItem::getStagePlanNo).collect(Collectors.toList());
            }
        }
        if (CollectionUtils.isEmpty(stagePlanList)) {
            repayContext.setMessage(String.format(ErrorCode.REPAY_STAGE_PLAN_COUNT_ERROR.getMsg(), repayContext.getUid()));
            return createPausedProcessResult(repayContext.getMessage());
        }

        try {
            Boolean flag = tryLockRepayApply(repayContext, stagePlanList);
            if (!flag) {
                repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), repayContext.getMessage());
                return createErrorProcessResult(repayContext.getMessage());
            }
            repayDataService.updateForProcessing(repayContext.getBo().getRepayApplyNo());
        } catch (CjjClientException | CjjServerException | HttpClientException e) {
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), e.getLocalizedMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private Boolean tryLockRepayApply(RepayApplyContext repayContext, List<String> stagePlanList) {
        for (String planNo : stagePlanList) {
            String repayApplyNo = redisService.getString(planNo);
            if (StringUtils.isEmpty(repayApplyNo)) {
                redisService.setStringMinutes(planNo, repayContext.getBo().getRepayApplyNo(), grayApiConfigs.getRepayTccRedisTimeOut());
                continue;
            }
            //如果该分期号已存在，且repayApplyNo和当前请求的repayApplyNo相同，表明是对该分期同一次还款请求。bizflow重试
            if (repayApplyNo.equals(repayContext.getBo().getRepayApplyNo())) {
                continue;
            }

            List<StagePlanItem> planOne = repayContext.getBo().getStagePlanItemList().stream().filter(item -> planNo.equals(item.getStagePlanNo())).collect(Collectors.toList());
            GetStageOrderReq stageOrderReq = GetStageOrderReq.builder()
                    .orderNo(planOne.get(0).getStageOrderNo())
                    .uid(repayContext.getUid())
                    .bank(planOne.get(0).getAssetBank().name())
                    .build();
            BankStageOrderBo bankStageOrderBo = bankGateWayClient.getStageOrder(stageOrderReq);
            if (bankStageOrderBo == null || CollectionUtils.isEmpty(bankStageOrderBo.getStagePlans())) {
                throw REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
            }
            List<BankStagePlanBo> stagePlanBos = bankStageOrderBo.getStagePlans().stream().filter(stage -> planOne.get(0).getStageNo() == stage.getStageNo()).collect(Collectors.toList());
            boolean flag = stagePlanBos.stream().anyMatch(stagePlanBo -> StageOrderStatus.THIRD_PAYING.name().equals(stagePlanBo.getHbStatus()));
            //如果有THIRD_PAYING的状态订单，不允许提交
            if (flag) {
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR);
            }
        }
        return true;
    }

    private void lockRepayApply(RepayApplyContext repayContext, List<String> stagePlanList) {
        loanClient.tryRepayPlans(LockPlanReq.builder()
                .uid(repayContext.getUid())
                .lockSerial(repayContext.getBo().getRepayApplyNo())
                .stagePlanNoList(stagePlanList)
                .deductType(calcRepayWay(repayContext.getRepayWay(), repayContext.getBo().getExtInfoMap()))
                .extRepayType(MapUtils.getString(repayContext.getBo().getExtInfoMap(), CommonConst.EXT_REPAY_TYPE))
                .build());
    }

    protected String calcRepayWay(RepayWay repayWay, Map<String, String> extField) {
        if (repayWay == RepayWay.AUTO_DEDUCT) {
            return DeductTypeEnum.AUTO_DEDUCT.name();
        }
        if (repayWay == RepayWay.MANUAL_DEDUCT && extField != null) {
            if (extField.containsKey(RepayWay.MANUAL_DEDUCT.name())) {
                return extField.get(RepayWay.MANUAL_DEDUCT.name());
            }
        }
        if (repayWay == RepayWay.AO_OFFLINE) {
            return DeductTypeEnum.OFFLINE_REPAY.name();
        }
        return null;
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