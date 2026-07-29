package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.loancore.common.constant.Constants;
import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanTagBo;
import cn.caijiajia.loancore.component.bo.common.TermRechargeBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.monitor.LogMonitorService;
import cn.caijiajia.loancore.dal.dao.IGuaranteeBankInfoDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 借据管理员
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/27
 */
@Component
public class LoanManager {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private ConfigsProxy configs;
    @Autowired
    private LogMonitorService logMonitorService;

    /**
     * 创建贷款信息扩展信息
     *
     * @param loanBO
     * @param loanDO
     * @param termDOList
     * @param termExtDOList
     * @return
     */
    public LoanExtDO newLoanExt(LoanBO loanBO, LoanDO loanDO, List<TermDO> termDOList, List<TermExtDO> termExtDOList) {
        final LoanExtDO loanExtDO = new LoanExtDO()
                .setUid(loanDO.getUid())
                .setBillNo(loanDO.getBillNo());
        // 反算年化利率
        final List<Integer> termAmountList = termDOList.stream().map(TermDO::getSchdTotalAmt).collect(Collectors.toList());
        final BigDecimal realAnnualFeeRate = FeeFunctionUtils.calcIRR(loanDO.getLoanPrin(), termAmountList);
        loanExtDO.setRealAnnualFeeRate(realAnnualFeeRate);
        // 反算年化利率-排除返现
        loanExtDO.setRealRateWithoutRebateAmount(realAnnualFeeRate);
        if (CollectionUtils.isNotEmpty(termExtDOList)) {
            final Map<String, Integer> termRebateAmountMap = termExtDOList.stream().filter(term -> term.getSchdTotalRebateAmt() != null).collect(Collectors.toMap(TermExtDO::getTermId, TermExtDO::getSchdTotalRebateAmt));
            if (termRebateAmountMap.size() > 0) {
                final List<Integer> termAmountWithoutRebateList = termDOList.stream().map(term -> {
                    final Integer termRebateAmount = termRebateAmountMap.get(term.getTermId());
                    return termRebateAmount != null ? term.getSchdTotalAmt() - termRebateAmount : term.getSchdTotalAmt();
                }).collect(Collectors.toList());
                final BigDecimal realRateWithoutRebateAmount = FeeFunctionUtils.calcIRR(loanDO.getLoanPrin(), termAmountWithoutRebateList);
                loanExtDO.setRealRateWithoutRebateAmount(realRateWithoutRebateAmount);
            }
        }
        // 反算年化利率-回灌还款计划
        final List<TermRechargeBO> termRechargeList = loanBO.getTermRechargeList();
        if (CollectionUtils.isNotEmpty(termRechargeList)) {
            final List<Integer> termRechargeAmountList = termRechargeList.stream().map(term -> IntegerUtil.sum(term.getPrincipal(), term.getInterest(), term.getGuaranteeFee())).collect(Collectors.toList());
            final BigDecimal realFundRate = FeeFunctionUtils.calcIRR(loanDO.getLoanPrin(), termRechargeAmountList);
            loanExtDO.setRealFundRate(realFundRate);
        }
        return loanExtDO;
    }

    /**
     * 创建贷款信息扩展信息
     *
     * @param loanLogDTO loanlog
     * @return LoanExtDO
     */
    public LoanExtDO newLoanExt(LoanLogDTO loanLogDTO) {
        LoanExtDO loanExtDO = new LoanExtDO()
                .setUid(loanLogDTO.getUid())
                .setBillNo(loanLogDTO.getBillNo());
        if (Objects.nonNull(loanLogDTO.getRealAnnualFeeRate())) {
            loanExtDO.setRealAnnualFeeRate(BigDecimalUtil.scale(loanLogDTO.getRealAnnualFeeRate(), 11));
        }
        if (Objects.nonNull(loanLogDTO.getRealRateWithoutRebateAmount())) {
            loanExtDO.setRealRateWithoutRebateAmount(BigDecimalUtil.scale(loanLogDTO.getRealRateWithoutRebateAmount(), 11));
        }
        return loanExtDO;
    }

