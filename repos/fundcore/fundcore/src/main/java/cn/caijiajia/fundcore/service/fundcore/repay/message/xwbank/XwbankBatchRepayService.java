package cn.caijiajia.fundcore.service.fundcore.repay.message.xwbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author admin
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XWBANK)
public class XwbankBatchRepayService {

    @Autowired
    private Configs configs;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StagePlanService stagePlanService;


    private static final String YES = "1";
    private static final String SETTLE_ADVANCE = "settleAdvance";
    private static final String OVERPAY = "overRepay";
    private static final int TWO = 2;


    public void repayNotify(RepayResult result) {
        if (result == null || StringUtils.isBlank(result.getLoanNo())) {
            log.info("还款明细通知结果result:{}", result);
            return;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(result.getLoanNo());
        if (stageOrder == null) {
            log.info("还款明细查询订单失败stageOrder:{}", result.getLoanNo());
            return;
        }
        result.setOrderNo(stageOrder.getStageOrderNo());
        //检查是否已推送
        TransLogExample batchDeductExample = new TransLogExample();
        batchDeductExample.createCriteria().andSerialNoEqualTo(result.getRepayNo())
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andTransTypeEqualTo(TransType.BATCH_DEDUCT.name())
                .andResultEqualTo(StatusEnum.SUCCESS.name());
        List<TransLog> batchDeductList = transLogService.selectTransLogs(batchDeductExample);
        if (CollectionUtils.isNotEmpty(batchDeductList)) {
            log.info("还款明细通知已推送：{}", result.getRepayNo());
            return;
        }
        if (CollectionUtils.isEmpty(result.getRepayStagePlanList())) {
            result.setRepayStagePlanList(splitStagePlan(result, stageOrder));
        }
        if (CollectionUtils.isEmpty(result.getRepayStagePlanList())) {
            log.info("还款明细为空：{}", result.getRepayNo());
            return;
        }
        if (CollectionUtils.isEmpty(result.getPlanNos())) {
            result.setPlanNos(result.getRepayStagePlanList().stream().map(RepayResult.RepayStagePlan::getStageNo).collect(Collectors.toList()));
        }

        String bizSerial = UUID.randomUUID().toString();
        //业务流推送
        result.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        newPipelineTask(result, bizSerial);
    }

    public void newPipelineTask(RepayResult result, String bizSerial) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        Map<String, Object> bankMap = configs.getBankProperties().get(bank);
        String bsKey = (String) bankMap.get("batchBskey");
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        String resultStr = JSONObject.toJSONString(result);
        NotifyResultBo notifyResultBo = JSONObject.parseObject(resultStr, NotifyResultBo.class);
        log.info("创建同步还款业务流{},{}", JSONObject.toJSONString(result), JSONObject.toJSONString(notifyResultBo));
        bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, notifyResultBo);
    }

    private List<RepayResult.RepayStagePlan> splitStagePlan(RepayResult repayResult, StageOrder stageOrder) {
        List<RepayResult.RepayStagePlan> repayStagePlanList = new ArrayList<>();
        Map<String, String> repayExts = repayResult.getRepayExts();
        String detailStr = repayExts.get("details");
        List<XwbankBatchDeductStageDetail> bankStageList = JSON.parseArray(detailStr, XwbankBatchDeductStageDetail.class);
        if (CollectionUtils.isEmpty(bankStageList)) {
            return repayStagePlanList;
        }
        // 本地还款计划
        List<StagePlan> stagePlanList = getLocalLendingStagePlanList(repayResult.getOrderNo());
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return repayStagePlanList;
        }
        Date repayTime = repayResult.getRepayTime();
        // ====== 不考虑部分还款，实还==应还，实还取批扣请求参数 ========
        if (Objects.equals(repayExts.get(SETTLE_ADVANCE), YES)) {
            // 提前结清；新网提前结清会缩到最后一期
            XwbankBatchDeductStageDetail bankStage = bankStageList.get(0);
            // 提前结清还款总额
            int repayTotal = repayResult.getRepayAmount().intValue();
            return settleAdvance(repayTime, repayTotal, stagePlanList, bankStage);
        }
        if (Objects.equals(repayExts.get(OVERPAY), YES) && bankStageList.size() == TWO) {
            // 逾期提前结清：逾期还款，且资方给的分期数据为2条
            // 资方所给分期：第一条为单期的逾期数据，期数为对应当当期的期数；第二条是提前结清的缩期数据，期数不是真实期数
            return overpaySettleAdvance(repayResult, stagePlanList, bankStageList);
        }
        // 逾期还款，正常还款
        for (XwbankBatchDeductStageDetail bankStage : bankStageList) {
            repayStagePlanList.add(eachStageAssemble(repayTime, bankStage));
        }
        return repayStagePlanList.stream()
                .sorted(Comparator.comparing(RepayResult.RepayStagePlan::getStageNo))
                .collect(Collectors.toList());
    }

    /**
     * 提前结清缩期处理
     *
     * @param repayTime          还款时间
     * @param repayTotal         提前结清还款总额
     * @param localStagePlanList 提前结清对应的本地还款计划
     * @param bankStage          资方提供的提前结清缩期数据
     * @return 拆分处理结果
     */
    private List<RepayResult.RepayStagePlan> settleAdvance(Date repayTime, int repayTotal,
                                                           List<StagePlan> localStagePlanList,
                                                           XwbankBatchDeductStageDetail bankStage) {
        List<RepayResult.RepayStagePlan> repayStagePlanList = new ArrayList<>();
        // 利息
        int interest = yuan2FenInt(bankStage.getInterestAmount());
        // 罚息 = 资方逾期罚息+还款平台罚费
        int penalty = getPenalty(bankStage);
        // 保费
        int premium = yuan2FenInt(bankStage.getParterFee());
        // 针对新网，赋值为提前结清手续费
        int stageRepayFee = yuan2FenInt(bankStage.getRepayEarlvclrFee());
        // 除提前结清首期外，剩余期数本金和
        int exceptFirstPrincipalTotal = getPrincipleTotalAfterStage(localStagePlanList, localStagePlanList.get(0).getStageNo());
        for (int i = 0; i < localStagePlanList.size(); i++) {
            StagePlan stagePlan = localStagePlanList.get(i);
            BigDecimal principal = new BigDecimal(stagePlan.getPrincipal());

            RepayResult.RepayStagePlan repayStagePlan = RepayResult.RepayStagePlan.builder()
                    .stageNo(stagePlan.getStageNo())
                    .repaidTime(repayTime)
                    .build();
            if (i == 0) {
                // 首期实还总额
                int totalAmount = repayTotal - exceptFirstPrincipalTotal;
                repayStagePlan.setRepaidTotalAmt(new BigDecimal(totalAmount));
                repayStagePlan.setRepaidPrinciple(principal);
                repayStagePlan.setRepaidInterest(new BigDecimal(interest));
                repayStagePlan.setRepaidPenalty(new BigDecimal(penalty));
                repayStagePlan.setPremium(new BigDecimal(premium));
                repayStagePlan.setRepaidFee(new BigDecimal(stageRepayFee));
                repayStagePlan.setStageRepayAmount(totalAmount);
                repayStagePlan.setStageRepayPrinciple(principal.intValue());
                repayStagePlan.setStageRepayInterest(interest);
                repayStagePlan.setStageRepayPenalty(penalty);
                repayStagePlan.setStagePremium(premium);
                repayStagePlan.setStageRepayFee(stageRepayFee);
            } else {
                repayStagePlan.setRepaidTotalAmt(principal);
                repayStagePlan.setRepaidPrinciple(principal);
                repayStagePlan.setRepaidInterest(BigDecimal.ZERO);
                repayStagePlan.setRepaidPenalty(BigDecimal.ZERO);
                repayStagePlan.setPremium(BigDecimal.ZERO);
                repayStagePlan.setRepaidFee(BigDecimal.ZERO);
                repayStagePlan.setStageRepayAmount(principal.intValue());
                repayStagePlan.setStageRepayPrinciple(principal.intValue());
                repayStagePlan.setStageRepayInterest(0);
                repayStagePlan.setStageRepayPenalty(0);
                repayStagePlan.setStagePremium(0);
                repayStagePlan.setStageRepayFee(0);
            }
            repayStagePlanList.add(repayStagePlan);
        }
        return repayStagePlanList.stream()
                .sorted(Comparator.comparing(RepayResult.RepayStagePlan::getStageNo))
                .collect(Collectors.toList());
    }

    /**
     * 单期组装，适用于未缩期且期数真实可用的其次
     *
     * @param repayTime 资方还款时间
     * @param bankStage 单期数据
     * @return 单期组装结果
     */
    private RepayResult.RepayStagePlan eachStageAssemble(Date repayTime,
                                                         XwbankBatchDeductStageDetail bankStage) {
        Integer stageNo = Integer.valueOf(bankStage.getTenorNo());
        int totalAmount = yuan2FenInt(bankStage.getTotalAmount());
        int principal = yuan2FenInt(bankStage.getPrincipalAmount());
        // 利息
        int interest = yuan2FenInt(bankStage.getInterestAmount());
        // 保费
        int premium = yuan2FenInt(bankStage.getParterFee());
        // 罚息 = 资方逾期罚息+还款平台罚费
        int stageRepayPenalty = getPenalty(bankStage);
        return RepayResult.RepayStagePlan.builder()
                .stageNo(stageNo)
                .repaidTime(repayTime)
                .repaidTotalAmt(new BigDecimal(totalAmount))
                .repaidPrinciple(new BigDecimal(principal))
                .repaidInterest(new BigDecimal(interest))
                .repaidPenalty(new BigDecimal(stageRepayPenalty))
                .premium(new BigDecimal(premium))
                .repaidFee(BigDecimal.ZERO)
                .stageRepayAmount(totalAmount)
                .stageRepayPrinciple(principal)
                .stageRepayInterest(interest)
                .stageRepayPenalty(stageRepayPenalty)
                .stagePremium(premium)
                .stageRepayFee(0).build();
    }

    /**
     * 逾期提前结清
     * 前提：逾期还款，且资方给的分期数据为2条
     * 资方所给分期：第一条为单期的逾期数据，期数为对应当当期的期数；第二天是提前结清的缩期数据，期数不是真实期数
     *
     * @param repayResult        批扣还款结果
     * @param localStagePlanList 本地所有LENDING的还款计划
     * @param bankStageList      批扣期次数据
     * @return 处理结果集合
     */
    private List<RepayResult.RepayStagePlan> overpaySettleAdvance(RepayResult repayResult,
                                                                  List<StagePlan> localStagePlanList,
                                                                  List<XwbankBatchDeductStageDetail> bankStageList) {
        List<RepayResult.RepayStagePlan> repayStagePlanList = new ArrayList<>();
        // =============== 逾期还款处理 =================
        XwbankBatchDeductStageDetail overpayStageDetail = bankStageList.get(0);
        Date repayTime = repayResult.getRepayTime();
        RepayResult.RepayStagePlan overpayStagePlan = eachStageAssemble(repayTime, overpayStageDetail);
        repayStagePlanList.add(overpayStagePlan);
        // 逾期还款总额
        int overpayStageTotalAmount = yuan2FenInt(overpayStageDetail.getTotalAmount());
        Integer overpayStageNo = Integer.valueOf(overpayStageDetail.getTenorNo());
        // =============== 提前结清缩期处理 ================
        XwbankBatchDeductStageDetail settleAdvanceStage = bankStageList.get(1);
        // 提前结清还款总额 = 还款总额 - 逾期期次还款总额
        int repayTotal = repayResult.getRepayAmount().intValue() - overpayStageTotalAmount;
        // 排除已经处理的逾期期次
        localStagePlanList.removeIf(v -> Objects.equals(v.getStageNo(), overpayStageNo));
        List<RepayResult.RepayStagePlan> settleAdvancePlanList =
                settleAdvance(repayTime, repayTotal, localStagePlanList, settleAdvanceStage);
        repayStagePlanList.addAll(settleAdvancePlanList);
        return repayStagePlanList;
    }

    private int getPenalty(XwbankBatchDeductStageDetail bankStage) {
        // 罚息 = 资方逾期罚息+还款平台罚费
        return yuan2FenInt(bankStage.getPenaltyIntAmount())
                + yuan2FenInt(bankStage.getParnerOverPayFee());
    }

    private List<StagePlan> getLocalLendingStagePlanList(String orderNo) {
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        return stagePlanList.stream()
                .sorted(Comparator.comparing(StagePlan::getStageNo))
                .filter(stagePlan -> StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus()))
                .collect(Collectors.toList());
    }

    private Integer getPrincipleTotalAfterStage(List<StagePlan> stagePlanList,
                                                Integer stageNo) {
        return stagePlanList.stream()
                .filter(v -> v.getStageNo() > stageNo)
                .mapToInt(StagePlan::getPrincipal).sum();
    }

    private int yuan2FenInt(String yuan) {
        if (StringUtils.isBlank(yuan)) {
            return 0;
        }
        return new BigDecimal(yuan).movePointRight(2).intValue();
    }

}
