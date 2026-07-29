package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.resp.customer.CustomerLoanItem;
import cn.caijiajia.loancore.common.resp.customer.CustomerSubLoanItem;
import cn.caijiajia.loancore.common.resp.customer.CustomerSubTermItem;
import cn.caijiajia.loancore.common.resp.customer.CustomerTermItem;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubTermPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermPo;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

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
        imports = {StringUtils.class, ObjectUtils.class, Arrays.class, Function.class})
public abstract class CustomerLoanQueryMapper {

    /**
     * 对客借据
     *
     * @param loanPos 对客借据
     * @param terms       对客分期
     * @return 对客借据响应参数
     */
    public List<CustomerLoanItem> convertCustomerLoanItem(List<ClsLoanPo> loanPos, List<ClsTermPo> terms) {
        if (CollectionUtils.isEmpty(loanPos)) {
            return null;
        }
        if (CollectionUtils.isNotEmpty(terms)) {
            Map<String, List<CustomerTermItem>> termMap = convertTermItem(terms).stream()
                    .collect(Collectors.groupingBy(CustomerTermItem::getBillNo));
            return convertCustomerLoanItem(loanPos, termMap);
        }
        return convertCustomerLoanItem(loanPos, Maps.newHashMap());
    }

    /**
     * 对客借据
     *
     * @param loanPos 对客借据
     * @param termMap     对客分期
     * @return 对客借据响应参数
     */
    abstract List<CustomerLoanItem> convertCustomerLoanItem(List<ClsLoanPo> loanPos, @Context Map<String, List<CustomerTermItem>> termMap);

    /**
     * 对客借据
     *
     * @param loanPo 对客借据
     * @param termMap    对客分期
     * @return 对客借据响应参数
     */
    @Mapping(target = "customerTermItems", expression = "java(termMap.get(loanPo.getBillNo()))")
    abstract CustomerLoanItem convertCustomerLoanItem(ClsLoanPo loanPo, @Context Map<String, List<CustomerTermItem>> termMap);

    /**
     * 对客分期
     *
     * @param terms 对客分期
     * @return 对客分期响应参数
     */
    abstract List<CustomerTermItem> convertTermItem(List<ClsTermPo> terms);

    /**
     * 对客分期
     *
     * @param term 对客分期
     * @return 对客分期响应参数
     */
    abstract CustomerTermItem convertTermItem(ClsTermPo term);

    /**
     * 对客子借据
     *
     * @param loanPos 对客子借据
     * @param terms       对客子分期
     * @return 对客子借据响应参数
     */
    public List<CustomerSubLoanItem> convertCustomerSubLoanItem(List<ClsSubLoanPo> loanPos, List<ClsSubTermPo> terms) {
        if (CollectionUtils.isEmpty(loanPos)) {
            return null;
        }
        if (CollectionUtils.isNotEmpty(terms)) {
            Map<String, List<CustomerSubTermItem>> termMap = convertSubTermItem(terms).stream()
                    .collect(Collectors.groupingBy(CustomerSubTermItem::getSubBillNo));
            return convertCustomerSubLoanItem(loanPos, termMap);
        }
        return convertCustomerSubLoanItem(loanPos, Maps.newHashMap());
    }

    /**
     * 对客子借据
     *
     * @param loanPos 对客子借据
     * @param termMap     对客子分期
     * @return 对客子借据响应参数
     */
    abstract List<CustomerSubLoanItem> convertCustomerSubLoanItem(List<ClsSubLoanPo> loanPos, @Context Map<String, List<CustomerSubTermItem>> termMap);


    /**
     * 子借据
     *
     * @param subLoanPo 子借据
     * @param termMap    子分期
     * @return 对客子借据响应参数
     */
    @Mapping(target = "customerSubTermItems", expression = "java(termMap.get(subLoanPo.getSubBillNo()))")
    abstract CustomerSubLoanItem convertCustomerSubLoanItem(ClsSubLoanPo subLoanPo, @Context Map<String, List<CustomerSubTermItem>> termMap);

    /**
     * 对客子分期
     *
     * @param terms 对客子分期
     * @return 对客子分期响应参数
     */
    abstract List<CustomerSubTermItem> convertSubTermItem(List<ClsSubTermPo> terms);

    /**
     * 对客子分期
     *
     * @param term 对客子分期
     * @return 对客子分期响应参数
     */
    abstract CustomerSubTermItem convertSubTermItem(ClsSubTermPo term);
}
