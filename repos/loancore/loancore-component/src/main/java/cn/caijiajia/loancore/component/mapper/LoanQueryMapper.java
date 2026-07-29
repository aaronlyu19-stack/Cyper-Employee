package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.resp.LoanItem;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.resp.TermItem;
import cn.caijiajia.loancore.common.resp.UserCancellationCheckResp;
import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import com.alibaba.fastjson.JSONPath;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * <pre>
 * 信贷账户相关参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/31
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanQueryMapper {

    LoanQueryMapper INSTANCE = Mappers.getMapper(LoanQueryMapper.class);

    /**
     * 分期映射
     *
     * @param term
     * @return
     */
    @Mappings({
            @Mapping(target = "billNo", source = "billNo"),
            @Mapping(target = "termNo", source = "termNo"),
            @Mapping(target = "termId", source = "termId"),
            @Mapping(target = "pmtDueDate", source = "pmtDueDate"),
            @Mapping(target = "originPrincipal", source = "origSchdPrin"),
            @Mapping(target = "originInterest", source = "origSchdInt"),
            @Mapping(target = "originGuaranteeFee", source = "origSchdGuarFee"),
            @Mapping(target = "originPenalty", source = "origSchdPen"),
            @Mapping(target = "originAmount", source = "origSchdAmt"),
            @Mapping(target = "principal", source = "schdTotalPrin"),
            @Mapping(target = "interest", source = "schdTotalInt"),
            @Mapping(target = "guaranteeFee", source = "schdTotalGuarFee"),
            @Mapping(target = "preFee", source = "schdTotalPreFee"),
            @Mapping(target = "penalty", source = "schdTotalPen"),
            @Mapping(target = "compound", source = "schdTotalComp"),
            @Mapping(target = "amount", source = "schdTotalAmt"),
            @Mapping(target = "paidPrincipal", source = "paidPrin"),
            @Mapping(target = "paidInterest", source = "paidInt"),
            @Mapping(target = "paidGuaranteeFee", source = "paidGuaranteeFee"),
            @Mapping(target = "paidPreFee", source = "paidPreFee"),
            @Mapping(target = "paidPenalty", source = "paidPen"),
            @Mapping(target = "paidCompound", source = "paidComp"),
            @Mapping(target = "paidAmount", source = "paidAmt"),
            @Mapping(target = "unpaidPrincipal", source = "unpaidPrin"),
            @Mapping(target = "unpaidInterest", source = "unpaidInt"),
            @Mapping(target = "unpaidGuaranteeFee", source = "unpaidGuarFee"),
            @Mapping(target = "unpaidPreFee", source = "unpaidPreFee"),
            @Mapping(target = "unpaidPenalty", source = "unpaidPen"),
            @Mapping(target = "unpaidCompound", source = "unpaidComp"),
            @Mapping(target = "unpaidAmount", source = "unpaidAmt"),
            @Mapping(target = "couponInterest", source = "coupInt"),
            @Mapping(target = "couponGuaranteeFee", source = "coupGuarFee"),
            @Mapping(target = "adjustPrincipal", source = "adjPrin"),
            @Mapping(target = "adjustInterest", source = "adjInt"),
            @Mapping(target = "adjustGuaranteeFee", source = "adjGuarFee"),
            @Mapping(target = "adjustPreFee", source = "adjPreFee"),
            @Mapping(target = "adjustPenalty", source = "adjPen"),
            @Mapping(target = "adjustCompound", source = "adjComp"),
            @Mapping(target = "termStatus", source = "termStatus"),
            @Mapping(target = "overdueStage", source = "overdueStage"),
            @Mapping(target = "acctingInterest", source = "acctingInt"),
    })
    TermBO convertTerm(TermDO term);

    /**
     * 分期映射
     *
     * @param term 分期
     * @param termExt 分期扩展信息
     * @return 响应值
     */
    @Mappings({
            @Mapping(target = "billNo", source = "term.billNo"),
            @Mapping(target = "termNo", source = "term.termNo"),
            @Mapping(target = "termId", source = "term.termId"),
            @Mapping(target = "pmtDueDate", source = "term.pmtDueDate"),
            @Mapping(target = "originPrincipal", source = "term.origSchdPrin"),
            @Mapping(target = "originInterest", source = "term.origSchdInt"),
            @Mapping(target = "originGuaranteeFee", source = "term.origSchdGuarFee"),
            @Mapping(target = "originPenalty", source = "term.origSchdPen"),
            @Mapping(target = "originAmount", source = "term.origSchdAmt"),
            @Mapping(target = "principal", source = "term.schdTotalPrin"),
            @Mapping(target = "interest", source = "term.schdTotalInt"),
            @Mapping(target = "guaranteeFee", source = "term.schdTotalGuarFee"),
            @Mapping(target = "preFee", source = "term.schdTotalPreFee"),
            @Mapping(target = "penalty", source = "term.schdTotalPen"),
            @Mapping(target = "compound", source = "term.schdTotalComp"),
            @Mapping(target = "amount", source = "term.schdTotalAmt"),
            @Mapping(target = "paidPrincipal", source = "term.paidPrin"),
            @Mapping(target = "paidInterest", source = "term.paidInt"),
            @Mapping(target = "paidGuaranteeFee", source = "term.paidGuaranteeFee"),
            @Mapping(target = "paidPreFee", source = "term.paidPreFee"),
            @Mapping(target = "paidPenalty", source = "term.paidPen"),
            @Mapping(target = "paidCompound", source = "term.paidComp"),
            @Mapping(target = "paidAmount", source = "term.paidAmt"),
            @Mapping(target = "unpaidPrincipal", source = "term.unpaidPrin"),
            @Mapping(target = "unpaidInterest", source = "term.unpaidInt"),
            @Mapping(target = "unpaidGuaranteeFee", source = "term.unpaidGuarFee"),
            @Mapping(target = "unpaidPreFee", source = "term.unpaidPreFee"),
            @Mapping(target = "unpaidPenalty", source = "term.unpaidPen"),
            @Mapping(target = "unpaidCompound", source = "term.unpaidComp"),
            @Mapping(target = "unpaidAmount", source = "term.unpaidAmt"),
            @Mapping(target = "couponInterest", source = "term.coupInt"),
            @Mapping(target = "couponGuaranteeFee", source = "term.coupGuarFee"),
            @Mapping(target = "adjustPrincipal", source = "term.adjPrin"),
            @Mapping(target = "adjustInterest", source = "term.adjInt"),
            @Mapping(target = "adjustGuaranteeFee", source = "term.adjGuarFee"),
            @Mapping(target = "adjustPreFee", source = "term.adjPreFee"),
            @Mapping(target = "adjustPenalty", source = "term.adjPen"),
            @Mapping(target = "adjustCompound", source = "term.adjComp"),
            @Mapping(target = "termStatus", source = "term.termStatus"),
            @Mapping(target = "overdueStage", source = "term.overdueStage"),
            @Mapping(target = "acctingInterest", source = "term.acctingInt"),
            @Mapping(target = "originAcctingInterest", source = "termExt.oriAcctingInt"),
            @Mapping(target = "originUnAcctingInterest", source = "termExt.oriUnAcctingInt"),
            @Mapping(target = "unAcctingInterest", source = "termExt.unAcctingInt"),
            @Mapping(target = "adjAcctingInt", source = "termExt.adjAcctingInt"),
            @Mapping(target = "adjUnAcctingInt", source = "termExt.adjUnAcctingInt"),
            @Mapping(target = "rebateInterest", source = "termExt.schdTotalRebateInt"),
            @Mapping(target = "rebateGuaranteeFee", source = "termExt.schdTotalRebateGuarFee")
    })
    TermBO convertTerm(TermDO term,TermExtDO termExt);

    @Mappings({
            @Mapping(target = "billNo", source = "subBillNo"),
            @Mapping(target = "mainBillNo", source = "mainBillNo"),
            @Mapping(target = "originPrincipal", source = "origSchdPrin"),
            @Mapping(target = "originInterest", source = "origSchdInt"),
            @Mapping(target = "originGuaranteeFee", source = "origSchdGuarFee"),
            @Mapping(target = "originPenalty", source = "origSchdPen"),
            @Mapping(target = "originAmount", source = "origSchdAmt"),
            @Mapping(target = "principal", source = "schdTotalPrin"),
            @Mapping(target = "interest", source = "schdTotalInt"),
            @Mapping(target = "guaranteeFee", source = "schdTotalGuarFee"),
            @Mapping(target = "preFee", source = "schdTotalPreFee"),
            @Mapping(target = "penalty", source = "schdTotalPen"),
            @Mapping(target = "amount", source = "schdTotalAmt"),
            @Mapping(target = "paidPrincipal", source = "paidPrin"),
            @Mapping(target = "paidInterest", source = "paidInt"),
            @Mapping(target = "paidGuaranteeFee", source = "paidGuaranteeFee"),
            @Mapping(target = "paidPreFee", source = "paidPreFee"),
            @Mapping(target = "paidPenalty", source = "paidPen"),
            @Mapping(target = "paidAmount", source = "paidAmt"),
            @Mapping(target = "unpaidPrincipal", source = "unpaidPrin"),
            @Mapping(target = "unpaidInterest", source = "unpaidInt"),
            @Mapping(target = "unpaidGuaranteeFee", source = "unpaidGuarFee"),
            @Mapping(target = "unpaidPreFee", source = "unpaidPreFee"),
            @Mapping(target = "unpaidPenalty", source = "unpaidPen"),
            @Mapping(target = "unpaidAmount", source = "unpaidAmt"),
            @Mapping(target = "couponInterest", source = "coupInt"),
            @Mapping(target = "adjustPrincipal", source = "adjPrin"),
            @Mapping(target = "adjustInterest", source = "adjInt"),
            @Mapping(target = "adjustGuaranteeFee", source = "adjGuarFee"),
            @Mapping(target = "adjustPreFee", source = "adjPreFee"),
            @Mapping(target = "adjustPenalty", source = "adjPen"),
            @Mapping(target = "termStatus", source = "termStatus"),
            @Mapping(target = "acctingInterest", source = "acctingInt"),

    })
    TermBO convertTerm(SubTermBO subTermDO);

    /**
     * 订单映射
     *
     * @param loan
     * @return
     */
    @Mappings({
            @Mapping(target = "exBizOrderId", source = "exBizOrderId"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "customerNo", source = "custId"),
            @Mapping(target = "loanAcctNo", source = "loanAcctNo"),
            @Mapping(target = "billNo", source = "billNo"),
            @Mapping(target = "overDueStage", source = "overDueStage"),
            @Mapping(target = "lendDate", source = "lendingDate"),
            @Mapping(target = "withdrawDate", source = "withdrawDate"),
            @Mapping(target = "bank", source = "bank"),
            @Mapping(target = "assetId", source = "assetId"),
            @Mapping(target = "productCd", source = "productCd"),
            @Mapping(target = "bankCardId", source = "bankCardId"),
            @Mapping(target = "loanTerm", source = "loanTerm"),
            @Mapping(target = "withdrawAmt", source = "withdrawAmt"),
            @Mapping(target = "extOrderType", source = "extOrderType"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "repayMethod", source = "repayMethod"),
            @Mapping(target = "riskIntRate", source = "riskIntRate"),
            @Mapping(target = "interestRate", source = "intRate"),
            @Mapping(target = "guaranteeCompany", source = "guarPartnerCd"),
            @Mapping(target = "subGuaranteeCompany", source = "subGuarPartnerCd"),
            @Mapping(target = "lendPurpose", source = "purpose"),
            @Mapping(target = "jointLoan", source = "isJointLoan"),
            @Mapping(target = "interestDate", source = "withdrawDate"),
            @Mapping(target = "loanStatus", source = "loanStatus"),
            @Mapping(target = "repayMethodParameterNo", source = "repayMethodParameterNo"),
            @Mapping(target = "stmtRepayDateParameterNo", source = "stmtRepayDateParameterNo"),
            @Mapping(target = "mappingRepayDateParameterNo", source = "mappingRepayDateParameterNo"),
            @Mapping(target = "adjustRepayDateParameterNo", source = "adjustRepayDateParameterNo"),
            @Mapping(target = "guaranteeParameterNo", source = "guaranteeParameterNo"),
            @Mapping(target = "doubleGuaranteeParameterNo", source = "doubleGuaranteeParameterNo"),
            @Mapping(target = "isJointLoan", source = "isJointLoan"),
            @Mapping(target = "penParameterNo", source = "penParameterNo"),
            @Mapping(target = "rateParameterNo", source = "rateParameterNo"),
            @Mapping(target = "fundCostIntRate", source = "fundCostIntRate"),
            @Mapping(target = "freeRepayParameterNo", source = "freeRepayParameterNo"),
    })
    LoanBO convertLoan(LoanDO loan);

    /**
     * 订单列表映射
     *
     * @param loanList
     * @return
     */
    List<LoanBO> convertLoan(List<LoanDO> loanList);

    /**
     * 分期列表映射
     *
     * @param termList
     * @return
     */
    List<TermBO> convertTerm(List<TermDO> termList);

    /**
     * 订单转快照映射
     *
     * @param currentTerm
     * @return
     */
    TermBO snapshotTermBO(TermBO currentTerm);

    /**
     * 订单列表转快照映射
     *
     * @param currentTermList
     * @return
     */
    List<TermBO> snapshotTermBOList(List<TermBO> currentTermList);

    /**
     * 订单列表转快照映射
     *
     * @param currentTermList currentTermList
     * @return TermDOList
     */
    List<TermDO> snapshotTermDOList(List<TermDO> currentTermList);

    /**
     * 订单转快照映射
     *
     * @param currentTermExt currentTermExt
     * @return TermExtDO
     */
    TermExtDO snapshotTermExtDO(TermExtDO currentTermExt);

    /**
     * 订单列表转快照映射
     *
     * @param currentTermExtList currentTermExtList
     * @return TermExtDOList
     */
    List<TermExtDO> snapshotTermExtDOList(List<TermExtDO> currentTermExtList);

    /**
     * 订单列表转快照映射
     *
     * @param termMap
     * @return
     */
    default Map<String, List<TermBO>> snapshotTermMap(Map<String, List<TermBO>> termMap) {
        if (termMap == null) {
            return null;
        }
        Map<String, List<TermBO>> result = new java.util.HashMap<>();
        for (Map.Entry<String, List<TermBO>> entry : termMap.entrySet()) {
            result.put(entry.getKey(), snapshotTermBOList(entry.getValue()));
        }
        return result;
    }

    /**
     * 订单列表转快照映射
     *
     * @param termMap
     * @return
     */
    Map<String, TermBO> snapshotSignleTermMap(Map<String, TermBO> termMap);


    SubLoanBO convertSubLoan(SubLoanDO subLoanDO);
    List<SubLoanBO> convertSubLoanList(List<SubLoanDO> subLoanDO);

    SubTermBO convertSubTerm(SubTermDO subTermDO);
    List<SubTermBO> convertSubTermList(List<SubTermDO> subTermDO);

    /**
     * 分期转快照映射
     *
     * @param currentTerm
     * @return
     */
    TermWihBigDecimalBO snapshotTerm(TermWihBigDecimalBO currentTerm);

    /**
     * 分期列表转快照映射
     *
     * @param currentTermList
     * @return
     */
    List<TermWihBigDecimalBO> snapshotTermList(List<TermWihBigDecimalBO> currentTermList);

    /**
     * 订单列表转快照映射
     *
     * @param loan
     * @return
     */
    LoanBO snapshotLoan(LoanBO loan);

    /**
     * 订单列表转快照映射
     *
     * @param loanMap
     * @return
     */
    default Map<String, LoanBO> snapshotLoanMap(Map<String,LoanBO> loanMap) {
        if (loanMap == null) {
            return null;
        }
        Map<String, LoanBO> result = new java.util.HashMap<>();
        for (Map.Entry<String, LoanBO> entry : loanMap.entrySet()) {
            result.put(entry.getKey(), snapshotLoan(entry.getValue()));
        }
        return result;
    }

    /**
     * 订单列表转快照映射
     *
     * @param termTagBoMap termTagBoMap
     * @return termTagBoMap
     */
    Map<String, TermTagBo> snapshotTermTagMap(Map<String, TermTagBo> termTagBoMap);

    /**
     * 订单映射
     *
     * @param loan
     * @param loanTag
     * @return
     */
    @Mappings({
            @Mapping(target = "uid", source = "loan.uid"),
            @Mapping(target = "billNo", source = "loan.billNo"),
            @Mapping(target = "exBizOrderId", source = "loan.exBizOrderId"),
            @Mapping(target = "productCd", source = "loan.productCd"),
            @Mapping(target = "bank", source = "loan.bank"),
            @Mapping(target = "assetId", source = "loan.assetId"),
            @Mapping(target = "businessType", source = "loan.businessType"),
            @Mapping(target = "bankCardId", source = "loan.bankCardId"),
            @Mapping(target = "loanTerm", source = "loan.loanTerm"),
            @Mapping(target = "loanPrin", source = "loan.loanPrin"),
//            @Mapping(target = "xfrOutPrin", source = "loan.xfrOutPrin"),
            @Mapping(target = "repayMethod", source = "loan.repayMethod"),
            @Mapping(target = "withdrawAmt", source = "loan.withdrawAmt"),
            @Mapping(target = "withdrawDate", source = "loan.withdrawDate"),
            @Mapping(target = "createdAt", source = "loan.createdAt"),
            @Mapping(target = "updatedAt", source = "loan.updatedAt"),
            @Mapping(target = "applyTime", source = "loan.createdAt"),
            @Mapping(target = "loanStatus", source = "loan.loanStatus"),
//            @Mapping(target = "depositBal", source = "loan.depositBal"),
            @Mapping(target = "settleReduceAmount", source = "loan.settWavAmt"),
            @Mapping(target = "exceedStatus", source = "loan.overDueStage"),
            @Mapping(target = "cutOverdueStage", source = "loan.cutOverDueStage"),
            @Mapping(target = "overdueDays", source = "loan.overdueDays"),
            @Mapping(target = "paidOutDate", source = "loan.paidOutDate"),
            @Mapping(target = "riskIntRate", source = "loan.riskIntRate"),
            @Mapping(target = "jointLoan", source = "loan.isJointLoan"),
            @Mapping(target = "interestRate", source = "loan.intRate"),
            @Mapping(target = "penRate", source = "loan.penRate"),
            @Mapping(target = "schRefundAmt", source = "loan.schRefundAmt"),
            @Mapping(target = "totRefundAmt", source = "loan.totRefundAmt"),
            @Mapping(target = "totCompensateRefund", source = "loan.totCompensateRefund"),
            @Mapping(target = "couponInfo", source = "loan.coupInfo"),
            @Mapping(target = "channel", source = "loan.channel"),
//            @Mapping(target = "extOrderType", source = "loan.extOrderType"),
            @Mapping(target = "fullRefundInd", source = "loan.fullRefundInd"),
            @Mapping(target = "guaranteeCompany", source = "loan.guarPartnerCd"),
            @Mapping(target = "returnAmt", source = "loan.returnAmt"),
            @Mapping(target = "processTagType", source = "loanTag.processTagType"),
            @Mapping(target = "processTagTime", source = "loanTag.processTagTime"),
            @Mapping(target = "handleTagType", source = "loanTag.handleTagType"),
            @Mapping(target = "handleTagTime", source = "loanTag.handleTagTime"),
            @Mapping(target = "handleSoldTo", source = "loanTag.handleTagContent", qualifiedByName = "getHandleSoldTo"),
            @Mapping(target = "paidGuaranteeFee", ignore = true),
            @Mapping(target = "paidPen", ignore = true),
            @Mapping(target = "paidLateFee", ignore = true),
            @Mapping(target = "paidPreFee", ignore = true)
    })
    LoanItem convertLoanItem(LoanDO loan, LoanTagDO loanTag);

    /**
     * 分期映射
     *
     * @param term
     * @param termExt
     * @param termTag
     * @return
     */
    @Mappings({
            @Mapping(target = "termId", source = "term.termId"),
            @Mapping(target = "termStatus", source = "term.termStatus"),
            @Mapping(target = "termNo", source = "term.termNo"),
            @Mapping(target = "stmtNo", source = "term.stmtNo"),
            @Mapping(target = "repaymentDate", source = "term.pmtDueDate"),
            @Mapping(target = "graceDate", source = "term.graceDate"),
//            @Mapping(target = "paidOutDate", source = "term.paidOutDate"),
            @Mapping(target = "paidOutTime", source = "term.paidOutTime"),
            @Mapping(target = "exceedStatus", source = "term.overdueStage"),
            @Mapping(target = "overdueDays", source = "term.overdueDays"),
            @Mapping(target = "returnDepositBal", source = "term.returnDepositBal", defaultValue = "0"),
            @Mapping(target = "payFlag", source = "term.payFlag"),
            @Mapping(target = "originalTotalAmount", source = "term.origSchdAmt", defaultValue = "0"),
            @Mapping(target = "originalPrincipal", source = "term.origSchdPrin", defaultValue = "0"),
            @Mapping(target = "originalInterest", source = "term.origSchdInt", defaultValue = "0"),
            @Mapping(target = "originalGuaranteeFee", source = "term.origSchdGuarFee", defaultValue = "0"),
            @Mapping(target = "originalPen", source = "term.origSchdPen", defaultValue = "0"),
            @Mapping(target = "originalLateFee", source = "term.origSchdLateFee", defaultValue = "0"),
            @Mapping(target = "originalPreFee", source = "term.origSchdPreFee", defaultValue = "0"),
            @Mapping(target = "originalCompFee", source = "term.origSchdComp", defaultValue = "0"),
            @Mapping(target = "scheduledAmount", source = "term.schdTotalAmt", defaultValue = "0"),
            @Mapping(target = "scheduledPrincipal", source = "term.schdTotalPrin", defaultValue = "0"),
            @Mapping(target = "scheduledInterest", source = "term.schdTotalInt", defaultValue = "0"),
            @Mapping(target = "scheduledGuaranteeFee", source = "term.schdTotalGuarFee", defaultValue = "0"),
            @Mapping(target = "scheduledPen", source = "term.schdTotalPen", defaultValue = "0"),
            @Mapping(target = "scheduledLateFee", source = "term.schdTotalLateFee", defaultValue = "0"),
            @Mapping(target = "scheduledPreFee", source = "term.schdTotalPreFee", defaultValue = "0"),
            @Mapping(target = "scheduledCompFee", source = "term.schdTotalComp", defaultValue = "0"),
            @Mapping(target = "couponAmount", source = "term.coupAmt", defaultValue = "0"),
            @Mapping(target = "couponPrincipal", source = "term.coupPrin", defaultValue = "0"),
            @Mapping(target = "couponInterest", source = "term.coupInt", defaultValue = "0"),
            @Mapping(target = "couponGuaranteeFee", source = "term.coupGuarFee", defaultValue = "0"),
            @Mapping(target = "adjustAmount", source = "term.adjAmt", defaultValue = "0"),
            @Mapping(target = "adjustPrincipal", source = "term.adjPrin", defaultValue = "0"),
            @Mapping(target = "adjustInterest", source = "term.adjInt", defaultValue = "0"),
            @Mapping(target = "adjustGuaranteeFee", source = "term.adjGuarFee", defaultValue = "0"),
            @Mapping(target = "adjustPen", source = "term.adjPen", defaultValue = "0"),
            @Mapping(target = "adjustLateFee", source = "term.adjLateFee", defaultValue = "0"),
            @Mapping(target = "adjustPreFee", source = "term.adjPreFee", defaultValue = "0"),
            @Mapping(target = "adjustCompFee", source = "term.adjComp", defaultValue = "0"),
            @Mapping(target = "paidAmount", source = "term.paidAmt", defaultValue = "0"),
            @Mapping(target = "paidPrincipal", source = "term.paidPrin", defaultValue = "0"),
            @Mapping(target = "paidInterest", source = "term.paidInt", defaultValue = "0"),
            @Mapping(target = "paidGuaranteeFee", source = "term.paidGuaranteeFee", defaultValue = "0"),
            @Mapping(target = "paidPen", source = "term.paidPen", defaultValue = "0"),
            @Mapping(target = "paidLateFee", source = "term.paidLateFee", defaultValue = "0"),
            @Mapping(target = "paidPreFee", source = "term.paidPreFee", defaultValue = "0"),
            @Mapping(target = "paidCompFee", source = "term.paidComp", defaultValue = "0"),
            @Mapping(target = "unpaidAmount", source = "term.unpaidAmt", defaultValue = "0"),
            @Mapping(target = "unpaidPrincipal", source = "term.unpaidPrin", defaultValue = "0"),
            @Mapping(target = "unpaidInterest", source = "term.unpaidInt", defaultValue = "0"),
            @Mapping(target = "unpaidGuaranteeFee", source = "term.unpaidGuarFee", defaultValue = "0"),
            @Mapping(target = "unpaidPen", source = "term.unpaidPen", defaultValue = "0"),
            @Mapping(target = "unpaidLateFee", source = "term.unpaidLateFee", defaultValue = "0"),
            @Mapping(target = "unpaidPreFee", source = "term.unpaidPreFee", defaultValue = "0"),
            @Mapping(target = "unpaidCompFee", source = "term.unpaidComp", defaultValue = "0"),
            @Mapping(target = "createdAt", source = "term.createdAt"),
            @Mapping(target = "updatedAt", source = "term.updatedAt"),
            @Mapping(target = "compensated", source = "term.compensated"),
            @Mapping(target = "buyback", source = "term.buyback"),
            @Mapping(target = "rebateAmount", source = "termExt.schdTotalRebateAmt", defaultValue = "0"),
            @Mapping(target = "rebatePrincipal", source = "termExt.schdTotalRebatePrin", defaultValue = "0"),
            @Mapping(target = "rebateInterest", source = "termExt.schdTotalRebateInt", defaultValue = "0"),
            @Mapping(target = "rebateGuaranteeFee", source = "termExt.schdTotalRebateGuarFee", defaultValue = "0"),
            @Mapping(target = "rebatePreFee", source = "termExt.schdTotalRebatePreFee", defaultValue = "0"),
            @Mapping(target = "rebatedAmount", source = "termExt.rebatedAmt", defaultValue = "0"),
            @Mapping(target = "rebatedPrincipal", source = "termExt.rebatedPrin", defaultValue = "0"),
            @Mapping(target = "rebatedInterest", source = "termExt.rebatedInt", defaultValue = "0"),
            @Mapping(target = "rebatedGuaranteeFee", source = "termExt.rebatedGuarFee", defaultValue = "0"),
            @Mapping(target = "rebatedPreFee", source = "termExt.rebatedPreFee", defaultValue = "0"),
            @Mapping(target = "processTagType", source = "termTag.processTagType"),
            @Mapping(target = "processTagTime", source = "termTag.processTagTime"),
            @Mapping(target = "handleTagType", source = "termTag.handleTagType"),
            @Mapping(target = "handleTagTime", source = "termTag.handleTagTime"),
            @Mapping(target = "handleSoldTo", source = "termTag.handleTagContent", qualifiedByName = "getSoldTo"),
    })
    TermItem convertTermItem(TermDO term, TermExtDO termExt, TermTagDO termTag);

    @Named("getSoldTo")
    default String getSoldTo(String content) {
        return Optional.ofNullable(content).map(it -> JSONPath.compile("$..soldTo").<String>eval(it, String.class)).orElse(null);
    }

    /**
     * 分期转快照映射
     *
     * @param term
     * @return
     */
    TermDO snapshotTermDO(TermDO term);

    /**
     * 分期列表转快照映射
     *
     * @param termMap
     * @return
     */
    Map<String, TermDO> snapshotTermDOMap(Map<String, TermDO> termMap);

    /**
     * 订单转快照映射
     *
     * @param loan
     * @return
     */
    LoanDO snapshotLoanDO(LoanDO loan);

    /**
     * 订单列表转快照映射
     *
     * @param loanMap
     * @return
     */
    Map<String, LoanDO> snapshotLoanDOMap(Map<String, LoanDO> loanMap);

    Map<String, List<TermDO>> snapshotTermDOByBillNoMap(Map<String, List<TermDO>> termDOMap);

    PaginationResp<LoanItem> convertLoanItemPage(PaginationResp<LoanDO> loanDOPage);

    @Mappings({
            @Mapping(target = "uid", source = "loan.uid"),
            @Mapping(target = "billNo", source = "loan.billNo"),
            @Mapping(target = "exBizOrderId", source = "loan.exBizOrderId"),
            @Mapping(target = "productCd", source = "loan.productCd"),
            @Mapping(target = "bank", source = "loan.bank"),
            @Mapping(target = "assetId", source = "loan.assetId"),
            @Mapping(target = "businessType", source = "loan.businessType"),
            @Mapping(target = "bankCardId", source = "loan.bankCardId"),
            @Mapping(target = "loanTerm", source = "loan.loanTerm"),
            @Mapping(target = "loanPrin", source = "loan.loanPrin"),
            @Mapping(target = "repayMethod", source = "loan.repayMethod"),
            @Mapping(target = "withdrawAmt", source = "loan.withdrawAmt"),
            @Mapping(target = "withdrawDate", source = "loan.withdrawDate"),
            @Mapping(target = "loanStatus", source = "loan.loanStatus"),
            @Mapping(target = "settleReduceAmount", source = "loan.settWavAmt"),
            @Mapping(target = "exceedStatus", source = "loan.overDueStage"),
            @Mapping(target = "cutOverdueStage", source = "loan.cutOverDueStage"),
            @Mapping(target = "overdueDays", source = "loan.overdueDays"),
            @Mapping(target = "paidOutDate", source = "loan.paidOutDate"),
            @Mapping(target = "riskIntRate", source = "loan.riskIntRate"),
            @Mapping(target = "jointLoan", source = "loan.isJointLoan"),
            @Mapping(target = "interestRate", source = "loan.intRate"),
            @Mapping(target = "penRate", source = "loan.penRate"),
            @Mapping(target = "schRefundAmt", source = "loan.schRefundAmt"),
            @Mapping(target = "totRefundAmt", source = "loan.totRefundAmt"),
            @Mapping(target = "totCompensateRefund", source = "loan.totCompensateRefund"),
            @Mapping(target = "couponInfo", source = "loan.coupInfo"),
            @Mapping(target = "channel", source = "loan.channel"),
            @Mapping(target = "fullRefundInd", source = "loan.fullRefundInd"),
            @Mapping(target = "guaranteeCompany", source = "loan.guarPartnerCd"),
            @Mapping(target = "returnAmt", source = "loan.returnAmt"),
    })
    LoanItem convertLoanItem(LoanDO loan);

    List<TermItem> convertTermItems(List<TermDO> termDOS);


    @Mappings({
            @Mapping(target = "termId", source = "term.termId"),
            @Mapping(target = "termStatus", source = "term.termStatus"),
            @Mapping(target = "termNo", source = "term.termNo"),
            @Mapping(target = "stmtNo", source = "term.stmtNo"),
            @Mapping(target = "repaymentDate", source = "term.pmtDueDate"),
            @Mapping(target = "graceDate", source = "term.graceDate"),
            @Mapping(target = "paidOutTime", source = "term.paidOutTime"),
            @Mapping(target = "exceedStatus", source = "term.overdueStage"),
            @Mapping(target = "overdueDays", source = "term.overdueDays"),
            @Mapping(target = "returnDepositBal", source = "term.returnDepositBal", defaultValue = "0"),
            @Mapping(target = "payFlag", source = "term.payFlag"),
            @Mapping(target = "originalTotalAmount", source = "term.origSchdAmt", defaultValue = "0"),
            @Mapping(target = "originalPrincipal", source = "term.origSchdPrin", defaultValue = "0"),
            @Mapping(target = "originalInterest", source = "term.origSchdInt", defaultValue = "0"),
            @Mapping(target = "originalGuaranteeFee", source = "term.origSchdGuarFee", defaultValue = "0"),
            @Mapping(target = "originalPen", source = "term.origSchdPen", defaultValue = "0"),
            @Mapping(target = "originalLateFee", source = "term.origSchdLateFee", defaultValue = "0"),
            @Mapping(target = "originalPreFee", source = "term.origSchdPreFee", defaultValue = "0"),
            @Mapping(target = "originalCompFee", source = "term.origSchdComp", defaultValue = "0"),
            @Mapping(target = "scheduledAmount", source = "term.schdTotalAmt", defaultValue = "0"),
            @Mapping(target = "scheduledPrincipal", source = "term.schdTotalPrin", defaultValue = "0"),
            @Mapping(target = "scheduledInterest", source = "term.schdTotalInt", defaultValue = "0"),
            @Mapping(target = "scheduledGuaranteeFee", source = "term.schdTotalGuarFee", defaultValue = "0"),
            @Mapping(target = "scheduledPen", source = "term.schdTotalPen", defaultValue = "0"),
            @Mapping(target = "scheduledLateFee", source = "term.schdTotalLateFee", defaultValue = "0"),
            @Mapping(target = "scheduledPreFee", source = "term.schdTotalPreFee", defaultValue = "0"),
            @Mapping(target = "scheduledCompFee", source = "term.schdTotalComp", defaultValue = "0"),
            @Mapping(target = "couponAmount", source = "term.coupAmt", defaultValue = "0"),
            @Mapping(target = "couponPrincipal", source = "term.coupPrin", defaultValue = "0"),
            @Mapping(target = "couponInterest", source = "term.coupInt", defaultValue = "0"),
            @Mapping(target = "couponGuaranteeFee", source = "term.coupGuarFee", defaultValue = "0"),
            @Mapping(target = "adjustAmount", source = "term.adjAmt", defaultValue = "0"),
            @Mapping(target = "adjustPrincipal", source = "term.adjPrin", defaultValue = "0"),
            @Mapping(target = "adjustInterest", source = "term.adjInt", defaultValue = "0"),
            @Mapping(target = "adjustGuaranteeFee", source = "term.adjGuarFee", defaultValue = "0"),
            @Mapping(target = "adjustPen", source = "term.adjPen", defaultValue = "0"),
            @Mapping(target = "adjustLateFee", source = "term.adjLateFee", defaultValue = "0"),
            @Mapping(target = "adjustPreFee", source = "term.adjPreFee", defaultValue = "0"),
            @Mapping(target = "adjustCompFee", source = "term.adjComp", defaultValue = "0"),
            @Mapping(target = "paidAmount", source = "term.paidAmt", defaultValue = "0"),
            @Mapping(target = "paidPrincipal", source = "term.paidPrin", defaultValue = "0"),
            @Mapping(target = "paidInterest", source = "term.paidInt", defaultValue = "0"),
            @Mapping(target = "paidGuaranteeFee", source = "term.paidGuaranteeFee", defaultValue = "0"),
            @Mapping(target = "paidPen", source = "term.paidPen", defaultValue = "0"),
            @Mapping(target = "paidLateFee", source = "term.paidLateFee", defaultValue = "0"),
            @Mapping(target = "paidPreFee", source = "term.paidPreFee", defaultValue = "0"),
            @Mapping(target = "paidCompFee", source = "term.paidComp", defaultValue = "0"),
            @Mapping(target = "unpaidAmount", source = "term.unpaidAmt", defaultValue = "0"),
            @Mapping(target = "unpaidPrincipal", source = "term.unpaidPrin", defaultValue = "0"),
            @Mapping(target = "unpaidInterest", source = "term.unpaidInt", defaultValue = "0"),
            @Mapping(target = "unpaidGuaranteeFee", source = "term.unpaidGuarFee", defaultValue = "0"),
            @Mapping(target = "unpaidPen", source = "term.unpaidPen", defaultValue = "0"),
            @Mapping(target = "unpaidLateFee", source = "term.unpaidLateFee", defaultValue = "0"),
            @Mapping(target = "unpaidPreFee", source = "term.unpaidPreFee", defaultValue = "0"),
            @Mapping(target = "unpaidCompFee", source = "term.unpaidComp", defaultValue = "0"),
    })
    TermItem convertTermItem(TermDO term);

    /**
     * 转换标签
     *
     * @param loanTag  DO
     * @return  BO
     */
    LoanTagBo convertLoanTagBo(LoanTagDO loanTag);

    /**
     * 转换标签
     *
     * @param termTag  BO
     * @return  DO
     */
    LoanTagDO convertLoanTagDo(LoanTagBo termTag);

    /**
     * 转换标签
     *
     * @param loanTags  DO
     * @return  BO
     */
    List<LoanTagBo> convertLoanTagBo(List<LoanTagDO> loanTags);

    /**
     * 转换标签
     *
     * @param loanTagBos  BO
     * @return  DO
     */
    List<LoanTagDO> convertLoanTagDo(List<LoanTagBo> loanTagBos);


    /**
     * 转换标签
     *
     * @param termTag  BO
     * @return  DO
     */
    TermTagDO convertTermTagDO(TermTagBo termTag);

    /**
     * 批量转换标签
     *
     * @param termTag  DO
     * @return  BO
     */
    TermTagBo convertTermTagBo(TermTagDO termTag);

    /**
     * 批量转换标签
     *
     * @param termTagList  DO
     * @return  BO
     */
    List<TermTagBo> convertTermTagBoList(List<TermTagDO> termTagList);

    /**
     * 批量转换标签
     *
     * @param termTagList  BO
     * @return  DO
     */
    List<TermTagDO> convertTermTagDOList(List<TermTagBo> termTagList);

    /**
     * convertActiveLoanDetail
     *
     * @param activeLoan 在贷订单
     * @return UserCancellationCheckResp.ActiveLoanDetail
     */
    @Mappings({
            @Mapping(target = "orderNo", source = "activeLoan.billNo")
    })
    UserCancellationCheckResp.ActiveLoanDetail convertActiveLoanDetail(LoanItem activeLoan);

    /**
     * convertActiveLoanDetails
     *
     * @param activeLoans 在贷订单明细
     * @return List<UserCancellationCheckResp.ActiveLoanDetail>
     */
    List<UserCancellationCheckResp.ActiveLoanDetail> convertActiveLoanDetails(List<LoanItem> activeLoans);

    /**
     * convertRebateOrder
     *
     * @param rebateLoan 返现订单
     * @return UserCancellationCheckResp.RebateOrder
     */
    @Mappings({
            @Mapping(target = "orderNo", source = "rebateLoan.billNo"),
            @Mapping(target = "leftRebateAmt", expression = "java(Math.min(rebateLoan.getTotalRefundableAmt(), rebateLoan.getRepayRefundableAmt() + rebateLoan.getRebateRefundableAmt()))")
    })
    UserCancellationCheckResp.RebateOrder convertRebateOrder(LoanItem rebateLoan);

    /**
     * convertRebateOrders
     *
     * @param rebateLoans 返现订单明细
     * @return List<UserCancellationCheckResp.RebateOrder>
     */
    List<UserCancellationCheckResp.RebateOrder> convertRebateOrders(List<LoanItem> rebateLoans);

    /**
     * copyLoanBoList
     *
     * @param value LoanBO
     * @return LoanBO
     */
    @Named("copyLoanBoList")
    LoanBO copyLoanBoList(LoanBO value);

    /**
     * copyTermBoList
     *
     * @param value TermBO
     * @return TermBO
     */
    @Named("copyTermBoList")
    List<TermBO> copyTermBoList(List<TermBO> termBO);
}