    /**
     * 创建贷款登记信息
     *
     * @return
     */
    public LoanRegDO newLoanReg(LoanBO loan, LendConfig lendConfig, OrderDO order) {
        return new LoanRegDO()
                .setOrg(order.getOrg())
                .setLoanRegId(SimpleUUIDUtils.generator())
                .setExBizOrderId(loan.getExBizOrderId())
                .setCustId(loan.getCustomerNo())
                .setUid(loan.getUid())
                .setLoanAcctNo(order.getLoanAcctNo())
                .setBillNo(loan.getBillNo())
                .setOrderId(order.getOrderId())
                .setProductCd(loan.getProductCd())
                .setProductSubCd(loan.getProductCd() + "|" + loan.getProductCd() + "_" + loan.getLoanTerm())
                .setBusinessType(lendConfig.getBusinessType())
                .setLoanPrin(loan.getWithdrawAmt())
                .setLendingAmt(loan.getWithdrawAmt())
                .setWithdrawAmt(loan.getWithdrawAmt())
                .setRepayMethod(lendConfig.getRepayMethod().name())
                .setLoanAction(LoanAction.A)
                .setActionDate(loan.getLendDate())
                .setLoanRegStatus(LoanRegStatus.S)
                .setSetupDate(order.getSetupDate())
                .setBank(loan.getBank())
                .setAssetId(loan.getAssetId())
                .setBankCardId(loan.getBankCardId())
                .setChannel(loan.getChannel());
    }

    /**
     * 创建贷款定价及费用定价
     */
    public LoanDefDO newLoanDef(LoanBO loan, LendConfig lendConfig, LoanRegDO loanReg) {
        return new LoanDefDO()
                .setOrg(loanReg.getOrg())
                .setExBizOrderId(loanReg.getExBizOrderId())
                .setCustId(loanReg.getCustId())
                .setUid(loanReg.getUid())
                .setLoanAcctNo(loanReg.getLoanAcctNo())
                .setBillNo(loanReg.getBillNo())
                .setLoanRegId(loanReg.getLoanRegId())
                .setProductCd(loanReg.getProductCd())
                .setProductSubCd(loanReg.getProductSubCd())
                .setLoanTerm(loan.getLoanTerm())
                .setCycleInterval(lendConfig.getCycleIntervalValue())
                .setWithdrawAmt(loanReg.getWithdrawAmt())
                .setRepayMethod(loanReg.getRepayMethod())
                .setIntRatePeriod(RateCycleType.Y)
                .setIntRate(loan.getInterestRate())
                // 罚息费率从账务配置中取
                .setPenRadix(lendConfig.getPenCalcAmtType())
                .setPenRatePeriod(lendConfig.getPenRateCycleType())
                .setPenRate(lendConfig.getPenRate())
                .setIsJointLoan(ObjectUtils.defaultIfNull(loan.getJointLoan(), Indicator.N))
                .setPurpose(loan.getLendPurpose())
                .setRiskIntRate(loan.getRiskIntRate())
                .setFundCostIntRate(lendConfig.getGuaranteeFeeTangent());
    }

    /**
     * 创建LoanDef
     *
     * @param loan       loan
     * @param lendConfig lendConfig
     * @param loanReg    loanReg
     * @param loanLogDTO loanLogDTO
     * @return LoanDefDO
     */
    public LoanDefDO newLoanDef(LoanBO loan, LendConfig lendConfig, LoanRegDO loanReg, LoanLogDTO loanLogDTO) {
        return new LoanDefDO()
                .setOrg(loanReg.getOrg())
                .setExBizOrderId(loanReg.getExBizOrderId())
                .setCustId(loanReg.getCustId())
                .setUid(loanReg.getUid())
                .setLoanAcctNo(loanReg.getLoanAcctNo())
                .setBillNo(loanReg.getBillNo())
                .setLoanRegId(loanReg.getLoanRegId())
                .setProductCd(loanReg.getProductCd())
                .setProductSubCd(loanReg.getProductSubCd())
                .setLoanTerm(loan.getLoanTerm())
                .setCycleInterval(lendConfig.getCycleIntervalValue())
                .setWithdrawAmt(loanReg.getWithdrawAmt())
                .setRepayMethod(loanReg.getRepayMethod())
                .setIntRatePeriod(RateCycleType.Y)
                .setIntRate(loan.getInterestRate())
                .setPenRadix(lendConfig.getPenCalcAmtType())
                .setPenRatePeriod(lendConfig.getPenRateCycleType())
                .setPenRate(loanLogDTO.getPenRate())
                .setIsJointLoan(ObjectUtils.defaultIfNull(loan.getJointLoan(), Indicator.N))
                .setPurpose(loan.getLendPurpose())
                .setRiskIntRate(loan.getRiskIntRate());
    }

