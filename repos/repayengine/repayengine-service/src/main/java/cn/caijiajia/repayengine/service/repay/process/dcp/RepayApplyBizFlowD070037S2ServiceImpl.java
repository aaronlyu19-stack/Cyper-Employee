package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeOrderTrial;
import cn.caijiajia.feecalculator.common.resp.repay.IncomePlanTrial;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.loan.common.bo.RepayIncomeBo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.vo.CouponDeductVo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.IncomeTrialHandleBo;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.dcp.repository.DcpRepayRepositoryProxy;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillUtils;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/10/27
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD070037S2ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanCoreRepayService loanCoreRepayService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private DcpRepayRepositoryProxy dcpRepayRepositoryProxy;

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D070037S2;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo bo = repayContext.getBo();
        List<BaseDeductBill> deductBillListTotal = deductBillService.getDeductBillList(bo.getRepayApplyNo(), null).stream()
                .filter(item -> item.getDeductStatus() != DeductStatus.ABORTED)
                .collect(Collectors.toList());

        Map<String, RepaymentBillHandleForDcp> repaymentBillHandleForDcpMap = bo.getRepaymentBillHandleForDcpList().stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
        Map<String, List<BaseDeductBill>> deductBillListByRepaymentBillNo = deductBillListTotal.stream().collect(Collectors.groupingBy(BaseDeductBill::getRepaymentBillNo));
        Map<String, BaseDeductBill> deductBillByIncomeSerialNo = deductBillListTotal.stream().collect(Collectors.toMap(BaseDeductBill::getIncomeSerialNo, Function.identity()));
        DeductBillUtils.arrangeDeductSeqNo(deductBillListTotal);

        if (deductBillListTotal.stream().allMatch(deductBill -> deductBill.getDeductStatus().isReconFinished())) {
            return createSuccessProcessResult();
        }
        if (repaymentBillHandleForDcpMap.values().stream()
                .map(RepaymentBillHandleForDcp::getIncomeTrialHandleBo)
                .allMatch(incomeTrialHandleBo -> incomeTrialHandleBo.getLoanIncomeStep() == IncomeTrialHandleBo.LoanIncomeStepEnum.SAVE_FINISH)) {
            return createSuccessProcessResult();
        }
        deductBillListByRepaymentBillNo.forEach((repaymentBillNo, deductBillListForRepaymentBill) -> {
            RepaymentBillHandleForDcp repaymentBillHandleForDcp = repaymentBillHandleForDcpMap.get(repaymentBillNo);
            IncomeTrialHandleBo incomeTrialHandleBo = repaymentBillHandleForDcp.getIncomeTrialHandleBo();

            if (incomeTrialHandleBo.getLoanIncomeStep() == IncomeTrialHandleBo.LoanIncomeStepEnum.INCOME_FINISH) {
                return;
            }

            if (incomeTrialHandleBo.getLoanIncomeStep() != IncomeTrialHandleBo.LoanIncomeStepEnum.TRIAL_FINISH) {
                RE_LOG.warn(null, LogPayLoad.of(ErrorCode.LOAN_INCOME_TRIAL_RESP_DEAL_ERROR.getMsg(), repaymentBillHandleForDcp));
                throw REExceptionUtils.newServerException(ErrorCode.LOAN_INCOME_TRIAL_RESP_DEAL_ERROR);
            }

            if (incomeTrialHandleBo.getIncomeTrialResp() == null) {
                return;
            }

            // 还款入账(不支持优惠券)
            RepayIncomeResp repayIncomeResp = loanRepayIncome(bo, repayContext.getStageOrderWrapperList(), repaymentBillNo, deductBillByIncomeSerialNo, incomeTrialHandleBo.getIncomeTrialResp(), incomeTrialHandleBo.getCouponDeductVo());

            // 更新入账
            if (repayIncomeResp.getRepayDetailBos() == null) {
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION);
            }

            incomeTrialHandleBo.setEarlySettleAmount(TradeUtils.nvl(repayIncomeResp.getEarlySettleAmount(), 0));
            incomeTrialHandleBo.setRepayIncomeResp(repayIncomeResp);


            // 结清订单状态更新
            Set<String> settleOrderSet = new HashSet<>(repayIncomeResp.getSettleOrders());
            repayContext.getStageOrderWrapperList().forEach(stageOrderWrapper -> {
                if (settleOrderSet.contains(stageOrderWrapper.getStageOrderNo())) {
                    stageOrderWrapper.setOrderStatus(StageOrderStatus.PAY_OFF.name());
                }
            });
            incomeTrialHandleBo.setLoanIncomeStep(IncomeTrialHandleBo.LoanIncomeStepEnum.INCOME_FINISH);
        });

        dcpRepayRepositoryProxy.doSaveIncomeResult(repayContext, deductBillListTotal, repaymentBillHandleForDcpMap);
        repaymentBillHandleForDcpMap.values().stream().map(RepaymentBillHandleForDcp::getIncomeTrialHandleBo).forEach(incomeTrialHandleBo -> incomeTrialHandleBo.setLoanIncomeStep(IncomeTrialHandleBo.LoanIncomeStepEnum.SAVE_FINISH));

        return createSuccessProcessResult();
    }


    /**
     * 还款入账
     *
     * @param repayContext               - 本次还款请求相关信息
     * @param deductBillByIncomeSerialNo - 还款请求拆分的扣款单列表
     * @param incomeTrialResp            -feecalculator 入账试算结果
     * @param discountCoupon             -本次入账优惠券，如有，没有传null
     * @return 还款入账结果
     */
    private RepayIncomeResp loanRepayIncome(RepayApplyBo repayContext, List<StageOrderWrapper> stageOrderWrapperList, String repaymentBillNo, Map<String, BaseDeductBill> deductBillByIncomeSerialNo, IncomeTrialRespV2 incomeTrialResp, CouponDeductVo discountCoupon) {
        if (discountCoupon != null) {
            discountCoupon.setUseValue(0);
        }
        List<RepayIncomeBo> repayIncomeList = Lists.newArrayList();
        incomeTrialResp.getIncomeDetailByDeducts().forEach(incomeDetailItem -> {
            RepayIncomeBo repayIncomeBo = RepayIncomeBo.builder()
                    .incomeSerial(incomeDetailItem.getIncomeSerial())
                    .couponDownAmount(incomeDetailItem.getCouponUseAmount())
                    .build();
            List<IncomeOrderTrial> incomeOrderTrialList = Lists.newArrayList();
            incomeDetailItem.getIncomeOrderTrials().stream().forEach(item -> {
                IncomeOrderTrial incomeOrderTrial = new IncomeOrderTrial();
                BeanUtils.copyProperties(item, incomeOrderTrial);
                incomeOrderTrial.setIncomePlanTrial(ConvertUtils.convertByMapper(item.getIncomePlanTrial(), IncomePlanTrial.class, modelMapper));
                incomeOrderTrialList.add(incomeOrderTrial);
            });
            repayIncomeBo.setIncomeOrderTrials(incomeOrderTrialList);
            BaseDeductBill deductBill = deductBillByIncomeSerialNo.get(incomeDetailItem.getBizSerial());
            repayIncomeBo.setAmount(deductBill.getRealDeductAmount());
            repayIncomeBo.setChannel(PayType.isWechatPay(deductBill.getPayType())
                    ? deductBill.getDeductBillExtInfo().getWeChatSubAppPayChannel()
                    : deductBill.getDeductBillExtInfo().getRepayChannel());
            repayIncomeList.add(repayIncomeBo);
            // 更新本次入账的 Coupon 金额
            if (discountCoupon != null) {
                discountCoupon.setUseValue(IntegerUtil.add(discountCoupon.getUseValue(), incomeDetailItem.getCouponUseAmount()));
            }
        });

        Coupon coupon = null;
        if (discountCoupon != null) {
            coupon = modelMapper.map(discountCoupon, Coupon.class);
            coupon.setValue(discountCoupon.getUseValue());
        }

        RepayIncomeReq repayIncomeReq = RepayIncomeReq.builder()
                .uid(repayContext.getUid())
                .ignoreLimit(true)
                .lockSerial(repayContext.getRepayApplyNo())
                .repayDate(incomeTrialResp.getRepayDate())
                .coupon(coupon)
                .repayIncomeBos(repayIncomeList)
                .totalAmount(deductBillByIncomeSerialNo.values().stream()
                        .filter(item -> repaymentBillNo.equals(item.getRepaymentBillNo()))
                        .mapToInt(BaseDeductBill::getRealDeductAmount)
                        .sum())
                .build();
        return loanCoreRepayService.repayIncome(repayIncomeReq, stageOrderWrapperList, deductBillByIncomeSerialNo);
    }

}
