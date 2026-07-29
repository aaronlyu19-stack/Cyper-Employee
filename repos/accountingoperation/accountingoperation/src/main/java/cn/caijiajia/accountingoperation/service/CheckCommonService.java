package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountentry.common.util.JsonUtil;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineProcessExt;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayConfig;
import cn.caijiajia.accountingoperation.bo.trail.TrailCommonResp;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.SplitFactBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.integration.ConfigProxy;
import cn.caijiajia.accountingoperation.service.repayreserve.HandleOfflineReserveRepayProcessService;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.feecalculator.common.constant.TrialModeEnum;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayfront.common.req.RepaymentCheckReq;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;
import cn.caijiajia.repayfront.common.vo.RefusedRepayPlanVo;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.caijiajia.repayfront.feignclient.RepayFrontFeignClient;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CheckCommonService {

    @Autowired
    private NewTrialService newTrialService;

    @Autowired
    private RepayFrontFeignClient repayFrontFeignClient;

    @Autowired
    private RepayFeignClient repayFeignClient;
    @Autowired
    private ProductConfigService productConfigService;

    @Autowired
    private Configs configs;

    @Autowired
    private ConfigProxy configProxy;
    public List<RepayOrderVo> partialRepaymentCheck(Map<String, OrdersInfo> orders, int repayAmount, List<String> needCheckBank, RepayWay repayWay) {
        List<OrdersInfo> orderList = orders.values().stream().collect(Collectors.toList());
        String uid = orderList.get(0).getUid();

        RepayTrialResp firstTry = newTrialService.submitRepayTrial(uid, orderList, Integer.MAX_VALUE);

        RepayTrialResp secondTry = newTrialService.submitRepayTrial(uid, orderList, repayAmount);

        Map<String, RepayTrialResp.StageRepayTrial> firstMap = firstTry.getPlanRepayTrialList().stream()
                .collect(Collectors.toMap(RepayTrialResp.StageRepayTrial::getStagePlanNo, Function.identity()));

        Map<String, List<RepayTrialResp.StageRepayTrial>> secondMap = secondTry.getPlanRepayTrialList().stream()
                .collect(Collectors.groupingBy(RepayTrialResp.StageRepayTrial::getStageOrderNo));

        List<RepayOrderVo> repayOrderVoList = new ArrayList<>();
        secondMap.forEach((k, v) -> {
            OrdersInfo ordersInfo = orders.get(k);
            if (needCheckBank.contains(ordersInfo.getBank())) {
                RepayOrderVo vo = new RepayOrderVo();
                vo.setUid(ordersInfo.getUid());
                vo.setOrderNo(k);
                vo.setAssetId(ordersInfo.getAssetId());
                vo.setBank(ordersInfo.getBank());
                vo.setStagePlanVos(v.stream().map(it -> {
                    StagePlanVo planVo = new StagePlanVo();
                    planVo.setPlanNo(it.getStagePlanNo());
                    planVo.setStageNo(it.getStageNo());
                    planVo.setRepayAmount(it.getPlanRepayAmount()); //实还
                    planVo.setLeftAmount(firstMap.get(it.getStagePlanNo()).getPlanRepayAmount()); //试算的应还
                    return planVo;
                }).collect(Collectors.toList()));
                repayOrderVoList.add(vo);
            }
        });
        callRepayFront(repayWay, repayOrderVoList);
        return repayOrderVoList;
    }

    /**
     * 调用repayFront
     *
     * @param repayWay
     * @param repayOrderVoList
     */
    public void callRepayFront(RepayWay repayWay, List<RepayOrderVo> repayOrderVoList) {
        if (CollectionUtils.isNotEmpty(repayOrderVoList)) {
            RepaymentCheckReq checkReq = RepaymentCheckReq.builder().repayOrderVoList(repayOrderVoList).repayWay(repayWay).build();
            RepaymentCheckResp resp = repayFrontFeignClient.repayCheckV2_0_0(checkReq);
            Checker.checkArgument(resp != null, "调用repay front失败");
            if (!resp.isResult()) {
                String errorMsg = resp.getMsg();
                boolean errorMsgBlank = StringUtils.isBlank(errorMsg);
                StringBuffer msg = new StringBuffer();
                if(!errorMsgBlank){
                    msg.append(errorMsg);
                }
                if (errorMsgBlank && CollectionUtils.isNotEmpty(resp.getRefusedRepayPlanVos())) {
                    Optional<RefusedRepayPlanVo> opt = resp.getRefusedRepayPlanVos().stream()
                            .filter(it -> StringUtils.isNotBlank(it.getMsg()))
                            .findAny();
                    if (opt.isPresent()) {
                        // 抛出命中的提示信息
                        RefusedRepayPlanVo refusedRepayPlanVo = opt.get();
                        msg.append(refusedRepayPlanVo.getMsg());
                        String bank = refusedRepayPlanVo.getBank();
                        String planNo = refusedRepayPlanVo.getPlanNo();
                        if(StringUtils.isNotBlank(bank)){
                            msg.append("，资方：").append(bank);
                        }
                        if(StringUtils.isNotBlank(planNo)){
                            msg.append("，分期号：").append(planNo);
                        }
                    }
                }
                log.warn("repayFront校验未通过:{}", msg);
                throw new CjjClientException(12001, msg.toString());
            }
        }
    }




    /**
     * 调用试算
     *
     * @param uid
     * @param respFeign
     * @param planNoList  分期号
     * @param repayAmount 实还金额
     * @return
     */
    public List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> getTrialResult(String uid,
                                                                                 TNQBillRespFeign respFeign,
                                                                                 List<String> planNoList,
                                                                                 Integer repayAmount) {
        // 调用新的试算方法
        return getTrialResultNew(uid, respFeign, planNoList, repayAmount);
    }

    /**
     * 调用feecalculator试算
     *
     * @param uid
     * @param respFeign
     * @param planNoList  分期号
     * @param repayAmount 还款金额
     * @return
     */
    public List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> getTrialResultNew(String uid,
                                                                                    TNQBillRespFeign respFeign,
                                                                                    List<String> planNoList,
                                                                                    Integer repayAmount) {
        log.info("调用试算新方法getTrialResultNew()");
        List<TrailOrderInfo> requestOrderInfoList = new ArrayList<>();
        List<LoanInfoNewItemFeign> loanList = respFeign.getLoanList();
        Map<String, String> feignMap = loanList.stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, LoanInfoNewItemFeign::getBank));
        Map<String, LoanTermNewItemFeign> stageMap = new HashMap<>();
        int amount = 0;
        Map<String, Integer> leftAmountMap = new HashMap<>();
        // 组装参数
        for (LoanInfoNewItemFeign itemFeign : loanList) {
            List<LoanTermNewItemFeign> termList = itemFeign.getTermList();
            termList.removeIf(t -> !planNoList.contains(t.getTermId()));
            for (LoanTermNewItemFeign it : termList) {
                int leftAmount = it.getBnpList().stream().mapToInt(t -> (Optional.ofNullable(t.getUnpaidAmt())
                        .orElse(BigDecimal.ZERO).intValue())).sum();
                leftAmountMap.put(it.getTermId(), leftAmount);
                amount += leftAmount;
                TrailOrderInfo trailOrderInfo = new TrailOrderInfo();
                trailOrderInfo.setOrderNo(itemFeign.getBillNo());
                trailOrderInfo.setStagePlanNo(it.getTermId());
                requestOrderInfoList.add(trailOrderInfo);
                // 分期信息
                stageMap.put(it.getTermId(), it);
            }
        }
        //amount = (repayAmount == null || repayAmount == 0) ? amount : repayAmount;
        JSONObject extInfo = getExtraInfo(respFeign);
        // 调用feecalculator试算
        TrailCommonResp trailCommonResp = newTrialService.callTrailCommonMethod(requestOrderInfoList, uid, new Date(), repayAmount, extInfo);
        log.info("试算结果：{}", JSON.toJSONString(trailCommonResp));
        // 试算结果校验&过滤
        List<TrailPlanInfoBo> planRepayTrialList = resultFilterAndCheck(requestOrderInfoList, loanList, trailCommonResp);
        // 组装试算返回结果
        return planRepayTrialList.stream().map(p -> {
            // 分期号
            String stagePlanNo = p.getStagePlanNo();
            OfflineRepayReserveTrialResp.TrialResultPlanInfo trialResultPlanInfo = new OfflineRepayReserveTrialResp.TrialResultPlanInfo();
            trialResultPlanInfo.setOrderNo(p.getOrderNo());
            trialResultPlanInfo.setBankName(feignMap.get(p.getOrderNo()));
            trialResultPlanInfo.setPlanNo(p.getStagePlanNo());
            trialResultPlanInfo.setStageNo(Integer.parseInt(stageMap.get(stagePlanNo).getTermNo())); // 期数
            trialResultPlanInfo.setLeftAmount(leftAmountMap.get(p.getStagePlanNo()));
            trialResultPlanInfo.setTotalLeftAmount(p.getTotalLeftAmount());
            trialResultPlanInfo.setRepayAmount(p.getTrailLeftAmount());
            // 本金
            trialResultPlanInfo.setPrincipal(p.getLeftPrincipal());
            // 剩余本金
            trialResultPlanInfo.setLeftPrincipalAfterRepay(p.getLeftPrincipalAfterRepay());
            trialResultPlanInfo.setFee(p.getLeftFee());
            trialResultPlanInfo.setWarrantyFee(p.getLeftWarrantyFee());
            trialResultPlanInfo.setLateFee(p.getLeftLateFee());
            trialResultPlanInfo.setInterest(p.getLeftPentyFee());
            trialResultPlanInfo.setEarlySettleFee(p.getLeftEarlySettleFee());
            trialResultPlanInfo.setAmcFee(p.getLeftAmcFee());
            // 还款日
            trialResultPlanInfo.setRepayDate(stageMap.get(stagePlanNo).getPmtDueDate());
            // 内部担保费
            trialResultPlanInfo.setInLeftWarrantyFee(p.getInLeftWarrantyFee());
            // 外部担保费
            trialResultPlanInfo.setOutLeftWarrantyFee(p.getOutLeftWarrantyFee());
            return trialResultPlanInfo;
        }).collect(Collectors.toList());
    }

    private List<TrailPlanInfoBo> resultFilterAndCheck(List<TrailOrderInfo> requestOrderInfoList, List<LoanInfoNewItemFeign> loanList, TrailCommonResp trailCommonResp) {
        List<TrailPlanInfoBo> planRepayTrialList = trailCommonResp.getTrailPlanInfoBos();
        // 过滤提前还当期试算结果包含调整的分期
        excludeTrialRespAdjustPlan(planRepayTrialList);
        // 订单信息
        Map<String, LoanInfoNewItemFeign> loanInfoNewItemFeignMap = loanList.stream().collect(
                Collectors.toMap(LoanInfoNewItemFeign::getBillNo, e -> e));
        /*
        不包含灵活还款
        - 需校验：响应分期数与提交分期数需相等
        灵活还款
        - 需过滤：只对外展示提交分期，未提交分期算费也会响应，需过滤
         */
        Map<String, TrailOrderInfo> requestPlanInfoMap = requestOrderInfoList.stream().collect(Collectors.toMap(TrailOrderInfo::getStagePlanNo, e -> e));
        List<TrailOrderInfo> freeRepayOrders = requestOrderInfoList.stream().filter(e -> {
            LoanInfoNewItemFeign loanInfoNewItemFeign = loanInfoNewItemFeignMap.get(e.getOrderNo());
            return productConfigService.isFreeRepayProduct(loanInfoNewItemFeign.getProductCd());
        }).collect(Collectors.toList());
        boolean containFreeRepayOrders = CollectionUtils.isNotEmpty(freeRepayOrders);
        if (containFreeRepayOrders) {
            planRepayTrialList = planRepayTrialList.stream().filter(e -> {
                TrailOrderInfo trailOrderInfo = requestPlanInfoMap.get(e.getStagePlanNo());
                return trailOrderInfo != null;
            }).collect(Collectors.toList());
        } else {
            Checker.checkAndThrowException(CollectionUtils.isEmpty(planRepayTrialList)
                || planRepayTrialList.size() != requestOrderInfoList.size(), "试算结果异常!");
        }
        return planRepayTrialList;
    }

    private void excludeTrialRespAdjustPlan(List<TrailPlanInfoBo> planRepayTrialList) {
        boolean flag = configs.getRepayReserveConfigBo().isExcludeTrialRespAdjustPlan();
        if (flag && (CollectionUtils.isNotEmpty(planRepayTrialList))) {
            // 过滤提前还当期试算结果包含调整的分期
            List<TrailPlanInfoBo> adjustTrailPlanInfoBoList = planRepayTrialList.stream().filter(trailPlanInfoBo -> AmountUtil.null2Zero(trailPlanInfoBo.getTrailLeftAmount()) <= 0).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(adjustTrailPlanInfoBoList)) {
                planRepayTrialList.removeAll(adjustTrailPlanInfoBoList);
                log.info("过滤提前还当期试算结果包含调整的分期, adjustTrailPlanInfoBoList{},planRepayTrialList{}",JSON.toJSONString(adjustTrailPlanInfoBoList),  JSON.toJSONString(planRepayTrialList));
            }
        }
    }

    public JSONObject getExtraInfo(TNQBillRespFeign respFeign) {
        // 增加试算扩展字段标识
        String trialMode = getTrialMode(respFeign);
        JSONObject extInfo = new JSONObject();
        extInfo.put(Constants.OFFLINE_APPLY_TRIAL_MODE, trialMode);
        return extInfo;
    }

    /**
     * 试算标识字段，当前逻辑：
     * 1. 众安分润资方线下还款时，均传SHUHE_TRIAL
     * 2.
     *
     * @param respFeign
     * @return
     */
    public String getTrialMode(TNQBillRespFeign respFeign) {
        // 线下还款试算增加特殊标识,强制走数禾试算
        OfflineRepayConfig offlineRepayConfig = configs.getOfflineRepayConfig();
        List<String> loanTrialBanks = offlineRepayConfig.getLoanTrialBanks();
        boolean flag = respFeign.getLoanList().stream().anyMatch(e -> loanTrialBanks.contains(e.getBank()));
        return flag ? TrialModeEnum.SHUHE_TRIAL.name() : TrialModeEnum.NORMAL.name();
    }

    /**
     * 调用repayEngine试算（废弃）建议调用新试算方法getTrialResultNew() 或 NewTrialService.callTrailCommonMethod()
     *
     * @param uid
     * @param respFeign
     * @param planNoList
     * @param repayAmount
     * @return
     */
    @Deprecated
    public List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> getTrialResultOld(String uid,
                                                                                    TNQBillRespFeign respFeign,
                                                                                    List<String> planNoList,
                                                                                    Integer repayAmount) {
        log.info("调用试算旧方法getTrialResultOld()");
        List<LoanInfoNewItemFeign> loanList = respFeign.getLoanList();
        Map<String, String> feignMap = loanList.stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, LoanInfoNewItemFeign::getBank));
        List<RepayTrialReq.StageRepayTrial> stageRepayTrials = new ArrayList<>();
        Map<String, LoanTermNewItemFeign> stageMap = new HashMap<>();
        int amount = 0;
        Map<String, Integer> leftAmountMap = new HashMap<>();
        for (LoanInfoNewItemFeign itemFeign : loanList) {
            List<LoanTermNewItemFeign> termList = itemFeign.getTermList();
            termList.removeIf(t -> !planNoList.contains(t.getTermId()));
            for (LoanTermNewItemFeign term : termList) {
                int leftAmount = term.getBnpList().stream().mapToInt(t -> (Optional.ofNullable(t.getUnpaidAmt())
                        .orElse(BigDecimal.ZERO).intValue())).sum();
                leftAmountMap.put(term.getTermId(), leftAmount);
                amount += leftAmount;
                RepayTrialReq.StageRepayTrial repayTrial = new RepayTrialReq.StageRepayTrial();
                repayTrial.setStageNo(Integer.valueOf(term.getTermNo()));
                repayTrial.setStageOrderNo(itemFeign.getBillNo());
                repayTrial.setStagePlanNo(term.getTermId());
                stageRepayTrials.add(repayTrial);
                // 分期信息
                stageMap.put(term.getTermId(), term);
            }
        }
        amount = (repayAmount == null || repayAmount == 0) ? amount : repayAmount;
        // 调用RE试算
        RepayTrialResp repayTrialResp = trialRequest(stageRepayTrials, amount, uid);
        log.info("试算结果：{}", JsonUtil.toJSONString(repayTrialResp));
        List<RepayTrialResp.StageRepayTrial> planRepayTrialList = repayTrialResp.getPlanRepayTrialList();
        Checker.checkAndThrowException(CollectionUtils.isEmpty(planRepayTrialList)
                || planRepayTrialList.size() != planNoList.size(), "试算结果异常!");
        return planRepayTrialList.stream().map(p -> OfflineRepayReserveTrialResp.TrialResultPlanInfo.builder()
                .planNo(p.getStagePlanNo())
                .orderNo(p.getStageOrderNo())
                .bankName(feignMap.get(p.getStageOrderNo()))
                .principal(p.getPrincipal())
                .fee(p.getFee())
                .interest(p.getInterest())
                .lateFee(p.getLateFee())
                .warrantyFee(p.getWarrantyFee())
                .earlySettleFee(p.getEarlySettleFee())
                .repayAmount(p.getPlanRepayAmount())
                .leftAmount(leftAmountMap.get(p.getStagePlanNo()))
                .stageNo(p.getStageNo())
                .repayDate(stageMap.get(p.getStagePlanNo()).getPmtDueDate())
                .build()).collect(Collectors.toList());
    }


    public RepayTrialResp trialRequest(List<RepayTrialReq.StageRepayTrial> stageRepayTrials, Integer amount, String uid) {
        cn.caijiajia.repayengine.common.req.RepayTrialReq repayTrialReq = new cn.caijiajia.repayengine.common.req.RepayTrialReq();
        repayTrialReq.setUid(uid);
        repayTrialReq.setRepayAmount(amount);
        repayTrialReq.setRepayCategory(RepayCategory.STAGE);
        repayTrialReq.setBizSerial(UUID.randomUUID().toString());
        repayTrialReq.setStageRepayTrialList(stageRepayTrials);
        return repayFeignClient.repayTrial(repayTrialReq);
    }

    /**
     *  拆单后不检查
     * @param ordersInfoList 订单列表
     * @param currentSplitFactBo 拆单信息
     * @param deductTypeEnum 扣款方式
     * @return 是否跳过
     */
    public boolean skipCheckRepayfront(List<OrdersInfo> ordersInfoList, SplitFactBo currentSplitFactBo, RepayWay deductTypeEnum) {
        List<String> channelList = ordersInfoList.stream().map(OrdersInfo::getChannel).distinct().collect(Collectors.toList());
        return skipCheckRepayfront(currentSplitFactBo, deductTypeEnum, channelList);
    }

    /**
     * 拆单后不检查
     * @param currentSplitFactBo 拆单信息
     * @param deductTypeEnum 扣款方式
     * @param channelList 订单列表
     * @return 是否跳过
     */

    public boolean skipCheckRepayfront(SplitFactBo currentSplitFactBo, RepayWay deductTypeEnum, List<String> channelList) {
        if (currentSplitFactBo == null || CollectionUtils.isEmpty(channelList)) {
            return false;
        }
        List<String> manualDeductSplitAndNotCheckChannels = getSplitAndNotCheckChannels(deductTypeEnum);
        return channelList.stream().anyMatch(manualDeductSplitAndNotCheckChannels::contains);
    }

    private List<String> getSplitAndNotCheckChannels(RepayWay deductTypeEnum) {
        if (deductTypeEnum == RepayWay.AO_OFFLINE) {
            return configProxy.getOfflineSplitAndNotCheckChannels();
        } else if (deductTypeEnum == RepayWay.MANUAL_DEDUCT) {
            return configProxy.getManualDeductSplitAndNotCheckChannels();
        }
        return Collections.emptyList();

    }

    /**
     * 跳过检查
     * @param reserveNo 预约单号
     * @param repayWay 还款方式
     * @param splitOrderNoList 拆单订单号
     * @param loanList 订单列表
     * @return 是否跳过
     */
    public boolean skipCheckRepayfront(String reserveNo, RepayWay repayWay, List<String> splitOrderNoList, List<LoanInfoNewItemFeign> loanList) {
        if (StringUtils.isBlank(reserveNo) || CollectionUtils.isEmpty(splitOrderNoList)) {
            return true;
        }
        List<String> channels = loanList.stream().filter(loan -> splitOrderNoList.contains(loan.getBillNo())).map(LoanInfoNewItemFeign::getChannel).distinct().collect(Collectors.toList());
        return skipCheckRepayfront(new SplitFactBo(), repayWay, channels);
    }

    /**
     * 跳过检查
     * @param superiorReserveNo 预约单号
     * @param repayWay 还款方式
     * @param repayReserveProcess 拆单订单号
     * @param loanList 订单列表
     * @return 是否跳过
     */
    public boolean skipCheckRepayfront(String superiorReserveNo, RepayWay repayWay, OfflineRepayReserveProcess repayReserveProcess, List<LoanInfoNewItemFeign> loanList) {
        if (repayReserveProcess == null) {
            return false;
        }
        OfflineProcessExt offlineProcessExt = HandleOfflineReserveRepayProcessService.getOfflineProcessExt(repayReserveProcess.getExtend());
        List<String> splitOrderNoList = Optional.ofNullable(offlineProcessExt).map(OfflineProcessExt::getSplitFactBo).map(SplitFactBo::getOrderList).orElse(null);
        return skipCheckRepayfront(superiorReserveNo, repayWay, splitOrderNoList, loanList);
    }
}