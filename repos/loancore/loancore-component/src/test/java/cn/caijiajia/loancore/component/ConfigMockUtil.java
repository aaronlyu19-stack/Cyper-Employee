package cn.caijiajia.loancore.component;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.account.AccountConfig;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.config.parameter.bean.*;
import cn.caijiajia.loancore.config.parameter.type.EarlySettleType;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.function.enums.TransAttribute;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ConfigMockUtil extends BaseTestWithoutSpring {

    public static void mockEventMappingConfig(Configs configs){
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        Mockito.when(configs.getFundLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockFundEventMappingConfig());
    }

    public static LendConfig buildLendConfig() {
        return new LendConfig().setGuarantee(Indicator.N)
                .setCycleType(CycleType.M)
                .setCycleIntervalValue(1)
                .setRepayMethod(RepayMethod.AI)
                .setPenGraceDays(3)
                .setGuaranteeType(GuaranteeType.INDEPENDENT)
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
                .setGuaranteeType(GuaranteeType.INDEPENDENT)
                .setDefaultCalcInterestType(CalcInterestType.BY_TERM)
                .setPenRateCycleType(RateCycleType.D)
                .setPenCalcAmtType(PenCalcAmtType.TERM_UNPAID_PRINCIPAL)
                .setPenRate(new BigDecimal("0.0986"))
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
        Map<String, JSONObject> map = JSONObject.parseObject(readFile("loanCode/config/eventMappingConfig.json"), Map.class);
        return map.entrySet().stream().collect(Collectors.toMap(
                        entry -> LoanEventEnum.valueOf(entry.getKey()), ent -> JSONObject.parseObject(ent.getValue().toJSONString(), LoanEventMappingConfig.class)
                )
        );
    }

    public static Map<LoanEventEnum, LoanEventMappingConfig> mockFundEventMappingConfig() {
        Map<String, JSONObject> map = JSONObject.parseObject(readFile("loanCode/config/fundEventMappingConfig.json"), Map.class);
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
    public static Map<String, List<LoanCodeConfigDO>> mockCodeConfig() {
        List<LoanCodeConfigDO> codeConfigDOS = JSONObject.parseArray(readFile("loanCode/config/codeConfig.json"), LoanCodeConfigDO.class);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(codeConfigDOS), "账务码配置为空");
        return codeConfigDOS.stream().collect(Collectors.groupingBy(LoanCodeConfigDO::getLoanCode));
    }

    /**
     * 构建扩展表字段的账务码配置
     */
    private static LoanCodeConfigDO buildExtCodeConfig(String loanCode, String loanCodeName,
                                                       String component, ComponentAmountType targetAmtType,
                                                       Direction direction) {
        LoanCodeConfigDO config = new LoanCodeConfigDO();
        config.setLoanCode(loanCode);
        config.setLoanCodeName(loanCodeName);
        config.setComponents(component);
        config.setDimension(TradeDimension.TERM);
        config.setSourceAmtType(ComponentAmountType.ORIG);
        config.setTransAttribute(TransAttribute.ACTUAL);

        Map<ComponentAmountType, Direction> targetMap = Maps.newHashMap();
        targetMap.put(targetAmtType, direction);
        config.setTargetAmtType(JSONObject.toJSONString(targetMap));

        return config;
    }

}
