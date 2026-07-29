package cn.sunline.cls.own.facility.query;

import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.api.comm.loan.proto.ContractInfo;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanBnpItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractResp;
import cn.sunline.cls.base.service.tnq.contract.TNQContractConstants;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.facility.query.bo.ClsLoanInfo;
import cn.sunline.cls.own.facility.query.bo.ClsTermInfo;
import cn.sunline.cls.own.facility.query.bo.ContractGroupInfo;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.own.facility.query.req.LoanInfoQueryReq;
import cn.sunline.cls.own.facility.query.resp.LoanInfoQueryResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.dbs.shared.PrimaryKey;
import cn.sunline.yer.dictionary.api.pp.protocol.LoanExtBo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.sunline.cls.base.facility.constants.Constants.*;
import static cn.sunline.cls.param.constants.BucketConstants.*;

/**
 * <pre>
 * 合同查询服务类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/11
 */
@Service
public class TnqContractQueryService {

    @Autowired
    private ClsLoanInfoQueryService clsLoanInfoQueryService;
    @Autowired
    private UnifiedParameterFacility unifiedParameterFacility;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private SystemStatusService globalManagementService;
    @Autowired
    private TermManager termManager;
    @Autowired
    private BnpManager bnpManager;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private NegotiateInquirer negotiateInquirer;

    /**
     * 合同查询
     *
     * @param req
     * @return
     */
    public TNQContractResp tnqContractQuery(TNQContractReq req) {
        QueryRange range = this.dealQueryRange(req);
        LoanInfoQueryReq loanInfoQueryReq = this.buildLoanInfoQueryReq(req, range);
        LoanInfoQueryResp loanInfoQueryResp = clsLoanInfoQueryService.queryLoanInfo(loanInfoQueryReq);

        // 构建查询返回
        TNQContractResp resp = new TNQContractResp();
        // 设置订单条数
        long loanCount = loanInfoQueryResp.getLoanCount();
        resp.setLoanCount(loanCount);
        if (QueryRange.LC.equals(range)) {
            return resp;
        }
        // 设置订单数据
        List<ClsLoanInfo> clsLoanInfos = loanInfoQueryResp.getClsLoanInfos();
        if (CollectionUtils.isNotEmpty(clsLoanInfos)) {
            Map<String, Product> productAll = unifiedParameterFacility.retrieveParameterObject(Product.class);
            Date bizDate = globalManagementService.getSystemStatus().getBizDate();
            // 处理通用数据
            Map<String, ClsLoanTag> loanTagMap = clsLoanInfos.stream().map(ClsLoanInfo::getClsLoanTag).filter(this::checkEntityNull).collect(Collectors.toMap(ClsLoanTag::getBillNo, clsLoanTag -> clsLoanTag));
            Map<String, ClsLoanExt> loanExtMap = clsLoanInfos.stream().map(ClsLoanInfo::getClsLoanExt).filter(this::checkEntityNull).collect(Collectors.toMap(ClsLoanExt::getBillNo, clsLoanExt -> clsLoanExt));
            List<ClsTermInfo> clsTermInfos = clsLoanInfos.stream()
                    .filter(l -> CollectionUtils.isNotEmpty(l.getClsTermInfos())).map(ClsLoanInfo::getClsTermInfos)
                    .flatMap(Collection::parallelStream).collect(Collectors.toList());
            Map<String, List<ClsTerm>> termMap = clsTermInfos.stream().map(ClsTermInfo::getClsTerm).filter(this::checkEntityNull).collect(Collectors.groupingBy(ClsTerm::getBillNo));
            Map<String, ClsTermTag> termTagMap = clsTermInfos.stream().map(ClsTermInfo::getClsTermTag).filter(this::checkEntityNull).collect(Collectors.toMap(t -> t.getBillNo() + t.getTermId(), t -> t));
            Map<String, ClsTermExt> termExtMap = clsTermInfos.stream().map(ClsTermInfo::getClsTermExt).filter(this::checkEntityNull).collect(Collectors.toMap(t -> t.getBillNo() + t.getTermId(), t -> t));
            final Map<String, List<ClsLoanFeeDef>> loanFeeDef;
            final Map<String, List<ClsTermFee>> termFeeMap;
            if (range.queryPlan()) {
                List<String> billNos = clsLoanInfos.stream().map(ClsLoanInfo::getBillNo).collect(Collectors.toList());
                loanFeeDef = loanInquirer.findLoanFeeDefByBillNos(billNos);
                termFeeMap = loanInquirer.findTermFeeMapByBillNos(billNos);
            } else {
                loanFeeDef = Maps.newHashMap();
                termFeeMap = Maps.newHashMap();
            }

            // 加载协商还款数据
            List<ClsLoan> loanList = clsLoanInfos.stream().map(ClsLoanInfo::getClsLoan).filter(this::checkEntityNull).collect(Collectors.toList());
            final List<String> uids = loanList.stream().map(ClsLoan::getUid).distinct().collect(Collectors.toList());
            final List<String> billNoList = loanList.stream().map(ClsLoan::getBillNo).distinct().collect(Collectors.toList());
            Map<String, List<ClsNegotiateFlow>> negotiateFlowMap = negotiateInquirer.queryClsNegotiateFlowMap(uids, billNoList);

           String canRepay = req.getCanRepay();
            // 按合同号分组
            clsLoanInfos = clsLoanInfos.stream().filter(c -> this.filterContract(range, c))
                    .collect(Collectors.toList());
            List<String> loanAcctNos = clsLoanInfos.stream().filter(c -> c.getClsLoanAcct() != null).map(ClsLoanInfo::getClsLoanAcct)
                    .sorted(Comparator.comparing(ClsLoanAcct::getId)).map(ClsLoanAcct::getLoanAcctNo).distinct().collect(Collectors.toList());
            Map<String, List<ClsLoanInfo>> clsLoanInfoGroup = clsLoanInfos.stream()
                    .collect(Collectors.groupingBy(ClsLoanInfo::getLoanAcctNo));
            List<ContractInfo> contractInfos = Lists.newArrayList();
            for (String loanAcctNo : loanAcctNos) {
                List<ClsLoanInfo> loanInfos = clsLoanInfoGroup.get(loanAcctNo);
                ContractGroupInfo contractGroupInfo = this.buildContactInfo(loanInfos, productAll, bizDate, loanTagMap, loanExtMap, termMap, termTagMap, termExtMap, loanFeeDef, termFeeMap, range, canRepay, negotiateFlowMap);
                ContractInfo contractInfo = this.setContractInfo(contractGroupInfo);
                contractInfos.add(contractInfo);
            }
            resp.setContrList(contractInfos);
        } else {
            resp.setContrList(Lists.newArrayList());
        }

        return resp;
    }

