package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 获取轻资产订单信息
 */


@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030687ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Override
    public void init() {
        // TODO: 2020-02-18 修改为配置项
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030687;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            List<String> stageOrderNoList = repayContext.getBo().getStagePlanItemList().stream().map(StagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
            List<StageOrderWrapper> orderWrappers = Lists.newArrayList();
            stageOrderNoList.forEach(orderNo -> {
                List<StageOrderWrapper> stageOrderList
                        = loanClient.getOrderDetailByConditions(repayContext.getUid(), null, Lists.newArrayList(orderNo), null);
                String bank = stageOrderList.get(0).getBank().name();

                GetStageOrderReq getStageOrderReq = GetStageOrderReq.builder()
                        .orderNo(orderNo)
                        .bank(bank)
                        .uid(repayContext.getReq().getUid())
                        .build();
                BankStageOrderBo bankStageOrderBo = bankGateWayClient.getStageOrder(getStageOrderReq);

                StageOrderWrapper stageOrderWrapper = StageOrderWrapper.builder()
                        .orderNo(orderNo)
                        .bank(BankEnum.valueOf(bankStageOrderBo.getBank()))
                        .assetId(bankStageOrderBo.getAssetId())
                        .businessType(StringUtils.isNotEmpty(bankStageOrderBo.getBusinessType()) ? BusinessTypeEnum.valueOf(bankStageOrderBo.getBusinessType()) : null)
                        .uid(repayContext.getReq().getUid())
                        .totalStage(bankStageOrderBo.getTotalStage())
                        .assetsAttribute(Constant.LIGHT_ASSET)
                        .stagePlanList(convertToStagePlan(bankStageOrderBo.getStagePlans()))
                        .build();
                orderWrappers.add(stageOrderWrapper);
            });

            //对于轻资产轻流程还款时其assetId是必要字段，否则额度信息无法触发同步
            if (orderWrappers.stream().filter(orderWrapper -> (StringUtils.isEmpty(orderWrapper.getAssetId()))).count() > 0) {
                //  TODO 自测需要，暂时将验证关闭，生产发布时需要打开
                  return createErrorProcessResult(ErrorCode.STAGE_ORDER_DETAILS_CAN_NOT_BE_EMPTY.getMsg());
            }

            List<StageOrderWrapper> stageOrderWrapperList = filterStageOrderWrapperList(repayContext.getReq().getStageRepayApplyList(), orderWrappers);

            if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
                return createErrorProcessResult(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND.getMsg());
            }
            if (stageOrderNoList.size() != stageOrderWrapperList.size()) {
                return createErrorProcessResult(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getMsg());
            }

            List<StagePlanItem> stagePlanItemList = Lists.newArrayList();
            stageOrderWrapperList.forEach(stageOrderWrapper -> {
                stageOrderWrapper.getStagePlanList()
                        .forEach(stagePlanItem -> {
                                    StagePlanItem stagePlan = buildStagePlanItem(stageOrderWrapper, stagePlanItem);
                                    stagePlanItemList.add(stagePlan);
                                }
                        );
            });
            //如果有处于锁定中的分期，则抛出错误
            List<StagePlanItem> thirdPayingStagePlanItemList = Lists.newArrayList();
            stagePlanItemList.forEach(stagePlanItem -> {
                if (StageOrderStatus.THIRD_PAYING.name().equals(stagePlanItem.getStatus())) {
                    thirdPayingStagePlanItemList.add(stagePlanItem);
                }
            });
            if (CollectionUtils.isNotEmpty(thirdPayingStagePlanItemList)) {
                return createErrorProcessResult(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getMsg());
            }

            repayContext.getBo().setStagePlanItemList(stagePlanItemList);

        } catch (HttpClientException e) {
            return createPausedProcessResult(e.getMessage());
        } catch (Exception e) {
            RE_LOG.warn(e, "获取轻资产订单信息异常");
            return createPausedProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private List<StageOrderWrapper> filterStageOrderWrapperList(List<RepayApplyReq.StageRepayApply> stageRepayTrialList, List<StageOrderWrapper> orderWrappers) {
        List<StageOrderWrapper> orderWrapperList = Lists.newArrayList();
        Map<String, StageOrderWrapper> stageOrderWrapperMap = orderWrappers.stream().collect(Collectors.toMap(StageOrderWrapper::getOrderNo, Function.identity()));
        Map<String, List<RepayApplyReq.StageRepayApply>> stageOrderListMap = stageRepayTrialList.stream().collect(Collectors.groupingBy(RepayApplyReq.StageRepayApply::getStageOrderNo));

        // 根据入参过滤出所需的分期信息
        stageOrderListMap.forEach((orderNo, stageRepayTrials) -> {
            Map<Integer, RepayApplyReq.StageRepayApply> stageRepayApplyMap = stageRepayTrials.stream().collect(Collectors.toMap(RepayApplyReq.StageRepayApply::getStageNo, Function.identity()));
            StageOrderWrapper stageOrderWrapper = stageOrderWrapperMap.get(orderNo);
            List<StageOrderWrapper.StagePlan> requestStagePlan = Lists.newArrayList();
            stageOrderWrapper.getStagePlanList().forEach(stagePlan -> {
                RepayApplyReq.StageRepayApply stageRepayApply = stageRepayApplyMap.get(stagePlan.getStageNo());
                if (stageRepayApply == null) {
                    return;
                }
                stagePlan.setAmount(stageRepayApply.getAmount());
                stagePlan.setStagePlanNo(stageRepayApply.getStagePlanNo());
                requestStagePlan.add(stagePlan);
            });
            stageOrderWrapper.setStagePlanList(requestStagePlan);
            orderWrapperList.add(stageOrderWrapper);
        });
        return orderWrapperList;
    }


    /**
     * 轻资产获取分期信息
     */
    private List<StageOrderWrapper.StagePlan> convertToStagePlan(List<BankStagePlanBo> bankStagePlanBoList) {
        List<StageOrderWrapper.StagePlan> stagePlanList = Lists.newArrayList();
        bankStagePlanBoList.forEach(planBo -> {
            Integer amount = IntegerUtil.valueof(planBo.getTotalAmount());
            Integer principal = IntegerUtil.valueof(planBo.getPrincipal());
            Integer fee = IntegerUtil.valueof(planBo.getInterest());
            Integer lateFee = IntegerUtil.valueof(planBo.getDamageFee());
            Integer interest = amount - principal - fee - lateFee;


            StageOrderWrapper.StagePlan stagePlan = StageOrderWrapper.StagePlan.builder()
                    .stagePlanNo(planBo.getStagePlanNo())
                    .stageNo(planBo.getStageNo())
                    .hbStatus(planBo.getHbStatus())
                    .repaymentDate(planBo.getRepayDate())
                    .amount(amount)
                    .leftAmount(amount)
                    .principal(principal)
                    .leftPrincipal(principal)
                    .fee(fee)
                    .leftFee(fee)
                    .lateFee(lateFee)
                    .leftLateFee(lateFee)
                    .interest(interest)
                    .leftInterest(interest)
                    .build();
            stagePlanList.add(stagePlan);
        });
        return stagePlanList;
    }

    private StagePlanItem buildStagePlanItem(StageOrderWrapper stageOrderWrapper, StageOrderWrapper.StagePlan stagePlanItem) {
        return StagePlanItem.builder()
                .stageOrderNo(stageOrderWrapper.getOrderNo())
                .businessType(stageOrderWrapper.getBusinessType())
                .assetBank(stageOrderWrapper.getBank())
                .stagePlanNo(stagePlanItem.getStagePlanNo())
                .stageNo(stagePlanItem.getStageNo().shortValue())
                .status(stagePlanItem.getHbStatus())

                .amount(stagePlanItem.getAmount())
                .principal(stagePlanItem.getPrincipal())
                .fee(stagePlanItem.getFee())
                .warrantyFee(stagePlanItem.getWarrantyFee())
                .lateFee(stagePlanItem.getLateFee())
                .interest(stagePlanItem.getInterest())
                .earlySettleFee(stagePlanItem.getEarlySettleFee())

                .leftAmount(stagePlanItem.getLeftAmount())
                .leftPrincipal(stagePlanItem.getLeftPrincipal())
                .leftFee(stagePlanItem.getLeftFee())
                .leftWarrantyFee(stagePlanItem.getLeftWarrantyFee())
                .leftLateFee(stagePlanItem.getLeftLateFee())
                .leftInterest(stagePlanItem.getLeftInterest())
                .leftEarlySettleFee(stagePlanItem.getLeftEarlySettleFee())
                .build();
    }


}

