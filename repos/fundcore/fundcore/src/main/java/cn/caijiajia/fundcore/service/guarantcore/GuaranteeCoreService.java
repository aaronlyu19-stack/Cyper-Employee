package cn.caijiajia.fundcore.service.guarantcore;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.guaranteecore.common.req.BankPlanTrialReq;
import cn.caijiajia.guaranteecore.common.req.BankTrialReq;
import cn.caijiajia.guaranteecore.common.req.GuaranteeComponentCalculateReq;
import cn.caijiajia.guaranteecore.common.req.GuaranteeInfoReq;
import cn.caijiajia.guaranteecore.common.resp.BankPlanTrialResp;
import cn.caijiajia.guaranteecore.common.resp.GuaranteeComponentCalculateResp;
import cn.caijiajia.guaranteecore.common.resp.GuaranteeOrderInfoResp;
import cn.caijiajia.guaranteecore.feignclient.GuaranteeBizFeignClient;
import com.google.common.base.Strings;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author 黄士民
 * @date 2025/8/13 16:02
 */
@Service
public class GuaranteeCoreService {

    @Autowired
    private GuaranteeBizFeignClient guaranteeBizFeignClient;

    @Autowired
    private RepayPlanService repayPlanService;

    /**
     * 找到中禾信的担保公司
     */
    private static String GUARANTEE_ZHX_KEYWORD = "中禾信";

    /**
     * 中禾信key
     */
    private static String GUARANTEE_ZHX = "guaranteeZHX";

    /**
     * 其他担保公司key
     */
    private static String GUARANTEE_OTHER = "guaranteeOther";

    /**
     * 网关参数key值,担保公司的金额信息
     */
    private static String UNION_GUARANTEE_AMT_INFO = "unionGranteeAmountInfo";

    /**
     * 调用融担核心获取订单及分期计划拆分金额
     * @param orderNo 订单号
     * @param stageNos  分期号
     * @return by担保公司分组的订单及分期
     */
    public Map<String, GuaranteeOrderInfoResp> getGuaranteeOrderInfoRespMap(String orderNo, List<Integer> stageNos) {
        GuaranteeInfoReq guaranteeInfoReq = new GuaranteeInfoReq();
        guaranteeInfoReq.setStageOrderNo(orderNo);
        guaranteeInfoReq.setStageNos(stageNos);
        List<GuaranteeOrderInfoResp> guaranteeOrderInfoResp = guaranteeBizFeignClient.queryBanStageOrderInfo(guaranteeInfoReq);
        // 构造map，key:担保公司 value:担保公司金额信息
        Map<String, GuaranteeOrderInfoResp> guaranteeOrderMap = guaranteeOrderInfoResp.stream()
                .collect(Collectors.toMap(
                        GuaranteeOrderInfoResp::getGuaranteeCompany,
                        guaranteeOrderInfo -> guaranteeOrderInfo,
                        (existing, replacement) -> existing
                ));
        return guaranteeOrderMap;
    }

    /**
     * 计算罚息拆分金额
     * @param orderNo 订单号
     * @param stageNo 期次
     * @param repayTrialResp 资方试算结果
     *
     * @return 罚息计算后的拆分金额
     */
    public List<GuaranteeComponentCalculateResp> getGuaranteeComponentCalculateResp(String orderNo, Integer stageNo, RepayTrialResp repayTrialResp) {
        GuaranteeComponentCalculateReq guaranteeComponentCalculateReq = new GuaranteeComponentCalculateReq();
        guaranteeComponentCalculateReq.setStageOrderNo(orderNo);

        List<GuaranteeComponentCalculateReq.GuaranteePlanReq> calculateGuaranteeList = new ArrayList<>();
        GuaranteeComponentCalculateReq.GuaranteePlanReq calculateGuarantee = new GuaranteeComponentCalculateReq.GuaranteePlanReq();

        calculateGuarantee.setStageNo(stageNo);
        calculateGuarantee.setDuePen(repayTrialResp.getPenaltyInterest().intValue());
        calculateGuaranteeList.add(calculateGuarantee);
        guaranteeComponentCalculateReq.setGuaranteePlanReqs(calculateGuaranteeList);

        return guaranteeBizFeignClient.calculateGuaranteeInterest(guaranteeComponentCalculateReq);
    }

    /**
     * 判断是联合担保还是独立担保
     *
     * @param orderExtendBo 订单扩展信息
     * @return
     */
    public String getZHXCompanyName(OrderExtendBo orderExtendBo) {
        // 获取主担保公司 和 联合担保公司
        String masterGuaranteeCompanyName = orderExtendBo.getMasterGuaranteeCompany();
        String unionGuaranteeCompanyName = orderExtendBo.getUnionGuaranteeCompany();

        String zhxGuaranteeCompanyName = null;
        if (masterGuaranteeCompanyName.contains(GUARANTEE_ZHX_KEYWORD)) {
            zhxGuaranteeCompanyName = masterGuaranteeCompanyName;
        } else if (unionGuaranteeCompanyName.contains(GUARANTEE_ZHX_KEYWORD)) {
            zhxGuaranteeCompanyName = unionGuaranteeCompanyName;
        }

        if (Strings.isNullOrEmpty(zhxGuaranteeCompanyName)) {
            throw new RuntimeException("匹配不到中禾信融担公司");
        }
        return zhxGuaranteeCompanyName;
    }


