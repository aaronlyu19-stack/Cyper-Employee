package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigRepayConfig;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.AibankdcpOperatorDataBaseService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.OrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeChecker;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Created by zhanghao on 2019/6/13.
 * 说明：检查是否提前还款， 如果在配置fundcore_pre_repay_check_config中对应资方加入了REPAY_ADVANCE，
 * 在用户发生提前还款，会进行校验，并将结果保存在参数传入的resultMap中，如果没有配置，则在提前还款时，抛出异常。
 */
@Slf4j
@Service
public class CheckCommonRepayAdvanceService implements ICommonRepayCheckServiceV2 {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private StandIncomeChecker standIncomeChecker;
    @Autowired
    private AibankdcpOperatorDataBaseService operatorDataBaseService;
    @Autowired
    private OrderQueryService orderQueryService;

    private static final int DAY_28 = 28;
    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        if (stagePlans.size() == 1 && stagePlanService.isRepayAdvance(stagePlans.get(0), bank)) {
            if (islastStage(stagePlans) && checkItems.contains(RepayCheckEnum.LAST_STAGE_REPAY_ADVANCE.toString())) {
                resultMap.putIfAbsent(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);
            } else {
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlans.get(0).getStageOrderNo());
                // 南银发巴历史还款日，客账和资账不同，单独判断，前提当前时间大于28，并且还款计划分期应还日大于28
                if (BankEnum.NYFBCFC.name().equals(bank) && new DateTime().getDayOfMonth() >= DAY_28
                        && stagePlans.stream().anyMatch(localPlan -> new DateTime(localPlan.getRepayDate()).getDayOfMonth() > DAY_28)) {
                    String deductLabel = orderQueryService.getDeductLabel(bank);
                    // 有一个满足直接返回即可，不校验后续逻辑
                    if (stagePlans.stream().anyMatch(plan -> orderQueryService.hitPayment(plan.getStagePlanNo(), deductLabel))) {
                        checkItems.add(RepayCheckEnum.REPAY_ADVANCE.toString());
                        return;
                    }
                }
                if (needRepayAdvanceCheck(stagePlans, stageOrder)) {
                    // 从资金配置中心判断是否支持提前还当期
                    checkConfigRepayAdvance(stageOrder, checkItems, stagePlans.get(0));
                    // DCP 不在灰度内的 不支持提前还当期
                    if (Objects.equals(bank, BankEnum.AIBANKDCP.name()) &&
                            Boolean.TRUE.equals(operatorDataBaseService.isDCPGrayScale(repayReq.getBank(), repayReq.getExt()))) {
                        StagePlan plan = stagePlans.get(0);
                        if (standIncomeChecker.checkInterTemporalRepayAdvance(plan, null)) {
                            throw CommonExceptionFactory.repayAdvanceException;
                        }
                        if (!checkItems.contains(RepayCheckEnum.REPAY_ADVANCE.toString())) {
                            checkItems.add(RepayCheckEnum.REPAY_ADVANCE.toString());
                        }
                    }
                    if (checkItems == null || !checkItems.contains(RepayCheckEnum.REPAY_ADVANCE.toString())) {
                        log.warn("stageOrderNo:{},还款参数:{}, 不能提前还款", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                        throw CommonExceptionFactory.repayAdvanceException;
                    }
                }
                resultMap.putIfAbsent(RepayCheckEnum.REPAY_ADVANCE.toString(), 1);
            }
        }
    }

    private void checkConfigRepayAdvance(StageOrder stageOrder, List<String> checkItems, StagePlan stagePlan) {
        if (repayConfigs.getGrayIncomeNotifyBanks().get(RepayCheckEnum.REPAY_ADVANCE.toString()).contains(stageOrder.getFund())) {
            FundConfigRepayConfig repayConfig = configurationService.getRepayConfig(stageOrder.getFund(), stageOrder.getAssetId());
            Optional.ofNullable(repayConfig).ifPresent(c -> {
                boolean multiRepayAdvanceFlag = standIncomeChecker.checkInterTemporalRepayAdvance(stagePlan, null);
                if (BooleanUtils.isFalse(repayConfig.getRepayControlModule().getEarlyRepay()) && !multiRepayAdvanceFlag) {
                    checkItems.add(RepayCheckEnum.REPAY_ADVANCE.toString());
                }
            });
        }
    }


    private boolean needRepayAdvanceCheck(List<StagePlan> stagePlans, StageOrder stageOrder) {
        try {
            if (stageOrder != null && AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(stageOrder.getAssetId()) && BankEnum.FMBANK.toString().equals(stageOrder.getFund())) {
                return false;
            }
        } catch (Exception e) {
            log.warn("提前还款检查参数获取异常", e);
        }
        return true;
    }

    public boolean islastStage(List<StagePlan> stagePlans) {
        if (stagePlans.size() == 1) {
            StagePlan stagePlan = stagePlans.get(0);
            return stagePlan.getStageNo().intValue() == stagePlan.getTotalStage();
        } else {
            return false;
        }
    }
}
