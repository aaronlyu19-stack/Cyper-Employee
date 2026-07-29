package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubLoanEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.DataMigrateDetailEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.DataMigrateTaskEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * loan相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanMapper {

    LoanMapper INSTANCE = Mappers.getMapper(LoanMapper.class);

    /**
     * loanDO 转 loanEntity
     *
     * @param loanDO loan领域对象
     * @return loan数据库对象
     */
    ClsLoanEntity convertLoan(LoanDO loanDO);

    DataMigrateTaskEntity convert(DataMigrateTaskDO loanDO);

    DataMigrateTaskDO convert(DataMigrateTaskEntity entry);

    DataMigrateDetailEntity convert(DataMigrateDetailDO loanDO);

    DataMigrateDetailDO convert(DataMigrateDetailEntity entry);

    /**
     * loanDO 转 loanEntity
     *
     * @param loanDOList loan领域对象
     * @return loan数据库对象
     */
    List<ClsLoanEntity> convertLoan(List<LoanDO> loanDOList);

    /**
     * loanEntityList 转 loanDomainList
     *
     * @param clsLoanEntityList loan数据库对象列表
     * @return loan领域对象列表
     */
    List<LoanDO> convertLoanDomain(List<ClsLoanEntity> clsLoanEntityList);

    /**
     * loanEntity 转 loanDO
     *
     * @param clsLoanEntity loanReg数据库对象
     * @return loan领域对象
     */
    LoanDO convertLoanDomain(ClsLoanEntity clsLoanEntity);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "billNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeLoanDO(LoanDO source, @MappingTarget LoanDO target);

    /**
     * subLoanDO 转 subLoanEntity
     *
     * @param subLoanDO 子订单领域对象
     * @return 子订单数据库对象
     */
    ClsSubLoanEntity convertSubLoan(SubLoanDO subLoanDO);

    /**
     * subLoanEntity 转 SubLoanDO
     *
     * @param subLoanEntity 子订单数据库对象
     * @return 子订单领域对象
     */
    SubLoanDO convertSubLoan(ClsSubLoanEntity subLoanEntity);

    List<SubLoanDO> convertSubLoan(List<ClsSubLoanEntity> subLoanEntity);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "subBillNo", ignore = true),
            @Mapping(target = "mainBillNo", ignore = true),
            @Mapping(target = "uid", ignore = true),
    })
    void mergeSubLoanDO(SubLoanDO source, @MappingTarget SubLoanDO target);

    /**
     * subLoanDOList 转 subLoanEntityList
     *
     * @param subLoanDOList 子订单领域对象列表
     * @return 子订单数据库对象列表
     */
    List<ClsSubLoanEntity> convertSubLoanEntity(List<SubLoanDO> subLoanDOList);

    /**
     * subLoanEntityList 转 subLoanDOList
     *
     * @param clsSubLoanEntityList 子订单数据库对象列表
     * @return 子订单领域对象列表
     */
    List<SubLoanDO> convertSubLoanDo(List<ClsSubLoanEntity> clsSubLoanEntityList);

    @Mappings({
            @Mapping(target = "subBillNo", source = "loan.billNo"),
            @Mapping(target = "paidOutTime", source = "loan.paidOutDate"),
            @Mapping(target = "mainGuaranteeCompany", constant = "N"),
            @Mapping(target = "guaranteeCompanyCode", source = "loan.guarPartnerCd"),
            @Mapping(target = "guaranteeRate", constant = "1"),
            @Mapping(target = "againGuarantee", constant = "N"),
            @Mapping(target = "loanType", expression = "java(cn.caijiajia.loancore.common.type.LoanTypeEnum.JOINT_LOAN_SUB)"),
    })
    SubLoanDO convertSubLoanDO(LoanDO loan);

    List<SubLoanDO> convertSubLoanDOs(List<LoanDO> loan);

    @Mappings({
            @Mapping(target = "billNo", source = "subBillNo"),
            @Mapping(target = "paidOutDate", source = "paidOutTime"),
            @Mapping(target = "overDueStage", constant = "M0"),
    })
    LoanDO convertLoanDO(SubLoanDO loan);

    List<LoanDO> convertLoanDO(List<SubLoanDO> subLoan);

    /**
     * 子借据主借据对象 转 子借据 （子借据对象）
     *
     * @param subLoan    子借据（主借据对象）
     * @param mainLoanDo 主借据
     * @return 子借据 （子借据对象）
     */
    default SubLoanDO convertSubLoanDO(LoanDO subLoan, LoanDO mainLoanDo, LoanExtDO loanExtDO) {
        SubLoanDO subLoanDO = convertSubLoanDO(subLoan);
        subLoanDO.setMainBillNo(mainLoanDo.getBillNo());
        // ~ 设置尾差
        if(loanExtDO != null && loanExtDO.getExtension() != null &&  loanExtDO.getExtension().getAcctingAccuracyAmt() != null){
            subLoanDO.setAcctingAccuracyAmt(loanExtDO.getExtension().getAcctingAccuracyAmt());
        }
        return subLoanDO;
    }

    /**
     * 子借据（子借据对象） 转 子借据（主借据对象）
     *
     * @param subLoans 子借据（子借据对象）
     * @param mainLoanDo 主借据
     * @return 子借据（主借据对象）
     */
    default List<SubLoanDO> convertSubLoanDO(List<LoanDO> subLoans, LoanDO mainLoanDo, Map<String,LoanExtDO> subLoanExtDos) {
        return subLoans.stream()
                .map(subLoan->convertSubLoanDO(subLoan, mainLoanDo, subLoanExtDos.get(subLoan.getBillNo())))
                .collect(Collectors.toList());
    }

    /**
     * 子借据（子借据对象） 转 子借据（主借据对象）
     *
     * @param subLoanDos 子借据（子借据对象）
     * @param mainLoanDo 主借据
     * @return 子借据（主借据对象）
     */
    default List<LoanDO> convertLoanDO(List<SubLoanDO> subLoanDos, LoanDO mainLoanDo) {
        return subLoanDos.stream()
                .map(subLoan -> {
                    LoanDO loanDO = convertLoanDO(subLoan);
                    loanDO.setProductCd(mainLoanDo.getProductCd());
                    loanDO.setChannel(mainLoanDo.getChannel());
                    loanDO.setOverDueStage(mainLoanDo.getOverDueStage());
                    loanDO.setWithdrawDate(mainLoanDo.getWithdrawDate());
                    loanDO.setIntRate(mainLoanDo.getIntRate());
                    loanDO.setLoanStatusHst(mainLoanDo.getLoanStatusHst());
                    loanDO.setFiveTier(mainLoanDo.getFiveTier());
                    loanDO.setFiveTierAuto(mainLoanDo.getFiveTierAuto());
                    loanDO.setFiveTierManual(mainLoanDo.getFiveTierManual());
                    loanDO.setAgeCd(mainLoanDo.getAgeCd());
                    loanDO.setAgeCdLast(mainLoanDo.getAgeCdLast());
                    loanDO.setAgeCdMax(mainLoanDo.getAgeCdMax());
                    loanDO.setAgeCdHst(mainLoanDo.getAgeCdHst());
                    loanDO.setAgingType(mainLoanDo.getAgingType());
                    loanDO.setRepayMethod(mainLoanDo.getRepayMethod());
                    loanDO.setAgingType(mainLoanDo.getAgingType());
                    loanDO.setNextAgingDate(mainLoanDo.getLastAgingDate());
                    loanDO.setLastAgingDate(mainLoanDo.getNextAgingDate());
                    loanDO.setLastAcctingDate(mainLoanDo.getLastAcctingDate());
                    loanDO.setLastLoanAction(mainLoanDo.getLastLoanAction());
                    loanDO.setLastActionDate(mainLoanDo.getLastSettleDate());
                    loanDO.setLoanActionHst(mainLoanDo.getLoanStatusHst());
                    loanDO.setLastRepayDate(mainLoanDo.getLastSettleDate());
                    loanDO.setInitExpireDate(mainLoanDo.getExpireDate());
                    loanDO.setPaidOutDate(mainLoanDo.getPaidOutDate());
                    loanDO.setCompenDate(mainLoanDo.getCompenDate());
                    loanDO.setCutOverDueStage(mainLoanDo.getCutOverDueStage());
                    loanDO.setOverdueDays(mainLoanDo.getOverdueDays());
                    return loanDO;
                })
                .collect(Collectors.toList());
    }

    @Mappings({
            @Mapping(target = "loanType", expression = "java(cn.caijiajia.loancore.common.type.LoanTypeEnum.JOINT_LOAN_SUB)"),
            @Mapping(target = "inComeSerial", source = "inComeserial")
    })
    SubLoanLogDO convertSubLoanLogDO(LoanLogDO loanLog);

    List<SubLoanLogDO> convertSubLoanLogDOList(List<LoanLogDO> loanLog);



}
