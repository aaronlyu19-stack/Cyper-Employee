package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.bo.adjust.AdjustRuleAndTrailBo;
import cn.caijiajia.accountingoperation.bo.adjust.CapitalRuleRespBo;
import cn.caijiajia.accountingoperation.bo.reserverepay.RepayReverseAdjustRuleInputBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustComponentRuleBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustRuleBo;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAccountAdjustTrialReq;
import cn.caijiajia.accountingoperation.constant.AdjustGroupStatusEnum;
import cn.caijiajia.accountingoperation.domain.AdjustReasonGroupWithBLOBs;
import cn.caijiajia.accountingoperation.integration.AdjustOrderFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustReasonService;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustRuleService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.feecalculator.common.constant.AdjustDimensionEnum;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderV1Req;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderV1Resp;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanSubBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * date 2019/6/6
 * time 上午11:03
 *
 * @author lilongsheng
 */

@Service
@Slf4j
public class AccountAdjustV1Service {
    @Autowired
    private AdjustOrderFeignClientProxy orderFeignClientProxy;
    @Autowired
    private TnqBillClientProxy billClientProxy;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    @Autowired
    private AdjustRuleService adjustRuleService;
    @Autowired
    private AdjustReasonService adjustReasonService;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;


    public RepayReverseAdjustRuleInputBo buildAdjustInput(String operatorId,
                                                          String uid,
                                                          String adjustType,
                                                          Integer maxOverDueDays) {
        log.info("buildAdjustInput() maxOverDueDays = {}", maxOverDueDays);
        //操作人ID
        String orgId = innerssoVoFeignClientProxy.getUserDepartment(operatorId).getOrgId();
        if (maxOverDueDays == null) {
            maxOverDueDays = billClientProxy.getMaxOverDueDays(uid, RangeType.L);
            log.info("buildAdjustInput() 查询客户最大逾期天数 = {}", maxOverDueDays);
        }
        AdjustReasonGroupWithBLOBs group = adjustReasonService.findGroup(adjustType);
        Checker.checkAndThrowException(group == null || !AdjustGroupStatusEnum.ENABLE.name().equals(group.getStatus()), "调账组别配置有误！");
        RepayReverseAdjustRuleInputBo ruleInputBo = new RepayReverseAdjustRuleInputBo();
        ruleInputBo.setOperatorId(operatorId);
        ruleInputBo.setDepartmentCode(orgId);
        ruleInputBo.setCustomerExceedDays(maxOverDueDays);
        ruleInputBo.setAdjustReasonGroup(group.getAdjustGroupCode());
        return ruleInputBo;
    }

    /**
     * 调减-试算
     *
     * @param operatorId
     * @param reserveReq
     * @param itemFeign
     * @param maxOverDueDays
     * @return
     */
    public AdjustOrderCalculateResp adjustV1(String operatorId,
                                             ReserveAccountAdjustTrialReq reserveReq,
                                             LoanInfoNewItemFeign itemFeign,
                                             Integer maxOverDueDays) {
        //查询调账规则
        RepayReverseAdjustRuleInputBo ruleInputBo = buildAdjustInput(operatorId, itemFeign.getUid(), reserveReq.getAdjustType(), maxOverDueDays);
        RepayReverseAdjustRuleBo adjustRule = adjustRuleService.findAdjustRule(ruleInputBo);

        //调账试算
        AdjustOrderV1Req orderV1Req = buildAdjustOrderV1Req(reserveReq, Arrays.asList(itemFeign), adjustRule);
        AdjustOrderV1Resp v1Resp = orderFeignClientProxy.adjustOrderV1(orderV1Req);
        return convertResp(v1Resp);
    }

