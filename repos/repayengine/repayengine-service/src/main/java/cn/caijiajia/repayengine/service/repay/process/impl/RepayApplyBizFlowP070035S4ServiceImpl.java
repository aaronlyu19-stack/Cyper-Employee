package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.loan.proxy.LoanRepayFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.client.feign.FeecalculatorClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItemExample;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentStagePlanItemMapper;
import cn.caijiajia.repayengine.service.adjustment.HeavyAssetAdjustmentService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillHandler;
import cn.caijiajia.repayengine.service.impl.repayapply.RepayApplyServiceImpl;
import cn.caijiajia.repayengine.service.income.IIncomeService;
import cn.caijiajia.repayengine.service.income.LoanIncomeV2Service;
import cn.caijiajia.repayengine.service.monitor.incomeresulttoas.IncomeResultToAsService;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.repaytrial.repository.impl.RepayTrialBillUtils;
import cn.caijiajia.repayengine.service.trial.IRepayTrialPerformer;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @desc：入账试算3.0 <p>和还款试算3.0相应</p>
 * @date：2021-03-10
 * @author：baizhaojun
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070035S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanClient loanClient;
    @Autowired
    private LoanIncomeV2Service loanIncomeV2Service;
    @Autowired
    private RepayApplyServiceImpl repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private FeecalculatorClient feecalculatorClient;
    @Autowired
    private LoanRepayFeignClientProxy loanRepayFeignClientProxy;
    @Autowired
    private CouponClient couponClient;
    @Autowired
    private IRepayDataService repayDataService;
    @Autowired
    private RepaymentBillHandler repaymentBillHandler;
    @Autowired
    private IIncomeService incomeService;
    @Autowired
    private HeavyAssetAdjustmentService heavyAssetAdjustmentService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private RedisService redisService;

    @Autowired
    private RepayEngineProducer repayEngineProducer;

    @Autowired(required = false)
    private TRepaymentStagePlanItemMapper repaymentStagePlanItemMapper;

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private IRepayTrialPerformer repayTrialPerformer;

    @Autowired
    private ModelMapper modelMapper;


    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070035S4;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        try {
            doBatchRepayIncomeTrial(repayContext);
        } catch (CjjServerException | CjjClientException e) {
            return createPausedProcessResult(e.getLocalizedMessage());
        }
        return createSuccessProcessResult();
    }

    private void doBatchRepayIncomeTrial(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        //获取所有待处理的扣款单
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());

        //TODO 仅处理当前流程应该处理的扣款单
        deductBillList = deductBillList.stream()
                .filter(deductBill -> deductBill.getRepaymentBillNo().equals(repayContext.getSubBizSerial()))
                .collect(Collectors.toList());

        //扣款失败的扣款单直接置为入账失败
        updateDeductFailedBill(deductBillList);

        //获取当前要入账的扣款单

        List<DeductBill> deductSuccessBillList = fetchDeductSuccessBill(deductBillList);

        //扣款成功，则需要入账，否则直接更新当前扣款单为入账失败
        if (CollectionUtils.isEmpty(deductSuccessBillList)) {
            return;
        }
        repayApplyBo.setCurrentDeductBillList(deductSuccessBillList);
        //组装入账试算需要的对象，RepayTrialBoV3 为试算环节内部使用，不需要对外部节点暴漏，不要放在 RepayApplyContext
        RepayTrialBill repayTrialBill = repayTrialService.safetyGetOneByTrialBillNo(repayApplyBo.getRepaymentBillList().get(0).getRepaymentBillNo());
        RepayTrialBoV3 repayTrialBo = RepayTrialBoV3.builder()
                .uid(repayContext.getUid())
                .bizSerial(deductBillList.get(0).getRepaymentBillNo())
                .repayDate(repayApplyBo.getRepayApplyDate())
                .repayReqAmount(deductSuccessBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum())
                .stageOrderWrapperList(refreshStageOrderWrapperByRepaymentBillNo(repayApplyBo))
                .repayCategory(RepayCategory.STAGE)
                .deductBillList(deductSuccessBillList)
                .repayTrialConfig(repayTrialBill.getExtInfo().getRepayTrialConfigsMap())
                .extraMap(repayApplyBo.getExtInfoMap())
                .build();
        repayTrialPerformer.repayTrial4Stage(repayTrialBo);
        IncomeResultToAsService.assembleEarlySettleForStageOrderContext(repayContext, repayTrialBo);

        List<RepaymentDetailByDeduct> repaymentDetailByDeductList = repayTrialBo.getRepayDetailByDeductList();
        checkRepaymentDetailByDeductList(Lists.newArrayList(deductSuccessBillList), Lists.newArrayList(repaymentDetailByDeductList));
        repayApplyBo.setRepaymentDetailByDeducts(repaymentDetailByDeductList);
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

    private List<StageOrderWrapper> refreshStageOrderWrapperByRepaymentBillNo(RepayApplyBo repayApplyBo) {
        List<String> repaymentBillNoList = repayApplyBo.getCurrentDeductBillList().stream().map(DeductBill::getRepaymentBillNo).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repaymentBillNoList)) {
            return null;
        }
        List<StagePlanItem> stagePlanItemList = Lists.newArrayList();
        TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
        TRepaymentStagePlanItemExample.Criteria criteria = stagePlanItemExample.createCriteria();
        if (repaymentBillNoList.size() == 0) {
            criteria.andRepaymentBillNoEqualTo(repaymentBillNoList.get(0));
        } else {
            criteria.andRepaymentBillNoIn(repaymentBillNoList);
        }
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
     * 从扣款单列表中当前需要入账的扣款单（非优惠券/折扣券类型）
     *
     * @param deductBillList 扣款单列表
     * @return
     */
    private List<DeductBill> fetchDeductSuccessBill(List<DeductBill> deductBillList) {
        return deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus()))
                .sorted(Comparator.comparing(DeductBill::getDeductSeqNo))
                .collect(Collectors.toList());
    }

    /**
     * 从扣款单列表中当前需要入账的扣款单（非优惠券/折扣券类型）
     *
     * @param deductBillList 扣款单列表
     * @return
     */
    private void updateDeductFailedBill(List<DeductBill> deductBillList) {
        deductBillList = deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_FAILED.equals(item.getDeductStatus()))
                .sorted(Comparator.comparing(DeductBill::getDeductSeqNo))
                .collect(Collectors.toList());
        for (DeductBill deductBill : deductBillList) {
            repayDataService.repayDeductBillFailure(deductBill);
        }
    }

}
