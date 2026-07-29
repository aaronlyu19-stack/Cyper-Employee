package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.resp.fund.FundLoanItem;
import cn.caijiajia.loancore.common.resp.fund.FundSubLoanItem;
import cn.caijiajia.loancore.common.resp.fund.FundSubTermItem;
import cn.caijiajia.loancore.common.resp.fund.FundTermItem;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanFundPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanFundPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubTermFundPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermFundPo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2025/3/26 16:14
 */
@Mapper(componentModel = "spring",
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {StringUtils.class, ObjectUtils.class, Arrays.class, Function.class})
public abstract class FundLoanQueryMapper {
    public static FundLoanQueryMapper INSTANCE = Mappers.getMapper(FundLoanQueryMapper.class);

    /**
     * 资方分期列表转快照映射
     *
     * @param termFundMap 资方分期
     * @return Map<String, List < TermDO>>
     */
    abstract Map<String, List<TermFundDO>> snapshotTermFund(Map<String, List<TermFundDO>> termFundMap);

    /**
     * 资方分期列表转快照映射
     *
     * @param termFundMap 资方分期
     * @return Map<String, List < TermDO>>
     */
    public Map<String, List<TermFundDO>> snapshotTermDOByBillNoMap(Map<String, List<TermFundDO>> termFundMap) {
        return this.snapshotTermFund(termFundMap);
    }

    /**
     * 资方分期列表转快照映射
     * @param termFundList
     * @return
     */
    abstract List<TermFundDO> snapshotTermDOList(List<TermFundDO> termFundList) ;

    /**
     *  资方分期列表转快照映射
     * @param termFundDO
     * @return
     */
    abstract TermFundDO snapshotTermFundDO(TermFundDO termFundDO);

    /**
     * 订单列表转快照映射
     *
     * @param loanMap 资方订单
     * @return Map<String, LoanFundDO>
     */
    abstract Map<String, LoanFundDO> snapshotLoanFund(Map<String, LoanFundDO> loanMap);

    /**
     *  资方订单列表转快照映射
     * @param loanFundDO
     * @return
     */
    abstract LoanFundDO snapshotLoanFundDO(LoanFundDO loanFundDO);

    /**
     * 订单列表转快照映射
     *
     * @param loanMap 资方订单
     * @return Map<String, LoanFundDO>
     */
    public Map<String, LoanFundDO> snapshotLoanDOMap(Map<String, LoanFundDO> loanMap) {
        return this.snapshotLoanFund(loanMap);
    }

    /**
     * 分期映射
     *
     * @param term 资金分期
     * @return TermBO
     */
    @Mappings({
            @Mapping(target = "termId", source = "termId"),
            @Mapping(target = "billNo", source = "billNo"),
            @Mapping(target = "termNo", source = "termNo"),
            @Mapping(target = "pmtDueDate", source = "pmtDueDate"),
            @Mapping(target = "graceDate", source = "graceDate"),
            @Mapping(target = "termStatus", source = "termStatus"),
            @Mapping(target = "originPrincipal", source = "origSchdPrin"),
            @Mapping(target = "originInterest", source = "origSchdInt"),
            @Mapping(target = "originPenalty", source = "origSchdPen"),
            @Mapping(target = "originAmount", source = "origSchdAmt"),
            @Mapping(target = "principal", source = "schdTotalPrin"),
            @Mapping(target = "interest", source = "schdTotalInt"),
            @Mapping(target = "penalty", source = "schdTotalPen"),
            @Mapping(target = "amount", source = "schdTotalAmt"),
            @Mapping(target = "unpaidPrincipal", source = "unpaidPrin"),
            @Mapping(target = "unpaidInterest", source = "unpaidInt"),
            @Mapping(target = "unpaidPenalty", source = "unpaidPen"),
            @Mapping(target = "unpaidAmount", source = "unpaidAmt"),
            @Mapping(target = "adjustPrincipal", source = "adjPrin"),
            @Mapping(target = "adjustInterest", source = "adjInt"),
            @Mapping(target = "adjustPenalty", source = "adjPen"),
            @Mapping(target = "paidPrincipal", source = "paidPrin"),
            @Mapping(target = "paidInterest", source = "paidInt"),
            @Mapping(target = "paidPenalty", source = "paidPen"),
            @Mapping(target = "overdueStage", source = "overdueStage")
    })
    abstract TermBO convertTerm(TermFundDO term);

    /**
     * 分期列表映射
     *
     * @param termList 资金分期列表
     * @return List<TermBO>
     */
    public List<TermBO> convertTerm(List<TermFundDO> termList) {
        if (CollectionUtils.isEmpty(termList)) {
            return Lists.newArrayList();
        }
        return termList.stream().map(this::convertTerm).collect(Collectors.toList());
    }