    /**
     * 调减-试算 多订单
     *
     * @param operatorId
     * @param reserveReq
     * @param itemFeigns
     * @param maxOverDueDays
     * @return
     */
    public List<AdjustOrderCalculateResp> adjustV1(String operatorId,
                                             ReserveAccountAdjustTrialReq reserveReq,
                                             List<LoanInfoNewItemFeign> itemFeigns,
                                             Integer maxOverDueDays) {
        //查询调账规则
        RepayReverseAdjustRuleInputBo ruleInputBo = buildAdjustInput(operatorId, itemFeigns.get(0).getUid(), reserveReq.getAdjustType(), maxOverDueDays);
        RepayReverseAdjustRuleBo adjustRule = adjustRuleService.findAdjustRule(ruleInputBo);

        //调账试算
        AdjustOrderV1Req orderV1Req = buildAdjustOrderV1Req(reserveReq, itemFeigns, adjustRule);
        AdjustOrderV1Resp v1Resp = orderFeignClientProxy.adjustOrderV1(orderV1Req);
        return convertResps(v1Resp);
    }

    /**
     * 调用调账规则并试算-客户纬度
     *
     * @param adjustRuleAndTrailBo
     * @param byUidBillsV2
     * @return
     */
    public AdjustOrderV1Resp getAdjustRuleAndTrail(AdjustRuleAndTrailBo adjustRuleAndTrailBo,
                                                   TnqBillRespFeignV2 byUidBillsV2,
                                                   AdjustOrderV1Req adjustOrderV1Req) {
        log.info("getAdjustRuleAndTrail（）,调用调账规则并试算-客户纬度, adjustRuleAndTrailBo = {}, adjustRule = {}",
                JSON.toJSONString(adjustRuleAndTrailBo), JSON.toJSONString(adjustOrderV1Req));
        DirectionEnum directionEnum = adjustRuleAndTrailBo.getDirectionEnum();
        if (DirectionEnum.UP.name().equals(directionEnum.name())) {
            adjustOrderV1Req = buildAdjustOrderReqByCustomer(adjustRuleAndTrailBo, byUidBillsV2, null, null);
        } else {
            if (Objects.isNull(adjustOrderV1Req)) {
                adjustOrderV1Req = getDownAdjustRule(adjustRuleAndTrailBo, byUidBillsV2, null);
                log.info("查询调账规则 = {}", JSON.toJSONString(adjustOrderV1Req));
            }
        }
        log.info("getAdjustRuleAndTrail（）,调用调账规则并试算-客户纬度, 调用调账规则，adjustOrderV1Req = {}", JSON.toJSONString(adjustOrderV1Req));
        //调账试算
        return orderFeignClientProxy.adjustOrderV1(adjustOrderV1Req);
    }

    /**
     * 获取调减规则-客户纬度
     *
     * @param capitalRuleRespBo 被资金规则命中的分期和成分
     * @return
     */
    public AdjustOrderV1Req getDownAdjustRule(AdjustRuleAndTrailBo adjustRuleAndTrailBo,
                                              TnqBillRespFeignV2 byUidBillsV2,
                                              CapitalRuleRespBo capitalRuleRespBo) {
        //查询调减规则
        RepayReverseAdjustRuleInputBo ruleInputBo = buildAdjustInput(adjustRuleAndTrailBo.getOperatorId(),
                byUidBillsV2.getLoanList().get(0).getUid(),
                adjustRuleAndTrailBo.getAdjustType(), adjustRuleAndTrailBo.getMaxOverDueDays());
        // 查询调账配置
        RepayReverseAdjustRuleBo adjustRule = adjustRuleService.findAdjustRule(ruleInputBo);
        log.info("adjustRule = {}", JSON.toJSONString(adjustRule));
        // 调减试算前参数组装
        return buildAdjustOrderReqByCustomer(adjustRuleAndTrailBo, byUidBillsV2, adjustRule, capitalRuleRespBo);
    }


    public AdjustOrderCalculateResp adjustV1(String operatorId,
                                             ReserveAccountAdjustTrialReq reserveReq,
                                             LoanInfoNewItemFeign itemFeign) {
        return adjustV1(operatorId, reserveReq, itemFeign, null);
    }

