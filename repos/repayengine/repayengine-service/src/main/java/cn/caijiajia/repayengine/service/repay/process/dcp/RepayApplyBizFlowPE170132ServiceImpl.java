package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.AccountClient;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.IncomeBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.IncomeBillOrderInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.assetbank.FundInComeNotifyService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentIncomeBillService;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.trial.IRepayTrialPerformer;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @description:资方入账
 * @author: wuqingwu
 * @create: 2024/04/10 17:11
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170132)
public class RepayApplyBizFlowPE170132ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private FundInComeNotifyService fundInComeNotifyService;
    @Autowired
    private IRepayCommonTrialService repayCommonTrialService;

    @Autowired
    private IRepayTrialPerformer repayTrialPerformer;
    @Autowired
    private CouponClient couponClient;

    @Autowired
    private AccountClient accountClient;
    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;
    @Autowired
    private IRepaymentIncomeBillService repaymentIncomeBillService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170132;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        try {
            dealProcess(repayApplyBo);
        } catch (Exception e) {
            RE_LOG.warn(e, "客账入账前资方入账「PE170132」异常");
            throw e;
        }
        return createSuccessProcessResult();

    }

    private void dealProcess(RepayApplyBo repayApplyBo) {
        List<DeductBill> successDeductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo()).stream()
                .filter(item -> item.getDeductStatus() == DeductStatus.DEDUCT_SUCCESS)
                .collect(Collectors.toList());
        //资方扣款则不需要处理，不存在既有DOCKING也有PAYMENT
        List<DeductBill> fundDeductBillList = successDeductBillList.stream().filter(item -> item.getPayChannel().isDocking()).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(fundDeductBillList)){
            repaymentIncomeBillService.updateByIncomeBillNo(repayApplyBo.getCurrentIncomeBillNo(),
                    RepaymentIncomeBill.builder().incomeStatus(IncomeBillStatusEnum.INCOMING)
                            .extInfo(IncomeBillExtInfo.builder().deductBillNo(fundDeductBillList.get(0).getDeductBillNo()).build())
                            .build());
            return;
        }
        RepaymentBillHandleForDcp repaymentBillHandleForDcp = RepaymentBillUtils.safetyRepaymentBillHandle(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillHandleForDcpList());
        List<RepayTrialPlanListComponent>  planListComponentList = repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList();
        RepaymentIncomeBill repaymentIncomeBill = repaymentIncomeBillService.getByIncomeBillNo(repayApplyBo.getCurrentIncomeBillNo());

        List<String> incomePlanNoList = repaymentIncomeBill.getIncomeOrderList().stream()
                .map(IncomeBillOrderInfo::getPlanInfoList)
                .flatMap(Collection::stream)
                .map(IncomeBillOrderInfo.IncomeBillPlanInfo::getPlanNo)
                .distinct()
                .collect(Collectors.toList());
        //未获取到的分期订单信息
        if(CollectionUtils.isEmpty(incomePlanNoList)){
            throw REExceptionUtils.newClientException(ErrorCode.INCOME_BILL_STATUS_ERROR);
        }
        //试算
        List<OrderRepayTrial> orderIncomeTrialList = incomeTrialV3(repayApplyBo,planListComponentList,successDeductBillList);
        //过滤出需要通知的订单
        orderIncomeTrialList = orderIncomeTrialList.stream().filter(item -> {
            List<OrderRepayTrial.StageRepayTrial> planRepayTrialList = item.getPlanRepayTrialList().stream()
                    .filter(planListComponent -> incomePlanNoList.contains(planListComponent.getStagePlanNo()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(planRepayTrialList)) {
                return false;
            }
            item.setPlanRepayTrialList(planRepayTrialList);
            return true;
        }).collect(Collectors.toList());

        //如果为空，则当前入账单无需入账，直接置为废弃
        if(CollectionUtils.isEmpty(orderIncomeTrialList)){
            repaymentIncomeBillService.updateByIncomeBillNo(repayApplyBo.getCurrentIncomeBillNo(),
                    RepaymentIncomeBill.builder().incomeStatus(IncomeBillStatusEnum.ABORTED).synchStatus(IncomeBillSynchStatusEnum.ABORTED).build());
            return;
        }
        HashMap<String, Object> extMap = Maps.newHashMap();
        extMap.put(CommonConst.BIZ_FACTS_KEY_DCP_EARLY_REPAY_CURR_PLAN, Boolean.TRUE);

        //通知资方
        fundInComeNotifyService.incomeNotifyBank(orderIncomeTrialList,repaymentIncomeBill,successDeductBillList,extMap);
        //更新数据库
        repaymentIncomeBillService.updateByIncomeBillNo(repayApplyBo.getCurrentIncomeBillNo(),
                RepaymentIncomeBill.builder().incomeStatus(IncomeBillStatusEnum.INCOMING).build());
    }


    private List<OrderRepayTrial> incomeTrialV3(RepayApplyBo repayApplyBo, List<RepayTrialPlanListComponent> planListComponentList, List<DeductBill> successDeductBillList) {
        RepayTrialBoV3 repayTrialBo = initRepayTrialBoV3(repayApplyBo, planListComponentList, successDeductBillList);

        //调用底层算费系统进行还款试算，试算结果 BY 优惠券分组
        repayTrialPerformer.repayTrial4Bill(repayTrialBo);

        //试算结果解析
        return repayTrialBo.getOrderRepayTrialList();

    }



    /**
     * 构建入账试算请求对象
     */
    private RepayTrialBoV3 initRepayTrialBoV3(RepayApplyBo repayApplyBo, List<RepayTrialPlanListComponent> planListComponentList, List<DeductBill> deductSuccessBillList) {

        JSONObject repayTrialConfigsMap = null;
        RepayTrialBill repayTrialBill = repayCommonTrialService.safetyGetOneByTrialBillNo(repayApplyBo.getRepayApplyNo());
        if (ObjectUtils.isNotEmpty(repayTrialBill) && ObjectUtils.isNotEmpty(repayTrialBill.getExtInfo())) {
            repayTrialConfigsMap = repayTrialBill.getExtInfo().getRepayTrialConfigsMap();
        }

        List<DeductBill> trialDeductBillList = deductSuccessBillList.stream()
                .filter(deductBillItem -> !PayType.isCouponPay(deductBillItem.getPayType()))
                .filter(deductBillItem -> !PayType.isDeductPay(deductBillItem.getPayType()))
                .collect(Collectors.toList());

        RepayTrialBoV3 repayTrialBo = RepayTrialBoV3.builder()
                .uid(repayApplyBo.getUid())
                .bizSerial(repayApplyBo.getBizSerial())
                .repayApplyNo(repayApplyBo.getRepayApplyNo())
                .repayDate(repayApplyBo.getRepayApplyDate())
                .repayTrialConfig(ObjectUtils.defaultIfNull(repayTrialConfigsMap, null))
                .deductBillList(trialDeductBillList)
                .businessTypeList(Lists.newArrayList(BusinessTypeEnum.ENJOY_PAY,BusinessTypeEnum.FUN_PAY))
                .stageOrderStatusList(Lists.newArrayList(StageOrderStatus.THIRD_PAYING))
                .repayWay(repayApplyBo.getRepayWay())
                .repayCategory(repayApplyBo.getRepayCategory())
                .repayReqAmount(deductSuccessBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum())
                .build();

        //更新订单信息
        List<String> stageOrderNoList = planListComponentList.stream().map(RepayTrialPlanListComponent::getStagePlanRepayComponentList).flatMap(Collection::stream).map(StagePlanRepayComponent::getStageOrderNo).collect(Collectors.toList());
        List<String> stagePlanNoList = planListComponentList.stream().map(RepayTrialPlanListComponent::getStagePlanRepayComponentList).flatMap(Collection::stream).map(StagePlanRepayComponent::getStagePlanNo).collect(Collectors.toList());
        repayTrialBo.setStageOrderNoList(stageOrderNoList);
        repayTrialBo.setStagePlanNoList(stagePlanNoList);
        repayTrialV3Tool.refreshRepayTrialBoOrderInfo(repayTrialBo);
        //更新特殊扣款单信息
        refreshCouponAndOverPayDeduct(repayApplyBo, deductSuccessBillList, repayTrialBo);
        Map<String,String> extMap = Maps.newHashMap();
        extMap.put(CommonConst.GRAY_FLAG, CommonConst.V4_FLOW);
        repayTrialBo.setExtraMap(extMap);
        return repayTrialBo;
    }


    private void refreshCouponAndOverPayDeduct(RepayApplyBo repayApplyBo, List<DeductBill> deductSuccessBillList, RepayTrialBoV3 repayTrialBo) {
        AtomicReference<AccountWrapper> accountWrapperReference = new AtomicReference<>();
        repayTrialBo.setRepayCouponKey(new StringBuffer(CouponTypeEnum.NONE.name()).append(CommonConst.CHAR_SEPARATOR_DELIMITER).toString());
        deductSuccessBillList.stream().forEach(deductBillItem -> {
            if (PayType.isCouponPay(deductBillItem.getPayType())) {
                CouponWrapper couponWrapper = couponClient.getCouponByCouponId(deductBillItem.getPayInstrumentNo());
                couponWrapper.setMaxCentAmt(deductBillItem.getRealDeductAmount());
                repayTrialBo.setRepayCouponKey(new StringBuffer(couponWrapper.getType().name()).append(CommonConst.CHAR_SEPARATOR_DELIMITER).append(couponWrapper.getCouponId()).toString());
                repayTrialBo.setCouponWrapperList(Lists.newArrayList(couponWrapper));
            }
            if (PayType.isDeductPay(deductBillItem.getPayType())) {
                CouponWrapper couponWrapper = couponClient.getCouponByCouponId(deductBillItem.getPayInstrumentNo());
                couponWrapper.setMaxCentAmt(deductBillItem.getRealDeductAmount());
                repayTrialBo.setRepayCouponKey(new StringBuffer(couponWrapper.getType().name()).append(CommonConst.CHAR_SEPARATOR_DELIMITER).append(couponWrapper.getCouponId()).toString());
                repayTrialBo.setCouponWrapperList(Lists.newArrayList(couponWrapper));
            }
            if (PayType.isOverPay(deductBillItem.getPayType())) {
                AccountWrapper accountWrapper = accountClient.getActiveDebitOverPayAccountByUid(repayApplyBo.getUid());
                accountWrapper.setAvailableBalance(deductBillItem.getRealDeductAmount());
                accountWrapperReference.set(accountWrapper);
            }
        });
        repayTrialBo.setAccountWrapper(accountWrapperReference.get());
    }
}
