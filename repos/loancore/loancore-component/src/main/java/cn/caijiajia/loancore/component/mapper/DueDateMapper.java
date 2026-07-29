package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermRechargeBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.function.bo.TermDueDate;
import cn.caijiajia.loancore.function.bo.input.CalcDueDateSetOfMonthEndRule;
import cn.caijiajia.loancore.function.bo.input.CalcFirstTermDueDate;
import cn.caijiajia.loancore.function.bo.input.CalcStmtRepayDayRule;
import cn.caijiajia.loancore.function.bo.input.CalcTermDueDate;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 分期还款日计算相关参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/31
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface DueDateMapper {

    DueDateMapper INSTANCE = Mappers.getMapper(DueDateMapper.class);

    /**
     * 计算首期还款日计算对象
     *
     * @param loan
     * @param lendConfig
     * @return
     */
    @Mappings({
            @Mapping(target = "lendingDate", source = "loan.withdrawDate"),
            @Mapping(target = "cycleType", source = "lendConfig.cycleType"),
            @Mapping(target = "cycleIntervalValue", source = "lendConfig.cycleIntervalValue"),
    })
    @BeanMapping(ignoreByDefault = true)
    CalcFirstTermDueDate buildCalcFirstTermDueDate(LoanBO loan, LendConfig lendConfig);

    /**
     * 计算账单制还款日计算对象
     *
     * @param loan
     * @return
     */
    @Mappings({
            @Mapping(target = "lendDate", source = "withdrawDate"),
            @Mapping(target = "stmtRepayDayRule.stmtDay", source = "stmtDay"),
            @Mapping(target = "stmtRepayDayRule.pmtDay", source = "repaymentDay"),
    })
    @BeanMapping(ignoreByDefault = true)
    CalcStmtRepayDayRule buildCalcStmtRepayDayRule(LoanBO loan);

    /**
     * 计算还款日月末调整计算对象
     *
     * @param loan
     * @param lendConfig
     * @param firstTermDueDate
     * @return
     */
    @Mappings({
            @Mapping(target = "lendingDate", source = "loan.withdrawDate"),
            @Mapping(target = "defaultFirstTermDueDate", source = "firstTermDueDate"),
            @Mapping(target = "dueDateSetOfMonthEndRule.repayDay", source = "lendConfig.repayDay"),
            @Mapping(target = "dueDateSetOfMonthEndRule.loanDays", source = "lendConfig.loanDays"),
    })
    @BeanMapping(ignoreByDefault = true)
    CalcDueDateSetOfMonthEndRule buildCalcRepayDaySetOfMonthEndRule(LoanBO loan, LendConfig lendConfig, LocalDate firstTermDueDate);

    /**
     * 构建还款日计算对象（指定首期还款日）
     *
     * @param loan
     * @param lendConfig
     * @param firstTermDueDate
     * @return
     */
    @Mappings({
            @Mapping(target = "lendingDate", source = "loan.withdrawDate"),
            @Mapping(target = "firstTermDueDate", source = "firstTermDueDate"),
            @Mapping(target = "loanTerm", source = "loan.loanTerm"),
            @Mapping(target = "cycleType", source = "lendConfig.cycleType"),
            @Mapping(target = "cycleIntervalValue", source = "lendConfig.cycleIntervalValue"),
    })
    @BeanMapping(ignoreByDefault = true)
    CalcTermDueDate buildCalcTermDueDate(LoanBO loan, LendConfig lendConfig, LocalDate firstTermDueDate);

    /**
     * 构建还款日计算对象
     *
     * @param loan
     * @param lendConfig
     * @return
     */
    @Mappings({
            @Mapping(target = "lendingDate", source = "loan.withdrawDate"),
            @Mapping(target = "loanTerm", source = "loan.loanTerm"),
            @Mapping(target = "cycleType", source = "lendConfig.cycleType"),
            @Mapping(target = "cycleIntervalValue", source = "lendConfig.cycleIntervalValue"),
    })
    @BeanMapping(ignoreByDefault = true)
    CalcTermDueDate buildCalcTermDueDate(LoanBO loan, LendConfig lendConfig);

    /**
     * 还款日计算对象转换当前分期计划
     *
     * @param termDueDate
     * @return
     */
    @Mappings({
            @Mapping(target = "termNo", source = "termNo"),
            @Mapping(target = "pmtDueDate", source = "pmtDueDate"),
            @Mapping(target = "cycleDays", source = "cycleDays"),
    })
    @BeanMapping(ignoreByDefault = true)
    TermWihBigDecimalBO convertCurrentTerm(TermDueDate termDueDate);

    /**
     * 还款日计算对象转换当前分期计划
     *
     * @param termDueDates
     * @return
     */
    List<TermWihBigDecimalBO> convertCurrentTermList(List<TermDueDate> termDueDates);

    /**
     * 当前分期对象转换还款日计算结果
     *
     * @param term
     * @return
     */
    @Mappings({
            @Mapping(target = "termNo", source = "termNo"),
            @Mapping(target = "pmtDueDate", source = "pmtDueDate"),
            @Mapping(target = "cycleDays", source = "cycleDays"),
    })
    @BeanMapping(ignoreByDefault = true)
    TermDueDate convertTermDueDate(TermWihBigDecimalBO term);

    /**
     * 当前分期对象转换还款日计算结果
     *
     * @param termList
     * @return
     */
    List<TermDueDate> convertTermDueDateList(List<TermWihBigDecimalBO> termList);


    /**
     * 当前分期对象转换为每期占用天数
     *
     * @param termList
     * @return
     */
    default Map<Integer,Integer> convertTermDueDateMap(List<TermWihBigDecimalBO> termList){
        return termList.stream().collect(Collectors.toMap(TermWihBigDecimalBO::getTermNo, TermWihBigDecimalBO::getCycleDays));
    };

    /**
     * 还款日回灌
     *
     * @param termDueDate
     * @return
     */
    @Mappings({
            @Mapping(target = "pmtDueDate", source = "pmtDueDate"),
    })
    @BeanMapping(ignoreByDefault = true)
    void rechargeTermDueDate(TermRechargeBO termRecharge, @MappingTarget TermDueDate termDueDate);

}