    private boolean filterContract(QueryRange range, ClsLoanInfo clsLoanInfo) {
        if (QueryRange.C.equals(range)) {
            return clsLoanInfo.getClsLoanAcct() != null;
        } else {
            return clsLoanInfo.getClsLoan() != null;
        }
    }

    private long sortContract(QueryRange range, ClsLoanInfo clsLoanInfo) {
        ClsLoanAcct clsLoanAcct = clsLoanInfo.getClsLoanAcct();
        if (QueryRange.C.equals(range)) {
            return clsLoanAcct.getId();
        }
        ClsLoan clsLoan = clsLoanInfo.getClsLoan();
        if (clsLoan != null) {
            return clsLoan.getId();
        } else {
            return clsLoanAcct.getId();
        }
    }

    /**
     * 构建合同查询请求
     * 合同查询订单条数只支持uid,businessType和status
     * 订单查询时也要查询分期,兼容订单上担保费金额计算,但是不返回分期明细
     *
     * @param req
     * @param range
     * @return
     */
    private LoanInfoQueryReq buildLoanInfoQueryReq(TNQContractReq req, QueryRange range) {
        List<String> statuses = this.dealLoanStatus(req.getStatuses());
        LoanInfoQueryReq loanInfoQueryReq = new LoanInfoQueryReq();
        loanInfoQueryReq.setUid(req.getUid());
        loanInfoQueryReq.setBusinessTypes(req.getBusinessTypes());
        loanInfoQueryReq.setStatuses(statuses);
        loanInfoQueryReq.setQueryRange(range);
        loanInfoQueryReq.setExtendField(req.getExtendField());
        loanInfoQueryReq.setProductGroupCd(req.getProductGroupCd());
        if (QueryRange.LC.equals(range)) {
            return loanInfoQueryReq;
        }
        loanInfoQueryReq.setBillNos(req.getBillNos());
        loanInfoQueryReq.setCusOrderNos(req.getCusOrderNos());
        loanInfoQueryReq.setBanks(req.getBanks());
        loanInfoQueryReq.setExBizOrderId(req.getExBizOrderId());
        loanInfoQueryReq.setChannel(req.getChannel());
        if (QueryRange.L.equals(range)) {
            loanInfoQueryReq.setQueryRange(QueryRange.T);
        }
        return loanInfoQueryReq;
    }

