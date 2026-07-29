package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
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
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.sunline.cls.param.enums.DeductType;
import cn.sunline.cls.param.enums.ProductGroupType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @desc：TODO @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP060010S1ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanCoreRepayService loanCoreRepayService;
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

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P060010S1;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            lockStagePlans(repayContext);
            repayDataService.updateForProcessing(repayContext.getBo().getRepayApplyNo());
        } catch (CjjClientException | CjjServerException | HttpClientException e) {
            repayDataService.updateForFailed(repayContext.getBo().getRepayApplyNo(), e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void lockStagePlans(RepayApplyContext repayContext) {
        List<String> contractNoList = repayContext.getBo().getStagePlanItemList().stream()
                .map(StagePlanItem::getContractNo).distinct().collect(Collectors.toList());
        List<String> stageOrderNoList =
                repayContext.getBo().getStagePlanItemList().stream().map(StagePlanItem::getStageOrderNo)
                        .filter(StringUtils::isNotEmpty).distinct().collect(Collectors.toList());
        List<String> stagePlanNoList = repayContext.getBo().getStagePlanItemList().stream()
                .map(StagePlanItem::getStagePlanNo).filter(StringUtils::isNotEmpty).distinct().collect(Collectors.toList());
        List<String> billCycleList = repayContext.getBo().getStagePlanItemList().stream()
                .map(StagePlanItem::getBillCycle).filter(StringUtils::isNotEmpty).distinct().collect(Collectors.toList());

        if (CollectionUtils.isEmpty(stageOrderNoList) || CollectionUtils.isEmpty(stagePlanNoList)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_COUNT_ERROR);
        }
        String deductType = calcRepayWay(repayContext.getRepayWay(), repayContext.getBo().getExtInfoMap());
        ProductGroupType productGroupType = ProductGroupType.D;
        if (CollectionUtils.isNotEmpty(billCycleList)) {
            productGroupType = ProductGroupType.Z;
            stageOrderNoList = null;
        }

        loanCoreRepayService.tryRepayPlans(repayContext.getUid(), contractNoList.get(0), billCycleList.get(0),
                stageOrderNoList, repayContext.getBo().getRepayApplyNo(), repayContext.getBo().getRepayAmount(),
                productGroupType, DeductType.valueOf(deductType));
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
        return repayWay.name();
    }

    @Override
    public void postMonitor(RepayApplyContext repayContext) {
        try {
            if (repayEngineProducer.canSenderMsg(repayContext.getBo().getRepayWay().name())) {
                List<BaseDeductBill> deductBillList =
                        deductBillService.getDeductBillList(repayContext.getBo().getRepayApplyNo(), null);

                deductBillList.stream()
                        .filter(deductBill -> DeductStatus.PRE_DEDUCT.equals(deductBill.getDeductStatus())
                                || DeductStatus.INIT.equals(deductBill.getDeductStatus()))
                        .forEach(deductBill -> {
                            String deductStartTimekey =
                                    RedisConstant.REPAYENGNE_REPAY_DEDUCTBILL_START_TIME + "_" + deductBill.getDeductBillNo();
                            String deductStartTime = DateUtil.convert2Str(deductBill.getUpdateAt(), DateUtil.ALL);
                            redisService.setDeductBillOperationTime(deductStartTimekey, deductStartTime,
                                    configs.getDeductOperationSaveTime().longValue());
                        });
            }
        } catch (Exception e) {
            log.warn("还款监控消息发送异常,repayApplyNo=" + repayContext.getBo().getRepayApplyNo(), e);
        }
    }

}
