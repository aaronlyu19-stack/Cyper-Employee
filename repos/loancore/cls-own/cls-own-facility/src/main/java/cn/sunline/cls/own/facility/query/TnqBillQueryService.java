package cn.sunline.cls.own.facility.query;

import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.facility.util.*;
import cn.sunline.cls.base.service.api.comm.loan.proto.*;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.own.facility.query.req.LoanInfoQueryReq;
import cn.sunline.cls.own.facility.query.bo.ClsLoanInfo;
import cn.sunline.cls.own.facility.query.bo.ClsTermInfo;
import cn.sunline.cls.own.facility.query.resp.LoanInfoQueryResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.*;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.dbs.shared.PrimaryKey;
import cn.sunline.yer.dictionary.api.pp.protocol.LoanExtBo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.param.constants.BucketConstants.*;

/**
 * <pre>
 * 订单查询服务类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/17
 */
@Service
public class TnqBillQueryService {

    public Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private ClsLoanInfoQueryService clsLoanInfoQueryService;
    @Autowired
    private UnifiedParameterFacility unifiedParameterFacility;
    @Autowired
    private SystemStatusService globalManagementService;
    @Autowired
    private BnpManager bnpManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private FundProxyUtils fundProxyUtils;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private NegotiateInquirer negotiateInquirer;

    public TNQBillResp tnqBillQuery(TNQBillReq req) {
        QueryRange range = QueryRange.valueOf(req.getRange());
        LoanInfoQueryReq loanInfoQueryReq = buildLoanInfoQueryReq(req, range);
        LoanInfoQueryResp loanInfoQueryResp = clsLoanInfoQueryService.queryLoanInfo(loanInfoQueryReq);

        TNQBillResp resp = new TNQBillResp();
        long loanCount = loanInfoQueryResp.getLoanCount();
        resp.setLoanCount(loanCount);
        if (QueryRange.LC.equals(range)) {
            return resp;
        }
        List<ClsLoanInfo> clsLoanInfos = loanInfoQueryResp.getClsLoanInfos();
        if (CollectionUtils.isNotEmpty(clsLoanInfos)) {
            //数据赋值、封装
            Map<String, Product> productAll = unifiedParameterFacility.retrieveParameterObject(Product.class);
            List<ClsLoan> loanList = clsLoanInfos.stream().map(ClsLoanInfo::getClsLoan).filter(this::checkEntityNotNull).collect(Collectors.toList());
            List<ClsLoanReg> loanRegs = clsLoanInfos.stream()
                    .filter(c -> c.getClsLoan() == null && this.checkEntityNotNull(c.getClsLoanReg()))
                    .map(ClsLoanInfo::getClsLoanReg).collect(Collectors.toList());
            Map<String, ClsLoanTag> loanTagMap = clsLoanInfos.stream().map(ClsLoanInfo::getClsLoanTag).filter(this::checkEntityNotNull).collect(Collectors.toMap(ClsLoanTag::getBillNo, clsLoanTag -> clsLoanTag));
            Map<String, ClsLoanDef> loanDefMap = clsLoanInfos.stream().map(ClsLoanInfo::getClsLoanDef).filter(this::checkEntityNotNull).collect(Collectors.toMap(ClsLoanDef::getBillNo, clsLoanDef -> clsLoanDef));
            Map<String, ClsLoanExt> loanExtMap = clsLoanInfos.stream().map(ClsLoanInfo::getClsLoanExt).filter(this::checkEntityNotNull).collect(Collectors.toMap(ClsLoanExt::getBillNo, clsLoanExt -> clsLoanExt));
            Map<String, Boolean> hBaseData = clsLoanInfos.stream().filter(loanInfo -> Objects.nonNull(loanInfo.getIsHbaseSource())).collect(Collectors.toMap(ClsLoanInfo::getBillNo, ClsLoanInfo::getIsHbaseSource));
            List<ClsLoanReg> clsLoanRegs = clsLoanInfos.stream().map(ClsLoanInfo::getClsLoanReg).filter(this::checkEntityNotNull)
                    .sorted(Comparator.comparing(ClsLoanReg::getId)).collect(Collectors.toList());
            Map<String, ClsLoanReg> loanRegMap = Maps.newHashMap();
            for (ClsLoanReg clsLoanReg : clsLoanRegs) {
                loanRegMap.put(clsLoanReg.getBillNo(), clsLoanReg);
            }
            List<ClsTermInfo> clsTermInfos = clsLoanInfos.stream()
                    .filter(l -> CollectionUtils.isNotEmpty(l.getClsTermInfos())).map(ClsLoanInfo::getClsTermInfos)
                    .flatMap(Collection::parallelStream).collect(Collectors.toList());
            Map<String, List<ClsTerm>> termMap = clsTermInfos.stream().map(ClsTermInfo::getClsTerm).filter(this::checkEntityNotNull).collect(Collectors.groupingBy(ClsTerm::getBillNo));
            Map<String, ClsTermExt> termExtMap = clsTermInfos.stream().map(ClsTermInfo::getClsTermExt).filter(this::checkEntityNotNull).collect(Collectors.toMap(t -> t.getBillNo() + t.getTermId(), t -> t));
            Map<String, ClsTermTag> termTagMap = clsTermInfos.stream().map(ClsTermInfo::getClsTermTag).filter(this::checkEntityNotNull).collect(Collectors.toMap(t -> t.getBillNo() + t.getTermId(), t -> t));

            // 读取资金配置
            Map<String, LendRule> fundsLendRule = Maps.newHashMap();
            if (Indicator.Y.name().equals(req.getQueryGuaranteeInfo())) {
                fundsLendRule = fundProxyUtils.getFundsLendRule();
            }

            // 加载协商还款数据
            final List<String> uids = loanList.stream().map(ClsLoan::getUid).distinct().collect(Collectors.toList());
            final List<String> billNoList = loanList.stream().map(ClsLoan::getBillNo).distinct().collect(Collectors.toList());
            Map<String, List<ClsNegotiateFlow>> negotiateFlowMap = negotiateInquirer.queryClsNegotiateFlowMap(uids, billNoList);
            Map<String, List<ClsTermNegotiate>> termNegotiateMap = Maps.newHashMap();
            if (range.queryLoan()) {
                termNegotiateMap = negotiateInquirer.queryClsTermNegotiateMap(uids, billNoList, Indicator.N.name());
            }

            Date processDate = globalManagementService.getSystemStatus().getBizDateTime();
            List<LoanInfoNewItem> loanInfoNewItems = this.setValuesNew(range, loanList, loanRegs, termMap,
                    loanTagMap, termTagMap, processDate, productAll, loanDefMap, loanExtMap, termExtMap, loanRegMap,hBaseData, fundsLendRule, negotiateFlowMap, termNegotiateMap);
            resp.setLoanList(loanInfoNewItems);
        } else {
            resp.setLoanList(Lists.newArrayList());
        }

        return resp;
    }

