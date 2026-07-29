package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.req.LendTrialReq;
import cn.caijiajia.loancore.common.req.RechargeTerm;
import cn.caijiajia.loancore.common.req.fund.FundLendIncomeReq;
import cn.caijiajia.loancore.common.resp.JointSubTermTrial;
import cn.caijiajia.loancore.common.resp.TermTrial;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermRechargeBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendFileIncomeBO;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.List;

/**
 * <pre>
 * 借款服务相关参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/31
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class,
        imports = {BigDecimalUtil.class})
public interface LendMapper {

    LendMapper INSTANCE = Mappers.getMapper(LendMapper.class);

    /**
     * 借款试算请求转换借据内部对象
     *
     * @param req 借款试算请求
     * @return 借款内部对象
     */
    @Mappings({
            @Mapping(target = "assetId", source = "req.assetId"),
            @Mapping(target = "bank", source = "req.bank"),
            @Mapping(target = "channel", source = "req.channel"),
            @Mapping(target = "exBizOrderId", source = "req.reqSerial"),
            @Mapping(target = "rechargeFirstTermDueDate", source = "req.firstRepaymentDate"),
            @Mapping(target = "lendDate", source = "req.lendDate"),
            @Mapping(target = "loanTerm", source = "req.loanTerm"),
            @Mapping(target = "productCd", source = "req.productCd"),
            @Mapping(target = "cycleIntervalValue", source = "req.cycleIntervalValue"),
            @Mapping(target = "repayMethod", source = "req.repayMethod"),
            @Mapping(target = "riskIntRate", source = "req.riskIntRate"),
            @Mapping(target = "interestRate", source = "req.riskIntRate"),
            @Mapping(target = "uid", source = "req.uid"),
            @Mapping(target = "withdrawAmt", source = "req.loanPrincipal"),
            @Mapping(target = "withdrawDate", source = "req.lendDate"),
            @Mapping(target = "termRechargeList", source = "req.termRechargeList")
    })
    LoanBO convertLendTrialContext(LendTrialReq req);

    LoanBO copy(LoanBO loanBO);

    TermTrial covertTermTrial(JointSubTermTrial jointSubTermTrial);

    /**
     * @param jointSubTermTrial
     * @return
     */
    @Mappings({
            @Mapping(target = "pmtDueDate", source = "repaymentDate"),
            @Mapping(target = "originAmount", source = "originalTotalAmount"),
            @Mapping(target = "originPrincipal", source = "originalPrincipal"),
            @Mapping(target = "originInterest", source = "originalInterest"),
            @Mapping(target = "originGuaranteeFee", source = "originalGuaranteeFee")
    })
    TermBO covertTermBO(JointSubTermTrial jointSubTermTrial);
    List<JointSubTermTrial> covertTermTrialList(List<TermTrial> jointSubTermTrial);

    /**
     * 借款入账请求转换借据内部对象
     *
     * @param req 借款试算请求
     * @return 借款内部对象
     */
    @Mappings({
            @Mapping(target = "exBizOrderId", source = "req.bizSerial"),
            @Mapping(target = "uid", source = "req.uid"),
            @Mapping(target = "customerNo", source = "req.customerNo"),
            @Mapping(target = "billNo", source = "req.withdraw.billNo"),
            @Mapping(target = "outBillNo", source = "req.withdraw.outBillNo"),
            @Mapping(target = "fundBillNo", source = "req.withdraw.fundBillNo"),
            @Mapping(target = "lendDate", source = "req.withdraw.lendDate"),
            @Mapping(target = "withdrawDate", source = "req.withdraw.withdrawDate"),
            @Mapping(target = "bank", source = "req.withdraw.bank"),
            @Mapping(target = "assetId", source = "req.withdraw.assetId"),
            @Mapping(target = "productCd", source = "req.withdraw.productCd"),
            @Mapping(target = "bankCardId", source = "req.withdraw.bankCardId"),
            @Mapping(target = "loanTerm", source = "req.withdraw.loanTerm"),
            @Mapping(target = "withdrawAmt", source = "req.withdraw.loanPrincipal"),
            @Mapping(target = "channel", source = "req.withdraw.channel"),
            @Mapping(target = "repayMethod", source = "req.withdraw.repayMethod"),
            @Mapping(target = "rechargeFirstTermDueDate", source = "req.withdraw.firstRepaymentDate"),
            @Mapping(target = "riskIntRate", source = "req.withdraw.riskIntRate"),
            @Mapping(target = "externalComprehensiveRate", source = "req.withdraw.externalComprehensiveRate"),
            @Mapping(target = "guaranteeCompany", source = "req.withdraw.guaranteeCompany"),
            @Mapping(target = "subGuaranteeCompany", source = "req.withdraw.subGuaranteeCompany"),
            @Mapping(target = "lendPurpose", source = "req.withdraw.lendPurpose"),
            @Mapping(target = "cycleIntervalValue", source = "req.withdraw.cycleIntervalValue"),
            @Mapping(target = "jointLoan", source = "req.withdraw.jointLoan", qualifiedByName = "convertIndicator"),
            @Mapping(target = "freeRepay", source = "req.withdraw.freeRepay", qualifiedByName = "convertIndicator"),
            @Mapping(target = "termRechargeList", source = "req.rechargeTermList", qualifiedByName = "convertRechargeTermList"),
            @Mapping(target = "collaborativeEntity", source = "req.withdraw.collaborativeEntity"),
            @Mapping(target = "jointSubLoanInfoList", source = "req.withdraw.jointSubLoanInfoList"),
    })
    LoanBO convertLendIncomeContext(LendIncomeReq req);

    /**
     * 借款入账请求转换借据内部对象
     *
     * @param req 借款试算请求
     * @return 借款内部对象
     */
    @Mappings({
            @Mapping(target = "exBizOrderId", source = "req.bizSerial"),
            @Mapping(target = "uid", source = "req.uid"),
            @Mapping(target = "customerNo", source = "req.customerNo"),
            @Mapping(target = "billNo", source = "req.withdraw.billNo"),
            @Mapping(target = "outBillNo", source = "req.withdraw.outBillNo"),
            @Mapping(target = "fundBillNo", source = "req.withdraw.fundBillNo"),
            @Mapping(target = "lendDate", source = "req.withdraw.lendDate"),
            @Mapping(target = "withdrawDate", source = "req.withdraw.withdrawDate"),
            @Mapping(target = "bank", source = "req.withdraw.bank"),
            @Mapping(target = "assetId", source = "req.withdraw.assetId"),
            @Mapping(target = "productCd", source = "req.withdraw.productCd"),
            @Mapping(target = "bankCardId", source = "req.withdraw.bankCardId"),
            @Mapping(target = "loanTerm", source = "req.withdraw.loanTerm"),
            @Mapping(target = "withdrawAmt", source = "req.withdraw.loanPrincipal"),
            @Mapping(target = "channel", source = "req.withdraw.channel"),
            @Mapping(target = "repayMethod", source = "req.withdraw.repayMethod"),
            @Mapping(target = "rechargeFirstTermDueDate", source = "req.withdraw.firstRepaymentDate"),
            @Mapping(target = "riskIntRate", source = "req.withdraw.riskIntRate"),
            @Mapping(target = "externalComprehensiveRate", source = "req.withdraw.externalComprehensiveRate"),
            @Mapping(target = "guaranteeCompany", source = "req.withdraw.guaranteeCompany"),
            @Mapping(target = "subGuaranteeCompany", source = "req.withdraw.subGuaranteeCompany"),
            @Mapping(target = "lendPurpose", source = "req.withdraw.lendPurpose"),
            @Mapping(target = "cycleIntervalValue", source = "req.withdraw.cycleIntervalValue"),
            @Mapping(target = "jointLoan", source = "req.withdraw.jointLoan", qualifiedByName = "convertIndicator"),
            @Mapping(target = "freeRepay", source = "req.withdraw.freeRepay", qualifiedByName = "convertIndicator"),
            @Mapping(target = "termRechargeList", source = "req.rechargeTermList", qualifiedByName = "convertRechargeTermList"),
            @Mapping(target = "collaborativeEntity", source = "req.withdraw.collaborativeEntity"),
            @Mapping(target = "jointSubLoanInfoList", source = "req.withdraw.jointSubLoanInfoList"),
            @Mapping(target = "realFundCostIntRate", source = "req.withdraw.realFundCostIntRate"),
    })
    LoanBO convertLendIncomeContext(FundLendIncomeReq req);

    /**
     * 借据内部对象转换成内部对象
     *
     * @param context log入账上下文
     * @return 借据内部对象
     */
    @Mappings({
            @Mapping(target = "exBizOrderId", source = "adjustId"),
            @Mapping(target = "lendDate", source = "loanLog.lendingDate"),
            @Mapping(target = "withdrawDate", source = "loanLog.lendingDate"),
            @Mapping(target = "bank", source = "loanLog.bank"),
            @Mapping(target = "assetId", source = "loanLog.assetId"),
            @Mapping(target = "productCd", source = "loanLog.productCd"),
            @Mapping(target = "bankCardId", source = "loanLog.bankCardId"),
            @Mapping(target = "loanTerm", source = "loanLog.loanTerm"),
            @Mapping(target = "withdrawAmt", source = "loanLog.loanPrin"),
            @Mapping(target = "channel", constant = "SHHB"),
            @Mapping(target = "riskIntRate", source = "loanLog.riskIntRate"),
            @Mapping(target = "interestRate", source = "loanLog.intRate"),
            @Mapping(target = "lendPurpose", source = "loanLog.lendPurpose"),
            @Mapping(target = "collaborativeEntity", source = "loanLog.collaborativeEntity"),
    })
    LoanBO convertLoanBO(LogIncomeContext context);

    /**
     * 回灌还款计划列表转换成还款计划内部回灌对象列表
     *
     * @param rechargeTermList 回灌还款计划列表
     * @return 还款计划内部回灌对象列表
     */
    @Named("convertRechargeTermList")
    List<TermRechargeBO> convertRechargeTermList(List<RechargeTerm> rechargeTermList);

    /**
     * 回灌还款计划转换成还款计划内部回灌对象
     *
     * @param rechargeTerm 回灌还款计划
     * @return 还款计划内部回灌对象
     */
    @Mappings({
            @Mapping(target = "guaranteeFee", source = "guaranteeFee"),
            @Mapping(target = "interest", source = "interest"),
            @Mapping(target = "pmtDueDate", source = "pmtDueDate"),
            @Mapping(target = "principal", source = "principal"),
            @Mapping(target = "termNo", source = "termNo"),
    })
    TermRechargeBO convertRechargeTerm(RechargeTerm rechargeTerm);


    TermBO convertFormatTerm(TermWihBigDecimalBO termWihBigDecimalBO);

    /**
     * 转换Indicator枚举类型
     *
     * @param indicator Indicator字符串
     * @return Indicator枚举
     */
    @Named("convertIndicator")
    default Indicator convertIndicator(String indicator) {
        return Indicator.valueFrom(indicator);
    }

    /**
     * 放款入账文件内部对象转放款入账请求
     *
     * @param reqSerial 请求流水号
     * @param customerNo 客户号
     * @param lendFileIncomeBO 放款文件入账对象
     * @return 放款入账请求
     */
    @Mappings({
            @Mapping(target = "bizSerial", source = "lendFileIncomeBO.exBizOrderId"),
            @Mapping(target = "withdraw.billNo", source = "lendFileIncomeBO.billNo"),
            @Mapping(target = "withdraw.outBillNo", source = "lendFileIncomeBO.outBillNo"),
            @Mapping(target = "withdraw.fundBillNo", source = "lendFileIncomeBO.fundBillNo"),
            @Mapping(target = "withdraw.lendDate", source = "lendFileIncomeBO.lendDate"),
            @Mapping(target = "withdraw.withdrawDate", source = "lendFileIncomeBO.withdrawDate"),
            @Mapping(target = "withdraw.loanPrincipal", source = "lendFileIncomeBO.loanPrincipal"),
            @Mapping(target = "withdraw.loanTerm", source = "lendFileIncomeBO.loanTerm"),
            @Mapping(target = "withdraw.lendPurpose", source = "lendFileIncomeBO.lendPurpose"),
            @Mapping(target = "withdraw.productCd", source = "lendFileIncomeBO.productCd"),
            @Mapping(target = "withdraw.riskIntRate", source = "lendFileIncomeBO.riskIntRate"),
            @Mapping(target = "withdraw.bank", source = "lendFileIncomeBO.bank"),
            @Mapping(target = "withdraw.assetId", source = "lendFileIncomeBO.assetId"),
            @Mapping(target = "withdraw.channel", source = "lendFileIncomeBO.channel")
    })
    LendIncomeReq convertLendIncomeReq(String reqSerial,
                                       String customerNo,
                                       LendFileIncomeBO lendFileIncomeBO);

    /**
     * TermLogDTO转TermWihBigDecimalBO
     *
     * @param termLogDTO termLogDTO
     * @return TermWihBigDecimalBO
     */
    @Mappings({
            @Mapping(target = "cycleDays", ignore = true),
            @Mapping(target = "originPrincipal", source = "postOrigSchdPrin"),
            @Mapping(target = "originInterest", source = "postOrigSchdInt"),
            @Mapping(target = "originGuaranteeFee", source = "postOrigSchdGuarFee"),
            @Mapping(target = "principal", source = "postSchdTotalPrin"),
            @Mapping(target = "interest", source = "postSchdTotalInt"),
            @Mapping(target = "guaranteeFee", source = "postSchdTotalGuarFee"),
            @Mapping(target = "unpaidPrincipal", source = "postUnpaidPrin"),
            @Mapping(target = "unpaidInterest", source = "postUnpaidInt"),
            @Mapping(target = "unpaidGuaranteeFee", source = "postUnpaidGuarFee"),
            @Mapping(target = "couponInterest", source = "postCoupInt"),
            @Mapping(target = "couponGuaranteeFee", source = "postCoupGuarFee"),
            @Mapping(target = "originAcctingInterest", constant = "0"),
            @Mapping(target = "acctingInterest", constant = "0"),
            @Mapping(target = "originUnAcctingInterest", source = "postOrigSchdInt"),
            @Mapping(target = "unAcctingInterest", source = "postSchdTotalInt"),
            @Mapping(target = "adjUnAcctingInt", expression = "java(BigDecimalUtil.subtract(termLogDTO.getPostOrigSchdInt(), termLogDTO.getPostSchdTotalInt()))"),
            @Mapping(target = "rebateInterest", source = "postSchdTotalRebateInt"),
            @Mapping(target = "rebateGuaranteeFee", source = "postSchdTotalRebateGuarFee")
    })
    TermWihBigDecimalBO convertTermWihBigDecimalBO(TermLogDTO termLogDTO);

    /**
     * TermLogDTO转TermWihBigDecimalBO 列表
     *
     * @param termLogDTOList TermLogDTO列表
     * @return TermWihBigDecimalBO列表
     */
    List<TermWihBigDecimalBO> convertTermWihBigDecimalBOList(List<TermLogDTO> termLogDTOList);

}
