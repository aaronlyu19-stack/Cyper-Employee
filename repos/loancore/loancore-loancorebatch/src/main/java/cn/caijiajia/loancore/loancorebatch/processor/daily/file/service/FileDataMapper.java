package cn.caijiajia.loancore.loancorebatch.processor.daily.file.service;

import cn.caijiajia.loancore.common.req.DeductInfo;
import cn.caijiajia.loancore.common.req.RechargeTerm;
import cn.caijiajia.loancore.common.req.WithdrawInfo;
import cn.caijiajia.loancore.common.req.fund.FundWithdrawInfo;
import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayDeductBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermRechargeBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.dal.dao.domain.*;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 文件对象转换
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface FileDataMapper {
    FileDataMapper INSTANCE = Mappers.getMapper(FileDataMapper.class);

    /**
     * 放款入账文件内部对象转放款入账请求
     */
    @Mappings({
            @Mapping(target = "outBillNo", source = "outOrderNo"),
            @Mapping(target = "fundBillNo", source = "fundOrderNo"),
    })
    WithdrawInfo convertWithdrawInfo(LoanLendFileDO lendFileDO);

    @Mappings({
            @Mapping(target = "outBillNo", source = "billNo"),
            @Mapping(target = "fundBillNo", source = "fundOrderNo"),
    })
    FundWithdrawInfo convertFundWithdrawInfo(LoanLendFileDO lendFileDO);

    @Mappings({
            @Mapping(target = "termNo", source = "termNo"),
            @Mapping(target = "pmtDueDate", source = "pmtDueDate"),
            @Mapping(target = "principal", source = "schdTotalPrin"),
            @Mapping(target = "interest", source = "schdTotalInt"),
            @Mapping(target = "guaranteeFee", source = "schdTotalGuarFee"),
    })
    RechargeTerm convertRechargeTerm(LoanTermFileDO termFileDO);

    List<RechargeTerm> convertRechargeTerm(List<LoanTermFileDO> termFileDOS);

    @Mappings({
            @Mapping(target = "termNo", source = "termNo"),
            @Mapping(target = "principal", source = "schdTotalPrin"),
            @Mapping(target = "interest", source = "schdTotalInt"),
            @Mapping(target = "guaranteeFee", source = "schdTotalGuarFee"),
            @Mapping(target = "pen", source = "schdTotalPen"),
            @Mapping(target = "preFee", source = "schdTotalPreFee"),
    })
    SyncTermItemBO convertSyncTermItemBO(LoanTermFileDO termFileDO);

    List<SyncTermItemBO> convertSyncTermItemBO(List<LoanTermFileDO> termFileDOS);

    @Mappings({
            @Mapping(target = "repaySerialNo", source = "repaySerialNo"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "deductType", source = "deductType"),
            @Mapping(target = "repayDay", source = "repayTime"),
            @Mapping(target = "repayAmount", source = "repayAmount"),
    })
    RepayBO convertRepayBO(LoanRepayFileDO loanRepayFileDO);

    @Mappings({
            @Mapping(target = "repaySerialNo", source = "bizKey"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "deductType", expression = "java(loanCompensateFileDO.getCompensateType() == cn.caijiajia.loancore.common.type.CompensateType.LOAN ? cn.caijiajia.loancore.common.type.DeductType.BUYBACK_REPAY : cn.caijiajia.loancore.common.type.DeductType.COMPENSATION_REPAY )"),
            @Mapping(target = "repayDay", source = "compensateDate"),
            @Mapping(target = "repayAmount", source = "compensateAmount"),
    })
    RepayBO convertRepayBO(LoanCompensateFileDO loanCompensateFileDO);

    @Mappings({
            @Mapping(target = "repayPrincipal", source = "repayPrin"),
            @Mapping(target = "repayInterest", source = "repayInt"),
            @Mapping(target = "repayGuaranteeFee", source = "repayGuarfee"),
            @Mapping(target = "repayPen", source = "repayPen"),
            @Mapping(target = "repayPreFee", source = "repayPreFee"),
    })
    RepayTermRechargeBO convertRepayRecharge(LoanRepayDetailDO detailDO);

    List<RepayTermRechargeBO> convertRepayRechargeList(List<LoanRepayDetailDO> detailDOList);

    DeductInfo convertDeductInfo(RepayDeductBO deductBO);

    List<DeductInfo> convertDeductInfo(List<RepayDeductBO> deductBOS);

    LoanTermFileDO convertLoanTermFileDO(TermDO termDO);

    List<LoanTermFileDO> convertLoanTermFileDO(List<TermDO> termDOS);

    List<RepayTermRechargeBO> convertRepayRechargeBO(List<SyncTermItemBO> syncTermItemBOS);

    @Mappings({
            @Mapping(target = "repayPrincipal", source = "repayPrin"),
            @Mapping(target = "repayInterest", source = "repayInt"),
            @Mapping(target = "repayGuaranteeFee", source = "repayGuarfee"),
            @Mapping(target = "repayPen", source = "repayPen"),
            @Mapping(target = "repayPreFee", source = "repayPreFee"),
    })
    void copyRepayTermRechargeBO(LoanRepayDetailDO repayDetailDO, @MappingTarget RepayTermRechargeBO repayTermRechargeBO);

    /**
     * 批量复制
     * @param compensateDetailDO 代偿明细
     * @param repayTermRechargeBO 还款入账明细
     */
    @Mappings({
            @Mapping(target = "repayPrincipal", source = "compensatePrin"),
            @Mapping(target = "repayInterest", source = "compensateInt"),
            @Mapping(target = "repayGuaranteeFee", source = "compensateGuarFee"),
            @Mapping(target = "repayPen", source = "compensatePen"),
    })
    void copyRepayTermRechargeBO(LoanCompensateDetailFileDO compensateDetailDO, @MappingTarget RepayTermRechargeBO repayTermRechargeBO);
}