    /**
     * 构建订单查询请求
     * 订单查询时也要查询分期,兼容订单上担保费金额计算,但是不返回分期明细
     *
     * @param req
     * @param range
     * @return
     */
    private LoanInfoQueryReq buildLoanInfoQueryReq(TNQBillReq req, QueryRange range) {
        LoanInfoQueryReq loanInfoQueryReq = new LoanInfoQueryReq();
        loanInfoQueryReq.setUid(req.getUid());
        loanInfoQueryReq.setBillNos(req.getBillNos());
        loanInfoQueryReq.setCusOrderNos(req.getCusOrderNos());
        loanInfoQueryReq.setBanks(req.getBanks());
        loanInfoQueryReq.setBusinessTypes(req.getBusinessTypes());
        loanInfoQueryReq.setStatuses(req.getStatuses());
        loanInfoQueryReq.setExBizOrderId(req.getExBizOrderId());
        loanInfoQueryReq.setChannel(req.getChannel());
        loanInfoQueryReq.setQueryRange(range);
        if (QueryRange.L.equals(range)) {
            loanInfoQueryReq.setQueryRange(QueryRange.T);
        }
        return loanInfoQueryReq;
    }

    /**
     * 各种业务数据赋值
     *
     * @param range
     * @param clsLoanList
     * @param loanRegs
     * @param termMap
     * @param loanTagMap
     * @param termTagMap
     * @param processDate
     * @param productAll
     * @param loanDefMap
     * @param loanExtMap
     * @param termExtMap
     * @param loanRegMap
     * @return
     */
    private List<LoanInfoNewItem> setValuesNew(QueryRange range, List<ClsLoan> clsLoanList, List<ClsLoanReg> loanRegs, Map<String, List<ClsTerm>> termMap,
                                               Map<String, ClsLoanTag> loanTagMap, Map<String, ClsTermTag> termTagMap, Date processDate,
                                               Map<String, Product> productAll, Map<String, ClsLoanDef> loanDefMap,
                                               Map<String, ClsLoanExt> loanExtMap, Map<String, ClsTermExt> termExtMap,
                                               Map<String, ClsLoanReg> loanRegMap,Map<String, Boolean> loanInfoMap,
                                               Map<String, LendRule> fundsLendRule,
                                               Map<String, List<ClsNegotiateFlow>> negotiateFlowMap,
                                               Map<String, List<ClsTermNegotiate>> termNegotiateMap) {
        List<LoanInfoNewItem> loanItemResList = new ArrayList<>();
        if (range.queryLoan()) {
            // 设值放款成功订单
            if (CollectionUtils.isNotEmpty(clsLoanList)) {
                clsLoanList.sort(Comparator.comparing(ClsLoan::getId));
                for (ClsLoan clsLoan : clsLoanList) {
                    if (null != clsLoan) {
                        BigDecimal overDueAmt = BigDecimal.ZERO;
                        BigDecimal overDueInt = BigDecimal.ZERO;
                        BigDecimal overDuePen = BigDecimal.ZERO;
                        BigDecimal duePen = BigDecimal.ZERO;
                        Product product = MapUtil.getOptional(clsLoan.getProductCd(), productAll).orElse(null);
                        String billNo = clsLoan.getBillNo();
                        ClsLoanTag loanTag = MapUtil.getOptional(billNo, loanTagMap).orElse(null);
                        ClsLoanExt clsLoanExt = MapUtil.getOptional(billNo, loanExtMap).orElse(null);
                        List<ClsTerm> clsTermList = MapUtil.getOptional(billNo, termMap).orElse(null);
                        Boolean hbaseData = MapUtil.getOptional(billNo, loanInfoMap).orElse(null);
                        //借据级数据赋值
                        LoanInfoNewItem loanItemRes = this.setLoanNewInfo(clsLoan, null, product, loanTag, null, clsLoanExt, clsTermList, loanRegMap, fundsLendRule, negotiateFlowMap);
                        loanItemRes.setIsHbaseSource(hbaseData);

                        //期供级明细则处理
                        if (range.queryPlan()) {
                            List<LoanTermNewItem> termResList = new ArrayList<>();
                            if (CollectionUtils.isNotEmpty(clsTermList)) {
                                for (ClsTerm clsTerm : clsTermList) {
                                    //如果为贷款终止，贷款终止的借据因已结息，累计罚息清零。罚息取值当期罚息
                                    if (clsLoan.getLoanStatus() == LoanStatus.T) {
                                        clsTerm.setAcruPen(clsTerm.getCtdPen());
                                    }
                                    String s = clsTerm.getBillNo() + clsTerm.getTermId();
                                    ClsTermTag termTag = MapUtil.getOptional(s, termTagMap).orElse(null);
                                    ClsTermExt termExt = MapUtil.getOptional(s, termExtMap).orElse(null);
                                    //期供级数据赋值
                                    LoanTermNewItem termRes = this.setTermInfo(clsTerm, termTag, processDate, termExt);
                                    //BNP级数据赋值，T级别默认加载
                                    this.setBnpList(clsTerm.getBillNo(), termRes, clsTerm, processDate, termExt, loanItemRes);
                                    overDueAmt = overDueAmt.add(termRes.getOverDueAmt());
                                    if (TermStatus.O.equals(termRes.getTermStatus())) {
                                        for (LoanBnpNewItem bnp : termRes.getBnpList()) {
                                            switch (bnp.getBnpType()) {
                                                case "INTEREST":
                                                    duePen = duePen.add(bnp.getOverDueAmt());
                                                    break;
                                                case "INTEREST_DELAY":
                                                    overDueInt = overDueInt.add(bnp.getOverDueAmt());
                                                    break;
                                                case "PENALTY":
                                                    overDuePen = overDuePen.add(bnp.getOverDueAmt());
                                                    break;
                                                default:
                                                    break;
                                            }
                                        }
                                    }
                                    termResList.add(termRes);
                                }
                                loanItemRes.setOverDueAmt(clsLoan.getOverDueAmt());
                                loanItemRes.setOverDueInt(duePen.add(overDueInt));
                                loanItemRes.setOverDuePen(overDuePen);
                                loanItemRes.setOverDueAmcFee(clsLoan.getOverDueAmcFee());
                                loanItemRes.setOverDueGuranteeFee(clsLoan.getOverDueGuaranteeFee());
                                loanItemRes.setTermList(termResList);
                                // 设置相关可退金额
                                setRefundableAmt(loanItemRes);
                            }
                            // 协商还款分期计划,协商还款成功才返回
                            if (NegotiateStatus.S.toString().equals(loanItemRes.getNegotiateStatus())) {
                                final List<LoanTermNegotiateItem> loanTermNegotiateItems = negotiateInquirer.fetchLoanTermNegotiateItem(loanItemRes.getBillNo(), termNegotiateMap);
                                if (CollectionUtils.isNotEmpty(loanTermNegotiateItems)) {
                                    // 还款中状态兼容
                                    final boolean thirdPaying = termResList.stream().anyMatch(term -> Indicator.Y.name().equals(term.getPayFlag()));
                                    if (thirdPaying) {
                                        loanTermNegotiateItems.forEach(termNegotiate -> termNegotiate.setPayFlag(Indicator.Y.name()));
                                    }
                                }
                                loanItemRes.setNegotiateStagePlanList(loanTermNegotiateItems);
                            }
                        }
                        loanItemResList.add(loanItemRes);
                    }
                }
            }
            // 设值放款失败或放款中订单
            if (CollectionUtils.isNotEmpty(loanRegs)) {
                loanRegs.sort(Comparator.comparing(ClsLoanReg::getId));
                for (ClsLoanReg clsLoanReg : loanRegs) {
                    Product product = MapUtil.getOptional(clsLoanReg.getProductCd(), productAll).orElse(null);
                    String billNo = clsLoanReg.getBillNo();
                    ClsLoanTag loanTag = MapUtil.getOptional(billNo, loanTagMap).orElse(null);
                    ClsLoanDef clsLoanDef = MapUtil.getOptional(billNo, loanDefMap).orElse(null);
                    ClsLoanExt clsLoanExt = MapUtil.getOptional(billNo, loanExtMap).orElse(null);
                    //借据级数据赋值
                    LoanInfoNewItem loanItemRes = this.setLoanNewInfo(null, clsLoanReg, product, loanTag, clsLoanDef, clsLoanExt, null, null, fundsLendRule, negotiateFlowMap);
                    loanItemResList.add(loanItemRes);
                }
            }
        }
        return loanItemResList;
    }

