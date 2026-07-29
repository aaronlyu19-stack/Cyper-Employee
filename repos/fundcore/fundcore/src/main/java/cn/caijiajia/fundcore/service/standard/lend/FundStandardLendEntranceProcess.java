package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.OrderStatusExEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static cn.caijiajia.fundcore.constant.CommonConstant.CREDIT_LIMIT_REFRESH_BEFORE_LEND;

/**
 * 标准化放款入口类
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_PREPARE)
public class FundStandardLendEntranceProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private StageService stageService;

    @Autowired
    private Configs configs;

    private String BANK = "bank";
    private String ASSET_ID = "assetId";

    private String FIRST_LEND_CHECK = "firstLendCheck";

    private String UID = "uid";

    private static final String LEND_BEFORE_CHECK_LIMIT = "lendBeforeCheckLimit";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        lendTransBo.setBizSupport(BizSupportEnum.LEND);
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> facts = processContext.getFacts();
        facts.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.LEND);
        facts.put(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);

        facts.put(BANK, lendTransBo.getBank());
        facts.put(ASSET_ID, lendTransBo.getLendForm().getAssetId());
        facts.put(UID, Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getUid).orElse(null));

        // 存在在贷/在途订单，直接放款失败
        if (configs.getRefuseLendNoPayOffOrderFund() != null && configs.getRefuseLendNoPayOffOrderFund().contains(lendForm.getBank())) {
            List<String> list = Lists.newArrayList(OrderStatusExEnum.UNKNOWN.name(), OrderStatusExEnum.LENDING.name());
            String message = "(内部拦截)有在贷不支持复借";
            if (configs.getBankAssetidList().containsKey(FIRST_LEND_CHECK) && configs.getBankAssetidList().get(FIRST_LEND_CHECK).contains(lendForm.getBank())) {
                list = Lists.newArrayList(OrderStatusExEnum.UNKNOWN.name(), OrderStatusExEnum.LENDING.name(), OrderStatusExEnum.PAY_OFF.name());
                message = "(内部拦截)不支持复借";
            }
            List<StageOrder> stageOrders = stageService.queryStageOrderByUid(lendTransBo.getUid(), list);
            if (CollectionUtil.isNotEmpty(stageOrders)) {
                //按订单id排序，第一个订单不用hold
                stageOrders.sort(Comparator.comparing(StageOrder::getId));
                if (!StringUtils.equals(lendTransBo.getStageOrderNo(), stageOrders.get(0).getStageOrderNo())) {
                    log.info("FundStandardLendEntranceProcess_refuse_lend_apply,{},{}", lendForm.getStageOrderNo(), lendForm.getBank());
                    facts.remove(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS);
                    facts.remove(DecisionInputConstant.NEED_CREDIT_APPLY);
                    lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                            .status(StatusEnum.FAILED)
                            .retMsg(message)
                            .build());
                    return createSuccessProcessResult();
                }
            }
        }
        // 是否需要调用sparkling策略
        if (Optional.ofNullable(lendTransBo.getSparklingStrategyOutBo()).isPresent()) {
            facts.put(DecisionInputConstant.FACT_NEED_CALL_STRATEGY_FLAG, YesNoEnum.NO.name());
        } else {
            facts.put(DecisionInputConstant.FACT_NEED_CALL_STRATEGY_FLAG, YesNoEnum.YES.name());
        }

        // 是否需要判断未到终态的订单就hold住
        if (configs.getHoldLendUnknownOrderFund() != null && configs.getHoldLendUnknownOrderFund().contains(lendForm.getBank())) {
            List<StageOrder> stageOrders = stageService.queryStageOrderByUid(lendTransBo.getUid(), Lists.newArrayList(OrderStatusExEnum.UNKNOWN.name()));
            if (CollectionUtil.isNotEmpty(stageOrders)) {
                //按订单id排序，第一个订单不用hold
                stageOrders.sort(Comparator.comparing(StageOrder::getId));
                if (!StringUtils.equals(lendTransBo.getStageOrderNo(), stageOrders.get(0).getStageOrderNo())) {
                    return createPausedProcessResult(String.format("资方%s，用户%s,存在未返回终态订单，先hold住", lendForm.getBank(), lendTransBo.getUid()));
                }
            }
        }

        Integer reLoanDays = Optional.ofNullable(configs.getReloanDaysMap()).map(v -> v.get(lendTransBo.getBank())).orElse(null);
        if (reLoanDays != null && !reLoanDaysCheck(lendTransBo.getUid(), reLoanDays)) {
            log.info("FundStandardLendEntranceProcess_不满足复借条件,{},{}", lendForm.getStageOrderNo(), lendForm.getBank());
            facts.remove(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS);
            facts.remove(DecisionInputConstant.NEED_CREDIT_APPLY);
            lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                    .status(StatusEnum.FAILED)
                    .retMsg(String.format("(内部拦截)未超过%s天不支持复借", reLoanDays))
                    .build());
            return createSuccessProcessResult();
        }

        //针对中原四期如果上游无借款用途，则放款失败，失败原因：【内部】借款用途不能为空。
        if (BankEnum.ZYXFBANKV4.name().equals(lendTransBo.getBank()) && lendTransBo.getLendForm() != null && StringUtils.isEmpty(lendTransBo.getLendForm().getComUseType())) {
            log.info("FundStandardLendEntranceProcess_refuse_lend_apply,{},{}", lendForm.getStageOrderNo(), lendForm.getBank());
            facts.remove(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS);
            facts.remove(DecisionInputConstant.NEED_CREDIT_APPLY);
            lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                    .status(StatusEnum.FAILED)
                    .retMsg("【内部】借款用途不能为空")
                    .build());
            return createSuccessProcessResult();
        }

        // 是否推送资方还款计划
        Boolean sendRepayPlanToFundFlag = Optional.ofNullable(commonConfigs.getSendRepayPlanToFundBankList())
                .map(banks -> banks.contains(lendForm.getBank()) || banks.contains(lendForm.getAssetId()))
                .orElse(false);
        facts.put(DecisionInputConstant.PUSH_LEND_REPAY_PLAN_TO_FUND, sendRepayPlanToFundFlag ? YesNoEnum.YES.name() : YesNoEnum.NO.name());

        // 还款计划生成方式（stage_plan表来源）
        facts.put(DecisionInputConstant.RECHARGE_LEND_REPAY_PLAN_SOURCE, BizFlowFactsConstants.REPAY_PLAN_SOURCE_FROM_BANK);

        // 放款前公共逻辑校验
        if (isNeedCheckAvailableLimit(lendForm.getBank())) {
            facts.put(DecisionInputConstant.FACT_CHECK_FUND_STANDARD_LEND_BEFORE_COMMON, YesNoEnum.YES.name());
        }

        boolean needRefresh = configs.getBankAssetidList().containsKey(CREDIT_LIMIT_REFRESH_BEFORE_LEND)
                && configs.getBankAssetidList().get(CREDIT_LIMIT_REFRESH_BEFORE_LEND).contains(lendTransBo.getBank());
        if (needRefresh) {
            facts.put(DecisionInputConstant.CREDIT_LIMIT_REFRESH_BEFORE_LEND, YesNoEnum.YES.name());
        }
        return createSuccessProcessResult();
    }

    private boolean isNeedCheckAvailableLimit(String bank) {
        return configs.getBankAssetidList().containsKey(LEND_BEFORE_CHECK_LIMIT) && configs.getBankAssetidList().get(LEND_BEFORE_CHECK_LIMIT).contains(bank);
    }

    private boolean reLoanDaysCheck(String uid, int reLoanDays) {
        List<String> hbStatusList = Lists.newArrayList(OrderStatusExEnum.LENDING.name(), OrderStatusExEnum.PAY_OFF.name());
        List<StageOrder> stageOrders = stageService.queryStageOrderByUid(uid, hbStatusList);
        if (CollectionUtil.isEmpty(stageOrders)) {
            return true;
        }
        // 订单时间倒序
        LocalDate maxBizDate = stageOrders.stream()
                .filter(v -> Objects.nonNull(v.getBizDate()))
                .max(Comparator.comparing(StageOrder::getBizDate))
                .map(v -> DateUtils.date2LocalDate(v.getBizDate()))
                .orElse(null);
        if (Objects.isNull(maxBizDate)) {
            return true;
        }
        // 最近一次放款成功订单时间距当前日期的间隔天数 >= 指定复借间隔天数
        return maxBizDate.until(LocalDate.now(), ChronoUnit.DAYS) >= reLoanDays;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