    /**
     * 订单映射
     *
     * @param loan 资金账务订单
     * @return LoanBO
     */
    @Mappings({
            @Mapping(target = "exBizOrderId", source = "exBizOrderId"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "billNo", source = "billNo"),
            @Mapping(target = "outBillNo", source = "billNo"),
            @Mapping(target = "fundBillNo", source = "loanReceiptNo"),
            @Mapping(target = "productCd", source = "productCd"),
            @Mapping(target = "bank", source = "bank"),
            @Mapping(target = "assetId", source = "assetId"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "loanTerm", source = "loanTerm"),
            @Mapping(target = "withdrawDate", source = "withdrawDate"),
            @Mapping(target = "withdrawAmt", source = "loanPrin"),
            @Mapping(target = "loanStatus", source = "loanStatus"),
            @Mapping(target = "guaranteeModel", source = "guaranteeModel"),
            @Mapping(target = "guaranteeCode", source = "guaranteeCode"),
            @Mapping(target = "guaranteeCompanyCode", source = "guaranteeCompanyCode"),
            @Mapping(target = "reverseGuarantee", source = "reverseGuarantee"),
            @Mapping(target = "reverseGuaranteeCompany", source = "reverseGuaranteeCompany"),
            @Mapping(target = "againGuarantee", source = "againGuarantee"),
            @Mapping(target = "againGuaranteeCompany", source = "againGuaranteeCompany"),
            @Mapping(target = "collaborativeEntity", source = "collaborativeEntity"),
            @Mapping(target = "lendPurpose", source = "purpose"),
            @Mapping(target = "jointLoan", source = "isJointLoan"),
            @Mapping(target = "bankCardId", source = "bankCardId"),
             @Mapping(target = "overDueStage", source = "overDueStage"),
    })
    abstract LoanBO convertLoan(LoanFundDO loan);

    /**
     * 订单列表映射
     *
     * @param loanList 资金账务订单列表
     * @return List<LoanBO>
     */
    public List<LoanBO> convertLoan(List<LoanFundDO> loanList) {
        if (CollectionUtils.isEmpty(loanList)) {
            return Lists.newArrayList();
        }
        return loanList.stream().map(this::convertLoan).collect(Collectors.toList());
    }

    /**
     * 资方借据
     *
     * @param loanFundPos 资方借据
     * @param terms       资方分期
     * @return 资方借据响应参数
     */
    public List<FundLoanItem> convertFundLoanItem(List<ClsLoanFundPo> loanFundPos, List<ClsTermFundPo> terms) {
        if (CollectionUtils.isEmpty(loanFundPos)) {
            return null;
        }
        if (CollectionUtils.isNotEmpty(terms)) {
            Map<String, List<FundTermItem>> termMap = convertFundTermItem(terms).stream()
                    .collect(Collectors.groupingBy(FundTermItem::getBillNo));
            return convertFundLoanItem(loanFundPos, termMap);
        }
        return convertFundLoanItem(loanFundPos, Maps.newHashMap());
    }

    /**
     * 资方借据
     *
     * @param loanFundPos 资方借据
     * @param termMap     资方分期
     * @return 资方借据响应参数
     */
    abstract List<FundLoanItem> convertFundLoanItem(List<ClsLoanFundPo> loanFundPos, @Context Map<String, List<FundTermItem>> termMap);

    /**
     * 资方借据
     *
     * @param loanFundPo 资方借据
     * @param termMap    资方分期
     * @return 资方借据响应参数
     */
    @Mapping(target = "termItems", expression = "java(termMap.get(loanFundPo.getBillNo()))")
    abstract FundLoanItem convertFundLoanItem(ClsLoanFundPo loanFundPo, @Context Map<String, List<FundTermItem>> termMap);

    /**
     * 资方分期
     *
     * @param terms 资方分期
     * @return 资方分期响应参数
     */
    abstract List<FundTermItem> convertFundTermItem(List<ClsTermFundPo> terms);

    /**
     * 资方分期
     *
     * @param term 资方分期
     * @return 资方分期响应参数
     */
    abstract FundTermItem convertFundTermItem(ClsTermFundPo term);

    /**
     * 资方子借据
     *
     * @param loanFundPos 资方子借据
     * @param terms       资方子分期
     * @return 资方子借据响应参数
     */
    public List<FundSubLoanItem> convertFundSubLoanItem(List<ClsSubLoanFundPo> loanFundPos, List<ClsSubTermFundPo> terms) {
        if (CollectionUtils.isEmpty(loanFundPos)) {
            return null;
        }
        if (CollectionUtils.isNotEmpty(terms)) {
            Map<String, List<FundSubTermItem>> termMap = convertFundSubTermItem(terms).stream()
                    .collect(Collectors.groupingBy(FundSubTermItem::getSubBillNo));
            return convertFundSubLoanItem(loanFundPos, termMap);
        }
        return convertFundSubLoanItem(loanFundPos, Maps.newHashMap());
    }

    /**
     * 资方子借据
     *
     * @param loanFundPos 资方子借据
     * @param termMap     资方子分期
     * @return 资方子借据响应参数
     */
    abstract List<FundSubLoanItem> convertFundSubLoanItem(List<ClsSubLoanFundPo> loanFundPos, @Context Map<String, List<FundSubTermItem>> termMap);


    /**
     * 资方子借据
     *
     * @param loanFundPo 资方子借据
     * @param termMap    资方子分期
     * @return 资方子借据响应参数
     */
    @Mapping(target = "subTermItems", expression = "java(termMap.get(loanFundPo.getSubBillNo()))")
    abstract FundSubLoanItem convertFundSubLoanItem(ClsSubLoanFundPo loanFundPo, @Context Map<String, List<FundSubTermItem>> termMap);

    /**
     * 资方子分期
     *
     * @param terms 资方子分期
     * @return 资方子分期响应参数
     */
    abstract List<FundSubTermItem> convertFundSubTermItem(List<ClsSubTermFundPo> terms);

    /**
     * 资方子分期
     *
     * @param term 资方子分期
     * @return 资方子分期响应参数
     */
    abstract FundSubTermItem convertFundSubTermItem(ClsSubTermFundPo term);
}