    /**
     * 处理订单状态
     *
     * @param statuses 订单状态
     * @return
     */
    private List<String> dealLoanStatus(List<LoanStatus> statuses) {
        if (CollectionUtils.isNotEmpty(statuses)) {
            return statuses.stream().map(LoanStatus::name).distinct().collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    /**
     * 兼容处理range
     *
     * @param req 请求入参
     * @return
     */
    private QueryRange dealQueryRange(TNQContractReq req) {
        QueryRange range = QueryRange.valueOf(req.getRange());
        if (TNQContractConstants.QUERY_LOAN_COUNT.equals(req.getExtendField())) {
            range = QueryRange.LC;
        }
        return range;
    }

    /**
     * 构建合同分组数据
     *
     * @param clsLoanInfos 分组订单数据，包含贷款信息的列表。
     * @param productMap 包含所有产品的映射，用于查找产品信息。
     * @param bizDateTime 业务发生时间，用于记录操作的时间点。
     * @param loanTagMap loanTag按订单号映射，用于查找订单的标签信息。
     * @param loanExtMap loanExt按订单号映射，用于查找订单的扩展信息。
     * @param termMap term按订单号映射，用于查找订单分期的信息。
     * @param termTagMap termTag按订单+分期号映射，用于查找订单分期的标签信息。
     * @param termExtMap termExt按订单+分期号映射，用于查找订单分期的扩展信息。
     * @param loanFeeDef loanFee按订单号映射，用于查找订单的费用定义信息。
     * @param termFeeMap termFee按订单+分期号映射，用于查找订单分期的费用信息。
     * @param range 查询范围，定义了数据查询的时间或条件范围。
     * @param canRepay 是否还款查询，标识此次查询是否涉及还款信息。
     * @param negotiateFlowMap 协商还款流水，按订单号映射，用于查找协商还款的流水记录。
     * @return ContractGroupInfo 合同分组信息对象，包含了构建好的合同及相关信息的分组。
     */
    private ContractGroupInfo buildContactInfo(List<ClsLoanInfo> clsLoanInfos, Map<String, Product> productMap, Date bizDateTime, Map<String, ClsLoanTag> loanTagMap, Map<String, ClsLoanExt> loanExtMap, Map<String, List<ClsTerm>> termMap, Map<String, ClsTermTag> termTagMap, Map<String, ClsTermExt> termExtMap, Map<String, List<ClsLoanFeeDef>> loanFeeDef, Map<String, List<ClsTermFee>> termFeeMap, QueryRange range, String canRepay, Map<String, List<ClsNegotiateFlow>> negotiateFlowMap) {
        List<ClsLoan> clsLoanList = clsLoanInfos.stream().map(ClsLoanInfo::getClsLoan).filter(this::checkEntityNull).collect(Collectors.toList());
        ContractGroupInfo contractGroupInfo = new ContractGroupInfo();
        clsLoanInfos.stream().map(ClsLoanInfo::getClsLoanAcct).findFirst().ifPresent(clsLoanAcct -> {
            contractGroupInfo.setRange(range);
            contractGroupInfo.setProcessDate(bizDateTime);
            contractGroupInfo.setContr(clsLoanAcct);
            contractGroupInfo.setClsLoanList(clsLoanList);
            contractGroupInfo.setLoanTagMap(loanTagMap);
            contractGroupInfo.setLoanExtMap(loanExtMap);
            contractGroupInfo.setLoanFeeDefMap(loanFeeDef);
            contractGroupInfo.setTermMap(termMap);
            contractGroupInfo.setTermTagMap(termTagMap);
            contractGroupInfo.setProductAll(productMap);
            contractGroupInfo.setTermFeeMap(termFeeMap);
            contractGroupInfo.setTermExtMap(termExtMap);
            contractGroupInfo.setCanRepay(canRepay);
            contractGroupInfo.setNegotiateFlowMap(negotiateFlowMap);
        });
        return contractGroupInfo;
    }

    /**
     * 设值合同数据
     *
     * @param groupInfo 分组订单数据，包含合同级和借据级的各种信息，用于数据处理和赋值。
     * @return 返回处理后的合同信息对象，包含了借据和期供等详细数据。
     */
    private ContractInfo setContractInfo(ContractGroupInfo groupInfo) {

        //合同级数据赋值
        ClsLoanAcct contr = groupInfo.getContr();
        ContractInfo info = this.setContrInfo(contr);

        //请求借据级明细则处理
        QueryRange range = groupInfo.getRange();
        List<ClsLoan> clsLoanList = groupInfo.getClsLoanList();
        Date processDate = groupInfo.getProcessDate();
        String canRepay = groupInfo.getCanRepay();
        if (range.queryLoan() && CollectionUtils.isNotEmpty(clsLoanList)) {

            List<LoanInfoItem> loanItemResList = new ArrayList<>();
            clsLoanList.sort(Comparator.comparing(ClsLoan::getId));
            for (ClsLoan clsLoan : clsLoanList) {
                if (!clsLoan.getLoanAcctNo().equals(contr.getLoanAcctNo())) {
                    continue;
                }
                String billNo = clsLoan.getBillNo();
                ClsLoanTag loanTag = MapUtil.getOptional(billNo, groupInfo.getLoanTagMap()).orElse(null);
                if (Indicator.Y.name().equals(canRepay) && !this.checkLoanCanRepay(clsLoan,loanTag)) {
                    continue;
                }
                BigDecimal overDueAmt = BigDecimal.ZERO;
                BigDecimal overDueInt = BigDecimal.ZERO;
                BigDecimal overDuePen = BigDecimal.ZERO;
                BigDecimal duePen = BigDecimal.ZERO;

                Product product = MapUtil.getOptional(clsLoan.getProductCd(), groupInfo.getProductAll()).orElse(null);

                ClsLoanExt loanExt = MapUtil.getOptional(billNo, groupInfo.getLoanExtMap()).orElse(null);
                List<ClsTerm> clsTermList = MapUtil.getOptional(billNo, groupInfo.getTermMap()).orElse(Lists.newArrayList());
                //借据级数据赋值
                LoanInfoItem loanItemRes = this.setLoanInfo(clsLoan, product, loanTag, loanExt, clsTermList, groupInfo.getNegotiateFlowMap());

                //请求期供级明细则处理
                if (range.queryPlan() && CollectionUtils.isNotEmpty(clsTermList)) {
                    List<LoanTermItem> termResList = new ArrayList<>();
                    if (CollectionUtils.isNotEmpty(clsTermList)) {
                        for (ClsTerm clsTerm : clsTermList) {
                            //如果为贷款终止，贷款终止的借据因已结息，累计罚息清零。罚息取值当期罚息
                            if (clsLoan.getLoanStatus() == LoanStatus.T) {
                                clsTerm.setAcruPen(clsTerm.getCtdPen());
                            }
                            String s = clsTerm.getBillNo() + clsTerm.getTermId();
                            ClsTermTag termTag = MapUtil.getOptional(s, groupInfo.getTermTagMap()).orElse(null);
                            ClsTermExt clsTermExt = MapUtil.getOptional(s, groupInfo.getTermExtMap()).orElse(null);
                            //期供级数据赋值
                            LoanTermItem termRes = this.setTermInfo(clsTerm, termTag, processDate, clsTermExt);
                            //BNP级数据赋值
                            if (QueryRange.B.equals(range)) {
                                Map<String, List<ClsTermFee>> termFeeMap = groupInfo.getTermFeeMap();
                                Map<String, List<ClsLoanFeeDef>> loanFeeDefMap = groupInfo.getLoanFeeDefMap();
                                termRes = this.setBnpList(clsTerm.getBillNo(), termRes, clsTerm, termFeeMap, loanFeeDefMap, processDate, clsTermExt, loanItemRes);
                            }
                            overDueAmt = overDueAmt.add(termRes.getOverDueAmt());
                            if (TermStatus.O.equals(termRes.getTermStatus())) {
                                for (LoanBnpItem bnp : termRes.getBnpList()) {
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
                    }
                }
                // ~ 设置子成分
                Optional.ofNullable(clsLoan.getSubComponentType()).filter(StringUtils::isNotBlank).map(s -> Arrays.asList(s.split(","))).ifPresent(loanItemRes::setSubComponentType);
                loanItemResList.add(loanItemRes);

            }
            info.setLoanList(loanItemResList);
        }
        return info;
    }

    /**
     * 借据级数据赋值
     * 该函数用于根据提供的订单、业务时间、产品等信息，创建并填充一个LoanInfoItem对象。
     *
     * @param loan             订单信息
     * @param product          产品信息
     * @param loanTag          订单标签
     * @param loanExt          订单扩展信息
     * @param clsTermList      分期列表
     * @param negotiateFlowMap 协商还款流水映射
     * @return LoanInfoItem    填充后的订单信息对象
     */
    private LoanInfoItem setLoanInfo(ClsLoan loan, Product product, ClsLoanTag loanTag, ClsLoanExt loanExt, List<ClsTerm> clsTermList, Map<String, List<ClsNegotiateFlow>> negotiateFlowMap) {
        LoanInfoItem loanItem = new LoanInfoItem();
        loanItem.setBillNo(loan.getBillNo());
        loanItem.setCusOrderNo(loan.getCusOrderNo());
        loanItem.setExBizOrderId(loan.getExBizOrderId());
        loanItem.setProductGroupCd(loan.getProductGroupCd());
        loanItem.setProductCd(loan.getProductCd());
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
        loanItem.setLoanStatus(loan.getLoanStatus());
        loanItem.setExceedStatus(loan.getOverDueStage());
        loanItem.setCurrBal(loan.getXfrOutPrin().add(loan.getOverDueAmt()));
        loanItem.setDepositBal(loan.getDepositBal());
        loanItem.setSettleReduceAmount(loan.getSettWavAmt());
        loanItem.setNextCycleDate(loan.getNextCycleDate());
        loanItem.setLastPaidDate(loan.getLastRepayDate());
        loanItem.setPaidOutDate(loan.getPaidOutDate());
        loanItem.setCutOverDueStage(loan.getCutOverDueStage());// 日终逾期阶段 20200611新增返回字段
        loanItem.setOverDueDate(loan.getOverDueDate());
        loanItem.setOverDueTerm(loan.getOverDueTerm());
        loanItem.setOverDueDays(loan.getOverdueDays());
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
        if (loan.getTotRefundAmt() != null && loan.getTotRefundAmt().compareTo(BigDecimal.ZERO) > 0) {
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
        loanItem.setCollaborativeEntity(loan.getCollaborativeEntity());
        // 设置协商还款信息
        final ClsNegotiateFlow clsNegotiateFlow = negotiateInquirer.fetchClsNegotiateFlow(loanItem.getBillNo(), negotiateFlowMap);
        if (clsNegotiateFlow != null) {
            loanItem.setNegotiateStatus(clsNegotiateFlow.getNegotiateStatus().toString());
            loanItem.setNegotiateDate(clsNegotiateFlow.getNegotiateDate());
            loanItem.setNegotiateInvalidDate(clsNegotiateFlow.getNegotiateInvalidDate());
        }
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
    private LoanTermItem setTermInfo(ClsTerm clsTerm, ClsTermTag termTag, Date processDate, ClsTermExt clsTermExt) {
        LoanTermItem termRes = new LoanTermItem();
        termRes.setTermId(clsTerm.getTermId());
        termRes.setTermNo(clsTerm.getTermNo().toString());
        termRes.setStmtNo(clsTerm.getStmtNo());
        termRes.setPmtDueDate(clsTerm.getPmtDueDate());
        termRes.setDeductType(clsTerm.getDeductType());
        if (TermStatus.S.equals(clsTerm.getTermStatus())) {
            termRes.setSchdAmt(clsTerm.getPaidAmt());
        }
        //宽限日外
        else if (KC.date.truncatedDateCompareTo(processDate, clsTerm.getGraceDate()) > 0) {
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
        if (null != termTag) {
            termRes.setProcessTagType(termTag.getProcessTagType());
            termRes.setProcessTagTime(termTag.getProcessTagTime());
            termRes.setProcessTagContent(termTag.getProcessTagContent());
            termRes.setHandleTagType(termTag.getHandleTagType());
            termRes.setHandleTagTime(termTag.getHandleTagTime());
            termRes.setHandleTagContent(termTag.getHandleTagContent());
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
        if (clsTermExt != null) {
            termRes.setSchdTotRebateAmt(Optional.ofNullable(clsTermExt.getSchdTotalRebateAmt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
            termRes.setRebatedAmt(Optional.ofNullable(clsTermExt.getRebatedAmt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
            termRes.setLeftRebateAmt(termRes.getSchdTotRebateAmt().subtract(termRes.getRebatedAmt()));
            termRes.setSchdTotRebateAmcFee(Optional.ofNullable(clsTermExt.getSchdTotalRebateAmcFee()).orElse(0));
            termRes.setRebatedAmcFee(Optional.ofNullable(clsTermExt.getRebatedAmcFee()).orElse(0));
            termRes.setLeftRebateAmcFee(MathUtil.subtract(termRes.getSchdTotRebateAmcFee(), termRes.getRebatedAmcFee()));
        } else {
            termRes.setSchdTotRebateAmt(BigDecimal.ZERO);
            termRes.setRebatedAmt(BigDecimal.ZERO);
            termRes.setLeftRebateAmt(BigDecimal.ZERO);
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
     * @param termFeeMap 分期费用列表
     * @param loanFeeDefMap 订单费用列表
     * @param bizDate 业务时间
     * @param clsTermExt 分期扩展对象
     * @param loanItemRes 订单响应对象
     * @return 分期响应对象
     */
    private LoanTermItem setBnpList(String billNo, LoanTermItem termItem, ClsTerm term, Map<String, List<ClsTermFee>> termFeeMap, Map<String, List<ClsLoanFeeDef>> loanFeeDefMap, Date bizDate, ClsTermExt clsTermExt, LoanInfoItem loanItemRes) {
        List<ClsTermFee> termFeeList = termFeeMap.get(billNo + termItem.getTermNo().toString());
        Map<String, ClsTermFee> _termFeeMap = Maps.newLinkedHashMap();
        StringBuilder sb = new StringBuilder(20);
        if (termFeeList != null && termFeeList.size() > 0) {
            for (ClsTermFee termFee : termFeeList) {
                sb.setLength(0);
                _termFeeMap.put(sb.append(termFee.getTermNo()).append(TERM_FEE_SPLIT).append(termFee.getLoanFeeCd()).toString(), termFee);
            }
        }

        List<ClsLoanFeeDef> loanFeeDefList = loanFeeDefMap.get(billNo);

        List<LoanBnpItem> bnpList = new ArrayList<>();
        for (String bnpCode : bnpShuheTypes) {
            if (!Indicator.Y.name().equals(loanItemRes.getWhetherAmc()) && AMC_FEE.equals(bnpCode)) {
                continue;
            }
            LoanBnpItem loanBnpItem = new LoanBnpItem();
            loanBnpItem.setBnpType(bnpCode);
            loanBnpItem.setBnpName(bnpNameMap.get(bnpCode));
            loanBnpItem.setOverDueAmt(bnpManager.getDueBnpTypeBalWithAcru(term, _termFeeMap, bnpCode, false, bizDate));
            loanBnpItem.setSchdAmt(bnpManager.getTermSchdAmt(term, bnpCode));
            loanBnpItem.setSchdTotAmt(bnpManager.getTermSchdTotAmt(term, bnpCode));
            loanBnpItem.setRefundAmt(bnpManager.getTermRefundAmt(term, bnpCode));
            loanBnpItem.setUnpaidAmt(bnpManager.getTermUnpaidAmt(term, bnpCode));
            loanBnpItem.setAdjAmt(bnpManager.getTermAdjAmt(term, bnpCode));
            loanBnpItem.setPaidAmt(bnpManager.getPaidBnpBal(term, _termFeeMap, bnpCode));
            loanBnpItem.setWavAmt(bnpManager.getWaiveBnpBal(term, _termFeeMap, bnpCode));
            if (clsTermExt != null) {
                loanBnpItem.setSchdTotRebateAmt(bnpManager.getTermSchdRebateAmt(clsTermExt, bnpCode));
                loanBnpItem.setRebatedAmt(bnpManager.getTermRebatedAmt(clsTermExt, bnpCode));
                loanBnpItem.setLeftRebateAmt(bnpManager.getTermLeftRebateAmt(clsTermExt, bnpCode));
            } else {
                loanBnpItem.setSchdTotRebateAmt(BigDecimal.ZERO);
                loanBnpItem.setRebatedAmt(BigDecimal.ZERO);
                loanBnpItem.setLeftRebateAmt(BigDecimal.ZERO);
            }
            bnpList.add(loanBnpItem);
        }
        if (loanFeeDefList != null && loanFeeDefList.size() > 0) {
            for (ClsLoanFeeDef loanFeeDef : loanFeeDefList) {
                ClsTermFee termFee = _termFeeMap.get(termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd()));
                if (null != termFee) {
                    LoanBnpItem loanBnpItem = new LoanBnpItem();
                    loanBnpItem.setBnpType(termFee.getLoanFeeCd());
                    loanBnpItem.setBnpName(termFee.getLoanFeeName());
                    loanBnpItem.setOverDueAmt(termFee.getCtdFeeAmt());
                    loanBnpItem.setSchdAmt(termFee.getSchdFeeAmt());
                    loanBnpItem.setPaidAmt(termFee.getPaidFeeAmt());
                    loanBnpItem.setCouponAmt(termFee.getCoupFeeAmt());
                    loanBnpItem.setWavAmt(termFee.getWavFeeAmt());
                    bnpList.add(loanBnpItem);
                }
            }
        }
        termItem.setBnpList(bnpList);
        return termItem;
    }

    /**
     * 合同对象映射
     *
     * @param contr 合同对象
     * @return 合同信息返回信息
     */
    private ContractInfo setContrInfo(ClsLoanAcct contr) {
        ContractInfo info = new ContractInfo();
        info.setContrNo(contr.getLoanAcctNo());
        info.setUid(contr.getUid());
        info.setStmtDay(contr.getStmtDay());
        info.setUid(contr.getUid());
        info.setProductGroupCd(contr.getProductGroupCd());
        info.setBlockCode(contr.getBlockCode());
        info.setSetupDate(contr.getSetupDate());
        info.setApplyDate(contr.getApplyDate());
        info.setSignDate(contr.getPurposeConfirmDate());
        info.setIsValid(contr.getIsValid());
        info.setCustSource(contr.getCustSource());
        info.setGuarNo(contr.getGuarNo());
        info.setChannel(contr.getChannel());
        return info;
    }

    /**
     * 校验数据库实体是否为空
     *
     * @param primaryKey
     * @return
     */
    private boolean checkEntityNull(PrimaryKey<Long> primaryKey) {
        return primaryKey != null && primaryKey.pk() != null;
    }

    /**
     * 订单状态是未结清并且未打出让标和预出让标
     *
     * @param clsLoanTag
     * @return
     */
    private boolean checkLoanCanRepay(ClsLoan clsLoan, ClsLoanTag clsLoanTag) {
        return LoanStatus.canRepayStatus().contains(clsLoan.getLoanStatus()) && !this.checkLoanSold(clsLoanTag);
    }

    /**
     * 判断订单是否打了出让标和预出让标
     *
     * @param clsLoanTag
     * @return
     */
    private boolean checkLoanSold(ClsLoanTag clsLoanTag) {
        return clsLoanTag != null && (TagType.PRE_SOLD.name().equals(clsLoanTag.getProcessTagType()) || TagType.SOLD.name().equals(clsLoanTag.getHandleTagType()));
    }
}
