package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.AssetTypeEnum;
import cn.caijiajia.loan.common.bo.RepayIncomeBo;
import cn.caijiajia.loan.common.constants.RepayOffStatusEnum;
import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.loan.proxy.LoanRepayFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillHandler;
import cn.caijiajia.repayengine.service.impl.repayapply.RepayApplyServiceImpl;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * 轻资产还款入账
 */

@Slf4j
@Builder
@Getter
@Setter
@Deprecated
public class RepayApplyBizFlowP070038ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanClient loanClient;
    @Autowired
    private RepayApplyServiceImpl repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private LoanRepayFeignClientProxy loanRepayFeignClientProxy;
    @Autowired
    private IRepayDataService repayDataService;
    @Autowired
    private RepaymentBillHandler repaymentBillHandler;
    @Autowired
    private RepayEngineProducer repayEngineProducer;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070038;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        try {
            doBatchRepayIncome(repayContext);
        } catch (CjjServerException | CjjClientException e) {
            return createPausedProcessResult(e.getLocalizedMessage());
        }
        //更新提前结清
        return createSuccessProcessResult();
    }

    private void doBatchRepayIncome(RepayApplyContext repayContext) {
        //获取所有待处理的扣款单
        List<BaseDeductBill> deductBillList = deductBillService.getDeductBillList(repayContext.getBo().getRepayApplyNo(), null);

        //扣款失败的扣款单直接置为入账失败
        updateDeductFailedBill(deductBillList);

        //获取当前要入账的扣款单
        List<BaseDeductBill> deductSuccessBillList = fetchDeductSuccessBill(deductBillList);

        //扣款成功，则需要入账，否则直接更新当前扣款单为入账失败
        if (CollectionUtils.isEmpty(deductSuccessBillList)) {
            return;
        }

        //还款入账
        RepayIncomeResp repayIncomeResp = comfirmIncome(repayContext, deductSuccessBillList);
        deductSuccessBillList.forEach(deductSuccessBill -> {
            DeductBill deductBill = deductBillService.getByDeductBillNo(deductSuccessBill.getDeductBillNo());
            saveDeductProcessResult(repayIncomeResp.getRepayStatus(), deductBill);
        });
    }

    private RepayIncomeResp comfirmIncome(RepayApplyContext repayContext, List<BaseDeductBill> deductSuccessBillList) {
        return RepayIncomeResp.builder().repayStatus(RepayOffStatusEnum.REPAID).build();
    }


    /**
     * 从扣款单列表中当前需要入账的扣款单（非优惠券/折扣券类型）
     *
     * @param deductBillList 扣款单列表
     * @return
     */
    private List<BaseDeductBill> fetchDeductSuccessBill(List<BaseDeductBill> deductBillList) {
        return deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus()))
                //扣款顺序，重要
                .sorted(Comparator.comparing(BaseDeductBill::getDeductSeqNo))
                .collect(Collectors.toList());
    }

    /**
     * 从扣款单列表中当前需要入账的扣款单（非优惠券/折扣券类型）
     *
     * @param deductBillList 扣款单列表
     * @return
     */
    private void updateDeductFailedBill(List<BaseDeductBill> deductBillList) {
        deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_FAILED.equals(item.getDeductStatus()))
                .filter(item -> !PayType.isCouponPay(item.getPayType()))
                .filter(item -> !PayType.isDeductPay(item.getPayType()))
                .forEach(item -> {
                    DeductBill deductBill = deductBillService.getByDeductBillNo(item.getDeductBillNo());
                    repayDataService.repayDeductBillFailure(deductBill);
                });
    }

    /**
     * 还款入账
     *
     * @param repayContext   - 本次还款请求相关信息
     * @param deductBillList - 本次入账扣款单列表
     * @return 还款入账结果
     */
    private RepayIncomeResp loanRepayIncome(RepayApplyContext repayContext, List<BaseDeductBill> deductBillList) {
        Map<String, BaseDeductBill> deductBillMap = deductBillList.stream().collect(Collectors.toMap(BaseDeductBill::getIncomeSerialNo, Function.identity()));
        String repayApplyNo = repayContext.getBo().getRepayApplyNo();
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyNo, Boolean.FALSE);
        List<RepayIncomeBo> repayIncomeList = Lists.newArrayList();
        deductBillList.forEach(deductBill -> {
            RepayIncomeBo repayIncomeBo = RepayIncomeBo
                    .builder()
                    .incomeSerial(deductBill.getIncomeSerialNo())
                    .amount(deductBill.getDeductAmount())
                    .build();
            repayIncomeBo.setChannel(PayType.isWechatPay(deductBill.getPayType()) ? deductBill.getDeductBillExtInfo().getWeChatSubAppPayChannel() : deductBill.getDeductBillExtInfo().getRepayChannel());
            repayIncomeList.add(repayIncomeBo);
        });

        RepayIncomeReq repayIncomeReq = RepayIncomeReq.builder()
                .uid(repayContext.getUid())
                .lockSerial(repayApplyNo)
                .assetType(AssetTypeEnum.LIGHT_ASSET)
                .repayDate(repayApply.getCreateAt())
                .repayIncomeBos(repayIncomeList)
                .totalAmount(deductBillMap.values().stream().mapToInt(BaseDeductBill::getRealDeductAmount).sum())
                .build();
        return loanRepayFeignClientProxy.repayIncome(repayIncomeReq);
    }

    /**
     * 入账结果更新
     */
    private RepayStatus saveDeductProcessResult(RepayOffStatusEnum repayStatus, DeductBill repayDeductBill) {

        if (RepayOffStatusEnum.PARTIAL_REPAYING.equals(repayStatus)
                || RepayOffStatusEnum.PARTIAL_REPAID.equals(repayStatus)
                || RepayOffStatusEnum.REPAID.equals(repayStatus)) {
            repayDeductBill.setDeductStatus(DeductStatus.RECORD_SUCCESS);
        } else {
            repayDeductBill.setDeductStatus(DeductStatus.RECORD_FAILED);
        }

        switch (repayDeductBill.getDeductStatus()) {
            case RECORD_SUCCESS:
                return repayDataService.repayDeductBillSuccessful(repayDeductBill);
            case RECORD_FAILED:
                //如果入账失败，优惠券已使用金额不变化
            default:
                return repayDataService.repayDeductBillFailure(repayDeductBill);
        }

    }
}
