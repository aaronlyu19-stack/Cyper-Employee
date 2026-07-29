package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.resp.SubTermItem;
import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubTermEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermEntity;
import org.apache.commons.collections4.CollectionUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <pre>
 * 分期相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface TermMapper {

    TermMapper INSTANCE = Mappers.getMapper(TermMapper.class);

    /**
     * 分期领域对象转实体对象
     *
     * @param termDO 分期领域对象
     * @return 实体对象
     */
    ClsTermEntity convertTerm(TermDO termDO);

    /**
     * 分期领域对象列表转实体对象列表
     *
     * @param termDOList 分期领域对象列表
     * @return 实体对象列表
     */
    List<ClsTermEntity> convertTerm(List<TermDO> termDOList);

    /**
     * 分期实体对象转分期领域对象
     *
     * @param clsTermEntity 分期实体对象
     * @return 分期领域对象
     */
    TermDO convertTermDomain(ClsTermEntity clsTermEntity);

    /**
     * 分期实体对象列表转分期领域对象列表
     *
     * @param clsTermEntityList 分期实体对象列表
     * @return 分期领域对象列表
     */
    List<TermDO> convertTermDomain(List<ClsTermEntity> clsTermEntityList);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "billNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeTermDO(TermDO source, @MappingTarget TermDO target);

    /**
     * 分期子领域对象转实体对象
     *
     * @param subTermDO 分期子领域对象
     * @return 实体对象
     */
    ClsSubTermEntity convertSubTermEntity(SubTermDO subTermDO);

    /**
     * 分期子领域对象列表转实体对象列表
     *
     * @param subTermEntity 分期子领域对象列表
     * @return 实体对象列表
     */
    SubTermDO convertSubTermEntity(ClsSubTermEntity subTermEntity);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "subBillNo", ignore = true),
            @Mapping(target = "mainBillNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeSubTermDO(SubTermDO source, @MappingTarget SubTermDO target);

    /**
     * 分期子实体对象列表转分期子领域对象列表
     *
     * @param subTermDOList 分期子实体对象列表
     * @return 分期子领域对象列表
     */
    List<ClsSubTermEntity> convertSubTermEntity(List<SubTermDO> subTermDOList);

    /**
     * 分期子实体对象列表转分期子领域对象列表
     *
     * @param clsSubTermEntityList 分期子实体对象列表
     * @return 分期子领域对象列表
     */
    List<SubTermDO> convertSubTermDo(List<ClsSubTermEntity> clsSubTermEntityList);

    @Mappings({
            @Mapping(target = "billNo", source = "subTermDO.subBillNo"),
            @Mapping(target = "overdueStage", constant = "M0"),
            @Mapping(target = "paidOutDate",  expression = "java(subTermDO.getPaidOutTime() == null ? null : subTermDO.getPaidOutTime().toLocalDate())")
    })
    TermDO transferTermBySub(SubTermDO subTermDO);

    /**
     * 子分期子领域对象列表转子分期子主领域对象列表
     *
     * @param subTermDOList 子分期子领域对象列表
     * @param mainTermList  主分期列表
     * @return 子分期子主领域对象列表
     */
    default List<TermDO> convertTermDO(List<SubTermDO> subTermDOList,List<TermDO> mainTermList){
        if(CollectionUtils.isEmpty(subTermDOList)){
            return Collections.emptyList();
        }
        Map<Integer, TermDO> maintermMap = mainTermList.stream()
                .collect(Collectors.toMap(TermDO::getTermNo, Function.identity()));
        return subTermDOList.stream()
                .map(subTermDO -> {
                    TermDO mianTermDo = maintermMap.get(subTermDO.getTermNo());
                    // ~ 将子分期子领域对象转成子分期子主领域对象
                    TermDO termDO = transferTermBySub(subTermDO);
                    // ~ 补充子分期对象和主分期对象一致但是子分期对象没有的成分
                    termDO.setAgeCd(mianTermDo.getAgeCd());
                    termDO.setOverdueStage(mianTermDo.getOverdueStage());
                    termDO.setHstMaxOverdueStage(mianTermDo.getHstMaxOverdueStage());
                    termDO.setOverdueDays(mianTermDo.getOverdueDays());
                    termDO.setHstMaxOverdueDays(mianTermDo.getHstMaxOverdueDays());
                    termDO.setPaidOutDate(mianTermDo.getPaidOutDate());
                    termDO.setDeductType(mianTermDo.getDeductType());
                    termDO.setTermDealType(mianTermDo.getTermDealType());
                    termDO.setPayFlag(mianTermDo.getPayFlag());
                    termDO.setLastPenAt(mianTermDo.getLastPenAt());
                    termDO.setCompensated(mianTermDo.getCompensated());
                    termDO.setBuyback(mianTermDo.getBuyback());
                    termDO.setLastAcctingAt(mianTermDo.getLastAcctingAt());
                    return termDO;
                })
                .collect(Collectors.toList());
    }

    List<SubTermDO> convertSubTermDOList(List<TermDO> termList);

    @Mappings({
            @Mapping(target = "subBillNo", source = "term.billNo"),
    })
    SubTermDO convertSubTermDO(TermDO term);

    /**
     * 子分期子主领域对象列表转子分期子领域对象列表
     *
     * @param sourceSubTermDo 子分期子主领域对象列表
     * @param mainLoanDo      主分期领域对象
     * @return 子分期子领域对象列表
     */
    default SubTermDO convertSubTermDO(TermDO sourceSubTermDo, LoanDO mainLoanDo){
        SubTermDO subTermDO = convertSubTermDO(sourceSubTermDo);
        subTermDO.setMainBillNo(mainLoanDo.getBillNo());
        return subTermDO;
    };

    /**
     * 子分期子主领域对象列表转子分期子领域对象列表
     *
     * @param sourceSubTermDoList 子分期子主领域对象列表
     * @param mainLoanDo          主分期领域对象
     * @return 子分期子领域对象列表
     */
    default List<SubTermDO> convertSubTermDOList(List<TermDO> sourceSubTermDoList, LoanDO mainLoanDo){
        if(CollectionUtils.isEmpty(sourceSubTermDoList)){
            return Collections.emptyList();
        }
        return sourceSubTermDoList.stream()
                .map(source->convertSubTermDO(source,mainLoanDo)).collect(Collectors.toList());
    };



    List<SubTermLogDO> convertSubTermLogDOList(List<TermLogDO> termLogList);

    @Mappings({
            @Mapping(target = "subBillNo", source = "termLog.billNo"),
    })
    SubTermLogDO convertSubTermLogDO(TermLogDO termLog);

    /**
     * 分期映射
     *
     * @param term
     * @return
     */
    @Mappings({
            @Mapping(target = "termId", source = "term.termId"),
            @Mapping(target = "termStatus", source = "term.termStatus"),
            @Mapping(target = "termNo", source = "term.termNo"),
            @Mapping(target = "repaymentDate", source = "term.pmtDueDate"),
            @Mapping(target = "graceDate", source = "term.graceDate"),
            @Mapping(target = "paidOutTime", source = "term.paidOutTime"),
            @Mapping(target = "originalTotalAmount", source = "term.origSchdAmt", defaultValue = "0"),
            @Mapping(target = "originalPrincipal", source = "term.origSchdPrin", defaultValue = "0"),
            @Mapping(target = "originalInterest", source = "term.origSchdInt", defaultValue = "0"),
            @Mapping(target = "originalGuaranteeFee", source = "term.origSchdGuarFee", defaultValue = "0"),
            @Mapping(target = "originalPen", source = "term.origSchdPen", defaultValue = "0"),
            @Mapping(target = "originalPreFee", source = "term.origSchdPreFee", defaultValue = "0"),
            @Mapping(target = "scheduledAmount", source = "term.schdTotalAmt", defaultValue = "0"),
            @Mapping(target = "scheduledPrincipal", source = "term.schdTotalPrin", defaultValue = "0"),
            @Mapping(target = "scheduledInterest", source = "term.schdTotalInt", defaultValue = "0"),
            @Mapping(target = "scheduledGuaranteeFee", source = "term.schdTotalGuarFee", defaultValue = "0"),
            @Mapping(target = "scheduledPen", source = "term.schdTotalPen", defaultValue = "0"),
            @Mapping(target = "scheduledPreFee", source = "term.schdTotalPreFee", defaultValue = "0"),
            @Mapping(target = "couponAmount", source = "term.coupAmt", defaultValue = "0"),
            @Mapping(target = "couponPrincipal", source = "term.coupPrin", defaultValue = "0"),
            @Mapping(target = "couponInterest", source = "term.coupInt", defaultValue = "0"),
            @Mapping(target = "couponGuaranteeFee", source = "term.coupGuarFee", defaultValue = "0"),
            @Mapping(target = "adjustAmount", source = "term.adjAmt", defaultValue = "0"),
            @Mapping(target = "adjustPrincipal", source = "term.adjPrin", defaultValue = "0"),
            @Mapping(target = "adjustInterest", source = "term.adjInt", defaultValue = "0"),
            @Mapping(target = "adjustGuaranteeFee", source = "term.adjGuarFee", defaultValue = "0"),
            @Mapping(target = "adjustPen", source = "term.adjPen", defaultValue = "0"),
            @Mapping(target = "adjustPreFee", source = "term.adjPreFee", defaultValue = "0"),
            @Mapping(target = "paidAmount", source = "term.paidAmt", defaultValue = "0"),
            @Mapping(target = "paidPrincipal", source = "term.paidPrin", defaultValue = "0"),
            @Mapping(target = "paidInterest", source = "term.paidInt", defaultValue = "0"),
            @Mapping(target = "paidGuaranteeFee", source = "term.paidGuaranteeFee", defaultValue = "0"),
            @Mapping(target = "paidPen", source = "term.paidPen", defaultValue = "0"),
            @Mapping(target = "paidPreFee", source = "term.paidPreFee", defaultValue = "0"),
            @Mapping(target = "unpaidAmount", source = "term.unpaidAmt", defaultValue = "0"),
            @Mapping(target = "unpaidPrincipal", source = "term.unpaidPrin", defaultValue = "0"),
            @Mapping(target = "unpaidInterest", source = "term.unpaidInt", defaultValue = "0"),
            @Mapping(target = "unpaidGuaranteeFee", source = "term.unpaidGuarFee", defaultValue = "0"),
            @Mapping(target = "unpaidPen", source = "term.unpaidPen", defaultValue = "0"),
            @Mapping(target = "unpaidPreFee", source = "term.unpaidPreFee", defaultValue = "0"),
    })
    SubTermItem convertTermItem(SubTermDO term);

    List<SubTermItem> convertSubTermItemList(List<SubTermDO> subTermDOList);
}
