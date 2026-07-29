package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.obtaindata.SparklingStrategyTransBo;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SparklingStrategyService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.ASSET_ID;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.BANK;


/**
 * 新网银行
 * <p>
 * 不同场景下的返回内容
 * <p>
 * 还款成功后查询     还款试算
 * balanceItems:    当为单期时,本次实际还款成功金额             单期试算时,为本次试算实际应还金额
 * currentItems:    当为单期时，为应还总金额                   单期试算时，为当期应还总金额
 *
 * @author admin
 */
@Slf4j
@Service
@SupportBank(BankEnum.XWBANK)
public class XwbankRepayTrialServiceImpl implements DefaultRepayTrialService {

    private static final String REPAY_BIZSERIAL = "repayBizSerial";
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Autowired
    private SparklingStrategyService sparklingStrategyService;
    @Autowired
    private CommonRepayCheckService commonRepayCheckService;

    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {
        if (commonRepayTrialReq.getExt() != null && commonRepayTrialReq.getExt().containsKey(REPAY_BIZSERIAL)) {
            // 还款明细
            return getRepayInfoResp(commonRepayTrialReq);
        }
        //试算逻辑处理
        return getRepayTrialResp(commonRepayTrialReq);
    }


    private CommonRepayTrialResp getRepayInfoResp(CommonRepayTrialReq commonRepayTrialReq) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(commonRepayTrialReq.getOrderNo());
        String repayBizSerial = commonRepayTrialReq.getExt().get(REPAY_BIZSERIAL).toString();
        TransLog transLog = transLogService.findTransLogByBizSerial(repayBizSerial, TransType.REPAY.name());
        if (transLog == null || StringUtils.isBlank(transLog.getRespInfo())) {
            return null;
        }
        RepayResult repayResult = JSON.parseObject(transLog.getRespInfo(), RepayResult.class);
        if (repayResult.getStatus() != StatusEnum.SUCCESS) {
            return null;
        }
        Map<String, String> repayExts = repayResult.getRepayExts();
        if (MapUtils.isEmpty(repayExts)) {
            return null;
        }
        String repayTrialRespStr = repayExts.get("repayTrialResp");
        if (StringUtils.isBlank(repayTrialRespStr)) {
            return null;
        }
        // 还款成功时使用的还款试算纪录
        RepayTrialResp repayTrialResp = JSON.parseObject(repayTrialRespStr, RepayTrialResp.class);
        return CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                // 新网银行的扣款金额，就是还款试算结果的金额
                .repayAmount(repayTrialResp.getTrialAmount().intValue())
                .bank(commonRepayTrialReq.getBank())
                .balanceItemList(buildBalanceItems(repayTrialResp, stageOrder, transLog.getBeginStage(), transLog.getEndStage()))
                .build();
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItems(RepayTrialResp repayTrialResp, StageOrder stageOrder,
                                                                         int beginStage, int endStage) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        // 实还取还款成功是的还款试算结果，应还取实还
        if (beginStage == endStage) {
            // 单期还款：到期还款，逾期还款
            // 实还
            List<CommonRepayTrialResp.BalanceItem> balanceItems = getBalanceItems(repayTrialResp);
            // 应还 -- 避免出现循环引用$ref，重新new 一个list
            List<CommonRepayTrialResp.BalanceItem> currentItems = copyBalanceItems(balanceItems);
            balanceItemList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
                    .stage(beginStage)
                    .balanceItems(balanceItems)
                    .currentItems(currentItems)
                    .build());
            return balanceItemList;
        }
        // 查询资方还款计划
        List<RepayPlanStoreResult.RepayPlan> fundPlans = commonOrderQueryService.getRepayPlanStoreResult(stageOrder).getPlans();
        Map<Integer, RepayPlanStoreResult.RepayPlan> fundPlanMap = fundPlans.stream()
                .collect(Collectors.toMap(RepayPlanStoreResult.RepayPlan::getStageNo, Function.identity()));
        // 除提前结清首期外，剩余期数本金和
        int exceptFirstPrincipalTotal = getPrincipleTotalAfterStage(fundPlans, beginStage);
        // 提前结清
        for (int i = beginStage; i <= endStage; i++) {
            RepayPlanStoreResult.RepayPlan fundPlan = fundPlanMap.get(i);
            // 实还
            List<CommonRepayTrialResp.BalanceItem> balanceItems = new ArrayList<>();
            if (i == beginStage) {
                // 首期
                // 实还
                int totalAmount = repayTrialResp.getTrialAmount().intValue() - exceptFirstPrincipalTotal;
                balanceItems.addAll(Lists.newArrayList(
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.name(), fundPlan.getPrincipal()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.name(), repayTrialResp.getInterest().intValue()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.name(), repayTrialResp.getPenaltyInterest().intValue()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.name(), repayTrialResp.getCompoundInterest().intValue()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.name(), repayTrialResp.getPremium().intValue()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.name(), repayTrialResp.getEarlySettleFee().intValue()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.name(), totalAmount)));
            } else {
                balanceItems.addAll(Lists.newArrayList(
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.name(), fundPlan.getPrincipal()),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.name(), 0),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.name(), 0),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.name(), 0),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.name(), 0),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.name(), 0),
                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.name(), fundPlan.getPrincipal())));
            }
            // 应还 -- 避免出现循环引用$ref，重新new 一个list
            List<CommonRepayTrialResp.BalanceItem> currentItems = copyBalanceItems(balanceItems);
            balanceItemList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
                    .stage(i)
                    .balanceItems(balanceItems)
                    .currentItems(currentItems)
                    .build());
        }
        return balanceItemList;
    }

    private List<CommonRepayTrialResp.BalanceItem> copyBalanceItems(List<CommonRepayTrialResp.BalanceItem> balanceItems) {
        List<CommonRepayTrialResp.BalanceItem> currentItems = new ArrayList<>();
        balanceItems.forEach(v -> {
            CommonRepayTrialResp.BalanceItem balanceItem = CommonRepayTrialResp.BalanceItem.builder()
                    .type(v.getType()).amount(v.getAmount()).build();
            currentItems.add(balanceItem);
        });
        return currentItems;
    }

    private Integer getPrincipleTotalAfterStage(List<RepayPlanStoreResult.RepayPlan> fundPlans,
                                                Integer stageNo) {
        return fundPlans.stream()
                .filter(v -> v.getStageNo() > stageNo)
                .mapToInt(RepayPlanStoreResult.RepayPlan::getPrincipal).sum();
    }

    private List<CommonRepayTrialResp.BalanceItem> getBalanceItems(RepayTrialResp repayTrialResp) {
        return Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayTrialResp.getPrincipal().intValue()),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), repayTrialResp.getInterest().intValue()),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), repayTrialResp.getPenaltyInterest().intValue()),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), repayTrialResp.getCompoundInterest().intValue()),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), repayTrialResp.getPremium().intValue()),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), repayTrialResp.getEarlySettleFee().intValue()),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayTrialResp.getTrialAmount().intValue()));
    }


    private CommonRepayTrialResp getRepayTrialResp(CommonRepayTrialReq commonRepayTrialReq) {

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(commonRepayTrialReq.getOrderNo());
        //查询还款试算
        RepayTrialResp repayResult = getRepayTrialInfo(stageOrder, commonRepayTrialReq);
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = buildBalanceItemsByTrial(repayResult, commonRepayTrialReq, stageOrder);
        return CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                .repayAmount(repayResult.getTrialAmount().intValue())
                .bank(commonRepayTrialReq.getBank())
                .balanceItemList(balanceItemList)
                .build();
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemsByTrial(RepayTrialResp repayTrialResp, CommonRepayTrialReq trialReq, StageOrder stageOrder) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        List<Integer> stageNoList = trialReq.getStageNoList();
        if (CollectionUtils.isEmpty(stageNoList)) {
            log.info("CommonRepayTrialReq stageNoList is empty, CommonRepayTrialReq:{}", JSON.toJSONString(trialReq));
            return balanceItemList;
        }
        IntSummaryStatistics summaryStatistics = stageNoList.stream().mapToInt(Integer::intValue).summaryStatistics();
        int maxStageNo = summaryStatistics.getMax();
        int minStageNo = summaryStatistics.getMin();
        if (stageNoList.size() != 1 && maxStageNo != stageOrder.getTotalStage()) {
            log.info("CommonRepayTrialReq 存在多期，但又不是提前结清, CommonRepayTrialReq:{}", JSON.toJSONString(trialReq));
            return balanceItemList;
        }
        return buildBalanceItems(repayTrialResp, stageOrder, minStageNo, maxStageNo);
    }

    private RepayTrialResp getRepayTrialInfo(StageOrder stageOrder, CommonRepayTrialReq req) {
        try {

            JSONObject dataJson = new JSONObject();
            dataJson.put("stageOrder", stageOrder);
            RepayTransBo repayTransBo = RepayTransBo.builder()
                    .bizSupport(BizSupportEnum.REPAY)
                    .bank(req.getBank())
                    .uid(stageOrder.getUid())
                    .orderNo(stageOrder.getStageOrderNo())
                    .requestNo(stageOrder.getTransSerial())
                    .loanNo(stageOrder.getLoanReceiptNo())
                    .stageNoList(req.getStageNoList())
                    .amount(req.getTrialAmount())
                    .sparklingStrategyOutBo(obtainSparklingStrategy(req.getBank(), stageOrder.getAssetId()))
                    .dataJson(dataJson)
                    .build();
            Map<String, Integer> resultMap = new HashMap<>(2);
            if (commonRepayCheckService.isSettleAdvance(repayTransBo)) {
                resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.name(), 1);
            }
            repayTransBo.setResultMap(resultMap);
            RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(),
                    TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
            if (repayTrialResp.getStatus() != StatusEnum.SUCCESS) {
                log.info("bank={}, 还款试算返回异常, stageOrderNo={},", req.getBank(), stageOrder.getStageOrderNo());
                throw CommonExceptionFactory.systemException;
            }
            return repayTrialResp;
        } catch (Exception e) {
            log.warn("bank={}, 还款试算返回异常, stageOrderNo={},", req.getBank(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }

    private SparklingStrategyOutBo obtainSparklingStrategy(String bank, String assetId) {
        // 数据输入项，与远程决策有关
        Map<String, Object> factsMap = new HashMap<>(4);
        factsMap.put(BANK, bank);
        factsMap.put(ASSET_ID, assetId);
        return sparklingStrategyService.obtainSparklingStrategy(
                SparklingStrategyTransBo.build().
                        setBank(bank)
                        .setBizSupport(BizSupportEnum.REPAY)
                        .setFacts(factsMap));
    }

}
