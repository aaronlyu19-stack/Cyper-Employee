package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.entrance;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigRepayConfig;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundcore.bo.obtaindata.SparklingStrategyTransBo;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeHandlerType;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SparklingStrategyService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.BaseStandIncomeNotifyHandler;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.entrance.prefilter.DefaultStandIncomeNotifyPreFilter;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.entrance.prefilter.StandIncomeNotifyPreFilter;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.ASSET_ID;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.BANK;


@Slf4j
@Service
public class StandIncomeNotifyEntranceHandler implements BaseStandIncomeNotifyHandler {

    @Autowired
    protected RepayConfigs repayConfigs;
    @Autowired
    protected CommonConfigs commonConfigs;
    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    protected SparklingStrategyService sparklingStrategyService;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private List<StandIncomeNotifyPreFilter> standIncomeNotifyPreFilters;
    @Autowired
    private DefaultStandIncomeNotifyPreFilter defaultStandIncomeNotifyPreFilter;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected StandIncomeHelper standIncomeHelper;

    @Override
    public boolean support(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        return false;
    }

    @Override
    public boolean preCheck(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        return CollectionUtils.isNotEmpty(oriReq.getNotifyPlans());
    }

    /**
     * 标准入账-入口
     * a.对入账的订单等进行数据填充
     * b.对入账的行为检查项、控制项的各项配置填充
     * 1. sparkling 配置项
     * 2. 资金配置中心还款规则repayRule
     * c.过滤本次结清的分期数据
     * 1. 分场景（本息结清、正常结清）
     */
    @Override
    public void execute(StandIncomeNotifyContext context, IncomeNotify oriReq) {

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(oriReq.getStageOrderNo());
        context.setBank(stageOrder.getFund());
        context.setAssetId(stageOrder.getAssetId());
        context.setStageOrder(stageOrder);
        oriReq.getNotifyPlans().sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));

        // 获取sparking还款配置项
        List<String> checkItems = getCheckItems(context, oriReq);

        // 方便测试环境配置
        if (!EnvUtil.isProd() && repayConfigs.getPreRepayCheckConfig().containsKey(oriReq.getBank())) {
            checkItems.addAll(repayConfigs.getPreRepayCheckConfig().get(oriReq.getBank()));
        }

        RepayRule repayRule = fundConfigService.getRepayRuleConfig(stageOrder.getFund(), stageOrder.getAssetId());
        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(stageOrder.getFund(), stageOrder.getAssetId());
        FundConfigRepayConfig repayConfig = configurationService.getRepayConfig(stageOrder.getFund(), stageOrder.getAssetId());
        FundsPartner fundsPartner = configurationService.getFundsPartner(stageOrder.getFund(), stageOrder.getAssetId());
        context.setRepayRule(repayRule);
        context.setFundConfigFundRepayRule(fundConfigFundRepayRule);
        context.setRepayConfig(repayConfig);
        context.setCheckItems(Optional.ofNullable(checkItems).orElse(new ArrayList<>()));
        context.setIncomeNotify(oriReq);
        context.setFunderAttribute(fundsPartner.getFunderAttribute());

        // 是否走资金配置中心灰度
        context.setFundConfigCheckFlag(standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), stageOrder.getFund(), stageOrder.getUid(), stageOrder.getAssetId()));
        context.setIncomeRule(buildIncomeRule(context));

        // 初步过滤出可以推送资方的期次
        List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos = preFilter(context);
        List<Integer> stageNos = stageIncomePlanBos.stream().map(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo).collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(oriReq.getStageOrderNo(), stageNos);
        context.setStage2PlanMap(stagePlans.stream().collect(Collectors.toMap(StagePlan::getStageNo, Function.identity())));
        check2ResultBizSerial(context);

    }

    /**
     * 构建入账规则
     * 1. 根据配置规则，匹配新老配置
     * 2. 判断当前时间是否符合黑暗期
     * @param context
     * @return
     */
    private StandIncomeNotifyContext.IncomeRule buildIncomeRule(StandIncomeNotifyContext context) {
        StandIncomeNotifyContext.IncomeRule incomeRule = new StandIncomeNotifyContext.IncomeRule();
        if (context.isFundConfigCheckFlag()) {
            FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
            incomeRule.setIncomePushDeadlineTime(fundConfigFundRepayRule.getFundIncomePushRuleModule().getIncomePushDeadlineTime());
            incomeRule.setIncomePushDeadlineIntervalDays(fundConfigFundRepayRule.getFundIncomePushRuleModule().getIncomePushDeadlineIntervalDays());
        } else {
            RepayRule repayRule = context.getRepayRule();
            incomeRule.setIncomePushDeadlineIntervalDays(repayRule.getGracePeriod());
            incomeRule.setIncomePushDeadlineTime(repayRule.getGracePeriodTime());
        }
        incomeRule.setIfDarkness(false);

        if (standIncomeHelper.ifDarknessByFundConfig(context.getBank(), context.getAssetId())) {
            incomeRule.setIfDarkness(true);
        }
        Integer gracePeriodByBizDate = standIncomeHelper.gracePeriodByBizDate(context.getStageOrder());
        Optional.ofNullable(gracePeriodByBizDate).ifPresent(v -> incomeRule.setIncomePushDeadlineIntervalDays(gracePeriodByBizDate));
        return incomeRule;
    }

    private void check2ResultBizSerial(StandIncomeNotifyContext context) {
        IncomeNotify oriReq = context.getIncomeNotify();
        if (commonConfigs.getFundRepayNotChangeFundStatus().contains(oriReq.getBank())) {
            oriReq.setBizSerial(oriReq.getBizSerial().concat("-income"));
            return;
        }
        if (MapUtils.isEmpty(context.getStage2PlanMap())) {
            return;
        }
        boolean existPayOff = context.getStage2PlanMap().values().stream().anyMatch(v -> v.getFundStatus().equals(StagePlanStatusEnum.PAY_OFF.name()));
        if (existPayOff) {
            return;
        }
        TransLog transLog = transLogService.findTransLogByBizSerial(oriReq.getBizSerial());
        if (transLog == null) {
            return;
        }

        if (TransType.REPAY.name().equals(transLog.getTransType()) && !transLog.getBank().equals(transLog.getDeductChannel())) {
            oriReq.setBizSerial(oriReq.getBizSerial().concat("-income"));
        }
    }

    /**
     * 用于过滤结清的分期
     * 结清的场景根据业务不同，规则也不同
     * 目前业务场景分为：本息结清、正常结清
     * @param context
     * @return
     */
    private List<StandIncomeNotifyContext.StageIncomePlanBo> preFilter(StandIncomeNotifyContext context) {
        StandIncomeNotifyPreFilter preFilter = standIncomeNotifyPreFilters.stream().sorted(Comparator.comparingInt(v -> v.scene().getSort())).filter(v -> v.support(context)).findFirst().orElse(defaultStandIncomeNotifyPreFilter);
        List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos = preFilter.filter(context);
        context.setStageIncomeBos(stageIncomePlanBos);
        return stageIncomePlanBos;
    }


    private List<String> getCheckItems(StandIncomeNotifyContext context, IncomeNotify incomeNotify) {
        StageOrder stageOrder = context.getStageOrder();
        // 数据输入项，与远程决策有关
        Map<String, Object> factsMap = new HashMap<>(8);
        factsMap.put(BANK, incomeNotify.getBank());
        factsMap.put(ASSET_ID, stageOrder.getAssetId());
        SparklingStrategyOutBo sparklingStrategyOutBo = sparklingStrategyService.obtainSparklingStrategy(
                SparklingStrategyTransBo.build().
                        setBank(incomeNotify.getBank())
                        .setBizSupport(BizSupportEnum.REPAY)
                        .setFacts(factsMap));
        // 获取授信检查项
        List<SparklingStrategyOutBo.RepayCheckItem> repayCheckItemList = Optional.ofNullable(sparklingStrategyOutBo)
                .map(SparklingStrategyOutBo::getRepayCheckItems)
                .orElse(null);
        // 获取预还款的检查项
        return CollectionUtils.isEmpty(repayCheckItemList) ? new ArrayList<>() :
                repayCheckItemList.stream()
                        .filter(SparklingStrategyOutBo.RepayCheckItem::isEnableCheck)
                        .sorted(Comparator.comparing(SparklingStrategyOutBo.RepayCheckItem::getOrder))
                        .map(SparklingStrategyOutBo.RepayCheckItem::getCheckItem)
                        .collect(Collectors.toList());
    }

    @Override
    public boolean ifBase() {
        return true;
    }


    @Override
    public StandIncomeHandlerType handlerType() {
        return StandIncomeHandlerType.ENTRANCE;
    }
}
