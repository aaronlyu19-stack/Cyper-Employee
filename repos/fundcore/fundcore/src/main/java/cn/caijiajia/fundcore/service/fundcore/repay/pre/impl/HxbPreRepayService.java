package cn.caijiajia.fundcore.service.fundcore.repay.pre.impl;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.RepayDimensionEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.loan.LoanClient;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.fundcore.repay.pre.IPreRepayService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.StagePlanStatusHelper;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.enums.TransType.INCOME;
import static java.util.stream.Collectors.toSet;

/**
 * Created by wangzhiwei on 2019/10/17.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.FUQIHXB)
public class HxbPreRepayService implements IPreRepayService {

    public static final String CLAIM_MARK = "1";

    @Autowired
    private IRepayCheckServiceV2 repayCheckService;
    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Resource
    private StagePlanService stagePlanService;
    @Resource
    private LoanClient loanClient;
    @Autowired
    private TransLogMapper transLogMapper;
    @Resource
    private StageOrderService stageOrderService;

    @Override
    public PreRepayResp preRepayHandle(PreRepayReq req) {
        List<RepayReq.StagePlanBo> plans = req.getStagePlans();
        try {
            Map<String, Integer> checkResult = repayCheckService.check(req.getBank(), plans);
            String stageOrderNo = req.getStagePlans().get(0).getStageOrderNo();
            Boolean isClaim = false;
            if (!isPackageRepay(req)) {
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
                isClaim = CLAIM_MARK.equals(stageOrder.getLoanOrg()) || stagePlanService.inLimitTime(stageOrderNo);
            }
            Integer bankAmount = getRepayAmount(req);
            if (bankAmount > req.getRepayTotal()) {
                bankAmount = req.getRepayTotal();
            }
            return PreRepayResp.builder()
                    .canSplit(isClaim)
                    .channel(RepayChannelEnum.PAYMENT)
                    .repayDimensionEnum(RepayDimensionEnum.ORDER)
                    .repayAmount(req.getRepayTotal())
                    .bankAmount(bankAmount)
                    .shuheAmount(req.getRepayTotal() - bankAmount)
                    .isClaim(isClaim)
                    .build();
        } catch (Exception e) {
            log.warn("preRepay返回异常，req{}", JSONObject.toJSONString(req), e);
            throw e;
        }
    }

    /**
     * 判断是否多订单还款
     *
     * @param req
     * @return
     */
    private boolean isPackageRepay(PreRepayReq req) {
        Set<String> orderNos = req.getStagePlans().stream().map(RepayReq.StagePlanBo::getStageOrderNo).collect(toSet());
        return orderNos.size() > 1;
    }

    private Integer getRepayAmount(PreRepayReq req) {
        List<RepayReq.StagePlanBo> stagePlanBos = req.getStagePlans();
        RepayType repayType = repayType(req.getStagePlans());
        Boolean partRepay = isPartRepay(req);
        return repayType.bankAmount(req, partRepay);
    }

    private Boolean isPartRepay(PreRepayReq req) {
        Integer actualTotal = 0;
        List<RepayReq.StagePlanBo> stagePlanBos = req.getStagePlans();
        stagePlanBos.sort(Comparator.comparingInt(RepayReq.StagePlanBo::getStage));
        List<Integer> stages = Lists.newArrayList(Collections2.transform(stagePlanBos, stagePlanBo -> stagePlanBo.getStage()));
        String orderNo = req.getStagePlans().get(0).getStageOrderNo();
        Map<String, String> map = Maps.newHashMap();
        map.put("uid", req.getUid());
        map.put("orderNo", orderNo);
        map.put("includePlan", "true");
        StageOrdersResp stageOrdersResp = loanClient.getLoanOrdersInfo(map);
        List<OrdersInfo.PlanInfo> planInfoList = stageOrdersResp.getOrdersInfoList().get(0).getPlanInfoList();
        for (Integer stage : stages) {
            for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                if (planInfo.getStageNo().equals(stage)) {
                    actualTotal += planInfo.getLeftAmount();
                }
            }
        }
        return !req.getRepayTotal().equals(actualTotal);
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.FUQIHXB;
    }

    public RepayType repayType(List<RepayReq.StagePlanBo> stagePlanBos) {
        //逾期和非逾期应该已经被限制掉了， 判断资方未多期逾期
        String stageOrderNo = stagePlanBos.get(0).getStageOrderNo();
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, stagePlanBos.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()));
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
        // 如果存在逾期还款计划（则全部归还呗）
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (CLAIM_MARK.equals(stageOrder.getLoanOrg()) || stagePlanService.inLimitTime(stageOrderNo)) {
            return ALL_HB;
        }
        if (stagePlanBos.size() == 1) {
            //判断是否逾期
            StagePlan stagePlan = stagePlans.get(0);
            StagePlanStatusHelper stagePlanStatusHelper = StagePlanStatusHelper.valueOf(stagePlan);
            // 资方已结清，则全部分给还呗
            if (stagePlanStatusHelper.fundSettle()) {
                return ALL_HB;
            } else {
                // 上一期还款计划
                StagePlan lowStagePlan = stagePlanService.getStagePlan(stagePlan.getStageOrderNo(), stagePlan.getStageNo() - 1);
                // 本期未到还款日
                if (new DateTime(stagePlan.getRepayDate()).withTimeAtStartOfDay().isAfter(DateTime.now().withTimeAtStartOfDay())) {
                    // 上一期未到还款日
                    if (lowStagePlan != null && new DateTime(lowStagePlan.getRepayDate()).withTimeAtStartOfDay().isAfter(DateTime.now().withTimeAtStartOfDay())) {
                        throw new CjjClientException(1001, "仅支持到期还款");
                    }
                    // 最后一期的提前还款视作提前结清
                    if (stagePlan.getStageNo().equals(stagePlan.getTotalStage())) {
                        return EARLY_SETTLE;
                    } else {
                        // 视作正常还款
                        return NORMAL;
                    }
                }
                // 下一期还款计划
//                StagePlan nextStagePlan = stagePlanService.getStagePlan(stagePlan.getStageOrderNo(), stagePlan.getStageNo() + 1);
//                // 上一期未结清（多期逾期）
//                if (lowStagePlan != null && !StagePlanStatusHelper.valueOf(lowStagePlan).fundSettle()
//                        // or下一期已逾期（多期逾期）
//                        || nextStagePlan != null && new DateTime(nextStagePlan.getRepayDate()).withTimeAtStartOfDay().isBeforeNow()) {
//                    return ALL_HB;
//                } else {
                // 单期逾期
                assert stagePlan.getDamageFee() != null;
                return SIGN_OVER;
//                }
            }
        } else {
            // 多笔还款，确保状态一致
            List<StagePlanStatusHelper> collect = stagePlans.stream().map(StagePlanStatusHelper::valueOf).collect(toSet()).stream().collect(Collectors.toList());
            assert collect.size() == 1;
            // 资方已还款（多笔）
            if (collect.get(0).fundSettle()
                    // or多笔都逾期
                    || new DateTime(stagePlans.get(stagePlans.size() - 1).getRepayDate()).isBefore(DateTime.now().withTimeAtStartOfDay())) {
                return ALL_HB;
            } else {
                return EARLY_SETTLE;
            }
        }
    }

    class RepayType {
        Integer bankAmount(PreRepayReq req, Boolean partRepay) {
            unSupport();
            return 0;
        }

        ;

        protected void unSupport() {
            throw new CjjClientException(4312, "暂不支持这种还款方式");
        }
    }

    RepayType NORMAL = new RepayType() {
        @Override
        Integer bankAmount(PreRepayReq req, Boolean partRepay) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(req.getStagePlans().get(0).getStageOrderNo());
            List<Integer> stages = Lists.newArrayList(Collections2.transform(req.getStagePlans(), stagePlanBo -> stagePlanBo.getStage()));
            if (partRepay) {
                unSupport();
            }
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrder.getStageOrderNo(), stages);
            return stagePlans.get(0).getTotalAmount();
        }
    };

    RepayType ALL_HB = new RepayType() {

        @Override
        Integer bankAmount(PreRepayReq req, Boolean partRepay) {
            List<RepayReq.StagePlanBo> stagePlanBos = req.getStagePlans();
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(stagePlanBos.get(0).getStageOrderNo(), stagePlanBos.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()));
            Set<StagePlanStatusHelper> stagePlanStatusHelpers = Sets.newHashSet(Lists.transform(stagePlans, StagePlanStatusHelper::valueOf));
            if (stagePlanStatusHelpers.size() != 1) {
                unSupport();
            }
//            if (!stagePlanStatusHelpers.iterator().next().fundSettle()
//                    && !stagePlanService.inLimitTime(stagePlanBos.get(0).getStageOrderNo())) {
//                unSupport();
//            }
            return 0;
        }
    };

    RepayType SIGN_OVER = new RepayType() {

        @Override
        Integer bankAmount(PreRepayReq req, Boolean partRepay) {
            if (partRepay) {
                unSupport();
            }

            List<RepayReq.StagePlanBo> stagePlanBos = req.getStagePlans();
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(stagePlanBos.get(0).getStageOrderNo(), stagePlanBos.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()));
            StagePlan stagePlan = stagePlans.get(0);
            return stagePlan.getTotalAmount() >= req.getRepayTotal() ? 0 : stagePlan.getTotalAmount();
        }
    };

    RepayType EARLY_SETTLE = new RepayType() {

        @Override
        Integer bankAmount(PreRepayReq req, Boolean partRepay) {
            //提结清不判断不会还款
            earlySettleLimit(req);
            List<RepayReq.StagePlanBo> stagePlans = req.getStagePlans();
            stagePlans.sort(Comparator.comparing(RepayReq.StagePlanBo::getStage));
            partRepay = stagePlanService.getStagePlans(stagePlans.get(0).getStageOrderNo(), stagePlans.stream()
                    .map(RepayReq.StagePlanBo::getStage)
                    .collect(Collectors.toList())).stream().mapToInt(StagePlan::getPrincipal).sum() > req.getRepayTotal();
            if (partRepay) {
                unSupport();
                ;
            }
            //银行金额是需要有变化的 因为可能存在分账金额 拉去到用户已经还款的全部金 找到全部的还未结清的订单并且记录还款的金额
            Integer amount = 0;
            amount = incomeAmount(stagePlanService.getStagePlanLessStageNo(stagePlans.get(0).getStageOrderNo(), stagePlans.get(0).getStage()));
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(req.getStagePlans().get(0).getStageOrderNo());
            RepayTransBo repayTransBo = RepayTransBo.builder()
                    .bank(stageOrder.getFund())
                    .dataJson(JSONObject.parseObject(JSONObject.toJSONString(stageOrder)))
                    .build();
            return Math.max(fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class)
                    .getTrialAmount().multiply(new BigDecimal(100)).setScale(0, BigDecimal.ROUND_DOWN).intValue() - amount, 0);

        }
    };

    private void earlySettleLimit(PreRepayReq req) {
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(req.getStagePlans().get(0).getStageOrderNo());
        stagePlanList.sort(Comparator.comparing(StagePlan::getStageNo));
        StagePlan stagePlan = stagePlanList.get(0);
        if (!new DateTime(stagePlan.getRepayDate()).isBeforeNow()) {
            throw new CjjClientException(1001, " 抱歉 由于资方限制 首期还款日之前不支持提前结清 ");
        }
        req.getStagePlans().sort(Comparator.comparing(RepayReq.StagePlanBo::getStage));
        RepayReq.StagePlanBo stagePlanBo = req.getStagePlans().get(0);
        stagePlanList.forEach(value -> {
            if (value.getStageNo() < stagePlanBo.getStage() && !StagePlanStatusHelper.valueOf(value).fundSettle()) {
                throw new CjjClientException(1001, " 抱歉 资方系统差异" + value.getStageNo() + "分期还未结清不允许提前结清");

            }
        });
        StagePlan currentPlan = stagePlanService.getCurrentPlan(req.getStagePlans().get(0).getStageOrderNo());
        if (currentPlan != null && currentPlan.getHbStatus().equals(StagePlanStatus.PAY_OFF.toString())) {
            throw new CjjClientException(1001, " 抱歉 由于资方限制 当期已还款不允许提前结清");
        }
    }

    private Integer incomeAmount(List<StagePlan> stagePlans) {
        Integer amount = 0;
        List<Integer> collect = stagePlans.stream().filter(plan -> plan.getFundStatus().equals(StagePlanStatus.LENDING.toString())).map(StagePlan::getStageNo).collect(Collectors.toList());
        //
        if (CollectionUtils.isEmpty(collect)) {
            return 0;
        }
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(stagePlans.get(0).getStageOrderNo()).andTransTypeEqualTo(INCOME.toString());
        List<TransLog> transLogs = transLogMapper.selectByExampleWithBLOBs(transLogExample);
        if (CollectionUtils.isEmpty(transLogs)) {
            return 0;
        }
        for (TransLog transLog : transLogs) {
            if (collect.contains(transLog.getBeginStage())) {
                IncomeNotify incomeNotify = JSONObject.parseObject(transLog.getRespInfo(), IncomeNotify.class);
                amount += incomeNotify.getShuheAmount();
            }
        }
        return amount;

    }
}