    /**
     * 调增调账试算，不调用调账规则
     *
     * @param reserveReq
     * @param itemFeign
     * @return
     */
    public AdjustOrderCalculateResp adjustV1(ReserveAccountAdjustTrialReq reserveReq,
                                             LoanInfoNewItemFeign itemFeign) {
        //调账试算
        AdjustOrderV1Req orderV1Req = buildAdjustOrderV1Req(reserveReq, itemFeign);
        AdjustOrderV1Resp v1Resp = orderFeignClientProxy.adjustOrderV1(orderV1Req);
        return convertResp(v1Resp);
    }

    private AdjustOrderCalculateResp convertResp(AdjustOrderV1Resp v1Resp) {
        Checker.checkArgument(CollectionUtils.size(v1Resp.getOrderInfoV1Res()) == 1, "调账结果计算不正确");
        AdjustOrderV1Resp.OrderInfoV1Res orderInfoV1Res = v1Resp.getOrderInfoV1Res().get(0);
        AdjustOrderCalculateResp calculateResp = new AdjustOrderCalculateResp();
        calculateResp.setOrderNo(orderInfoV1Res.getOrderNo());
        calculateResp.setNeedAdjust(true);
        calculateResp.setPlanInfos(orderInfoV1Res.getPlanInfo());
        return calculateResp;
    }

    private List<AdjustOrderCalculateResp> convertResps(AdjustOrderV1Resp v1Resp) {
        List<AdjustOrderCalculateResp> calculateResps = new ArrayList<>();
        for (AdjustOrderV1Resp.OrderInfoV1Res orderInfoV1Re : v1Resp.getOrderInfoV1Res()) {
            AdjustOrderCalculateResp calculateResp = new AdjustOrderCalculateResp();
            calculateResp.setOrderNo(orderInfoV1Re.getOrderNo());
            calculateResp.setNeedAdjust(true);
            calculateResp.setPlanInfos(orderInfoV1Re.getPlanInfo());
            calculateResps.add(calculateResp);
        }
        return calculateResps;
    }

    /**
     * 调减试算前参数组装
     *
     * @param reserveReq
     * @param itemFeigns
     * @param adjustRule
     * @return
     */
    private AdjustOrderV1Req buildAdjustOrderV1Req(ReserveAccountAdjustTrialReq reserveReq,
                                                   List<LoanInfoNewItemFeign> itemFeigns,
                                                   RepayReverseAdjustRuleBo adjustRule) {

        AdjustOrderV1Req orderV1Req = new AdjustOrderV1Req();
        orderV1Req.setDirection(DirectionEnum.valueOf(reserveReq.getAdjustDirection()));
        orderV1Req.setAmount(reserveReq.getTotalAmount());
        orderV1Req.setOrderInfoV1Req(Lists.newArrayList());
        orderV1Req.getOrderInfoV1Req().addAll(buildOrder(itemFeigns, adjustRule));
        // 新增试算参数调账维度，传给算费系统统一用：纵向
        orderV1Req.setAdjustDimension(AdjustDimensionEnum.LONGITUDINAL.name());
        return orderV1Req;
    }

    /**
     * 调减试算前参数组装-客户纬度
     *
     * @param capitalRuleRespBo 被资金规则命中的分期和成分
     * @return
     */
    private AdjustOrderV1Req buildAdjustOrderReqByCustomer(AdjustRuleAndTrailBo adjustRuleAndTrailBo,
                                                           TnqBillRespFeignV2 byUidBillsV2,
                                                           RepayReverseAdjustRuleBo adjustRule,
                                                           CapitalRuleRespBo capitalRuleRespBo) {
        AdjustOrderV1Req orderV1Req = new AdjustOrderV1Req();
        orderV1Req.setDirection(adjustRuleAndTrailBo.getDirectionEnum());
        orderV1Req.setAmount(adjustRuleAndTrailBo.getTotalAmount());
        // 调账组装参数-客户纬度
        List<AdjustOrderV1Req.OrderInfoV1> orderInfoV1s = buildOrderByCustomer(adjustRuleAndTrailBo.getDirectionEnum(),
                byUidBillsV2, adjustRule, capitalRuleRespBo);
        orderV1Req.setOrderInfoV1Req(orderInfoV1s);
        // 参数调账维度，传给算费系统统一用：纵向
        orderV1Req.setAdjustDimension(AdjustDimensionEnum.LONGITUDINAL.name());
        return orderV1Req;
    }


