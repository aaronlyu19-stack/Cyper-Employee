package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.common.TermRechargeBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.CalcTermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.CalcTermPrincipalInterestBase;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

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
public interface PrincipalAndInterestMapper {

    PrincipalAndInterestMapper INSTANCE = Mappers.getMapper(PrincipalAndInterestMapper.class);

    /**
     * 构建本息计算对象
     *
     * @param loan
     * @param lendConfig
     * @param currentTermList
     * @return
     */
    @Mappings({
            @Mapping(target = "lendingDate", source = "loan.withdrawDate"),
            @Mapping(target = "loanPrincipal", source = "loan.withdrawAmt"),
            @Mapping(target = "loanTerm", source = "loan.loanTerm"),
            @Mapping(target = "repayMethod", source = "lendConfig.repayMethod"),
            @Mapping(target = "annualRate", source = "loan.interestRate"),
            @Mapping(target = "cycleType", source = "lendConfig.cycleType"),
            @Mapping(target = "firstCalcInterestByDay", source = "firstCalcInterestByDay"),
            @Mapping(target = "calcInterestType", source = "lendConfig.defaultCalcInterestType"),
            @Mapping(target = "cycleIntervalValue", source = "lendConfig.cycleIntervalValue"),
            @Mapping(target = "termDaysMap", expression = "java(cn.caijiajia.loancore.component.mapper.DueDateMapper.INSTANCE.convertTermDueDateMap(currentTermList))"),
    })
    @BeanMapping(ignoreByDefault = true)
    CalcTermPrincipalInterest buildCalcTermPrincipalInterest(LoanBO loan, LendConfig lendConfig, List<TermWihBigDecimalBO> currentTermList, boolean firstCalcInterestByDay);

    /**
     * 构建本息计算对象基类
     *
     * @param loan
     * @param lendConfig
     * @param currentTermList
     * @return
     */
    @Mappings(
            {
                    @Mapping(target = "lendingDate", source = "loan.withdrawDate"),
                    @Mapping(target = "loanPrincipal", source = "loan.withdrawAmt"),
                    @Mapping(target = "loanTerm", source = "loan.loanTerm"),
                    @Mapping(target = "repayMethod", source = "lendConfig.repayMethod"),
                    @Mapping(target = "cycleType", source = "lendConfig.cycleType"),
                    @Mapping(target = "firstCalcInterestByDay", source = "firstCalcInterestByDay"),
                    @Mapping(target = "calcInterestType", source = "lendConfig.defaultCalcInterestType"),
                    @Mapping(target = "cycleIntervalValue", source = "lendConfig.cycleIntervalValue"),
                    @Mapping(target = "termDaysMap", expression = "java(cn.caijiajia.loancore.component.mapper.DueDateMapper.INSTANCE.convertTermDueDateMap(currentTermList))"),
            }
    )
    @BeanMapping(ignoreByDefault = true)
    CalcTermPrincipalInterestBase buildCalcTermPrincipalInterestBase(LoanBO loan, LendConfig lendConfig, List<TermWihBigDecimalBO> currentTermList, boolean firstCalcInterestByDay);


    /**
     * 本息回灌
     *
     * @param termRecharge
     * @return
     */
    @Mappings({
            @Mapping(target = "termNo", source = "termNo"),
            @Mapping(target = "principal", source = "principal"),
            @Mapping(target = "interest", source = "interest"),
    })
    @BeanMapping(ignoreByDefault = true)
    TermPrincipalInterest rechargeTermPrincipalInterest(TermRechargeBO termRecharge);

    /**
     * 本息回灌
     *
     * @param termRechargeList
     * @return
     */
    List<TermPrincipalInterest> rechargeTermPrincipalInterest(List<TermRechargeBO> termRechargeList);

    /**
     * 更新当前分期计划-本息
     *
     * @param termPrincipalInterest
     * @param term
     */
    @Mappings(
            {
                    @Mapping(target = "principal", source = "principal"),
                    @Mapping(target = "originPrincipal", source = "principal"),
                    @Mapping(target = "unpaidPrincipal", source = "principal"),
                    @Mapping(target = "interest", source = "interest"),
                    @Mapping(target = "originInterest", source = "interest"),
                    @Mapping(target = "unpaidInterest", source = "interest"),
            }
    )
    @BeanMapping(ignoreByDefault = true)
    void updateTermPrincipalAndInterest(TermPrincipalInterest termPrincipalInterest, @MappingTarget TermWihBigDecimalBO term);

    /**
     * 当前分期对象转换本息计算结果
     *
     * @param termList
     * @return
     */
    List<TermPrincipalInterest> convertTermPrincipalInterestList(List<TermWihBigDecimalBO> termList);

}