    /**
     * 借据级数据赋值
     *
     * @param loan
     * @param clsLoanReg
     * @param product
     * @param loanTag
     * @param loanDef
     * @param loanExt
     * @param clsTermList
     * @param loanRegMap
     * @return
     */
    private LoanInfoNewItem setLoanNewInfo(ClsLoan loan, ClsLoanReg clsLoanReg, Product product, ClsLoanTag loanTag,
                                           ClsLoanDef loanDef, ClsLoanExt loanExt, List<ClsTerm> clsTermList, Map<String, ClsLoanReg> loanRegMap, Map<String, LendRule> fundsLendRule, Map<String, List<ClsNegotiateFlow>> negotiateFlowMap) {
        LoanInfoNewItem loanItem = new LoanInfoNewItem();
        // 赋值放款成功订单
        if (!Objects.isNull(loan)) {
            loanItem.setUid(loan.getUid());
            loanItem.setBillNo(loan.getBillNo());
            loanItem.setCusOrderNo(loan.getCusOrderNo());
            loanItem.setExBizOrderId(loan.getExBizOrderId());
            loanItem.setProductGroupCd(loan.getProductGroupCd());
            loanItem.setProductCd(loan.getProductCd());
            ClsLoanReg loanRegTemp = loanRegMap.get(loan.getBillNo());
            if (loanRegTemp != null) {
                loanItem.setApplyTime(loanRegTemp.getCreatedAt());
            }
            if (product != null) {
                loanItem.setProductName(product.productName);
            }
            if (StringUtils.isNotBlank(loan.getProductSubCd()) && loan.getProductSubCd().contains("|")) {
                loanItem.setProductSubCd(loan.getProductSubCd().substring(loan.getProductSubCd().indexOf("|") + 1));
            }
            loanItem.setBank(loan.getBank());
            loanItem.setLendFundCode(loan.getLendFundId());
            loanItem.setAssetId(loan.getAssetId());
            loanItem.setBusinessType(loan.getBusinessType());
            loanItem.setBankCardId(loan.getBankCardId());
            loanItem.setLoanTerm(loan.getLoanTerm());
            loanItem.setLoanPrin(loan.getLoanPrin());
            loanItem.setXfrOutPrin(loan.getXfrOutPrin());
            loanItem.setRepayMethod(loan.getRepayMethod());
            loanItem.setWithdrawAmt(loan.getWithdrawAmt());
            loanItem.setWithdrawDate(loan.getWithdrawDate());
            loanItem.setTermNo(loan.getTermNo());
            loanItem.setLoanStatus(loan.getLoanStatus().name());
            loanItem.setExceedStatus(loan.getOverDueStage());
            loanItem.setCurrBal(loan.getXfrOutPrin().add(loan.getOverDueAmt()));
            loanItem.setDepositBal(loan.getDepositBal());
            loanItem.setSettleReduceAmount(loan.getSettWavAmt());
            loanItem.setNextCycleDate(loan.getNextCycleDate());
            loanItem.setLastPaidDate(loan.getLastRepayDate());
            loanItem.setPaidOutDate(loan.getPaidOutDate());
            loanItem.setCutOverDueStage(loan.getCutOverDueStage());
            loanItem.setOverDueDate(loan.getOverDueDate());
            loanItem.setOverDueTerm(loan.getOverDueTerm());
            loanItem.setOverDueDays(loan.getOverdueDays());
            loanItem.setPenStopDays(loan.getPenStopDays());
            loanItem.setOverDuePrin(loan.getOverDuePrin());
            loanItem.setOverDueInt(loan.getOverDueInt());
            loanItem.setOverDueGuranteeFee(loan.getOverDueGuaranteeFee());
            loanItem.setOverDuePen(loan.getOverDuePen());
            loanItem.setOverDueMulctFee(loan.getOverDueMulctFee());
            loanItem.setOverDueLateFee(loan.getOverDueLateFee());
            loanItem.setOverDueTxnFee(loan.getOverDueTxnFee());
            loanItem.setOverDueServFee(loan.getOverDueLoanServFee().add(loan.getOverDueTermServFee()).add(loan.getOverDueFee()));
            loanItem.setOverDueAmt(loan.getOverDueAmt());
            loanItem.setGuaranteeFee(loanManager.queryLoanBnqSchdAmt(clsTermList, GUARANTEE_FEE));
            loanItem.setUpaidGuarnteeFee(loanManager.queryLoanBnqUnpaidAmt(clsTermList, GUARANTEE_FEE));
            loanItem.setExpireDate(loan.getExpireDate());
            loanItem.setReturnAmt(loan.getReturnAmt());
            loanItem.setReturnCnt(loan.getReturnCnt());
            loanItem.setSchRefundAmt(loan.getSchRefundAmt());
            loanItem.setTotRefundAmt(loan.getTotRefundAmt());
            // 20200616新增累计补偿退款金额
            loanItem.setTotCompensateRefund(loan.getTotCompensateRefund());
            if (loan.getTotRefundAmt() != null && loan.getTotRefundAmt().compareTo(BigDecimal.ZERO) == 1) {
                loanItem.setRefund(true);
            } else {
                loanItem.setRefund(false);
            }
            loanItem.setCouponId(loan.getCoupInfo());
            loanItem.setInterestRate(loan.getIntRate());
            loanItem.setInterestRatePeriod(loan.getIntRatePeriod());
            loanItem.setFundDepIntRate(loan.getFundDepIntRate());
            loanItem.setPenRate(loan.getPenRate());
            loanItem.setRiskIntRate(loan.getRiskIntRate());
            loanItem.setFundCostIntRate(loan.getFundCostIntRate());
            loanItem.setLoanType(loan.getLoanType());
            loanItem.setCalculationMethod(loan.getCalculationMethod());
            loanItem.setExtOrderType(loan.getExtOrderType());
            loanItem.setWhetherAmc(loan.getWhetherAmc());
            loanItem.setAmcCompany(loan.getAmcCompany());
            loanItem.setAmcFee(loan.getAmcFee());
            loanItem.setOverDueAmcFee(loan.getOverDueAmcFee());
            loanItem.setPaidAmcFee(loan.getPaidAmcFee());
            loanItem.setIsJointLoan(loan.getIsJointLoan() == null ? null : loan.getIsJointLoan().name());
            if (null != loanTag) {
                loanItem.setProcessTagType(loanTag.getProcessTagType());
                loanItem.setProcessTagTime(loanTag.getProcessTagTime());
                loanItem.setProcessTagContent(loanTag.getProcessTagContent());
                loanItem.setHandleTagType(loanTag.getHandleTagType());
                loanItem.setHandleTagTime(loanTag.getHandleTagTime());
                loanItem.setHandleTagContent(loanTag.getHandleTagContent());
            }
            loanItem.setPaidOutDate(loan.getPaidOutDate());
            loanItem.setFullRefundInd(loan.getFullRefundInd());
            loanItem.setCreatedAt(loan.getCreatedAt());
            loanItem.setUpdatedAt(loan.getUpdatedAt());
            loanItem.setChannel(loan.getChannel());
            loanItem.setUnpaidAmt(loan.getUnpaidAmt());
            BigDecimal loanPrin = loan.getLoanPrin();
            if (!Objects.isNull(loanPrin)) {
                String s = loanPrin.toString();
                int i = Integer.parseInt(s);
                //转化为年利率
                BigDecimal annualFeeRate = Calculator.calcYearIntRt(loan.getIntRate(), loan.getIntRatePeriod());
                BigDecimal month = new BigDecimal("12");
                BigDecimal interestAprRate = FunctionTools.calcMonthFeeRate(annualFeeRate, loan.getLoanTerm(), i).multiply(month);
                loanItem.setInterestAprRate(interestAprRate);
            }
            loanItem.setLastSettleDate(loan.getLastSettleDate());
            loanItem.setLastSettlePaidInt(loan.getLastSettlePaidInt());
            loanItem.setLastSettlePaidGuarFee(loan.getLastSettlePaidGuarFee());
            loanItem.setPaidAmt(MathUtil.intValue(loan.getPaidAmt()));
            loanItem.setCollaborativeEntity(loan.getCollaborativeEntity());
            Optional.ofNullable(loan.getSubComponentType()).filter(StringUtils::isNotBlank).map(s -> Arrays.asList(s.split(","))).ifPresent(loanItem::setSubComponentType);
        }
        // 赋值放款失败或放款中订单
        if (!Objects.isNull(clsLoanReg)) {
            loanItem.setUid(clsLoanReg.getUid());
            loanItem.setBillNo(clsLoanReg.getBillNo());
            loanItem.setCusOrderNo(clsLoanReg.getCusOrderNo());
            loanItem.setExBizOrderId(clsLoanReg.getExBizOrderId());
            loanItem.setProductCd(clsLoanReg.getProductCd());
            loanItem.setProductGroupCd(clsLoanReg.getProductGroupCd());
            loanItem.setApplyTime(clsLoanReg.getCreatedAt());
            if (product != null) {
                loanItem.setProductName(product.productName);
            }
            if (StringUtils.isNotBlank(clsLoanReg.getProductSubCd()) && clsLoanReg.getProductSubCd().contains("|")) {
                loanItem.setProductSubCd(clsLoanReg.getProductSubCd().substring(clsLoanReg.getProductSubCd().indexOf("|") + 1));
            }
            loanItem.setBank(clsLoanReg.getBank());
            loanItem.setLendFundCode(clsLoanReg.getLendFundId());
            loanItem.setAssetId(clsLoanReg.getAssetId());
            loanItem.setBusinessType(clsLoanReg.getBusinessType());
            loanItem.setBankCardId(clsLoanReg.getBankCardId());
            loanItem.setLoanPrin(clsLoanReg.getLoanPrin());
            loanItem.setRepayMethod(clsLoanReg.getRepayMethod());
            loanItem.setWithdrawAmt(clsLoanReg.getWithdrawAmt());
            loanItem.setLoanType(clsLoanReg.getLoanType());
            loanItem.setLoanStatus(clsLoanReg.getLoanRegStatus().name());
            if (null != loanTag) {
                loanItem.setProcessTagType(loanTag.getProcessTagType());
                loanItem.setProcessTagTime(loanTag.getProcessTagTime());
                loanItem.setProcessTagContent(loanTag.getProcessTagContent());
                loanItem.setHandleTagType(loanTag.getHandleTagType());
                loanItem.setHandleTagTime(loanTag.getHandleTagTime());
                loanItem.setHandleTagContent(loanTag.getHandleTagContent());
            }
            String attachInfo = clsLoanReg.getAttachInfo();
            if (!Objects.isNull(attachInfo) && !"".equals(attachInfo)) {
                WithdrawItem withdrawItem = JSONObject.parseObject(attachInfo, WithdrawItem.class);
                String couponInfo = withdrawItem.getCouponInfo();
                loanItem.setCouponId(couponInfo);

            }
            if (!Objects.isNull(loanDef)) {
                loanItem.setInterestRate(loanDef.getIntRate());
                loanItem.setInterestRatePeriod(loanDef.getIntRatePeriod());
                BigDecimal loanPrin = clsLoanReg.getLoanPrin();
                if (!Objects.isNull(loanPrin)) {
                    String s = loanPrin.toString();
                    int i = Integer.parseInt(s);
                    //转化为年利率
                    BigDecimal annualFeeRate = Calculator.calcYearIntRt(loanDef.getIntRate(), loanDef.getIntRatePeriod());
                    BigDecimal month = new BigDecimal("12");
                    BigDecimal interestAprRate = FunctionTools.calcMonthFeeRate(annualFeeRate, loanDef.getLoanTerm(), i).multiply(month);
                    loanItem.setInterestAprRate(interestAprRate);
                }
                loanItem.setLoanTerm(loanDef.getLoanTerm());
                loanItem.setRiskIntRate(loanDef.getRiskIntRate());
                loanItem.setFundDepIntRate(loanDef.getFundDepIntRate());
                loanItem.setFundCostIntRate(loanDef.getFundCostIntRate());
            }
            loanItem.setCreatedAt(clsLoanReg.getCreatedAt());
            loanItem.setUpdatedAt(clsLoanReg.getUpdatedAt());
            loanItem.setChannel(clsLoanReg.getChannel());
            LoanRegStatus loanRegStatus = clsLoanReg.getLoanRegStatus();
            if (LoanRegStatus.F == loanRegStatus) {
                loanItem.setOrderRespDesc(clsLoanReg.getOptMemo());
            }
        }
        if (!Objects.isNull(loanExt)) {
            loanItem.setLpr(loanExt.getLpr());
            loanItem.setUpperLimitOfRate(loanExt.getUpperLimitRate());
            LoanExtBo loanExtBo = JSONObject.parseObject(loanExt.getExtension(), LoanExtBo.class);
            loanItem.setLendConfigs(loanExtBo.getLendConfigs());
            loanItem.setSettleConfigs(loanExtBo.getSettleConfigs());
            loanItem.setPenaltyConfigs(loanExtBo.getPenaltyConfigs());
            loanItem.setCalculatorVersion(loanExtBo.getCalculatorVersionEnum());
            loanItem.setFundTag(loanExtBo.getFundTag());
        }
        // 赋值担保公司信息
        if (StringUtils.isNoneBlank(loanItem.getBank(), loanItem.getAssetId())) {
            String key = Joiner.on("-").join(loanItem.getBank(), loanItem.getAssetId());
            Optional<LendRule> lendRuleOptional = MapUtil.getOptional(key, fundsLendRule);
            loanItem.setGuaranteeCompany(lendRuleOptional.map(LendRule::getGuaranteeCompany).orElse(null));
            loanItem.setGuaranteeCreditCode(lendRuleOptional.map(LendRule::getGuaranteeCreditCode).orElse(null));
        }
        // 设置协商还款信息
        final ClsNegotiateFlow clsNegotiateFlow = negotiateInquirer.fetchClsNegotiateFlow(loanItem.getBillNo(), negotiateFlowMap);
        if (clsNegotiateFlow != null) {
            loanItem.setNegotiateStatus(clsNegotiateFlow.getNegotiateStatus().toString());
            loanItem.setNegotiateDate(clsNegotiateFlow.getNegotiateDate());
            loanItem.setNegotiateInvalidDate(clsNegotiateFlow.getNegotiateInvalidDate());
        }
        // 订单是否在贷标识
        loanItem.setIsLending(loanManager.isLending(clsLoanReg, loan, loanTag));
        return loanItem;
    }