    /**
     * 设置担保相关信息
     *
     * @param loanBO     借据业务对象
     * @param lendConfig 借款配置
     * @param loan       借据对象
     */
    public void fillGuaranteeInfo(LoanBO loanBO, LendConfig lendConfig, LoanDO loan) {
        // 主担保公司
        loan.setGuaranteeCompanyCode(loanBO.getGuaranteeCompany());
        final IGuaranteeBankInfoDao guaranteeBankInfoDao = daoFactory.getDao(IGuaranteeBankInfoDao.class);
        final GuaranteeModelEnum guaranteeModelEnum = GuaranteeModelEnum.valueFrom(lendConfig.getGuaranteeType());
        if (guaranteeModelEnum != null) {
            // 担保模式
            loan.setGuaranteeModel(guaranteeModelEnum);
            final GuaranteeBankInfoDO guaranteeBankInfo = guaranteeBankInfoDao.findGuaranteeBankInfo(loanBO.getBank(), loanBO.getAssetId(), guaranteeModelEnum);
            if (guaranteeBankInfo != null) {
                // 担保类型编码
                loan.setGuaranteeCode(guaranteeBankInfo.getGuaranteeCode());
                // 反担保
                loan.setReverseGuarantee(guaranteeBankInfo.getReverseGuarantee());
                loan.setReverseGuaranteeCompany(guaranteeBankInfo.getReverseGuaranteeCompany());
                // 再担保
                loan.setAgainGuarantee(guaranteeBankInfo.getAgainGuarantee());
                loan.setAgainGuaranteeCompany(guaranteeBankInfo.getAgainGuaranteeCompany());
                // 再反担保
                loan.setAgainReverseGuarantee(guaranteeBankInfo.getAgainReverseGuarantee());
                loan.setAgainReverseGuaranteeCompany(guaranteeBankInfo.getAgainReverseGuaranteeCompany());
                // 助贷主体,上游没传从担保信息中取
                if (StringUtils.isBlank(loan.getCollaborativeEntity())) {
                    loan.setCollaborativeEntity(guaranteeBankInfo.getCollaborativeEntity());
                }
            }
        }
    }

    /**
     * 新建订单
     *
     * @param businessDate 业务时间
     * @param order        借据订单支付流水
     * @param loan         借款对象
     * @param lendConfig   借款配置
     * @return 借据对象
     */
    public LoanDO newLoan(LocalDate businessDate, OrderDO order, LoanBO loan, LendConfig lendConfig) {
        return new LoanDO()
                .setOrg(order.getOrg())
                .setBillNo(order.getBillNo())
                .setOutBillNo(loan.getOutBillNo())
                .setLoanAcctNo(order.getLoanAcctNo())
                .setUid(loan.getUid())
                .setCustId(loan.getCustomerNo())
                .setExBizOrderId(loan.getExBizOrderId())
//                .setLoanRegId()
                .setProductCd(loan.getProductCd())
                .setProductSubCd(loan.getProductCd() + "|" + loan.getProductCd() + "_" + loan.getLoanTerm())
                .setLoanTerm(loan.getLoanTerm())
                .setInitTerm(loan.getLoanTerm())
                .setLoanPrin(loan.getWithdrawAmt())
                .setLoanOrigPrin(loan.getWithdrawAmt())
                .setRepayMethod(lendConfig.getRepayMethod().name())
                .setWithdrawDate(loan.getWithdrawDate())
                .setWithdrawAmt(loan.getWithdrawAmt())
                .setLendingDate(businessDate)
                .setLendingAmt(loan.getWithdrawAmt())
                .setLoanStatus(LoanStatus.N)
                .setFiveTier(FiveTier.A)
                .setFiveTierAuto(FiveTier.A)
                .setFiveTierManual(FiveTier.A)
                .setAgeCd(Constants.AGE_CD_0)
                .setAgeCdLast(Constants.AGE_CD_0)
                .setAgeCdMax(Constants.AGE_CD_0)
                .setAgeCdHst(StringUtils.EMPTY)
                .setAgingType(AgingType.P)
                .setLastAgingDate(businessDate)
                .setLastLoanAction(LoanAction.A)
                .setLastActionDate(businessDate)
                .setSetupDate(businessDate)
                .setAdvRepayPrin(IntegerUtil.ZERO)
                .setReturnAmt(IntegerUtil.ZERO)
                .setReturnCnt(IntegerUtil.ZERO)
                .setIntRatePeriod(RateCycleType.Y)
                .setIntRate(loan.getInterestRate())
                .setPenRadix(lendConfig.getPenCalcAmtType())
                .setPenRatePeriod(lendConfig.getPenRateCycleType())
                .setPenRate(lendConfig.getPenRate())
                .setPurpose(loan.getLendPurpose())
                .setGuarType(Objects.isNull(lendConfig.getGuaranteeType()) ? getGuaranteeType(loan) : lendConfig.getGuaranteeType())
                .setGuarPartnerCd(loan.getGuaranteeCompany())
                .setSubComponentType(loan.getSubGuaranteeCompany())
                .setIsJointLoan(ObjectUtils.defaultIfNull(loan.getJointLoan(), Indicator.N))
                .setDepositBal(IntegerUtil.ZERO)
                .setBank(loan.getBank())
                .setAssetId(loan.getAssetId())
                .setFundCostIntRate(lendConfig.getGuaranteeFeeTangent())
                .setCutOverDueStage(OverDueStage.M0)
                .setOverDueStage(OverDueStage.M0)
                .setBankCardId(loan.getBankCardId())
                .setBusinessType(lendConfig.getBusinessType())
                .setRiskIntRate(loan.getRiskIntRate())
                .setExternalComprehensiveRate(loan.getExternalComprehensiveRate())
                .setExtOrderType(loan.getExtOrderType())
                .setChannel(loan.getChannel())
                .setSubComponentType(this.getSubComponentType(lendConfig))
                .setCollaborativeEntity(loan.getCollaborativeEntity())
                .setRepayMethodParameterNo(lendConfig.getRepayMethodParameterNo())
                .setStmtRepayDateParameterNo(lendConfig.getStmtRepayDateParameterNo())
                .setMappingRepayDateParameterNo(lendConfig.getMappingRepayDateParameterNo())
                .setAdjustRepayDateParameterNo(lendConfig.getAdjustRepayDateParameterNo())
                .setGuaranteeParameterNo(lendConfig.getGuaranteeParameterNo())
                .setDoubleGuaranteeParameterNo(lendConfig.getDoubleGuaranteeParameterNo())
                .setPenParameterNo(lendConfig.getPenParameterNo())
                .setRateParameterNo(lendConfig.getRateParameterNo())
                .setFreeRepayParameterNo(lendConfig.getFreeRepayParameterNo())
                .setPaidOutTermNo(0)
                ;
    }

