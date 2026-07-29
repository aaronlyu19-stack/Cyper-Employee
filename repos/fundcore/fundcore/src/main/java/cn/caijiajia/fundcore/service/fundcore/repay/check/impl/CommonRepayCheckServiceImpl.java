package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.repayrule.RepayRuleDetail;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.obtaindata.SparklingStrategyTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SparklingStrategyService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.ASSET_ID;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.BANK;

/**
 * Created by zhanghao on 2019/6/14.
 */
@Slf4j
@Service
public class CommonRepayCheckServiceImpl implements IRepayCheckServiceV2, ApplicationContextAware {
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private StageService stageService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private SparklingStrategyService sparklingStrategyService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public Map<String, Integer> check(String bank, List<RepayReq.StagePlanBo> plans, Integer repayTotalAmount) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlansByOrderNoAndStageNo(plans);
        // 参数验证
        preRepayCheck(plans, stagePlans);
        // 获取预还款的检查项
        List<String> checkItems = Optional.ofNullable(repayConfigs.getPreRepayCheckConfig().get(bank)).orElseGet(ArrayList::new);
        // 这边后续都直接读取sparkling，不再confplus配置。
        if (CollectionUtils.isEmpty(checkItems)) {
            // 如果confplus配置的校验为空，从sparkling取
            StageOrder stageOrder = stageService.queryStageOrderByStageOrderNo(plans.get(0).getStageOrderNo());
            checkItems = getCheckItems(bank, stageOrder.getAssetId());
            // 灵活还款
            anyRepayCheck(stageOrder.getAssetId(), bank, repayTotalAmount, plans);
        }
        // 获取所有的还款校验类CheckNeedRepayTrailServiceImpl
        Map<String, ICommonRepayCheckServiceV2> repayCheckMap = applicationContext.getBeansOfType(ICommonRepayCheckServiceV2.class);
        List<ICommonRepayCheckServiceV2> repayCheckList = Lists.newArrayList(repayCheckMap.values());
        repayCheckList.sort(Comparator.comparing(ICommonRepayCheckServiceV2::priorityOrder));
        Map<String, Integer> resultMap = Maps.newHashMap();
        List<String> finalCheckItems = checkItems;
        repayCheckList.forEach(repayCheckServiceV2 -> repayCheckServiceV2.checkRepay(bank, finalCheckItems, stagePlans, plans, resultMap, null));
        return resultMap;
    }

    /**
     * 检查还款
     *
     * @param bank
     * @param plans
     * @return
     */
    @Override
    public Map<String, Integer> check(String bank, List<RepayReq.StagePlanBo> plans) {
        return check(bank, plans, null);
    }

    private void preRepayCheck(List<RepayReq.StagePlanBo> plans, List<StagePlan> stagePlans) {
        // 校验还款计划不能为空
        checkRepayPlansNotNull(plans);
        // 校验订单是否存在
        checkStageOrderExist(plans.get(0).getStageOrderNo());
        // 校验还款计划是否都存在数据库
        checkRepayPlanSizeEquals(plans, stagePlans);
    }

    private void checkRepayPlansNotNull(List<RepayReq.StagePlanBo> plans) {
        if (CollectionUtils.isEmpty(plans)) {
            throw CommonExceptionFactory.requestValidException;
        }
    }

    private void checkStageOrderExist(String stageOrderNo) {
        if (stageService.queryStageOrderByStageOrderNo(stageOrderNo) == null) {
            throw CommonExceptionFactory.orderNotFoundException;
        }
    }

    private void checkRepayPlanSizeEquals(List<RepayReq.StagePlanBo> plans, List<StagePlan> stagePlans) {
        if (plans.size() != stagePlans.size()) {
            throw CommonExceptionFactory.stagePlanNotFoundException;
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 这边是属于还款交易流程里的check
     *
     * @param repayTransBo 还款流程参数
     * @return
     */
    @Override
    public Map<String, Integer> check(RepayTransBo repayTransBo) {
        // 获取还款检查项
        List<SparklingStrategyOutBo.RepayCheckItem> repayCheckItemList = Optional.ofNullable(repayTransBo.getSparklingStrategyOutBo())
                .map(SparklingStrategyOutBo::getRepayCheckItems)
                .orElse(null);
        List<RepayReq.StagePlanBo> plans = repayTransBo.getRepayReq().getStagePlans();
        List<StagePlan> stagePlans = stagePlanService.getStagePlansByOrderNoAndStageNo(plans);
        // 获取预还款的检查项
        List<String> checkItems = CollectionUtils.isEmpty(repayCheckItemList) ? new ArrayList<>() :
                repayCheckItemList.stream()
                        .filter(SparklingStrategyOutBo.RepayCheckItem::isEnableCheck)
                        .sorted(Comparator.comparing(SparklingStrategyOutBo.RepayCheckItem::getOrder))
                        .map(SparklingStrategyOutBo.RepayCheckItem::getCheckItem)
                        .collect(Collectors.toList());

        // 方便测试环境配置
        if (!EnvUtil.isProd() && repayConfigs.getPreRepayCheckConfig().containsKey(repayTransBo.getBank())) {
            checkItems.addAll(repayConfigs.getPreRepayCheckConfig().get(repayTransBo.getBank()));
        }

        // 检查资方状态和是否超过切扣天数
        checkFundStatusAndGracePeriod(stagePlans, repayTransBo, null);

        // 参数验证
        preRepayCheck(plans, stagePlans);
        String bank = repayTransBo.getBank();

        // 获取所有的还款校验类
        Map<String, ICommonRepayCheckServiceV2> repayCheckMap = applicationContext.getBeansOfType(ICommonRepayCheckServiceV2.class);
        List<ICommonRepayCheckServiceV2> repayCheckList = Lists.newArrayList(repayCheckMap.values()).stream()
                .sorted(Comparator.comparing(ICommonRepayCheckServiceV2::priorityOrder))
                .collect(Collectors.toList());
        Map<String, Integer> resultMap = new HashMap<>(16);
        repayCheckList.forEach(repayCheckServiceV2 -> repayCheckServiceV2.checkRepay(bank, checkItems, stagePlans, plans, resultMap, repayTransBo.getRepayReq()));
        // 这边还要增加一个资金配置中心的校验

        return resultMap;
    }


    private void checkFundStatusAndGracePeriod(List<StagePlan> stagePlans, RepayTransBo repayTransBo, RepayRule repayRule) {
        TransLog log = transLogService.getTransLogNoBlobByBizSerial(repayTransBo.getBizSerial());

        // 南京银行灵活还款，回购后，上游还款需要跳过该校验
        if (BankEnum.NJBANK.name().equals(repayTransBo.getBank()) && AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId())) {
            return;
        }

        if (stagePlans.stream().anyMatch(plan -> StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus())) && (log != null && TransType.REPAY.name().equals(log.getTransType()))) {
            throw CommonExceptionFactory.fundStatusIsPayoff;
        }
    }

    private List<String> getCheckItems(String bank, String assetId) {
        // 数据输入项，与远程决策有关
        Map<String, Object> factsMap = new HashMap<>(8);
        factsMap.put(BANK, bank);
        factsMap.put(ASSET_ID, assetId);
        return sparklingStrategyService.getRepayCheckItems(SparklingStrategyTransBo.build().
                setBank(bank)
                .setBizSupport(BizSupportEnum.REPAY)
                .setFacts(factsMap));
    }

    private void anyRepayCheck(String assetId, String bank, Integer repayTotalAmt, List<RepayReq.StagePlanBo> plans) {
        if (!AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(assetId) || CollectionUtils.isEmpty(plans)) {
            return;
        }

        RepayReq.StagePlanBo stagePlanBo = plans.stream().min(Comparator.comparingInt(RepayReq.StagePlanBo::getStage)).get();
        StagePlan stagePlan = stagePlanService.getStagePlanByStage(stagePlanBo.getStageOrderNo(), stagePlanBo.getStage());
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stagePlanBo.getStageOrderNo());
        Integer planTotalAmount = plans.stream().mapToInt(RepayReq.StagePlanBo::getTotalAmount).sum();
        if (stagePlanService.isDueRepay(stagePlans) && repayTotalAmt.compareTo(planTotalAmount) != 0) {
            throw CommonExceptionFactory.duePartRepayException;
        }

        if (BankEnum.FMBANK.name().equals(bank) && stagePlanBo.getStage() > 1) {
            StagePlan preStagePlan = stagePlanService.getStagePlan(stagePlanBo.getStageOrderNo(), stagePlanBo.getStage() - 1);
            if(stagePlanBo.getStage().equals(stagePlan.getTotalStage())){
                if(StagePlanStatusEnum.PAY_OFF.toString().equals(preStagePlan.getHbStatus())
                        && stagePlanService.isDueRepay(Lists.newArrayList(preStagePlan))
                        && repayTotalAmt.compareTo(stagePlan.getPrincipal()) < 0){
                    throw CommonExceptionFactory.duePartRepayException;
                }
            }else {
                if (StagePlanStatusEnum.PAY_OFF.toString().equals(preStagePlan.getHbStatus())
                        && stagePlanService.isDueRepay(Lists.newArrayList(preStagePlan))
                        && repayTotalAmt.compareTo(stagePlan.getTotalAmount()) < 0) {
                    throw CommonExceptionFactory.duePartRepayException;
                }
            }
        }

    }

}
