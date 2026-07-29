package cn.caijiajia;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.account.AccountConfig;
import cn.caijiajia.loancore.component.bo.common.BatchJobConfigBo;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.config.parameter.bean.*;
import cn.caijiajia.loancore.config.parameter.type.EarlySettleType;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ConfigMockUtil  {

    public static void mockEventMappingConfig(Configs configs){
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        Mockito.when(configs.getFundLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockFundEventMappingConfig());
    }

    public static LendConfig buildMonthEndLendConfig() {
        LendConfig lendConfig = buildLendConfig();
        lendConfig.setSupportMappingRepayDay(Indicator.Y);
        lendConfig.setLoanDays(Lists.newArrayList(29,30,31));
        lendConfig.setPmtDay(28);
        lendConfig.setRepayDay(28);
        return lendConfig;
    }

    public static LendConfig buildLendConfig() {
        return new LendConfig().setGuarantee(Indicator.N)
                .setCycleType(CycleType.M)
                .setCycleIntervalValue(1)
                .setRepayMethod(RepayMethod.AI)
                .setPenGraceDays(3)
                .setGuaranteeType(GuaranteeType.INDEPENDENT_B)
                .setDefaultCalcInterestType(CalcInterestType.BY_TERM)
                .setPenRateCycleType(RateCycleType.D)
                .setPenCalcAmtType(PenCalcAmtType.TERM_UNPAID_PRINCIPAL)
                .setPenRate(new BigDecimal("0.0986"))
                .setGuaranteeFeeCalcMethod(GuaranteeFeeCalcMethod.DIFF);
    }

    public static LendConfig buildLendRecharge() {
        return new LendConfig()
                .setCycleType(CycleType.M)
                .setCycleIntervalValue(1)
                .setRepayMethod(RepayMethod.AI)
                .setPenGraceDays(3)
                .setGuarantee(Indicator.Y)
                .setGuaranteeRecharge(Indicator.Y)
                .setPrincipalAndInterestRecharge(Indicator.Y)
                .setGuaranteeType(GuaranteeType.INDEPENDENT_B)
                .setDefaultCalcInterestType(CalcInterestType.BY_TERM)
                .setPenRateCycleType(RateCycleType.D)
                .setPenCalcAmtType(PenCalcAmtType.TERM_UNPAID_PRINCIPAL)
                .setPenRate(new BigDecimal("0.0986"))
                .setGuaranteeFeeTangent(new BigDecimal("0.07"))
                .setGuaranteeFeeCalcMethod(GuaranteeFeeCalcMethod.DIFF);
    }

    public static LendConfig buildLendRechargeWithNoGuarantee() {
        return new LendConfig()
                .setCycleType(CycleType.M)
                .setCycleIntervalValue(1)
                .setRepayMethod(RepayMethod.AI)
                .setPenGraceDays(3)
                .setGuarantee(Indicator.N)
                .setGuaranteeRecharge(Indicator.N)
                .setPrincipalAndInterestRecharge(Indicator.Y)
                .setGuaranteeType(GuaranteeType.UNSECURED)
                .setDefaultCalcInterestType(CalcInterestType.BY_TERM)
                .setPenRateCycleType(RateCycleType.D)
                .setPenCalcAmtType(PenCalcAmtType.TERM_UNPAID_PRINCIPAL)
                .setPenRate(new BigDecimal("0.0986"))
                .setGuaranteeFeeTangent(new BigDecimal("0.07"))
                .setGuaranteeFeeCalcMethod(GuaranteeFeeCalcMethod.DIFF);
    }

    public static AccountConfig buildAccountConfig(Indicator stmt){
        return new AccountConfig().setStmt(stmt);
    }

    public static RepayConfig buildRepayConfig() {
        return new RepayConfig()
                .setEarlySettleParameter(new EarlySettleParameter().setEarlySettleType(EarlySettleType.ORDER_RATE))
                .setRepayOrderParameters(repayOrderParameters())
                .setRepayOrderParameterNos(repayOrderConditionStringMap())
                .setEarlySettleFeeParameter(new FeeParameter());
    }

    public static Map<String,BatchJobConfigBo> getBatchJobConfigBoMap() {
        String string = DataFileUtil.readFile("cutday/xdloancore_loan_batch_job_config.json");
        Map<String, JSONObject> map = JSONObject.parseObject(string, Map.class);
        if (map != null) {
            return map.entrySet().stream().collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> JSONObject.parseObject(entry.getValue().toJSONString(), BatchJobConfigBo.class)
            ));
        }
        return Maps.newHashMap();
    }

    public static Map<String, List<String>> getDatabaseTableIndexConfig() {
        Map<String, List<String>> config = Maps.newHashMap();
        config.put("dataSource_cls_loan", Lists.newArrayList(""));
        config.put("dataSource_customer_summary", Lists.newArrayList(""));
        config.put("dataSource_cls_term", Lists.newArrayList(""));
        return config;
    }

    public static RepayConfig buildRechargeConfig() {
        return new RepayConfig()
                .setEarlySettleParameter(new EarlySettleParameter().setEarlySettleType(EarlySettleType.ORDER_RATE))
                .setRepayOrderParameters(repayOrderParameters())
                .setRepayOrderParameterNos(repayOrderConditionStringMap())
                .setIncomeWithBankCondition(Arrays.stream(RepaySceneEnum.values()).map(Enum::name).collect(Collectors.toList()))
                .setEarlySettleFeeParameter(new FeeParameter());
    }

    private static Map<String, RepayOrderParameter> repayOrderParameters() {
        RepayOrderParameter RepayOrder001 = repayOrderParameter("RepayOrder001",
                "通用还款冲销顺序",
                "适用常规还款方式的冲销顺序",
                RepayIncomeType.TERM);

        RepayOrderParameter RepayOrder002 = repayOrderParameter("RepayOrder002",
                "纵向还款冲销顺序",
                "适用提前结清时的纵向冲销顺序",
                RepayIncomeType.COMPONENT);

        Map<String, RepayOrderParameter> map = Maps.newHashMap();
        map.put("RepayOrder001", RepayOrder001);
        map.put("RepayOrder002", RepayOrder002);
        return map;
    }

    private static RepayOrderParameter repayOrderParameter(String no,
                                                           String name,
                                                           String desc,
                                                           RepayIncomeType incomeType) {
        RepayOrderParameter parameter = new RepayOrderParameter();
        parameter.setParameterNo(no);
        parameter.setParameterName(name);
        parameter.setParameterDescription(desc);
        parameter.setRepayIncomeType(incomeType);
        parameter.setRepayOrderIncomeList(repayOrderIncomeList());
        return parameter;
    }

    private static List<RepayOrderIncome> repayOrderIncomeList() {
        List<RepayOrderIncome> incomes = Lists.newArrayList();
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.PRINCIPAL, 1));
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.INTEREST, 5));
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.GUARANTEE_FEE, 10));
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.ADV_SETTLE_FEE, 15));

        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.PENALTY, 20));
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.LATE_FEE, 25));
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.COMPOUND, 30));

        return incomes;
    }

    protected static List<RepayOrderCondition> repayOrderConditionStringMap() {
        List<RepayOrderCondition> map = org.assertj.core.util.Lists.newArrayList();
        map.add(new RepayOrderCondition(true, null, 0, "RepayOrder001"));
        map.add(new RepayOrderCondition(null, true, 10, "RepayOrder002"));
        return map;
    }

    /**
     * 事件-账务码映射
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public static Map<LoanEventEnum, LoanEventMappingConfig> mockEventMappingConfig() {
        Map<String, JSONObject> map = JSONObject.parseObject(DataFileUtil.readFile("loanCode/config/eventMappingConfig.json"), Map.class);
        return map.entrySet().stream().collect(Collectors.toMap(
                        entry -> LoanEventEnum.valueOf(entry.getKey()), ent -> JSONObject.parseObject(ent.getValue().toJSONString(), LoanEventMappingConfig.class)
                )
        );
    }

    public static Map<LoanEventEnum, LoanEventMappingConfig> mockFundEventMappingConfig() {
        Map<String, JSONObject> map = JSONObject.parseObject(DataFileUtil.readFile("loanCode/config/fundEventMappingConfig.json"), Map.class);
        return map.entrySet().stream().collect(Collectors.toMap(
                        entry -> LoanEventEnum.valueOf(entry.getKey()), ent -> JSONObject.parseObject(ent.getValue().toJSONString(), LoanEventMappingConfig.class)
                )
        );
    }

    /**
     * 账务码配置
     *
     * @return
     */
    public static Map<String, LoanCodeConfigDO> mockCodeConfig() {
        List<LoanCodeConfigDO> codeConfigDOS = JSONObject.parseArray(DataFileUtil.readFile("loanCode/config/codeConfig.json"), LoanCodeConfigDO.class);
        return codeConfigDOS.stream().collect(Collectors.toMap(LoanCodeConfigDO::getLoanCode, loanCodeConfigDO -> loanCodeConfigDO));
    }

}
