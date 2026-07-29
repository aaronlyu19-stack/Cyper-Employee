package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermRechargeBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.function.bo.TermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.TermSubGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermSubGuaranteeFee;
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
public interface GuaranteeMapper {

    GuaranteeMapper INSTANCE = Mappers.getMapper(GuaranteeMapper.class);

    /**
     * 保费回灌
     *
     * @param termRecharge
     * @return
     */
    @Mappings({
            @Mapping(target = "termNo", source = "termNo"),
            @Mapping(target = "guaranteeFee", source = "guaranteeFee"),
    })
    @BeanMapping(ignoreByDefault = true)
    TermGuaranteeFee rechargeTermGuarantee(TermRechargeBO termRecharge);

    /**
     * 保费回灌
     *
     * @param termRechargeList
     * @return
     */
    List<TermGuaranteeFee> rechargeTermGuarantee(List<TermRechargeBO> termRechargeList);

    /**
     * 构建担保费计算对象
     *
     * @return
     */
    @Mappings({
            @Mapping(target = "guaranteeFeeCalcMethod", source = "lendConfig.guaranteeFeeCalcMethod"),
            @Mapping(target = "annualRate", source = "loan.interestRate"),
            @Mapping(target = "calcTermPrincipalInterest", expression = "java(cn.caijiajia.loancore.component.mapper.PrincipalAndInterestMapper.INSTANCE.buildCalcTermPrincipalInterestBase(loan, lendConfig, currentTermList,firstCalcInterestByDay))"),
            @Mapping(target = "termPrincipalInterests", expression = "java(cn.caijiajia.loancore.component.mapper.PrincipalAndInterestMapper.INSTANCE.convertTermPrincipalInterestList(currentTermList))"),
    })
    @BeanMapping(ignoreByDefault = true)
    CalcTermGuaranteeFee buildCalcTermGuaranteeFee(LoanBO loan, LendConfig lendConfig, List<TermWihBigDecimalBO> currentTermList,boolean firstCalcInterestByDay);

    /**
     * 构建子担保费计算对象
     *
     * @return
     */
    @Mappings({
            @Mapping(target = "calcTermPrincipalInterest", expression = "java(cn.caijiajia.loancore.component.mapper.PrincipalAndInterestMapper.INSTANCE.buildCalcTermPrincipalInterestBase(loan, lendConfig, currentTermList,firstCalcInterestByDay))"),
            @Mapping(target = "termPrincipalInterests", expression = "java(cn.caijiajia.loancore.component.mapper.PrincipalAndInterestMapper.INSTANCE.convertTermPrincipalInterestList(currentTermList))"),
    })
    @BeanMapping(ignoreByDefault = true)
    CalcTermSubGuaranteeFee buildCalcTermSubGuaranteeFee(LoanBO loan, LendConfig lendConfig, List<TermWihBigDecimalBO> currentTermList, List<TermGuaranteeFee> termGuaranteeFees, boolean firstCalcInterestByDay);

    /**
     * 更新当前分期计划-保费
     *
     * @param termGuaranteeFee
     * @param term
     */
    @Mappings({
            @Mapping(target = "guaranteeFee", source = "guaranteeFee"),
            @Mapping(target = "originGuaranteeFee", source = "guaranteeFee"),
            @Mapping(target = "unpaidGuaranteeFee", source = "guaranteeFee"),
    })
    @BeanMapping(ignoreByDefault = true)
    void updateTermGuaranteeFee(TermGuaranteeFee termGuaranteeFee, @MappingTarget TermWihBigDecimalBO term);

    /**
     * 更新当前分期计划-子保费
     *
     * @param termGuaranteeFee
     * @param term
     */
    @Mappings({
            @Mapping(target = "subGuaranteeFeeIn", source = "subGuaranteeFeeIn"),
            @Mapping(target = "subGuaranteeFeeOut", source = "subGuaranteeFeeOut"),
    })
    @BeanMapping(ignoreByDefault = true)
    void updateTermSubGuaranteeFee(TermSubGuaranteeFee termGuaranteeFee, @MappingTarget TermWihBigDecimalBO term);

}
