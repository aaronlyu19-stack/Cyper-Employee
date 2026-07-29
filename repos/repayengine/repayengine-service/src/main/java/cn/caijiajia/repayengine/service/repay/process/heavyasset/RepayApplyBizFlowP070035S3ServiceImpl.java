package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItemExample;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentStagePlanItemMapper;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.client.FacadeBankGateWayClient;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillUtils;
import cn.caijiajia.repayengine.service.monitor.incomeresulttoas.IncomeResultToAsService;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.repaytrial.repository.impl.RepayTrialBillUtils;
import cn.caijiajia.repayengine.service.trial.IRepayTrialPerformer;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 入账试算
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070035S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private IRepayTrialPerformer repayTrialPerformer;

    @Autowired
    private TRepaymentStagePlanItemMapper repaymentStagePlanItemMapper;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070035S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            doIncomeTrial(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "入账试算流程异常");
            return createPausedProcessResult(e.getLocalizedMessage());
        }
        return createSuccessProcessResult();
    }

    /**
     * 入账试算
     */
    private void doIncomeTrial(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo());
        List<DeductBill> deductSuccessBillList = fetchDeductSuccessBill(deductBillList);
        if (CollectionUtils.isEmpty(deductSuccessBillList)) {
            return;
        }
        List<StagePlanItem> stagePlanWrapperList = Lists.newArrayList();
        DeductBillUtils.arrangeDeductSeqNo(deductSuccessBillList);
        RepayTrialBill repayTrialBill = repayTrialService.safetyGetOneByTrialBillNo(repayApplyBo.getCurrentRepaymentBillNo());
        //组装入账试算需要的对象，RepayTrialBoV3 为试算环节内部使用，不需要对外部节点暴漏，不要放在 RepayApplyContext
        RepayTrialBoV3 repayTrialBo = RepayTrialBoV3.builder()
                .uid(repayContext.getUid())
                .bizSerial(repayTrialBill.getRepaymentBillNo())
                .repayDate(repayApplyBo.getRepayApplyDate())
                .repayReqAmount(deductSuccessBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum())
                .stageOrderWrapperList(refreshStageOrderWrapperByRepaymentBillNo(repayApplyBo, stagePlanWrapperList))
                .repayCategory(RepayCategory.STAGE)
                .deductBillList(deductSuccessBillList)
                .repayTrialConfig(repayTrialBill.getExtInfo().getRepayTrialConfigsMap())
                .extraMap(repayApplyBo.getExtInfoMap())
                .stagePlanRepayComponentList(refreshRepayComponentList(repayApplyBo, stagePlanWrapperList.get(0), deductSuccessBillList.get(0)))
                .build();
        repayTrialPerformer.repayTrial4Stage(repayTrialBo);

        IncomeResultToAsService.assembleEarlySettleForStageOrderContext(repayContext, repayTrialBo);

        List<RepaymentDetailByDeduct> repaymentDetailByDeductList = repayTrialBo.getRepayDetailByDeductList();
        checkRepaymentDetailByDeductList(Lists.newArrayList(deductSuccessBillList), Lists.newArrayList(repaymentDetailByDeductList));
        repayApplyBo.setRepaymentDetailByDeducts(repaymentDetailByDeductList);
    }

    private List<StagePlanRepayComponent> refreshRepayComponentList(RepayApplyBo repayApplyBo, StagePlanItem stagePlanItem, DeductBill deductBill) {
        //只有中原、海尔批扣数据回灌时、美团api数据回灌时，此条件为true。
        if (CollectionUtils.isNotEmpty(repayApplyBo.getStagePlanRepayComponentList())) {
            return repayApplyBo.getStagePlanRepayComponentList();
        }
        if (!BankEnum.ZYXFBANK.name().equals(deductBill.getAssetBank().name()) && !BankEnum.HAIERCFC.name().equals(deductBill.getAssetBank().name())) {
            return null;
        }
        CommonRepayTrialResp commonRepayTrialResp = getComponentAmount(deductBill.getAssetBank().name(), stagePlanItem.getStageOrderNo(), deductBill.getDeductBillNo());
        return repayTrialV3Tool.convert2RepayComponentList(commonRepayTrialResp);
    }

    private void checkRepaymentDetailByDeductList(List<DeductBill> deductSuccessBillList, List<RepaymentDetailByDeduct> repaymentDetailByDeductList) {
        Map<String, DeductBill> deductBillMap = deductSuccessBillList.stream().collect(Collectors.toMap(DeductBill::getDeductBillNo, Function.identity()));
        for (RepaymentDetailByDeduct repaymentDetailByDeduct : repaymentDetailByDeductList) {
            deductBillMap.remove(repaymentDetailByDeduct.getBizSerial());
        }
        if (MapUtils.isNotEmpty(deductBillMap)) {
            throw REExceptionUtils.newClientException(ErrorCode.LOAN_INCOME_TRIAL_RESP_DEAL_ERROR);
        }
    }


    private List<StageOrderWrapper> refreshStageOrderWrapperByRepaymentBillNo(RepayApplyBo repayApplyBo, List<StagePlanItem> stagePlanItemList) {
        TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
        stagePlanItemExample.createCriteria().andRepaymentBillNoEqualTo(repayApplyBo.getCurrentRepaymentBillNo());
        List<TRepaymentStagePlanItem> tRepaymentStagePlanList = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
        tRepaymentStagePlanList.forEach(tRepaymentStagePlanItem -> {
            StagePlanItem stagePlanWrapper = StagePlanItem.builder()
                    .stageOrderNo(tRepaymentStagePlanItem.getStageOrderNo())
                    .stagePlanNo(tRepaymentStagePlanItem.getStagePlanNo())
                    .stageNo(tRepaymentStagePlanItem.getStageNo())
                    .build();
            stagePlanItemList.add(stagePlanWrapper);
        });

        return RepayTrialBillUtils.convert2StageOrderWrapperList(stagePlanItemList, repayApplyBo);
    }


    /**
     * 从扣款单列表中当前需要入账的扣款单
     *
     * @param deductBillList 扣款单列表
     */
    private List<DeductBill> fetchDeductSuccessBill(List<DeductBill> deductBillList) {
        return deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus()))
                .sorted(Comparator.comparing(DeductBill::getDeductSeqNo))
                .collect(Collectors.toList());
    }

    private CommonRepayTrialResp getComponentAmount(String bankName, String orderNo, String deductBillNo) {
        // 获取资方入账成分金额
        CommonRepayTrialReq req = CommonRepayTrialReq.builder()
                .bank(bankName)
                .orderNo(orderNo)
                .build();
        if (StringUtils.isNotBlank(deductBillNo)) {
            Map<String, Object> extParam = Maps.newHashMap();
            extParam.put(CommonConst.REPAY_BIZ_SERIAL, deductBillNo);
            req.setExt(extParam);
        }
        CommonRepayTrialResp resp = bankGateWayClient.commonTrial(req);
        if (resp == null || CollectionUtils.isEmpty(resp.getBalanceItemList())) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_COMPONENT_ERROR);
        }
        return resp;
    }

}