    /**
     * 期供级数据赋值
     *
     * @param clsTerm
     * @param termTag
     * @param processDate
     * @param clsTermExt
     * @return
     */
    public LoanTermNewItem setTermInfo(ClsTerm clsTerm, ClsTermTag termTag, Date processDate, ClsTermExt clsTermExt) {
        LoanTermNewItem termRes = new LoanTermNewItem();
        termRes.setTermId(clsTerm.getTermId());
        termRes.setTermNo(clsTerm.getTermNo().toString());
        termRes.setStmtNo(clsTerm.getStmtNo());
        termRes.setPmtDueDate(clsTerm.getPmtDueDate());
        termRes.setDeductType(clsTerm.getDeductType());
        if (TermStatus.S.equals(clsTerm.getTermStatus())) {
            termRes.setSchdAmt(clsTerm.getPaidAmt());
        } else if (KC.date.truncatedDateCompareTo(processDate, clsTerm.getGraceDate()) > 0) {
            termRes.setSchdAmt(clsTerm.getSchdAmt().add(clsTerm.getAcruInt().setScale(RESULT_SCALE, ROUNDING_MODE))
                    .add(clsTerm.getAcruPen().setScale(RESULT_SCALE, ROUNDING_MODE))
                    .add(clsTerm.getAcruPenPurpose().setScale(RESULT_SCALE, ROUNDING_MODE))
                    .add(clsTerm.getAcruComp().setScale(RESULT_SCALE, ROUNDING_MODE)));
        } else {
            termRes.setSchdAmt(clsTerm.getSchdAmt().add(clsTerm.getAcruIntDelay().setScale(RESULT_SCALE, ROUNDING_MODE)));
        }
        termRes.setPaidAmt(clsTerm.getPaidAmt());
        termRes.setReturnDepositBal(clsTerm.getReturnDepositBal());
        termRes.setOverDueAmt(termManager.getTermBalWithAcru(clsTerm, processDate));
        termRes.setWavAmt(clsTerm.getWavAmt());
        termRes.setCoupInt(clsTerm.getCoupInt());
        termRes.setCoupGuarFee(clsTerm.getCoupGuarFee());
        termRes.setAgeCd(clsTerm.getAgeCd());
        termRes.setOverDueDays(clsTerm.getOverdueDays());
        if (null != termTag) {
            termRes.setProcessTagType(termTag.getProcessTagType());
            termRes.setProcessTagTime(termTag.getProcessTagTime());
            termRes.setProcessTagContent(termTag.getProcessTagContent());
            termRes.setHandleTagType(termTag.getHandleTagType());
            termRes.setHandleTagTime(termTag.getHandleTagTime());
            termRes.setHandleTagContent(termTag.getHandleTagContent());
            termRes.setSoldPayoff(termTag.getSoldPayoff());
            termRes.setSoldPayoffTime(termTag.getSoldPayoffTime());
        }
        termRes.setPaidOutDate(clsTerm.getPaidOutDate());
        termRes.setPaidOutTime(clsTerm.getPaidOutTime());
        termRes.setTermStatus(clsTerm.getTermStatus());
        termRes.setExceedStatus(clsTerm.getHstMaxOverdueStage());
        termRes.setPayFlag(clsTerm.getPayFlag());
        termRes.setCreatedAt(clsTerm.getCreatedAt());
        termRes.setUpdatedAt(clsTerm.getUpdatedAt());
        // amc
        termRes.setSchdTotAmcFeeAmt(clsTerm.getSchdTotalAmcFee());
        termRes.setUnpaidAmcFeeAmt(clsTerm.getUnpaidAmcFee());
        termRes.setPaidAmcFeeAmt(clsTerm.getPaidAmcFee());
        termRes.setCoupAmcFee(clsTerm.getCoupAmcFee());
        if (clsTermExt != null) {
            termRes.setSchdTotRebateAmt(Optional.ofNullable(clsTermExt.getSchdTotalRebateAmt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
            termRes.setRebatedAmt(Optional.ofNullable(clsTermExt.getRebatedAmt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
            termRes.setLeftRebateAmt(termRes.getSchdTotRebateAmt().subtract(termRes.getRebatedAmt()));
            termRes.setTermReduceAdjust(MathUtil.lessThanZero(clsTermExt.getAdjustChangeAmt()) ? Indicator.Y.name() : Indicator.N.name());
            termRes.setSchdTotRebateAmcFee(Optional.ofNullable(clsTermExt.getSchdTotalRebateAmcFee()).orElse(0));
            termRes.setRebatedAmcFee(Optional.ofNullable(clsTermExt.getRebatedAmcFee()).orElse(0));
            termRes.setLeftRebateAmcFee(MathUtil.subtract(termRes.getSchdTotRebateAmcFee(), termRes.getRebatedAmcFee()));
        } else {
            termRes.setSchdTotRebateAmt(BigDecimal.ZERO);
            termRes.setRebatedAmt(BigDecimal.ZERO);
            termRes.setLeftRebateAmt(BigDecimal.ZERO);
            termRes.setTermReduceAdjust(Indicator.N.name());
            termRes.setSchdTotRebateAmcFee(0);
            termRes.setRebatedAmcFee(0);
            termRes.setLeftRebateAmcFee(0);
        }
        return termRes;
    }

    /**
     * BNP级数据赋值
     *
     * @param billNo 订单号
     * @param termItem 分期响应对象
     * @param term 分期对象
     * @param bizDate 业务时间
     * @param clsTermExt 分期扩展字段
     * @param loanItemRes 订单响应对象
     * @return 分期响应对象
     */
    public LoanTermNewItem setBnpList(String billNo, LoanTermNewItem termItem, ClsTerm term, Date bizDate, ClsTermExt clsTermExt, LoanInfoNewItem loanItemRes) {

        List<LoanBnpNewItem> bnpList = new ArrayList<>();
        for (String bnpCode : bnpShuheTypes) {
            if (loanItemRes != null && !Indicator.Y.name().equals(loanItemRes.getWhetherAmc()) && AMC_FEE.equals(bnpCode)) {
                continue;
            }
            LoanBnpNewItem loanBnpItem = new LoanBnpNewItem();
            loanBnpItem.setBnpType(bnpCode);
            loanBnpItem.setBnpName(bnpNameMap.get(bnpCode));
            loanBnpItem.setOverDueAmt(bnpManager.getDueBnpTypeBalWithAcru(term, null, bnpCode, false, bizDate));
            loanBnpItem.setSchdAmt(bnpManager.getTermSchdAmt(term, bnpCode));
            // 20200601新增schdTotAmt、unpaidAmt、refundAmt、adjAmt
            loanBnpItem.setSchdTotAmt(bnpManager.getTermSchdTotAmt(term, bnpCode));
            loanBnpItem.setRefundAmt(bnpManager.getTermRefundAmt(term, bnpCode));
            loanBnpItem.setUnpaidAmt(bnpManager.getTermUnpaidAmt(term, bnpCode));
            loanBnpItem.setAdjAmt(bnpManager.getTermAdjAmt(term, bnpCode));
            // 20220901新增coupAmt
            loanBnpItem.setCouponAmt(bnpManager.getTermCoupAmt(term, bnpCode));
            loanBnpItem.setPaidAmt(bnpManager.getPaidBnpBal(term, null, bnpCode));
            loanBnpItem.setWavAmt(bnpManager.getWaiveBnpBal(term, null, bnpCode));
            if (clsTermExt != null) {
                loanBnpItem.setSchdTotRebateAmt(bnpManager.getTermSchdRebateAmt(clsTermExt, bnpCode));
                loanBnpItem.setRebatedAmt(bnpManager.getTermRebatedAmt(clsTermExt, bnpCode));
                loanBnpItem.setLeftRebateAmt(bnpManager.getTermLeftRebateAmt(clsTermExt, bnpCode));
                loanBnpItem.setOrigRebateAmt(bnpManager.getTermOrigRebateAmt(clsTermExt, bnpCode));
            } else {
                loanBnpItem.setSchdTotRebateAmt(BigDecimal.ZERO);
                loanBnpItem.setRebatedAmt(BigDecimal.ZERO);
                loanBnpItem.setLeftRebateAmt(BigDecimal.ZERO);
                loanBnpItem.setOrigRebateAmt(BigDecimal.ZERO);
            }
            loanBnpItem.setOrigSchdAmt(bnpManager.getTermOrigAmt(term, bnpCode));
            bnpList.add(loanBnpItem);
        }
        termItem.setBnpList(bnpList);
        // 子成分余额成分
        List<LoanSubBnpNewItem> subBnpList = new ArrayList<>();
        if (this.checkSubBnpAmt(clsTermExt)) {
            subBnpShuheTypes.forEach(bnpCode -> subBnpList.add(bnpManager.getLoanSubBnoItem(clsTermExt, bnpCode)));
        }
        termItem.setSubBnpList(subBnpList);
        return termItem;
    }

    /**
     * 判断需要返回子成分
     * 1. clsTermExt不等于null
     * 2. 原始和应还担保费子成分存在不为0
     *
     * @param clsTermExt
     * @return
     */
    private boolean checkSubBnpAmt(ClsTermExt clsTermExt) {
        return clsTermExt != null && MathUtil.anyNotEqualsZero(clsTermExt.getOrigSchdGuarFeeIn(), clsTermExt.getOrigSchdGuarFeeOut(),
                clsTermExt.getSchdTotalGuarFeeIn(), clsTermExt.getSchdTotalGuarFeeOut());
    }

    /**
     * 设置相关可退金额
     * 总可退金额 = 已还利息+已还担保费+已还提前结清手续费+已还违约金+已还罚息+已还AMC-客户还款已退金额（补偿退款金额）-还款返现已退金额-优惠返现已退金额
     * 还款返现可退金额 = Min(还款返现应退金额 - 还款返现已退金额,总可退金额)
     * 优惠返现可退金额 = Min(优惠返现应退金额 - 优惠返现已退金额,总可退金额)
     *
     * @param loanItem
     */
    private void setRefundableAmt(LoanInfoNewItem loanItem) {
        BigDecimal totalRefundableAmt = LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.INTEREST, loanItem)
                .add(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.GUARANTEE_FEE, loanItem))
                .add(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.ADV_SETTLE_FEE, loanItem))
                .add(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.LATE_FEE, loanItem))
                .add(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.PENALTY, loanItem))
                .add(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.AMC_FEE, loanItem))
                .subtract(Optional.ofNullable(loanItem.getTotCompensateRefund()).orElse(BigDecimal.ZERO))
                .subtract(LoanInfoMapping.getLoanRebatedAmt(loanItem))
                .subtract(Optional.ofNullable(loanItem.getTotRefundAmt()).orElse(BigDecimal.ZERO));
        BigDecimal repayRefundableAmt = totalRefundableAmt.min(Optional.ofNullable(loanItem.getSchRefundAmt()).orElse(BigDecimal.ZERO)
                .subtract(Optional.ofNullable(loanItem.getTotRefundAmt()).orElse(BigDecimal.ZERO)));
        BigDecimal rebateRefundableAmt;
        if(loanCoreAppConfig.getTnqConfig().isSettleRebateAmtQuery()){
            rebateRefundableAmt = totalRefundableAmt.min(LoanInfoMapping.getSettleLoanSchdTotRebateAmt(loanItem)
                    .subtract(LoanInfoMapping.getLoanRebatedAmt(loanItem)));
        }else {
            rebateRefundableAmt = totalRefundableAmt.min(LoanInfoMapping.getLoanSchdTotRebateAmt(loanItem)
                    .subtract(LoanInfoMapping.getLoanRebatedAmt(loanItem)));
        }
        logger.debug("rebateRefundableAmt:{} isSettleRebateAmtQuery:{}", rebateRefundableAmt, loanCoreAppConfig.getTnqConfig().isSettleRebateAmtQuery());
        loanItem.setTotalRefundableAmt(totalRefundableAmt);
        loanItem.setRepayRefundableAmt(repayRefundableAmt);
        loanItem.setRebateRefundableAmt(rebateRefundableAmt);
    }

    /**
     * 校验数据库实体是否为空
     *
     * @param primaryKey
     * @return
     */
    private boolean checkEntityNotNull(PrimaryKey<Long> primaryKey) {
        return primaryKey != null && primaryKey.pk() != null;
    }

}