    /**
     * 融担核心试算
     *
     * @param stageOrder 订单
     * @param repayTrialResp 资方试算结果
     */
    public Map<String, List<BankPlanTrialResp>> guaranteeCoreTrial(StageOrder stageOrder, RepayTrialResp repayTrialResp,Integer stageNo) {
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getId().longValue());

        BankTrialReq bankTrialReq = new BankTrialReq();
        bankTrialReq.setStageOrderNo(stageOrder.getStageOrderNo());
        bankTrialReq.setFund(stageOrder.getFund());
        bankTrialReq.setAssetId(stageOrder.getAssetId());
        bankTrialReq.setTotalStage(stageOrder.getTotalStage());
        bankTrialReq.setPlanTrialReqs(buildPlanTrial(repayPlanItemBos, repayTrialResp, stageNo));

        List<BankPlanTrialResp> trial = guaranteeBizFeignClient.trial(bankTrialReq);
        if (CollectionUtils.isEmpty(trial)) {
            return null;
        }

        // 只需要回购的期次，回购前已结清的期次不需要
        trial.removeIf(resp -> resp.getStageNo() < stageNo);

        return trial.stream().collect(Collectors.groupingBy(BankPlanTrialResp::getGuaranteeCompany));
    }

    /**
     * 构造融担核心分期试算参数
     * @param repayPlanItemBos 资金还款计划
     * @return 试算分期
     */
    private List<BankPlanTrialReq> buildPlanTrial(List<RepayPlanItemBo> repayPlanItemBos, RepayTrialResp repayTrialResp, Integer stageNo) {
        List<BankPlanTrialReq> bankPlanTrialReqs = new ArrayList<>();
        for (RepayPlanItemBo repayPlanItemBo : repayPlanItemBos) {
            BankPlanTrialReq bankPlanTrialReq = new BankPlanTrialReq();
            bankPlanTrialReq.setStagePlanNo(repayPlanItemBo.getStagePlanNo());
            bankPlanTrialReq.setStageNo(repayPlanItemBo.getStageNo());
            bankPlanTrialReq.setDuePrincipal(repayPlanItemBo.getDuePrincipal());

            // 等于回购首期，将资方试算的本息罚放到这里
            if (repayPlanItemBo.getStageNo().equals(stageNo)) {
                bankPlanTrialReq.setDuePrincipal(repayPlanItemBo.getDuePrincipal());
                bankPlanTrialReq.setDueInterest(repayTrialResp.getInterest().intValue());
                bankPlanTrialReq.setDueGuaranteeFee(repayPlanItemBo.getDueCharge());
                bankPlanTrialReq.setDuePen(repayTrialResp.getPenaltyInterest().intValue());
                bankPlanTrialReq.setDuePreFee(repayPlanItemBo.getDueBreachEarlySettle());
            }
            bankPlanTrialReqs.add(bankPlanTrialReq);
        }
        return bankPlanTrialReqs;
    }


    /**
     * 构造融担核心试算信息明细
     * @param bankPlanTrialResp
     * @return
     */
    public HashMap<String, Integer> buildGuaranteeTrialInfo(List<BankPlanTrialResp> bankPlanTrialResp, Integer stageNo) {
        HashMap<String, Integer> componentMap = new HashMap<>(8);
        Integer duePrincipal = bankPlanTrialResp.stream().filter(resp -> resp.getDuePrincipal() != null).mapToInt(BankPlanTrialResp::getDuePrincipal).sum();
        Integer dueInterest = bankPlanTrialResp.stream().filter(resp -> resp.getDueInterest() != null).mapToInt(BankPlanTrialResp::getDueInterest).sum();
        Integer duePen = bankPlanTrialResp.stream().filter(resp -> resp.getDuePen() != null).mapToInt(BankPlanTrialResp::getDuePen).sum();
        Integer dueTotalAmount = bankPlanTrialResp.stream().filter(resp -> resp.getDueTotalAmount() != null).mapToInt(BankPlanTrialResp::getDueTotalAmount).sum();
        // 期次，默认首期
        componentMap.put("stageNo", stageNo);
        // 本金
        componentMap.put(ComponentsEnum.PRINCIPAL.name(), duePrincipal);
        // 利息
        componentMap.put(ComponentsEnum.FEE.name(), dueInterest);
        // 设置罚息
        componentMap.put(ComponentsEnum.INTEREST.name(), duePen);
        // 设置总额
        componentMap.put(ComponentsEnum.AMOUNT.name(), dueTotalAmount);

        return componentMap;
    }
}