    /**
     * 调增试算前参数组装，无调账规则
     *
     * @param reserveReq
     * @param itemFeign
     * @return
     */
    private AdjustOrderV1Req buildAdjustOrderV1Req(ReserveAccountAdjustTrialReq reserveReq,
                                                   LoanInfoNewItemFeign itemFeign) {
        AdjustOrderV1Req orderV1Req = new AdjustOrderV1Req();
        orderV1Req.setDirection(DirectionEnum.valueOf(reserveReq.getAdjustDirection()));
        orderV1Req.setAmount(reserveReq.getTotalAmount());
        orderV1Req.setOrderInfoV1Req(Lists.newArrayList());
        orderV1Req.getOrderInfoV1Req().add(buildOrder(reserveReq, itemFeign));
        // 新增试算参数调账维度，传给算费系统统一用：纵向
        orderV1Req.setAdjustDimension(AdjustDimensionEnum.LONGITUDINAL.name());
        return orderV1Req;
    }

    /**
     * 调减组装参数
     *
     * @param itemFeigns
     * @param adjustRule
     * @return
     */
    public List<AdjustOrderV1Req.OrderInfoV1> buildOrder(List<LoanInfoNewItemFeign> itemFeigns,
                                                   RepayReverseAdjustRuleBo adjustRule) {
        List<AdjustOrderV1Req.OrderInfoV1> orderInfoV1s = new ArrayList<>(itemFeigns.size());
        for (LoanInfoNewItemFeign itemFeign : itemFeigns) {
            // 分期
            List<String> termIdCollect = itemFeign.getTermList().stream().map(LoanTermNewItemFeign::getTermId).distinct().collect(Collectors.toList());
            // 订单信息
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = tnqBillClientProxy.findByBillsV2(Arrays.asList(itemFeign.getBillNo()), RangeType.T)
                    .getLoanList().get(0);
            List<LoanTermNewItemFeignV2> termList = loanInfoNewItemFeignV2.getTermList();
            List<String> subComponentType = loanInfoNewItemFeignV2.getSubComponentType();
            // 过滤后的分期号
            List<LoanTermNewItemFeignV2> filterV2 = termList.stream()
                    .filter(infoNewItemFeignV2 -> termIdCollect.contains(infoNewItemFeignV2.getTermId()))
                    .collect(Collectors.toList());
            log.info("过滤后的分期 = {}", JSON.toJSONString(filterV2));

            AdjustOrderV1Req.OrderInfoV1 orderInfoV1 = new AdjustOrderV1Req.OrderInfoV1();
            orderInfoV1.setOrderNo(itemFeign.getBillNo());
            orderInfoV1.setPlanInfo(Lists.newArrayList());

            for (LoanTermNewItemFeignV2 item : filterV2) {
                AdjustOrderV1Req.PlanInfoV1 planInfoV1 = new AdjustOrderV1Req.PlanInfoV1();
                planInfoV1.setStagePlanNo(item.getTermId());
                planInfoV1.setStageNo(Integer.valueOf(item.getTermNo()));
                planInfoV1.setRepaymentDate(item.getPmtDueDate());

                Map<BnpTypeEnum, LoanBnpNewItemFeignV2> bnpMap = billClientProxy.bnpMapV2(item);

                planInfoV1.setFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.INTEREST));
                planInfoV1.setInterest(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.PENALTY));
                planInfoV1.setLateFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.LATE_FEE));
                planInfoV1.setWarrantyFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.GUARANTEE_FEE));
                planInfoV1.setAmcFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.AMC_FEE));
                planInfoV1.setEarlySettleFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.ADV_SETTLE_FEE));

                planInfoV1.setAdjustDownTotalFee(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.INTEREST));
                planInfoV1.setAdjustDownTotalInterest(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.PENALTY));
                planInfoV1.setAdjustDownTotalLateFee(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.LATE_FEE));
                planInfoV1.setAdjustDownTotalWarrantyFee(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.GUARANTEE_FEE));
                planInfoV1.setAdjustDownTotalAmcFee(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.AMC_FEE));
                planInfoV1.setAdjustDownTotalEarlySettleFee(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.ADV_SETTLE_FEE));

                List<RepayReverseAdjustComponentRuleBo> componentRuleBos = adjustRule.findAdjustRule(item.getExceedStatus());
                planInfoV1.setPlanAdjustComponentV1s(planAdjustComponentV1s(componentRuleBos));
                // 是否有担保费子成分
                if (CollectionUtils.isNotEmpty(subComponentType) &&
                        subComponentType.contains(BnpTypeEnum.GUARANTEE_FEE.getBnpType())) {
                    Map<SubBnpTypeEnum, LoanSubBnpNewItemFeign> subBnpMap = billClientProxy.subBnpMapV2(item);
                    AdjustOrderV1Req.SubComponentsInfo subComponentsInfo = new AdjustOrderV1Req.SubComponentsInfo();
                    // 子成分的未还金额v2
                    subComponentsInfo.setSubWarrantyFeeIn(billClientProxy.subUnpaidAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_IN));
                    subComponentsInfo.setSubWarrantyFeeOut(billClientProxy.subUnpaidAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_OUT));
                    // 子成分的调账金额v2
                    subComponentsInfo.setAdjustDownSubWarrantyFeeIn(billClientProxy.subAdjAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_IN));
                    subComponentsInfo.setAdjustDownSubWarrantyFeeOut(billClientProxy.subAdjAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_OUT));
                    planInfoV1.setSubComponentsInfo(subComponentsInfo);
                }
                orderInfoV1.getPlanInfo().add(planInfoV1);
            }
            orderInfoV1s.add(orderInfoV1);
        }
        return orderInfoV1s;
    }


    /**
     * 调增组装参数，无调账规则
     *
     * @param reserveReq
     * @param itemFeign
     * @return
     */
    public AdjustOrderV1Req.OrderInfoV1 buildOrder(ReserveAccountAdjustTrialReq reserveReq,
                                                   LoanInfoNewItemFeign itemFeign) {
        /**
         * 子成分双保费只能查询TnqBillClientV2的接口返回，因外部调用链路太多，改动太多，一下子切换到TnqBillClientV2可能有风险，先在这里做兼容
         */
        // 分期
        List<String> termIdCollect = itemFeign.getTermList().stream().map(LoanTermNewItemFeign::getTermId).distinct().collect(Collectors.toList());

        // 订单信息
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = tnqBillClientProxy.findByBillsV2(Collections.singletonList(reserveReq.getStageOrderNo()), RangeType.T)
                .getLoanList().get(0);
        List<LoanTermNewItemFeignV2> termList = loanInfoNewItemFeignV2.getTermList();
        List<String> subComponentType = loanInfoNewItemFeignV2.getSubComponentType();
        // 过滤后的分期号
        List<LoanTermNewItemFeignV2> filterV2 = termList.stream()
                .filter(infoNewItemFeignV2 -> termIdCollect.contains(infoNewItemFeignV2.getTermId()))
                .collect(Collectors.toList());
        log.info("过滤后的分期 = {}", JSON.toJSONString(filterV2));

        AdjustOrderV1Req.OrderInfoV1 orderInfoV1 = new AdjustOrderV1Req.OrderInfoV1();
        orderInfoV1.setOrderNo(reserveReq.getStageOrderNo());
        orderInfoV1.setPlanInfo(Lists.newArrayList());
        for (LoanTermNewItemFeignV2 item : filterV2) {
            AdjustOrderV1Req.PlanInfoV1 planInfoV1 = new AdjustOrderV1Req.PlanInfoV1();
            planInfoV1.setStagePlanNo(item.getTermId());
            planInfoV1.setStageNo(Integer.valueOf(item.getTermNo()));
            planInfoV1.setRepaymentDate(item.getPmtDueDate());

            Map<BnpTypeEnum, LoanBnpNewItemFeignV2> bnpMap = billClientProxy.bnpMapV2(item);

            planInfoV1.setFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.INTEREST));
            planInfoV1.setInterest(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.PENALTY));
            planInfoV1.setLateFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.LATE_FEE));
            planInfoV1.setWarrantyFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.GUARANTEE_FEE));
            planInfoV1.setEarlySettleFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.ADV_SETTLE_FEE));

            planInfoV1.setAdjustDownTotalFee(reverse(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.INTEREST)));
            planInfoV1.setAdjustDownTotalInterest(reverse(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.PENALTY)));
            planInfoV1.setAdjustDownTotalLateFee(reverse(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.LATE_FEE)));
            planInfoV1.setAdjustDownTotalWarrantyFee(reverse(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.GUARANTEE_FEE)));
            planInfoV1.setAdjustDownTotalEarlySettleFee(reverse(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.ADV_SETTLE_FEE)));

            // 是否有担保费子成分
            if (CollectionUtils.isNotEmpty(subComponentType) && subComponentType.contains(BnpTypeEnum.GUARANTEE_FEE.getBnpType())) {
                Map<SubBnpTypeEnum, LoanSubBnpNewItemFeign> subBnpMap = billClientProxy.subBnpMapV2(item);
                AdjustOrderV1Req.SubComponentsInfo subComponentsInfo = new AdjustOrderV1Req.SubComponentsInfo();
                // 子成分的未还金额v2
                subComponentsInfo.setSubWarrantyFeeIn(billClientProxy.subUnpaidAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_IN));
                subComponentsInfo.setSubWarrantyFeeOut(billClientProxy.subUnpaidAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_OUT));
                // 子成分的调账金额v2
                subComponentsInfo.setAdjustDownSubWarrantyFeeIn(billClientProxy.subAdjAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_IN));
                subComponentsInfo.setAdjustDownSubWarrantyFeeOut(billClientProxy.subAdjAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_OUT));
                planInfoV1.setSubComponentsInfo(subComponentsInfo);
            }
            orderInfoV1.getPlanInfo().add(planInfoV1);
        }
        return orderInfoV1;
    }


    /**
     * 调账组装参数-客户纬度
     *
     * @param capitalRuleRespBo 被资金规则命中的分期和成分
     * @return
     */
    public List<AdjustOrderV1Req.OrderInfoV1> buildOrderByCustomer(DirectionEnum directionEnum,
                                                                   TnqBillRespFeignV2 respFeignV2,
                                                                   RepayReverseAdjustRuleBo adjustRule,
                                                                   CapitalRuleRespBo capitalRuleRespBo) {
        // 收集不能调账的分期-成分
        List<Map<String, ComponentsEnum>> maps = capitalRuleRespByPlanCollect(capitalRuleRespBo);

        boolean isDown = DirectionEnum.DOWN.name().equals(directionEnum.name());
        List<AdjustOrderV1Req.OrderInfoV1> orderInfoV1Req = com.google.common.collect.Lists.newArrayList();
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : respFeignV2.getLoanList()) {
            List<LoanTermNewItemFeignV2> termList = loanInfoNewItemFeignV2.getTermList();
            // 子成分类型列表-兼容双保费订单
            List<String> subComponentType = loanInfoNewItemFeignV2.getSubComponentType();

            AdjustOrderV1Req.OrderInfoV1 orderInfoV1 = new AdjustOrderV1Req.OrderInfoV1();
            orderInfoV1.setOrderNo(loanInfoNewItemFeignV2.getBillNo());
            orderInfoV1.setPlanInfo(Lists.newArrayList());
            orderInfoV1.setLendDate(loanInfoNewItemFeignV2.getApplyTime());
            for (LoanTermNewItemFeignV2 item : termList) {
                AdjustOrderV1Req.PlanInfoV1 planInfoV1 = new AdjustOrderV1Req.PlanInfoV1();
                planInfoV1.setStagePlanNo(item.getTermId());
                planInfoV1.setStageNo(Integer.valueOf(item.getTermNo()));
                planInfoV1.setRepaymentDate(item.getPmtDueDate());

                Map<BnpTypeEnum, LoanBnpNewItemFeignV2> bnpMap = billClientProxy.bnpMapV2(item);

                planInfoV1.setFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.INTEREST));
                planInfoV1.setInterest(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.PENALTY));
                planInfoV1.setLateFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.LATE_FEE));
                planInfoV1.setWarrantyFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.GUARANTEE_FEE));
                planInfoV1.setEarlySettleFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.ADV_SETTLE_FEE));
                planInfoV1.setAmcFee(billClientProxy.unpaidAmtV2(bnpMap, BnpTypeEnum.AMC_FEE));

                planInfoV1.setAdjustDownTotalFee(convertReverse(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.INTEREST), isDown));
                planInfoV1.setAdjustDownTotalInterest(convertReverse(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.PENALTY), isDown));
                planInfoV1.setAdjustDownTotalLateFee(convertReverse(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.LATE_FEE), isDown));
                planInfoV1.setAdjustDownTotalWarrantyFee(convertReverse(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.GUARANTEE_FEE), isDown));
                planInfoV1.setAdjustDownTotalEarlySettleFee(convertReverse(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.ADV_SETTLE_FEE), isDown));
                planInfoV1.setAdjustDownTotalAmcFee(convertReverse(billClientProxy.adjAmtV2(bnpMap, BnpTypeEnum.AMC_FEE), isDown));

                // 调减规则
                if (isDown) {
                    List<RepayReverseAdjustComponentRuleBo> componentRuleBos = adjustRule.findAdjustRule(item.getExceedStatus());
                    // 组装分期成分调减百分比，同时过滤不能调账的分期成分
                    List<AdjustOrderV1Req.PlanAdjustComponentV1> planAdjustComponentV1s = planAdjustComponentByCustomer(componentRuleBos, item.getTermId(), maps);
                    if(CollectionUtils.isEmpty(planAdjustComponentV1s)){
                        log.info("buildOrderByCustomer(), 订单号 = {}, 分期 = {}， 过滤资金规则后没有可调成分",
                                loanInfoNewItemFeignV2.getBillNo(), item.getTermId());
                        continue;
                    }
                    planInfoV1.setPlanAdjustComponentV1s(planAdjustComponentV1s);
                }
                // 是否有担保费子成分
                if (CollectionUtils.isNotEmpty(subComponentType) &&
                        subComponentType.contains(BnpTypeEnum.GUARANTEE_FEE.getBnpType())) {
                    Map<SubBnpTypeEnum, LoanSubBnpNewItemFeign> subBnpMap = billClientProxy.subBnpMapV2(item);
                    AdjustOrderV1Req.SubComponentsInfo subComponentsInfo = new AdjustOrderV1Req.SubComponentsInfo();
                    // 子成分的未还金额v2
                    subComponentsInfo.setSubWarrantyFeeIn(billClientProxy.subUnpaidAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_IN));
                    subComponentsInfo.setSubWarrantyFeeOut(billClientProxy.subUnpaidAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_OUT));
                    // 子成分的调账金额v2
                    subComponentsInfo.setAdjustDownSubWarrantyFeeIn(billClientProxy.subAdjAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_IN));
                    subComponentsInfo.setAdjustDownSubWarrantyFeeOut(billClientProxy.subAdjAmtV2(subBnpMap, SubBnpTypeEnum.GUARANTEE_FEE_OUT));
                    planInfoV1.setSubComponentsInfo(subComponentsInfo);
                }
                orderInfoV1.getPlanInfo().add(planInfoV1);
            }
            orderInfoV1Req.add(orderInfoV1);
        }
        return orderInfoV1Req;
    }



    /**
     * 组装分期成分调减百分比
     *
     * @param ruleBos
     * @return
     */
    public List<AdjustOrderV1Req.PlanAdjustComponentV1> planAdjustComponentV1s(List<RepayReverseAdjustComponentRuleBo> ruleBos) {
        return ruleBos.stream().map(it -> new AdjustOrderV1Req.PlanAdjustComponentV1(it.getComponent(), it.getPercent())).collect(Collectors.toList());
    }

    /**
     * 组装分期成分调减百分比，同时过滤不能调账的分期成分-客户维度
     *
     * @param ruleBos
     * @param maps    不能调账的分期-成分
     * @return
     */
    public List<AdjustOrderV1Req.PlanAdjustComponentV1> planAdjustComponentByCustomer(List<RepayReverseAdjustComponentRuleBo> ruleBos,
                                                                                      String stagePlanNo,
                                                                                      List<Map<String, ComponentsEnum>> maps) {
        List<RepayReverseAdjustComponentRuleBo> ruleBosNew = new ArrayList<>(ruleBos);
        if (CollectionUtils.isNotEmpty(maps)) {
            for (Map<String, ComponentsEnum> map : maps) {
                ComponentsEnum componentsEnum = map.get(stagePlanNo);
                if (Objects.nonNull(componentsEnum)) {
                    ruleBosNew.removeIf(v -> componentsEnum.name().equals(v.getComponent().name()));
                }
            }
        }
        if (CollectionUtils.isNotEmpty(ruleBosNew)) {
            return ruleBosNew.stream()
                    .map(it -> new AdjustOrderV1Req.PlanAdjustComponentV1(it.getComponent(), it.getPercent()))
                    .collect(Collectors.toList());
        }
        return null;
    }


    public static int reverse(int adjAmt) {
        return -adjAmt;
    }

    public int convertReverse(int adjAmt, boolean isDown) {
        if (isDown) {
            return adjAmt;
        }
        return reverse(adjAmt);
    }

    /**
     * 收集不能调账的分期-成分
     *
     * @param capitalRuleRespBo
     */
    private List<Map<String, ComponentsEnum>> capitalRuleRespByPlanCollect(CapitalRuleRespBo capitalRuleRespBo) {
        List<Map<String, ComponentsEnum>> stringComponentsEnumMap = Lists.newArrayList();
        if (Objects.isNull(capitalRuleRespBo) || CollectionUtils.isEmpty(capitalRuleRespBo.getOrderList())) {
            return stringComponentsEnumMap;
        }
        capitalRuleRespBo.getOrderList().removeIf(v -> CollectionUtils.isEmpty(v.getAdjustPlanList()));
        if(CollectionUtils.isEmpty(capitalRuleRespBo.getOrderList())){
            return stringComponentsEnumMap;
        }
        List<CapitalRuleRespBo.AdjustOrder.AdjustPlan> adjustPlanCollect = capitalRuleRespBo.getOrderList().stream()
                .map(CapitalRuleRespBo.AdjustOrder::getAdjustPlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(adjustPlanCollect)) {
            return stringComponentsEnumMap;
        }

        for (CapitalRuleRespBo.AdjustOrder.AdjustPlan adjustPlan : adjustPlanCollect) {
            if (CollectionUtils.isEmpty(adjustPlan.getAdjustComponentList())) {
                continue;
            }
            for (CapitalRuleRespBo.AdjustOrder.AdjustComponent adjustComponent : adjustPlan.getAdjustComponentList()) {
                Boolean capitalRuleNotAdjust = adjustComponent.getCapitalRuleNotAdjust();
                if (Objects.nonNull(capitalRuleNotAdjust) && capitalRuleNotAdjust) {
                    Map<String, ComponentsEnum> map = new HashMap<>();
                    map.put(adjustPlan.getStagePlanNo(), adjustComponent.getComponents());
                    stringComponentsEnumMap.add(map);
                }
            }
        }
        return stringComponentsEnumMap;
    }

}