    /**
     * 新建订单
     *
     * @param businessDate 业务时间
     * @param loanReg      借据注册
     * @param loanDef      借据定义
     * @param loan         借款对象
     * @param lendConfig   借款配置
     * @return 借据对象
     */
    public LoanDO newLoan(LocalDate businessDate, LoanRegDO loanReg, LoanDefDO loanDef, LoanBO loan, LendConfig lendConfig) {
        return new LoanDO()
                .setOrg(loanReg.getOrg())
                .setBillNo(loanReg.getBillNo())
                .setLoanAcctNo(loanReg.getLoanAcctNo())
                .setUid(loanReg.getUid())
                .setCustId(loanReg.getCustId())
                .setExBizOrderId(loanReg.getExBizOrderId())
                .setLoanRegId(loanReg.getLoanRegId())
                .setProductCd(loanReg.getProductCd())
                .setProductSubCd(loanReg.getProductSubCd())
                .setLoanTerm(loanDef.getLoanTerm())
                .setInitTerm(loanDef.getLoanTerm())
                .setLoanPrin(loanReg.getWithdrawAmt())
                .setLoanOrigPrin(loanReg.getWithdrawAmt())
                .setRepayMethod(loanReg.getRepayMethod())
                .setWithdrawDate(loan.getWithdrawDate())
                .setWithdrawAmt(loan.getWithdrawAmt())
                .setLendingDate(businessDate)
                .setLendingAmt(loanReg.getWithdrawAmt())
                .setLoanStatus(LoanStatus.N)
                .setFiveTier(FiveTier.A)
                .setFiveTierAuto(FiveTier.A)
                .setFiveTierManual(FiveTier.A)
                .setAgeCd(Constants.AGE_CD_0)
                .setAgeCdLast(Constants.AGE_CD_0)
                .setAgeCdMax(Constants.AGE_CD_0)
                .setAgeCdHst(StringUtils.EMPTY)
                .setAgingType(AgingType.P)
                .setLastAgingDate(businessDate)
                .setLastLoanAction(LoanAction.A)
                .setLastActionDate(businessDate)
                .setSetupDate(businessDate)
                .setAdvRepayPrin(IntegerUtil.ZERO)
                .setReturnAmt(IntegerUtil.ZERO)
                .setReturnCnt(IntegerUtil.ZERO)
                .setIntRatePeriod(loanDef.getIntRatePeriod())
                .setIntRate(loanDef.getIntRate())
                .setPenRadix(loanDef.getPenRadix())
                .setPenRatePeriod(loanDef.getPenRatePeriod())
                .setPenRate(loanDef.getPenRate())
                .setCompRatePeriod(loanDef.getCompRatePeriod())
                .setCompRate(loanDef.getCompRate())
                .setPurpose(loanDef.getPurpose())
                .setGuarType(Objects.isNull(lendConfig.getGuaranteeType()) ? getGuaranteeType(loan) : lendConfig.getGuaranteeType())
                .setGuarPartnerCd(loan.getGuaranteeCompany())
                .setSubGuarPartnerCd(loan.getSubGuaranteeCompany())
                .setIsJointLoan(loanDef.getIsJointLoan())
                .setDepositBal(IntegerUtil.ZERO)
                .setBank(loanReg.getBank())
                .setAssetId(loanReg.getAssetId())
                .setFundCostIntRate(loanDef.getFundCostIntRate())
                .setCutOverDueStage(OverDueStage.M0)
                .setOverDueStage(OverDueStage.M0)
                .setBankCardId(loanReg.getBankCardId())
                .setBusinessType(loanReg.getBusinessType())
                .setRiskIntRate(loanDef.getRiskIntRate())
                .setExternalComprehensiveRate(loan.getExternalComprehensiveRate())
                .setExtOrderType(loan.getExtOrderType())
                .setChannel(loanReg.getChannel())
                .setSubComponentType(this.getSubComponentType(lendConfig))
                .setCollaborativeEntity(loan.getCollaborativeEntity())
                .setRepayMethodParameterNo(lendConfig.getRepayMethodParameterNo())
                .setStmtRepayDateParameterNo(lendConfig.getStmtRepayDateParameterNo())
                .setMappingRepayDateParameterNo(lendConfig.getMappingRepayDateParameterNo())
                .setAdjustRepayDateParameterNo(lendConfig.getAdjustRepayDateParameterNo())
                .setGuaranteeParameterNo(lendConfig.getGuaranteeParameterNo())
                .setDoubleGuaranteeParameterNo(lendConfig.getDoubleGuaranteeParameterNo())
                .setPenParameterNo(lendConfig.getPenParameterNo())
                .setRateParameterNo(lendConfig.getRateParameterNo())
                .setFreeRepayParameterNo(lendConfig.getFreeRepayParameterNo())
                .setTermNo(1)
                .setCoupInfo(Objects.isNull(loan.getCoupon()) ? null : JSON.toJSONString(loan.getCoupon()))
                ;
    }

