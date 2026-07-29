package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.req.*;
import cn.caijiajia.loancore.common.resp.*;
import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.repay.*;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.function.bo.RepayGuaranteeFee;
import cn.caijiajia.loancore.function.bo.RepayInterest;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 还款服务相关参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/31
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface RepayMapper {

    RepayMapper INSTANCE = Mappers.getMapper(RepayMapper.class);

    /**
     * 还款试算请求转换内部业务对象
     *
     * @param req 还款试算请求
     * @return 内部业务对象
     */
    @Mappings({
            @Mapping(target = "trial", constant = "Y"),
            @Mapping(target = "repaySerialNo", source = "repaySerialNo"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "repayDay", source = "repayDay"),
            @Mapping(target = "repayAmount", source = "repayAmount"),
            @Mapping(target = "inputAmount", source = "inputAmount"),
            @Mapping(target = "repayLoanList", source = "repayLoanList", qualifiedByName = "convertRepayLoanList"),
    })
    @BeanMapping(ignoreByDefault = true)
    RepayBO convertRepay(RepayTrialReq req);

    @Mappings({
            @Mapping(target = "compensateDeduct", constant = "N"),
            @Mapping(target = "deductInfoList", source = "deductInfoList", qualifiedByName = "copyDeductList"),
            @Mapping(target = "loanCodeConfigMap", ignore = true),
            @Mapping(target = "loanDO", ignore = true),
            @Mapping(target = "termDO", ignore = true)
    })
    DeductBO convertDeduct(DeductReq req);

    /**
     * 还款订单转换内部业务对象
     *
     * @param repayLoan 还款订单
     * @return 内部业务对象
     */
    @Mappings({
            @Mapping(target = "billNo", source = "billNo"),
            @Mapping(target = "repayTermList", source = "repayTermList", qualifiedByName = "convertRepayTermList"),
    })
    @BeanMapping(ignoreByDefault = true)
    RepayLoanBO convertRepayLoan(RepayLoan repayLoan);


    RepayInterest copyRepayInterest(RepayInterest repayLoan);



    /**
     * 还款订单列表转换内部业务对象列表
     *
     * @param repayLoanList 还款订单列表
     * @return 内部业务对象列表
     */
    @Named("convertRepayLoanList")
    List<RepayLoanBO> convertRepayLoanList(List<RepayLoan> repayLoanList);

    /**
     * 还款分期转换内部业务对象
     *
     * @param repayTerm 还款分期
     * @return 内部业务对象
     */
    @Mappings({
            @Mapping(target = "termId", source = "termId"),
    })
    @BeanMapping(ignoreByDefault = true)
    RepayTermBO convertRepayTerm(RepayTerm repayTerm);

    /**
     * 还款分期列表转换内部业务对象列表
     *
     * @param repayTermList 还款分期列表
     * @return 内部业务对象列表
     */
    @Named("convertRepayTermList")
    List<RepayTermBO> convertRepayTermList(List<RepayTerm> repayTermList);

    /**
     * 还款申请请求转换内部业务对象
     *
     * @param req 还款申请
     * @return 内部业务对象
     */
    @Mappings({
            @Mapping(target = "repaySerialNo", source = "repaySerialNo"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "repayDay", source = "repayDay"),
            @Mapping(target = "deductType", source = "deductType"),
            @Mapping(target = "repayLoanList", source = "repayLoanList", qualifiedByName = "convertRepayLoanList"),
    })
    @BeanMapping(ignoreByDefault = true)
    RepayBO convertRepay(RepayApplyReq req);

    RepayBO copy(RepayBO repayBO);

    RepayLoanBO copy(RepayLoanBO repayLoanBO);
    RepayTermBO copy(RepayTermBO repayLoanBO);

    /**
     * 还款入账请求转换内部业务对象
     *
     * @param req 还款申请
     * @return 内部业务对象
     */
    @Mappings({
            @Mapping(target = "repaySerialNo", source = "repaySerialNo"),
            @Mapping(target = "trial", constant = "N"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "repayLoanList", source = "repayIncomeLoanList", qualifiedByName = "convertRepayIncomeLoan"),
            @Mapping(target = "repayDeductList", source = "deductDetailList", qualifiedByName = "convertRepayDeductList"),
            @Mapping(target = "repayAmount", expression = "java(req.getDeductDetailList().stream().mapToInt(DeductInfo::getDeductAmount).sum())"),
    })
    @BeanMapping(ignoreByDefault = true)
    RepayBO convertRepay(RepayIncomeReq req);

    @Named("convertRepayIncomeLoan")
    List<RepayLoanBO> convertRepayIncomeLoan(List<RepayIncomeLoan> repayIncomeLoanList);

    @Mappings({
            @Mapping(target = "repayTermList", source = "repayIncomeTermList"),
            @Mapping(target = "repayTermRechargeList", source = "repayTermRechargeList"),
            @Mapping(target = "billNo", source = "billNo"),
    })
    @BeanMapping(ignoreByDefault = true)
    RepayLoanBO convertRepayIncomeLoan(RepayIncomeLoan repayIncomeLoan);

    List<RepayTermBO> convertRepayIncomeTerms(List<RepayIncomeTerm> repayIncomeTermList);

    List<RepayTermRechargeBO> convertRepayTermRecharge(List<RepayTermRecharge> repayTermRecharge);

    @Mappings({
            @Mapping(target = "termId", source = "termId"),
            @Mapping(target = "repaySceneEnum", source = "repaySceneEnum"),
    })
    @BeanMapping(ignoreByDefault = true)
    RepayTermBO convertRepayIncomeTerm(RepayIncomeTerm RepayIncomeTerm);

    @Mappings({
            @Mapping(target = "leftDeductAmount", source = "deductAmount"),
    })
    RepayDeductBO convertRepayDeduct(DeductInfo deductInfo);

    @Named("convertRepayDeductList")
    List<RepayDeductBO> convertRepayDeductList(List<DeductInfo> deductInfoList);

    List<DeductInfo> copyDeductList(List<DeductInfo> deductInfo);

    DeductInfo copy(DeductInfo deductInfo);

    /**
     * 还款解锁请求转换内部业务对象
     *
     * @param req 还款解锁请求
     * @return 内部业务对象
     */
    RepayBO convertRepay(RepayClearReq req);

    /**
     * 还款试算订单合并分期明细应还金额
     *
     * @param repayTrialLoan 还款试算订单
     * @param repayTrialTerm 分期明细
     */
    @Mappings({
            @Mapping(target = "repayAmount", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayAmount(), repayTrialTerm.getRepayAmount()))"),
            @Mapping(target = "repayPrincipal", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayPrincipal(), repayTrialTerm.getRepayPrincipal()))"),
            @Mapping(target = "repayInterest", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayInterest(), repayTrialTerm.getRepayInterest()))"),
            @Mapping(target = "repayGuaranteeFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayGuaranteeFee(), repayTrialTerm.getRepayGuaranteeFee()))"),
            @Mapping(target = "repayPen", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayPen(), repayTrialTerm.getRepayPen()))"),
            @Mapping(target = "repayPreFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayPreFee(), repayTrialTerm.getRepayPreFee()))"),
            @Mapping(target = "repayLateFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayLateFee(), repayTrialTerm.getRepayLateFee()))"),
            @Mapping(target = "repayCompFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayCompFee(), repayTrialTerm.getRepayCompFee()))"),
    })
    @BeanMapping(ignoreByDefault = true)
    void fillLoanRepayAmount(@MappingTarget RepayTrialLoan repayTrialLoan, RepayTrialTerm repayTrialTerm);
    /**
     * 还款试算订单合并分期明细应还金额
     *
     * @param repayTrialLoan 还款试算订单
     * @param repayTrialTerm 分期明细
     */
    @Mappings({
            @Mapping(target = "repayAmount", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayAmount(), repayTrialTerm.getRepayAmount()))"),
            @Mapping(target = "repayPrincipal", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayPrincipal(), repayTrialTerm.getRepayPrincipal()))"),
            @Mapping(target = "repayInterest", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayInterest(), repayTrialTerm.getRepayInterest()))"),
            @Mapping(target = "repayGuaranteeFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayGuaranteeFee(), repayTrialTerm.getRepayGuaranteeFee()))"),
            @Mapping(target = "repayPen", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayPen(), repayTrialTerm.getRepayPen()))"),
            @Mapping(target = "repayPreFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayTrialLoan.getRepayPreFee(), repayTrialTerm.getRepayPreFee()))"),
    })
    @BeanMapping(ignoreByDefault = true)
    void fillLoanRepayAmount(@MappingTarget SubRepayTrialLoan repayTrialLoan, RepayTrialTerm repayTrialTerm);

    /**
     * 还款试算订单合并分期明细应还金额
     *
     * @param repayIncomeLoanDetail 还款入账订单
     * @param repayIncomeTermDetail 还款入账分期
     */
    @Mappings({
            @Mapping(target = "repayAmount", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayAmount(), repayIncomeTermDetail.getRepayAmount()))"),
            @Mapping(target = "repayPrincipal", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayPrincipal(), repayIncomeTermDetail.getRepayPrincipal()))"),
            @Mapping(target = "repayInterest", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayInterest(), repayIncomeTermDetail.getRepayInterest()))"),
            @Mapping(target = "repayGuaranteeFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayGuaranteeFee(), repayIncomeTermDetail.getRepayGuaranteeFee()))"),
            @Mapping(target = "repayPen", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayPen(), repayIncomeTermDetail.getRepayPen()))"),
            @Mapping(target = "repayPreFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayPreFee(), repayIncomeTermDetail.getRepayPreFee()))"),
            @Mapping(target = "repayLateFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayLateFee(), repayIncomeTermDetail.getRepayLateFee()))"),
            @Mapping(target = "repayCompFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayCompFee(), repayIncomeTermDetail.getRepayCompFee()))"),
    })
    @BeanMapping(ignoreByDefault = true)
    void fillLoanRepayAmount(@MappingTarget RepayIncomeLoanDetail repayIncomeLoanDetail, RepayIncomeTermDetail repayIncomeTermDetail);

    /**
     * 还款试算订单合并分期明细应还金额
     *
     * @param repayIncomeLoanDetail 还款入账订单
     * @param repayIncomeTermDetail 还款入账分期
     */
    @Mappings({
            @Mapping(target = "repayAmount", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayAmount(), repayIncomeTermDetail.getRepayAmount()))"),
            @Mapping(target = "repayPrincipal", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayPrincipal(), repayIncomeTermDetail.getRepayPrincipal()))"),
            @Mapping(target = "repayInterest", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayInterest(), repayIncomeTermDetail.getRepayInterest()))"),
            @Mapping(target = "repayGuaranteeFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayGuaranteeFee(), repayIncomeTermDetail.getRepayGuaranteeFee()))"),
            @Mapping(target = "repayPen", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayPen(), repayIncomeTermDetail.getRepayPen()))"),
            @Mapping(target = "repayPreFee", expression = "java(cn.caijiajia.loancore.function.util.IntegerUtil.sum(repayIncomeLoanDetail.getRepayPreFee(), repayIncomeTermDetail.getRepayPreFee()))"),
    })
    @BeanMapping(ignoreByDefault = true)
    void fillSubLoanRepayAmount(@MappingTarget JointRepayIncomeLoanDetail repayIncomeLoanDetail, JointRepayIncomeTermDetail repayIncomeTermDetail);

    /**
     * 还款试算分期合并分期应还金额
     *
     * @param repayTrialTerm 还款试算分期
     * @param termBO         分期信息
     */
    @Mappings({
            @Mapping(target = "scheduledAmount", source = "amount"),
            @Mapping(target = "scheduledPrincipal", source = "principal"),
            @Mapping(target = "scheduledInterest", source = "interest"),
            @Mapping(target = "scheduledGuaranteeFee", source = "guaranteeFee"),
            @Mapping(target = "scheduledPen", source = "penalty"),
            @Mapping(target = "scheduledLateFee", source = "lateFee"),
            @Mapping(target = "scheduledPreFee", source = "preFee"),
            @Mapping(target = "scheduledCompFee", source = "compound"),
    })
    @BeanMapping(ignoreByDefault = true)
    void fillTermScheduledAmount(@MappingTarget RepayTrialTerm repayTrialTerm, TermBO termBO);

    @Mappings(
            {
                    @Mapping(target = "repayTermList", ignore = true),
            }
    )
    RepayLoanBO copyRepayLoanBO(RepayLoanBO loanBO);

    TermWihBigDecimalBO transferBigDecimalTermBO(TermBO termBO);


    LoanBO copy(LoanBO value);

    TermBO copy(TermBO termBO);

    LoanChangeBO copy(LoanChangeBO loanChangeBO);

    List<TermChangeBO> copyTermChangeBOs(List<TermChangeBO> termChangeBOs);

    TermChangeBO copy(TermChangeBO termChangeBO);

    @Mappings({
            @Mapping(target = "amountBO", source = "amountBO", qualifiedByName = "copyAmountBO"),
    })
    TermComponentChangeBO copy(TermComponentChangeBO termComponentChangeBO);
    List<TermComponentChangeBO> copyTermComponentChangeList(List<TermComponentChangeBO> termComponentChangeBOS);

    @Mappings({
            @Mapping(target = "amountBO", source = "amountBO", qualifiedByName = "copyAmountBO"),
    })
    LoanComponentChangeBO copy(LoanComponentChangeBO loanComponentChangeBO);
    List<LoanComponentChangeBO> copyLoanComponentChangeList(List<LoanComponentChangeBO> loanComponentChangeBOS);

    @Named("copyAmountBO")
    AmountBO copyAmountBO(AmountBO amountBO);

    TermWihBigDecimalBO copyTermWihBigDecimalBO(TermWihBigDecimalBO termWihBigDecimalBO);


    RepayInterest copyRepayInterest(TermWihBigDecimalBO termWihBigDecimalBO);


    void copy(RepayInterest repayInterest, @MappingTarget TermWihBigDecimalBO current);

    void copy(TermBO calcTerm, @MappingTarget TermBO current);

    RepayGuaranteeFee copyRepayGuaranteeFee(TermWihBigDecimalBO termWihBigDecimalBO);

    void copy(RepayGuaranteeFee repayGuaranteeFee, @MappingTarget TermWihBigDecimalBO current);

    TermDO convert(TermBO termBO);

    LoanDO copy(LoanDO loanDO);

    TermDO copy(TermDO termDO);

}
