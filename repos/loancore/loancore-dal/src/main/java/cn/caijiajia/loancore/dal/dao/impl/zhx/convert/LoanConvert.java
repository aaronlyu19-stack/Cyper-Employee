package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.*;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 对客借据转换
 *
 * @author zfl
 * @date 2025/3/16 15:24
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanConvert {
    LoanConvert INSTANCE = Mappers.getMapper(LoanConvert.class);

    /**
     * clsLoanPo 转换 loanDO
     *
     * @param clsLoanPo 数据对象
     * @return 领域对象
     */
    @Mapping(target = "xfrOutPrin", ignore = true)
    @Mapping(target = "totPen", ignore = true)
    @Mapping(target = "totLateFee", ignore = true)
    @Mapping(target = "totInt", ignore = true)
    @Mapping(target = "totComp", ignore = true)
    @Mapping(target = "subGuarPartnerCd", ignore = true)
    @Mapping(target = "schdTotalAmt", ignore = true)
    @Mapping(target = "pmtDueDate", ignore = true)
    @Mapping(target = "paidOutDate", ignore = true)
    @Mapping(target = "paidLateFee", ignore = true)
    @Mapping(target = "paidComp", ignore = true)
    @Mapping(target = "overDueTerm", ignore = true)
    @Mapping(target = "overDuePrin", ignore = true)
    @Mapping(target = "overDuePen", ignore = true)
    @Mapping(target = "overDueLateFee", ignore = true)
    @Mapping(target = "overDueInt", ignore = true)
    @Mapping(target = "overDueGuaranteeFee", ignore = true)
    @Mapping(target = "overDueDate", ignore = true)
    @Mapping(target = "overDueComp", ignore = true)
    @Mapping(target = "overDueAmt", ignore = true)
    @Mapping(target = "outerRiskCode", ignore = true)
    @Mapping(target = "origSchdAmt", ignore = true)
    @Mapping(target = "nextAgingDate", ignore = true)
    @Mapping(target = "loanRegId", ignore = true)
    @Mapping(target = "loanOrigPrin", ignore = true)
    @Mapping(target = "loanActionHst", ignore = true)
    @Mapping(target = "lendingDate", ignore = true)
    @Mapping(target = "lendingAmt", ignore = true)
    @Mapping(target = "lastRepayDate", ignore = true)
    @Mapping(target = "lastLoanAction", ignore = true)
    @Mapping(target = "lastAgingDate", ignore = true)
    @Mapping(target = "lastActionDate", ignore = true)
    @Mapping(target = "initTerm", ignore = true)
    @Mapping(target = "initExpireDate", ignore = true)
    @Mapping(target = "guarPartnerCd", ignore = true)
    @Mapping(target = "graceDate", ignore = true)
    @Mapping(target = "extOrderType", ignore = true)
    @Mapping(target = "expireDate", ignore = true)
    @Mapping(target = "compenPartnerType", ignore = true)
    @Mapping(target = "compenDate", ignore = true)
    @Mapping(target = "compRatePeriod", ignore = true)
    @Mapping(target = "compRate", ignore = true)
    @Mapping(target = "agingType", ignore = true)
    @Mapping(target = "ageCdMax", ignore = true)
    @Mapping(target = "ageCdLast", ignore = true)
    @Mapping(target = "ageCdHst", ignore = true)
    @Mapping(target = "ageCd", ignore = true)
    @Mapping(target = "advRepayPrin", ignore = true)
    @Mapping(target = "loanAcctNo", source = "accountNo")
    @Mapping(target = "custId", source = "customerNo")
    @Mapping(target = "guarType", source = "guaranteeModel")
    @Mapping(target = "withdrawAmt", source = "loanPrin")
    LoanDO convertLoan(ClsLoanPo clsLoanPo);

    /**
     * loanDOList 转换为 ClsLoanPoList
     *
     * @param clsLoanPos 数据对象
     * @return 领域对象
     */
    List<LoanDO> convertLoan(List<ClsLoanPo> clsLoanPos);

    /**
     * loanDO 转换为 ClsLoanPo
     *
     * @param loanDO 领域对象
     * @return 数据对象
     */
    @Mapping(target = "accountNo", source = "loanAcctNo")
    @Mapping(target = "customerNo", source = "custId")
    @Mapping(target = "guaranteeModel", source = "guarType")
    ClsLoanPo convertLoanPo(LoanDO loanDO);

    /**
     * loanDOList 转换为 ClsLoanPoList
     *
     * @param loanDOList 领域对象
     * @return 数据对象
     */
    List<ClsLoanPo> convertLoanPoList(List<LoanDO> loanDOList);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "billNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeLoanPO(ClsLoanPo source, @MappingTarget ClsLoanPo target);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "subBillNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeLoanPO(ClsSubLoanPo source, @MappingTarget ClsSubLoanPo target);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "termId", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeTermPO(ClsTermPo source, @MappingTarget ClsTermPo target);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "termId", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeTermPO(ClsSubTermPo source, @MappingTarget ClsSubTermPo target);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "termId", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeTermExtPO(ClsTermExtPo source, @MappingTarget ClsTermExtPo target);


    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "billNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeLoanFundPO(ClsLoanFundPo source, @MappingTarget ClsLoanFundPo target);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "subBillNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeLoanFundPO(ClsSubLoanFundPo source, @MappingTarget ClsSubLoanFundPo target);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "termId", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeTermFundPO(ClsTermFundPo source, @MappingTarget ClsTermFundPo target);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "termId", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeTermFundPO(ClsSubTermFundPo source, @MappingTarget ClsSubTermFundPo target);


    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "billNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeLoanTagPO(LoanTagDO source, @MappingTarget LoanTagDO target);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "termId", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeTermTagPO(ClsTermTagPo migrateTermTag, @MappingTarget ClsTermTagPo termTag);

    /**
     * 转换借据日志
     * @param clsLoanLogPo 借据日志Po
     * @return 借据日志Do
     */
    LoanLogDO convertLoanLog(ClsLoanLogPo clsLoanLogPo);

    /**
     * mergeLoanLogPO
     * @param source source
     * @param target target
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "billNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
            @Mapping(target = "eventId", ignore = true),
            @Mapping(target = "adjustId", ignore = true),
            @Mapping(target = "logUnionId", ignore = true),
    })
    void mergeLoanLogPO(ClsLoanLogPo source, @MappingTarget ClsLoanLogPo target);
}
