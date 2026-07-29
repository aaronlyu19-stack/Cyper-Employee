package cn.caijiajia.loancore.component.service;


import cn.caijiajia.loancore.common.type.CalcInterestType;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.config.loan.CfgLoan;
import cn.caijiajia.loancore.config.parameter.CfgParameterProvider;
import cn.caijiajia.loancore.config.parameter.bean.*;
import cn.caijiajia.loancore.config.parameter.type.MappingRepayDayType;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ParameterService {

    @Autowired
    private CfgParameterProvider parameterProvider;

    /**
     * 灵活还款参数
     *
     * @param accounting
     * @param freeRepay
     * @param freeRepayParameterNo
     * @return
     */
    public Optional<FreeRepayParameter> getFreeRepayParameter(CfgLoan accounting, Indicator freeRepay, String freeRepayParameterNo) {
        if (StringUtils.isNotBlank(freeRepayParameterNo)) {
            return Optional.ofNullable(parameterProvider.findFreeRepay(freeRepayParameterNo));
        }
        if (Indicator.isTrue(freeRepay)) {
            return Optional.ofNullable(accounting.getFreeRepayParameter());
        }
        return Optional.empty();
    }

    /**
     * 双担保参数
     *
     * @param accounting
     * @param doubleGuaranteeParameterNo todo 待优化
     * @return
     */
    public Optional<GuaranteeParameter> getDoubleGuaranteeParameter(CfgLoan accounting, String doubleGuaranteeParameterNo) {
        final Indicator supportDoubleGuaranteeFee = accounting.getSupportDoubleGuaranteeFee();
        if (Indicator.isTrue(supportDoubleGuaranteeFee)) {
            return Optional.ofNullable(accounting.getDoubleGuaranteeParameter());
        }
        return Optional.empty();
    }

    /**
     * 担保费参数
     *
     * @param accounting
     * @param guaranteeParameterNo
     * @return
     */
    public Optional<GuaranteeParameter> getGuaranteeParameter(CfgLoan accounting, String guaranteeParameterNo) {
        if (StringUtils.isNotBlank(guaranteeParameterNo)) {
            return Optional.ofNullable(parameterProvider.findGuaranteeFee(guaranteeParameterNo));
        }
        final Indicator supportGuaranteeFee = accounting.getSupportGuaranteeFee();
        if (Indicator.isTrue(supportGuaranteeFee)) {
            return Optional.ofNullable(accounting.getGuaranteeParameter());
        }
        return Optional.empty();
    }

    /**
     * 调整还款日
     *
     * @param accounting
     * @param adjustRepayDateParameterNo
     * @return
     */
    public Optional<RepayDateParameter> getAdjustRepayDateParameter(CfgLoan accounting, String adjustRepayDateParameterNo) {
        if (StringUtils.isNotBlank(adjustRepayDateParameterNo)) {
            return Optional.ofNullable(parameterProvider.findRepayDate(adjustRepayDateParameterNo));
        }
        final RepayDateParameter adjustRepayDateParameter = accounting.getAdjustRepayDateParameter();
        return Optional.ofNullable(adjustRepayDateParameter).filter(parameter -> Indicator.isTrue(parameter.getSupportAdjustRepayDays()));
    }

    /**
     * 还款日月末配置映射
     *
     * @param mappingRepayDateParameter
     * @return
     */
    public Optional<MappingRepayDay> getMappingRepayDay(RepayDateParameter mappingRepayDateParameter) {
        final List<MappingRepayDay> mappingRepayDays = mappingRepayDateParameter.getMappingRepayDays();
        return mappingRepayDays.stream().filter(it -> MappingRepayDayType.FIX.equals(it.getMappingRepayDayType())).findFirst();
    }

    /**
     * 还款日月末参数
     *
     * @param accounting
     * @param mappingRepayDateParameterNo
     * @return
     */
    public Optional<RepayDateParameter> getMappingRepayDateParameter(CfgLoan accounting, String mappingRepayDateParameterNo) {
        if (StringUtils.isNotBlank(mappingRepayDateParameterNo)) {
            return Optional.ofNullable(parameterProvider.findRepayDate(mappingRepayDateParameterNo));
        }
        final RepayDateParameter mappingRepayDateParameter = accounting.getMappingRepayDateParameter();
        return Optional.ofNullable(mappingRepayDateParameter).filter(parameter -> Indicator.isTrue(parameter.getSupportMappingRepayDay()));
    }


    /**
     * 账单日参数
     * 已配置且支持账单制的配置
     *
     * @param accounting
     * @return
     */
    public Optional<RepayDateParameter> getStmtRepayDateParameter(CfgLoan accounting, String stmtRepayDateParameterNo) {
        if (StringUtils.isNotBlank(stmtRepayDateParameterNo)) {
            return Optional.ofNullable(parameterProvider.findRepayDate(stmtRepayDateParameterNo));
        }
        final RepayDateParameter stmtRepayDateParameter = accounting.getStmtRepayDateParameter();
        return Optional.ofNullable(stmtRepayDateParameter).filter(parameter -> Indicator.isTrue(parameter.getSupportStmtRepayDate()));
    }


    /**
     * 罚息参数
     *
     * @param accounting
     * @param penParameterNo
     * @return
     */
    public PenParameter getPenParameter(CfgLoan accounting, String penParameterNo) {
        if (StringUtils.isNotBlank(penParameterNo)) {
            return parameterProvider.findPen(penParameterNo);
        }
        return ObjectUtil.getWithoutNull(accounting.getPenParameter()
                , ErrorResponseEnum.ACCOUNTING_CONFIG_NULL, "账务配置罚息不能为空");
    }

    /**
     * 取最大的利率,同时校验传参利率不能超过最大利率
     *
     * @param accounting
     * @param interestRate
     * @param rateParameterNo
     * @return
     */
    public RateParameter getRateParameter(CfgLoan accounting, BigDecimal interestRate, String rateParameterNo) {
        if (StringUtils.isNotBlank(rateParameterNo)) {
            return parameterProvider.findRate(rateParameterNo);
        }
        ExceptionUtils.checkArgument(interestRate != null && interestRate.compareTo(BigDecimal.ZERO) > 0
                , ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "订单年化利率不能为空");
        final List<RateParameter> rateParameters = ObjectUtil.getWithoutNull(accounting.getRateParameters()
                , ErrorResponseEnum.ACCOUNTING_CONFIG_NULL, "账务配置利率参数不能为空");
        return ObjectUtil.getWithoutNull(rateParameters.stream()
                        .filter(rateParameter -> rateParameter.getBaseRate().compareTo(interestRate) >= 0)
                        .max(Comparator.comparing(RateParameter::getBaseRate)).orElse(null)
                , ErrorResponseEnum.ACCOUNTING_CONFIG_NULL, "账务配置利率参数不匹配");
    }

    /**
     * repayMethod不为空,则以入参repayMethod为准
     * 否则匹配cycleIntervalValue对应参数片no
     * 如果都匹配不上，则取默认参数片no
     * @return
     */
    public RepayMethodParameter getRepayMethodParameter(CfgLoan cfgLoan, Integer cycleIntervalValue, String repayMethodParameterNo) {
        if (StringUtils.isNotBlank(repayMethodParameterNo)) {
            return parameterProvider.findRepayMethod(repayMethodParameterNo);
        }
        final List<RepayMethodCondition> repayMethodConditionList = ObjectUtil.getWithoutNull(cfgLoan.getRepayMethodParameterNos()
                , ErrorResponseEnum.ACCOUNTING_CONFIG_NULL, "账务配置还款方式不能为空");
        List<RepayMethodCondition> result = repayMethodConditionList.stream()
                .filter(it -> it.match(true, cycleIntervalValue))
                .sorted(Comparator.comparingInt(RepayMethodCondition::getOrder).reversed()).collect(Collectors.toList());
        ExceptionUtils.checkArgument(CollectionUtils.size(result) > 0, "账务配置还款方式不能为空");
        final Map<String, RepayMethodParameter> repayMethodParameterMap = ObjectUtil.getWithoutNull(cfgLoan.getRepayMethodParameters()
                , ErrorResponseEnum.ACCOUNTING_CONFIG_NULL, "账务配置还款方式不能为空");
        return repayMethodParameterMap.get(result.get(0).getParameterNo());

    }

    /**
     * 灵活还款取灵活还款计息方式, 其他取默认计息方式
     */
    public CalcInterestType getCalcInterestType(CfgLoan accounting, Indicator freeRepay) {
        final List<CalcInterestTypeCondition> calcInterestTypeConditionList = ObjectUtil.getWithoutNull(accounting.getCalcInterestTypes()
                , ErrorResponseEnum.ACCOUNTING_CONFIG_NULL, "账务配置计息方式不能为空");
        List<CalcInterestTypeCondition> result = calcInterestTypeConditionList.stream()
                .filter(it -> it.match(true, freeRepay == Indicator.Y))
                .sorted(Comparator.comparingInt(CalcInterestTypeCondition::getOrder).reversed()).collect(Collectors.toList());
        ExceptionUtils.checkArgument(CollectionUtils.size(result) > 0, "账务配置计息方式不匹配");
        return result.get(0).getCalcInterestType();
    }
}