    /**
     * 新建订单标签
     *
     * @param billNo 订单编号
     * @param uid    用户编号
     * @return 订单标签
     */
    public LoanTagBo newLoanTagBo(String billNo, String uid) {
        return LoanTagBo.builder()
                .uid(uid)
                .billNo(billNo)
                .build();
    }

    /**
     * 新建订单标签
     *
     * @param billNo 订单编号
     * @param uid    用户编号
     * @return 订单标签
     */
    public LoanTagDO newLoanTagDo(LoanTagBo loanTagBo) {
        LoanTagDO loanTagDO = new LoanTagDO();
        loanTagDO.setUid(loanTagBo.getUid());
        loanTagDO.setBillNo(loanTagBo.getBillNo());
        return loanTagDO;
    }

    private GuaranteeType getGuaranteeType(LoanBO loan) {
        if (loan.getGuaranteeCompany() == null) {
            return GuaranteeType.UNSECURED;
        }
        if (loan.getSubGuaranteeCompany() == null) {
            return GuaranteeType.INDEPENDENT;
        }
        return GuaranteeType.UNION;
    }

    /**
     * 订单统计
     *
     * @param loan     借据
     * @param termList 分期列表(需包含该借据全部分期)
     */
    public void statLoan(LoanDO loan, List<TermDO> termList) {
        if (termList.size() != loan.getLoanTerm()) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.LOAN_DATA_STAT_ERROR, String.format("借据统计方法调用异常，期望分期数：%s，传入分期数：%s", loan.getLoanTerm(), termList.size()), loan);
        }
        final LoanStatus originLoanStatus = loan.getLoanStatus();

        // 判断是否为冲销场景
        boolean isReversed = termList.stream().allMatch(t -> TermStatus.R.equals(t.getTermStatus()));

        // 金额统计 - 无论是否冲销都执行
        this.statLoanAmt(loan, termList);

        if (isReversed) {
            // 冲销场景：设置订单状态为 R，跳过逾期和结清统计
            loan.setLoanStatus(LoanStatus.R)
                    .setOverdueDays(IntegerUtil.ZERO)
                    .setOverDueStage(OverDueStage.M0);
        } else {
            // 正常场景：执行逾期和结清统计
            // 结清统计
            this.statLoanPayoff(loan, termList);
            // 逾期统计
            this.statLoanOverdue(loan, termList);

        }

        // 订单历史状态
        final LoanStatus loanStatus = loan.getLoanStatus();
        if (!originLoanStatus.equals(loanStatus)) {
            loan.setLoanStatusHst(StringUtils.substring(ObjectUtils.defaultIfNull(originLoanStatus, StringUtils.EMPTY) + ObjectUtils.defaultIfNull(loan.getLoanStatusHst(), StringUtils.EMPTY), 0, 36));
        }

        // 下个账龄提升日 - 冲销场景无需设置
        if (!isReversed) {
            termList.stream().filter(term -> TermStatus.U.equals(term.getTermStatus()) || TermStatus.X.equals(term.getTermStatus()))
                    .min(Comparator.comparing(TermDO::getTermNo))
                    .ifPresent(term -> loan.setNextAgingDate(term.getPmtDueDate()));
        }

        // 订单有效期
        if (loan.getExpireDate() == null) {
            termList.stream().max(Comparator.comparing(TermDO::getTermNo))
                    .ifPresent(term -> loan.setExpireDate(term.getPmtDueDate()).setInitExpireDate(term.getPmtDueDate()));
        }
    }

    /**
     * 订单结清统计
     *
     * @param loan
     * @param termList
     */
    public void statLoanPayoff(LoanDO loan, List<TermDO> termList) {
        // 最大结清分期
        Optional<TermDO> maxEndTermNo = termList.stream().filter(term -> term.getTermStatus().isEnd())
                .max(Comparator.comparing(TermDO::getTermNo));
        if(maxEndTermNo.isPresent()){
            loan.setPaidOutTermNo(maxEndTermNo.get().getTermNo());
        }else{
            loan.setPaidOutTermNo(null);
        }

        // 订单结清
        final boolean anyMatch = termList.stream().anyMatch(term -> !term.getTermStatus().isEnd());
        if(anyMatch && loan.getLoanStatus().isEnd()){
            loan.setLoanStatus(LoanStatus.O);
        }
        if (!anyMatch) {
            loan.setLoanStatus(LoanStatus.S)
                    .setOverdueDays(IntegerUtil.ZERO)
                    .setOverDueStage(OverDueStage.M0);
            // 订单结清时间
            if (loan.getPaidOutDate() == null) {
                termList.stream().max(Comparator.comparing(TermDO::getPaidOutDate)).map(TermDO::getPaidOutDate).ifPresent(loan::setPaidOutDate);
            }
            // 订单结清时间
            if (loan.getPaidOutTime() == null) {
                termList.stream().max(Comparator.comparing(TermDO::getPaidOutTime)).map(TermDO::getPaidOutTime).ifPresent(loan::setPaidOutTime);
            }
            if (loan.getPaidOutDate() != null || loan.getPaidOutTime() != null) {
                termList.stream().max(Comparator.comparing(TermDO::getPmtDueDate)).ifPresent(termDO -> {
                    loan.setPaidOutType(PaidOutType.computePaidOutType(loan.getPaidOutDate() == null ? loan.getPaidOutTime().toLocalDate() : loan.getPaidOutDate(), termDO.getPmtDueDate()));
                });
            }
        }
    }

    /**
     * 订单金额统计
     *
     * @param loan     借据
     * @param termList 分期列表
     */
    public void statLoanAmt(LoanDO loan, List<TermDO> termList) {
        // 订单金额累计
        int schdTotalAmt = IntegerUtil.ZERO;
        int origSchdAmt = IntegerUtil.ZERO;
        int guaranteeFee = IntegerUtil.ZERO;
        int unpaidAmt = IntegerUtil.ZERO;
        int paidPreFee = IntegerUtil.ZERO;
        int paidPrin = IntegerUtil.ZERO;
        int paidInt = IntegerUtil.ZERO;
        int paidPen = IntegerUtil.ZERO;
        int paidComp = IntegerUtil.ZERO;
        int paidLateFee = IntegerUtil.ZERO;
        int paidGuaranteeFee = IntegerUtil.ZERO;
        int paidAmt = IntegerUtil.ZERO;
        int totInt = IntegerUtil.ZERO;
        int totPen = IntegerUtil.ZERO;
        int totComp = IntegerUtil.ZERO;
        int totLateFee = IntegerUtil.ZERO;
        for (TermDO term : termList) {
            schdTotalAmt = IntegerUtil.plus(schdTotalAmt, term.getSchdTotalAmt());
            origSchdAmt = IntegerUtil.plus(origSchdAmt, term.getOrigSchdAmt());
            guaranteeFee = IntegerUtil.plus(guaranteeFee, term.getSchdTotalGuarFee());
            unpaidAmt = IntegerUtil.plus(unpaidAmt, term.getUnpaidAmt());
            paidPreFee = IntegerUtil.plus(paidPreFee, term.getPaidPreFee());
            paidPrin = IntegerUtil.plus(paidPrin, term.getPaidPrin());
            paidInt = IntegerUtil.plus(paidInt, term.getPaidInt());
            paidPen = IntegerUtil.plus(paidPen, term.getPaidPen());
            paidComp = IntegerUtil.plus(paidComp, term.getPaidComp());
            paidLateFee = IntegerUtil.plus(paidLateFee, term.getPaidLateFee());
            paidGuaranteeFee = IntegerUtil.plus(paidGuaranteeFee, term.getPaidGuaranteeFee());
            paidAmt = IntegerUtil.plus(paidAmt, term.getPaidAmt());
            totInt = IntegerUtil.plus(totInt, term.getTotInt());
            totPen = IntegerUtil.plus(totPen, term.getTotPen());
            totComp = IntegerUtil.plus(totComp, term.getTotComp());
            totLateFee = IntegerUtil.plus(totLateFee, term.getTotLateFee());
        }
        loan.setOrigSchdAmt(origSchdAmt)
                .setSchdTotalAmt(schdTotalAmt)
                .setGuaranteeFee(guaranteeFee)
                .setUnpaidAmt(unpaidAmt)
                .setPaidPreFee(paidPreFee)
                .setPaidPrin(paidPrin)
                .setPaidInt(paidInt)
                .setPaidPen(paidPen)
                .setPaidComp(paidComp)
                .setPaidLateFee(paidLateFee)
                .setPaidGuaranteeFee(paidGuaranteeFee)
                .setPaidAmt(paidAmt)
                .setTotInt(totInt)
                .setTotPen(totPen)
                .setTotComp(totComp)
                .setTotLateFee(totLateFee);
    }

    /**
     * 订单逾期统计
     *
     * @param loan     借据
     * @param termList 分期列表
     */
    public void statLoanOverdue(LoanDO loan, List<TermDO> termList) {
        // 分期逾期金额累计
        int overdueAmt = IntegerUtil.ZERO;
        int overduePrin = IntegerUtil.ZERO;
        int overdueInt = IntegerUtil.ZERO;
        int overduePen = IntegerUtil.ZERO;
        int overdueComp = IntegerUtil.ZERO;
        int overdueLateFee = IntegerUtil.ZERO;
        int overdueGuaranteeFee = IntegerUtil.ZERO;
        List<TermDO> overdueTermDOList = termList.stream().filter(termDO -> termDO.getTermStatus().isOverdue()).collect(Collectors.toList());
        // 逾期期数
        loan.setOverDueTerm(overdueTermDOList.size());
        // 逾期阶段
        loan.setOverDueStage(termList.stream().map(TermDO::getOverdueStage).max(Comparator.naturalOrder()).orElse(OverDueStage.M0));
        for (TermDO term : overdueTermDOList) {
            overdueAmt = IntegerUtil.plus(overdueAmt, term.getUnpaidAmt());
            overduePrin = IntegerUtil.plus(overduePrin, term.getUnpaidPrin());
            overdueInt = IntegerUtil.plus(overdueInt, term.getUnpaidInt());
            overduePen = IntegerUtil.plus(overduePen, term.getUnpaidPen());
            overdueComp = IntegerUtil.plus(overdueComp, term.getUnpaidComp());
            overdueLateFee = IntegerUtil.plus(overdueLateFee, term.getUnpaidLateFee());
            overdueGuaranteeFee = IntegerUtil.plus(overdueGuaranteeFee, term.getUnpaidGuarFee());
        }
        loan.setOverDuePrin(overduePrin)
                .setOverDueInt(overdueInt)
                .setOverDuePen(overduePen)
                .setOverDueComp(overdueComp)
                .setOverDueLateFee(overdueLateFee)
                .setOverDueGuaranteeFee(overdueGuaranteeFee)
                .setOverDueAmt(overdueAmt);
        // 最大逾期天数
        loan.setOverdueDays(termList.stream().mapToInt(value -> IntegerUtil.null2Zero(value.getOverdueDays())).max().orElse(0));
        if (overdueAmt > 0) {
            loan.setLoanStatus(LoanStatus.O);
        }
        if (overdueAmt == 0 && loan.getLoanStatus() == LoanStatus.O) {
            loan.setLoanStatus(LoanStatus.N);
        }
        // 设置逾期日期 (取最早到期日+1)
        LocalDate overDueDate = termList.stream().filter(value -> value.getTermStatus().isOverdue()).map(TermDO::getPmtDueDate)
                .min(Comparator.naturalOrder()).orElse(null);

        loan.setOverDueDate(overDueDate == null ? null : overDueDate.plusDays(1));
    }

    /**
     * 更新主借据信息
     *
     * @param loanDO        主借据
     * @param subLoanDoList 子借据列表
     * @param termList      分期列表
     */
    public void updateMainLoanBySubLoans(LoanDO loanDO, List<LoanDO> subLoanDoList, List<TermDO> termList) {
        // ~ 子订单状态一致性校验
        ExceptionUtils.checkArgument(subLoanDoList.stream().collect(Collectors.groupingBy(LoanDO::getLoanStatus)).size() == 1, "子订单状态不一致");
        ExceptionUtils.checkArgument(subLoanDoList.stream().collect(Collectors.groupingBy(LoanDO::getOverdueDays)).size() == 1, "子订单逾期天数不一致");
        ExceptionUtils.checkArgument(subLoanDoList.stream().collect(Collectors.groupingBy(LoanDO::getOverDueStage)).size() == 1, "子订单逾期状态不一致");
        ExceptionUtils.checkArgument(subLoanDoList.stream().collect(Collectors.groupingBy(LoanDO::getCutOverDueStage)).size() == 1, "子订单日切逾期状态不一致");

        LoanDO subLoanDo = subLoanDoList.get(0);
        loanDO.setLoanPrin(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getLoanPrin())).sum());
        loanDO.setRepayMethod(subLoanDo.getRepayMethod());
        loanDO.setLoanStatus(subLoanDo.getLoanStatus());
        loanDO.setLoanStatusHst(subLoanDo.getLoanStatusHst());
        loanDO.setFiveTier(subLoanDo.getFiveTier());
        loanDO.setFiveTierAuto(subLoanDo.getFiveTierAuto());
        loanDO.setFiveTierManual(subLoanDo.getFiveTierManual());
        loanDO.setAgeCd(subLoanDo.getAgeCd());
        loanDO.setAgeCdLast(subLoanDo.getAgeCdLast());
        loanDO.setAgeCdMax(subLoanDo.getAgeCdMax());
        loanDO.setAgeCdHst(subLoanDo.getAgeCdHst());
        loanDO.setAgingType(subLoanDo.getAgingType());
        loanDO.setNextAgingDate(subLoanDo.getLastAgingDate());
        loanDO.setLastAgingDate(subLoanDo.getNextAgingDate());
        loanDO.setLastAcctingDate(subLoanDo.getLastAcctingDate());
        loanDO.setLastLoanAction(subLoanDo.getLastLoanAction());
        loanDO.setLastActionDate(subLoanDo.getLastSettleDate());
        loanDO.setLoanActionHst(subLoanDo.getLoanStatusHst());
        loanDO.setLastRepayDate(subLoanDo.getLastSettleDate());
        loanDO.setInitExpireDate(subLoanDo.getExpireDate());
        loanDO.setPaidOutDate(subLoanDo.getPaidOutDate());
        loanDO.setCompenDate(subLoanDo.getCompenDate());
        loanDO.setOverDueStage(subLoanDo.getOverDueStage());
        loanDO.setCutOverDueStage(subLoanDo.getCutOverDueStage());
        loanDO.setOverdueDays(subLoanDo.getOverdueDays());
        loanDO.setOverDueTerm(subLoanDo.getOverDueTerm());
        loanDO.setOverDuePrin(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getOverDuePrin())).sum());
        loanDO.setOverDueAmt(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getOverDueAmt())).sum());
        loanDO.setOverDueInt(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getOverDueInt())).sum());
        loanDO.setOverDuePen(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getOverDuePen())).sum());
        loanDO.setOverDueComp(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getOverDueComp())).sum());
        loanDO.setOverDueLateFee(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getOverDueLateFee())).sum());
        loanDO.setOverDueGuaranteeFee(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getOverDueGuaranteeFee())).sum());
        loanDO.setPaidPrin(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getPaidPrin())).sum());
        loanDO.setPaidInt(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getPaidInt())).sum());
        loanDO.setPaidPen(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getPaidPen())).sum());
        loanDO.setPaidComp(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getPaidComp())).sum());
        loanDO.setPaidLateFee(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getPaidLateFee())).sum());
        loanDO.setPaidGuaranteeFee(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getPaidGuaranteeFee())).sum());
        loanDO.setPaidAmt(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getPaidAmt())).sum());
        loanDO.setTotInt(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getTotInt())).sum());
        loanDO.setTotPen(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getTotPen())).sum());
        loanDO.setTotComp(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getTotComp())).sum());
        loanDO.setTotLateFee(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getTotLateFee())).sum());
        loanDO.setTotRefundAmt(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getTotRefundAmt())).sum());
        loanDO.setTotCompensateRefund(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getTotCompensateRefund())).sum());
        loanDO.setCurrRefundAmt(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getCurrRefundAmt())).sum());
        loanDO.setSchRefundAmt(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getSchRefundAmt())).sum());
        loanDO.setUnpaidAmt(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getUnpaidAmt())).sum());
        loanDO.setSchdTotalAmt(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getSchdTotalAmt())).sum());
        loanDO.setOrigSchdAmt(subLoanDoList.stream().mapToInt(subLoan -> IntegerUtil.null2Zero(subLoan.getOrigSchdAmt())).sum());

        // ~ 借据统计
//        this.statLoan(loanDO, termList);

    }

    /**
     * 获取存在子成分的成分类型,多个子成分则逗号隔开
     * 1. GUARANTEE_FEE 担保费
     *
     * @return 子成分类型
     */
    private String getSubComponentType(LendConfig lendConfig) {
        List<String> componentType = Lists.newArrayList();
        if (Indicator.isTrue(lendConfig.getDoubleGuarantee())) {
            componentType.add(TermComponentType.GUARANTEE_FEE.name());
        }
        return CollectionUtils.isNotEmpty(componentType) ? String.join(",", componentType) : null;
    }


}
