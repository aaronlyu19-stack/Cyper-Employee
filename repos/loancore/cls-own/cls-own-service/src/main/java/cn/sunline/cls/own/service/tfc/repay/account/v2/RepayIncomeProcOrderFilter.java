package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.constants.FlowNodeConstants;
import cn.sunline.cls.base.facility.context.IncomeInfo;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.context.RepayClsLoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.manager.NegotiateManager;
import cn.sunline.cls.base.facility.manager.TagManager;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogExtInfo;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.facility.migrate.TermLogSpecFiled;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.facility.util.RepayUtil;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.comm.respcode.RepayRespCode;
import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.infrastructure.server.repos.*;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.facility.util.BeanConverterUtils;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.AdjustAmountInfoBo;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomePlanTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Req;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayIncomeV2Resp;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayLoanInfo;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepaymentLoanResult;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.FundTag;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.feignclient.config.LoanCoreClientConfig;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.LoanExtBo;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 账单制还款入账业务逻辑处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/10
 */
public class RepayIncomeProcOrderFilter extends AbstractProcessFilter<ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp>> {
    private Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private TxnManager txnManager;
    @Autowired
    private LoadService loadService;
    @Autowired
    private ParamManager paramService;
    @Autowired
    private RClsOrder rclsOrder;
    @Autowired
    private RClsLoan rClsLoan;
    @Autowired
    private RClsLoanLog rClsLoanLog;

    @Autowired
    private RClsLoanExt rClsLoanExt;
    @Autowired
    private LedgerCommonUtil ledgerCommonUtil;
    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private TermExtManager termExtManager;
    @Autowired
    private UnifiedParameterFacility unifiedParameterFacility;
    @Autowired
    private RClsLoanMonitor rClsLoanMonitor;
    @Autowired
    private LoanCoreClientConfig loanCoreClientConfig;
    @Autowired
    private TagManager tagManager;
    @Autowired
    private NegotiateManager negotiateManager;

    @Override
    @FlowNode(nodeId = FlowNodeConstants.EXECUTE_INCOME,contextSourceType= ContextSourceType.MANUAL_SET)
    public ExecuteStatus process(ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp> context) {
        RepayIncomeV2Req req = context.getReqInfo();
        FlowTraceContextThreadLocal.addNo(req.getOrigExtBizOrderId());
        FlowTraceContextThreadLocal.addUid(req.getUid());
        List<IncomeInfo> incomeInfos = context.getIncomeInfos();
        incomeInfos.sort(Comparator.comparing(IncomeInfo::getIncomeNo));

        // 获取订单快照数据
        LoanInfo loanInfo = context.getLoanInfo();
        Map<String, ClsLoan> loanMap = context.getLoanMap();
        Map<String, ClsOrder> orderMap = loanInfo.getOrderMap();

        try {
            // 构建订单资金标签
            Map<String, String> loanFundTagMap = this.getLoanFundTagMap(req);
            //保存本次入账已处理的提前结清减免金额，兼容处理同一借据号，有多个提前结清减免金额，导致重复入账
            Set<String> earlySettleBillNoSet = new HashSet<>();
            List<String> billNos = new ArrayList<>();

            // loanLog是否补充最终还款状态
            boolean finalRepayStatus = loanCoreClientConfig.getRepayIncomeGrayConfig().isFinalRepayStatus();
            List<ClsLoanLog> loanLogList = Lists.newArrayList();
            // 还款入账
            for (IncomeInfo incomeBo : incomeInfos) {
                String loanAdjustId = incomeBo.getExtBizOrderId();
                String extBizOrderId = incomeBo.getExtBizOrderId();

                // 处理的借据
                List<IncomeOrderTrial> incomeOrderTrialList = incomeBo.getIncomeOrderTrials();

                for (IncomeOrderTrial incomeOrderTrial : incomeOrderTrialList) {
                    List<Integer> termNos = Lists.newArrayList();

                    if (!billNos.contains(incomeOrderTrial.getBillNo())){
                        billNos.add(incomeOrderTrial.getBillNo());
                    }

                    String logUnionId = UUID.randomUUID().toString();
                    String billNo = incomeOrderTrial.getBillNo();
                    List<IncomePlanTrial> incomePlanTrialList = incomeOrderTrial.getIncomePlanTrialList();
                    // 获取订单数据
                    ClsLoan clsLoan = loanMap.get(billNo);
                    Map<String, ClsTerm> clsTermMap = context.getMapInfo().get(billNo);
                    if (clsLoan == null || clsTermMap == null) {
                        RespCode.E_400.exception(String.format("借据号:%s,入账数据错误", billNo));
                    }
                    incomeOrderTrial.setLastSettleDate(clsLoan.getLastSettleDate());
                    incomeOrderTrial.setLastSettlePaidInt(clsLoan.getLastSettlePaidInt());
                    incomeOrderTrial.setLastSettlePaidGuarFee(clsLoan.getLastSettlePaidGuarFee());
                    // 保存快照数据
                    ClsLoan preLoan = getPreClsLoan(clsLoan);
                    Map<String, ClsTerm> preTerms = getPreClsTerms(clsTermMap, incomeOrderTrial);
                    // 保存分期扩展对象快照数据
                    Map<String, ClsTermExt> termExtMap = loanInfo.getTermExtMap();
                    Map<String, ClsTermExt> preClsTermExts = getPreClsTermExts(termExtMap, incomeOrderTrial);

                    // 更新clsOrder
                    String stmtNo = incomeOrderTrial.getStmtNo();
                    ClsOrder clsOrder = orderMap.get(stmtNo + billNo);
                    if (Objects.isNull(clsOrder)) {
                        RespCode.E_400.exception(String.format("借据号:%s,数据在本账期内不存在或已还清", billNo));
                    }
                    ClsOrder newClsOrder = new ClsOrder();
                    BeanConverterUtils.orderToNewOrder(clsOrder, newClsOrder);
                    newClsOrder.setExtBizOrderId(extBizOrderId);
                    newClsOrder.setCoupInfo(KC.json.serializerNoNull(req.getRepayCoupon()));
                    newClsOrder.setRepayInfo(KC.json.serializerNoNull(incomeOrderTrial));
                    newClsOrder.setPayChannel(incomeBo.getChannel());
                    newClsOrder.setDealAmt(incomeOrderTrial.getRepayAmount());

                    // 兼容多账期入账
                    List<String> stmtNos = incomePlanTrialList.stream().map(IncomePlanTrial::getStmtNo).distinct().collect(Collectors.toList());
                    if (CollectionUtils.isNotEmpty(stmtNos) && stmtNos.size() >1) {
                        List<String> termIds = incomePlanTrialList.stream().map(IncomePlanTrial::getTermId).distinct().collect(Collectors.toList());
                        String termDetails = RepayUtil.geneLockTermDetails(termIds);
                        newClsOrder.setLockTermDetails(termDetails);
                        newClsOrder.setStmtNo(null);
                    }

                    // 还款入账
                    String repayInfo = KC.json.serializerNoNull(incomePlanTrialList);
                    BigDecimal earlySettleAmount = incomeOrderTrial.getEarlySettleAmount();
                    if (!earlySettleBillNoSet.contains(billNo)) {
                        if (earlySettleAmount != null && earlySettleAmount.compareTo(BigDecimal.ZERO) > 0) {
                            earlySettleBillNoSet.add(billNo);
                            BigDecimal settWavAmt = clsLoan.getSettWavAmt();
                            if (settWavAmt == null) {
                                clsLoan.setSettWavAmt(earlySettleAmount);
                            } else {
                                clsLoan.setSettWavAmt(clsLoan.getSettWavAmt().add(earlySettleAmount));
                            }
                        }
                    }
                    loanInfo.setLoan(clsLoan);
                    //2020-10-19;解决宽限期内跨日入账不计罚息的问题
                    loanInfo.setLockOrderDate(clsOrder.getSetupDate());
                    loadService.loadContr(loanInfo, clsLoan.getLoanAcctNo());
                    paramService.loadProduct(clsLoan.getProductCd(), loanInfo);
                    loadService.retrieveTermByBillNoNotTermId(context, billNo);
                    // 生成交易入账
                    loanInfo.setOrder(newClsOrder);
                    txnManager.postingTxnSH(loanInfo, newClsOrder, repayInfo);
                    newClsOrder.setOrderStatus(OrderStatus.S);
                    newClsOrder.setSendTime(loanInfo.getProcessDate());
                    newClsOrder.setRespTime(loanInfo.getProcessDate());
                    newClsOrder.setPostDate(loanInfo.getProcessDate());
                    newClsOrder.setDealTime(loanInfo.getProcessDate());
                    newClsOrder.setSetupDate(loanInfo.getProcessDate());
                    newClsOrder.setPostDate(loanInfo.getProcessDate());
                    rclsOrder.save(newClsOrder);
                    context.getIncomeOrders().add(newClsOrder);

                    //保存更新后的借据信息
                    ClsLoan postLoan = loanInfo.getLoan();
                    Map<String, ClsTerm> postTerms = loanInfo.getTermIdMap();
                    RepayClsLoanInfo postClsLoanInfo = new RepayClsLoanInfo();
                    postClsLoanInfo.setRepayClsLoan(postLoan);
                    postClsLoanInfo.setRepayClsTerms(new ArrayList<>(postTerms.values()));
                    context.getIncomeLoanInfos().add(postClsLoanInfo);
                    final Date currentSettleDate = incomeOrderTrial.getCurrentSettleDate();
                    Date lastSettleDate;
                    if (currentSettleDate != null) {
                        lastSettleDate = currentSettleDate;
                    } else {
                        lastSettleDate = this.getLastSettleDate(postLoan, postTerms, incomePlanTrialList);
                    }
                    this.updateLastSettleInfo(postLoan, lastSettleDate, incomePlanTrialList);
                    rClsLoan.saveAndFlush(clsLoan);

                    //保存更新借据扩展信息
                    if(MapUtils.isNotEmpty(req.getRepaymentLoanResults()) && Objects.nonNull(req.getRepaymentLoanResults().get(billNo))
                    && MapUtils.isNotEmpty(loanInfo.getClsLoanExtMap()) && Objects.nonNull(loanInfo.getClsLoanExtMap().get(billNo))){
                        ClsLoanExt clsLoanExt = loanInfo.getClsLoanExtMap().get(billNo);
                        RepaymentLoanResult loanResult = req.getRepaymentLoanResults().get(billNo);
                        clsLoanExt.setOrderLimitAmt(MathUtil.bigDecimalValue(loanResult.getOrderLimitAmt()));
                        clsLoanExt.setOrderSettleRate(loanResult.getOrderSettleRate());
                        rClsLoanExt.saveAndFlush(clsLoanExt);
                    }
                    // 保存资金标签
                    final Optional<String> optionalLoanFundTag = MapUtil.getOptional(billNo, loanFundTagMap);
                    if (optionalLoanFundTag.isPresent()) {
                        ClsLoanExt clsLoanExt = loanInfo.getClsLoanExtMap().get(billNo);
                        if (clsLoanExt != null) {
                            LoanExtBo loanExtBo;
                            final String extension = clsLoanExt.getExtension();
                            if (StringUtils.isNotBlank(extension)) {
                                loanExtBo = JSON.parseObject(extension, LoanExtBo.class);
                            } else {
                                loanExtBo = new LoanExtBo();
                            }
                            final FundTag currentFundTag = FundTag.valueFrom(loanExtBo.getFundTag());
                            // 当前资金标签为空或者非终态时才更新
                            if (currentFundTag == null || !currentFundTag.isTerminal()) {
                                loanExtBo.setFundTag(optionalLoanFundTag.get());
                                clsLoanExt.setExtension(JSON.toJSONString(loanExtBo));
                                rClsLoanExt.saveAndFlush(clsLoanExt);
                            }
                        }
                    }

                    // 协商还款分期计划入账
                    negotiateManager.handleRepay(billNo, incomeOrderTrial.getIncomeNegotiatePlanTrialList());

                    // 记录台账数据
                    LoanLogSpecFiled logSpecFiled = new LoanLogSpecFiled();
                    logSpecFiled.setDockingIncomeDate(Optional.ofNullable(incomeBo.getDockingIncomeDate()).orElse(new Date()));
                    Optional.ofNullable(postLoan.getSubComponentType()).filter(s -> s.contains(BucketConstants.GUARANTEE_FEE)).ifPresent(s -> logSpecFiled.setUseDoubleGuarantee(true));

                    for (IncomePlanTrial planTrial : incomePlanTrialList) {
                        ClsTerm preTerm = preTerms.get(planTrial.getTermId());
                        ClsTerm postTerm = postTerms.get(planTrial.getTermId());
                        TermLogSpecFiled filed = new TermLogSpecFiled();
                        filed.setAmount(planTrial.getRepayAmount());
                        filed.setPayChannel(incomeBo.getChannel());
                        // 处理分期扩展信息
                        Optional<ClsTermExt> termExtOptional = MapUtil.getOptional(planTrial.getTermId(), preClsTermExts);
                        if (termExtOptional.isPresent()) {
                            ClsTermExt preClsTermExt = termExtOptional.get();
                            ClsTermExt postTermExt = termExtMap.get(planTrial.getTermId());
                            ledgerCommonUtil.generateTermLog(preTerm, postTerm, AdjustType.REPAY, loanAdjustId,
                                    filed, logUnionId, preClsTermExt, postTermExt);
                            termNos.add(postTerm.getTermNo());
                        } else {
                            ledgerCommonUtil.generateTermLog(preTerm, postTerm, AdjustType.REPAY, loanAdjustId,
                                    filed, logUnionId);
                            termNos.add(postTerm.getTermNo());
                        }
                    }
                    if (finalRepayStatus) {
                        ClsLoanLog loanLog = ledgerCommonUtil.generateRepayLoanLogV2(preLoan, postLoan, newClsOrder, AdjustType.REPAY,
                                loanAdjustId, logSpecFiled, logUnionId, null, termNos);
                        loanLogList.add(loanLog);
                        // 联合贷拆分子借据
                        jointLoanService.generateJointLoanSubLoan(logUnionId, postLoan, loanLog,null);
                    } else {
                        ledgerCommonUtil.generateLoanLog(preLoan, postLoan, newClsOrder, AdjustType.REPAY,
                                loanAdjustId, logSpecFiled, logUnionId, null, termNos);
                        // 联合贷拆分子借据
                        jointLoanService.generateJointLoanSubLoan(logUnionId, postLoan);
                    }
                    // 标签处理
                    tagManager.tagLitigationFinishByRepay(clsLoan, loanAdjustId);
                    tagManager.tagFpnFinishByRepay(clsLoan, loanAdjustId);
                }
            }
            if (finalRepayStatus) {
                updateFinalRepayStatus(loanLogList);
                rClsLoanLog.saveAll(loanLogList);
            }
            //保存更新借据监控扩展信息
            if (loanCoreClientConfig.getRepayIncomeGrayConfig().getMonitorGraySwitch()){
                log.info("saveClsLoanMonitor gray");
                saveClsLoanMonitor(req, billNos, loanInfo);
            }
            return ExecuteStatus.CONTINUE;
        } catch (Exception e) {
            log.warn("RepayIncomeProcOrderFilter occur Exception", e);
            throw e;
        }
    }

    private static void updateFinalRepayStatus(List<ClsLoanLog> loanLogList) {
        loanLogList.stream().collect(Collectors.groupingBy(ClsLoanLog::getBillNo)).values()
                .forEach(clsLoanLogs -> {
                    String finalRepayStatus = clsLoanLogs.stream().max(Comparator.comparing(o -> Integer.valueOf(o.getEventId())))
                            .map(ClsLoanLog::getPostLoanStatus).orElse(null);
                    clsLoanLogs.forEach(loanLog->{
                        String extInfo = loanLog.getExtInfo();
                        LoanLogExtInfo loanLogExtInfo = ObjectUtils.defaultIfNull(JSONObject.parseObject(extInfo, LoanLogExtInfo.class), new LoanLogExtInfo());
                        loanLogExtInfo.setFinalOrderRepaymentStatus(finalRepayStatus);
                        loanLog.setExtInfo(JSONObject.toJSONString(loanLogExtInfo));
                    });
                });
    }

    /**
     * 从入账请求中获取订单是否存在资金标签
     *
     * @param req
     * @return
     */
    private Map<String, String> getLoanFundTagMap(RepayIncomeV2Req req) {
        Map<String, String> loanFundTagMap = Maps.newHashMap();
        final List<RepayLoanInfo> repayLoanInfos = req.getRepayLoanInfos();
        if (CollectionUtils.isNotEmpty(repayLoanInfos)) {
            for (RepayLoanInfo repayLoanInfo : repayLoanInfos) {
                if (repayLoanInfo.getRepaySceneExtInfoMap() == null) {
                    if (FundTag.valueFrom(repayLoanInfo.getFundTag()) != null) {
                        loanFundTagMap.put(repayLoanInfo.getBillNo(), repayLoanInfo.getFundTag());
                    }
                } else {
                    Set<String> fundTagSet = repayLoanInfo.getRepaySceneExtInfoMap().values().stream()
                            .map(RepayLoanInfo.OrderExtInfoByScene::getFundTag).filter(FundTag::isTerminal).collect(Collectors.toSet());
                    if (fundTagSet.size() > 1) {
                        throw new CjjClientException(400, String.format("还款入账资金标签异常,%s", fundTagSet.toString()));
                    }
                    if (fundTagSet.size() == 1) {
                        loanFundTagMap.put(repayLoanInfo.getBillNo(), fundTagSet.iterator().next());
                    }
                }
            }
        }
        return loanFundTagMap;
    }

    /**
     * 保存借据扩展监控信息
     * @param req
     * @param billNos
     * @param loanInfo
     */
    private void saveClsLoanMonitor(RepayIncomeV2Req req, List<String> billNos, LoanInfo loanInfo){
        try {
            String repaymentLoanResultsLog = JSON.toJSONString(req.getRepaymentLoanResults());
            String clsLoanMonitorMapLog = JSON.toJSONString(loanInfo.getClsLoanMonitorMap());
            String billNosLog = JSON.toJSONString(billNos);
            log.info("saveClsLoanMonitor repaymentLoanResultsLog:{}, billNos:{} clsLoanMonitorMapLog:{}", repaymentLoanResultsLog, billNosLog, clsLoanMonitorMapLog);

            if (CollectionUtils.isEmpty(billNos)){
                return;
            }
            for (String billNo : billNos) {
                if(MapUtils.isNotEmpty(req.getRepaymentLoanResults()) && Objects.nonNull(req.getRepaymentLoanResults().get(billNo))){
                    RepaymentLoanResult loanResult = req.getRepaymentLoanResults().get(billNo);
                    ClsLoanMonitor clsLoanMonitor;
                    if (MapUtils.isNotEmpty(loanInfo.getClsLoanMonitorMap()) && Objects.nonNull(loanInfo.getClsLoanMonitorMap().get(billNo))){
                        clsLoanMonitor = loanInfo.getClsLoanMonitorMap().get(billNo);
                    }else {
                        clsLoanMonitor = new ClsLoanMonitor();
                        clsLoanMonitor.setBillNo(billNo);
                        clsLoanMonitor.setExtKey(Constants.REFUND_AMOUNT);
                    }
                    clsLoanMonitor.setExtValue(Objects.nonNull(loanResult.getRefundAmount()) ? loanResult.getRefundAmount().toString() : null);
                    rClsLoanMonitor.saveAndFlush(clsLoanMonitor);
                }
            }
        }catch (Exception ex){
            log.warn("saveClsLoanMonitor ex:{}", ex.getMessage());
        }
    }

    /**
     * 随借随还产品计算最近结息时间
     * 先筛选出IncomePlanTrial中还了本金的分期
     * - 如果没有还本金的，不更新结息时间
     * 根据分期号排序，取max(termNo)的分期
     * 判断该分期是否逾期
     * - 未逾期，结息时间取当前时间
     * - 逾期，结息时间取分期应还款日
     *
     * @param postLoan
     * @param termMap
     * @param incomePlanTrialList
     * @return
     */
    private Date getLastSettleDate(ClsLoan postLoan, Map<String, ClsTerm> termMap, List<IncomePlanTrial> incomePlanTrialList) {
        Product product = unifiedParameterFacility.retrieveParameterObject(postLoan.getProductCd(), Product.class);
        if (!SuccessType.Y.name().equals(product.getSupportAnyRepayInd())) {
            return null;
        }
        IncomePlanTrial planTrial = incomePlanTrialList.stream()
                .filter(incomePlanTrial -> {
                    Map<String, AdjustAmountInfoBo> adjustAmountInfoMap = incomePlanTrial.getAdjustAmountInfoMap();
                    AdjustAmountInfoBo adjustAmountInfoBo = adjustAmountInfoMap.get(ShuHeBucketConstants.PRINCIPAL);
                    return adjustAmountInfoBo != null && adjustAmountInfoBo.getRepayValue().compareTo(BigDecimal.ZERO) > 0;
                })
                .max(Comparator.comparing(incomePlanTrial -> Integer.parseInt(incomePlanTrial.getTermNo())))
                .orElse(null);
        if (planTrial != null) {
            ClsTerm clsTerm = termMap.get(planTrial.getTermId());
            if (clsTerm.getGraceDate().compareTo(new Date()) < 0) {
                if (TermStatus.S.equals(clsTerm.getTermStatus())) {
                    return clsTerm.getPmtDueDate();
                }
            } else {
                return new Date();
            }
        }
        return null;
    }

    /**
     * 更新上次结息相关数据
     * 1. 只有随借随还产品才会更新
     * 2. 如果上次结息时间更新了,则上次结息后还款利息和担保费清零
     * 3. 如果上次结息时间未更新,则累加上次结息后还款利息和担保费
     * 4. 百信DCP提前还当期场景只根据试算返回更新上次结息时间
     *
     * @param postLoan
     * @param lastSettleDate
     * @param incomePlanTrialList
     */
    private void updateLastSettleInfo(ClsLoan postLoan, Date lastSettleDate, List<IncomePlanTrial> incomePlanTrialList) {
        Product product = unifiedParameterFacility.retrieveParameterObject(postLoan.getProductCd(), Product.class);
        if (!Indicator.Y.name().equals(product.getSupportAnyRepayInd())) {
            if (DateUtils.after(lastSettleDate, postLoan.getLastSettleDate())) {
                postLoan.setLastSettleDate(lastSettleDate);
            }
            return;
        }
        if (DateUtils.after(lastSettleDate, postLoan.getLastSettleDate())) {
            postLoan.setLastSettleDate(lastSettleDate);
            postLoan.setLastSettlePaidInt(0);
            postLoan.setLastSettlePaidGuarFee(0);
        } else {
            int paidInt = incomePlanTrialList.stream()
                    .map(incomePlanTrial -> MapUtil.getOptional(ShuHeBucketConstants.FEE, incomePlanTrial.getAdjustAmountInfoMap()))
                    .mapToInt(adjustAmountInfoBo -> adjustAmountInfoBo.map(AdjustAmountInfoBo::getRepayValue).map(MathUtil::intValue).orElse(0))
                    .sum();
            int paidGuarFee = incomePlanTrialList.stream()
                    .map(incomePlanTrial -> MapUtil.getOptional(ShuHeBucketConstants.WARRANTY_FEE, incomePlanTrial.getAdjustAmountInfoMap()))
                    .mapToInt(adjustAmountInfoBo -> adjustAmountInfoBo.map(AdjustAmountInfoBo::getRepayValue).map(MathUtil::intValue).orElse(0))
                    .sum();
            postLoan.setLastSettlePaidInt(MathUtil.add(postLoan.getLastSettlePaidInt(), paidInt));
            postLoan.setLastSettlePaidGuarFee(MathUtil.add(postLoan.getLastSettlePaidGuarFee(), paidGuarFee));
        }
    }

    /**
     * 映射出试算对象需要的cls_term对象并备份,如果不存在抛异常
     * 入账试算返回成分对象时
     *
     * @param termMap
     * @param incomeOrderTrial
     * @return
     */
    private Map<String, ClsTerm> getPreClsTerms(Map<String, ClsTerm> termMap, IncomeOrderTrial incomeOrderTrial) {
        Map<String, ClsTerm> preClsTerms = Maps.newHashMap();
        List<IncomePlanTrial> incomePlanTrialList = incomeOrderTrial.getIncomePlanTrialList();
        for (IncomePlanTrial planTrial : incomePlanTrialList) {
            if (planTrial.getAdjustAmountInfoMap() == null || planTrial.getAdjustAmountInfoMap().isEmpty()) {
                continue;
            }
            ClsTerm preTerm = new ClsTerm();
            ClsTerm clsTerm = MapUtil.getOptional(planTrial.getTermId(), termMap).orElseThrow(RepayRespCode.REIC_001::getProcessException);
            preTerm.fillValueFromBO(clsTerm.toBO());
            preClsTerms.put(planTrial.getTermId(), preTerm);
        }
        return preClsTerms;
    }

    /**
     * 映射出试算对象需要的cls_term_ext对象并备份,如果不存在抛异常
     * 入账试算返回子成分对象时
     *
     * @param termExtMap
     * @param incomeOrderTrial
     * @return
     */
    private Map<String, ClsTermExt> getPreClsTermExts(Map<String, ClsTermExt> termExtMap, IncomeOrderTrial incomeOrderTrial) {
        Map<String, ClsTermExt> preClsTermExts = Maps.newHashMap();
        List<IncomePlanTrial> incomePlanTrialList = incomeOrderTrial.getIncomePlanTrialList();
        for (IncomePlanTrial planTrial : incomePlanTrialList) {
            if (!this.checkClsTermExts(planTrial)) {
                continue;
            }
            ClsTermExt clsTermExt = MapUtil.getOptional(planTrial.getTermId(), termExtMap).orElseThrow(RepayRespCode.REIC_002::getProcessException);
            ClsTermExt preTerm = new ClsTermExt();
            preTerm.fillValueFromBO(clsTermExt.toBO());
            preClsTermExts.put(planTrial.getTermId(), preTerm);
        }
        return preClsTermExts;
    }

    /**
     * 双保费或返现时需要验证clsTermExt
     *
     * @param planTrial
     * @return
     */
    private boolean checkClsTermExts(IncomePlanTrial planTrial) {
        boolean checkSubGuar = planTrial.getSubAdjustAmountInfoMap() != null && !planTrial.getSubAdjustAmountInfoMap().isEmpty();
        boolean checkRebate = false;
        Map<String, AdjustAmountInfoBo> adjustAmountInfoMap = planTrial.getAdjustAmountInfoMap();
        if (adjustAmountInfoMap != null && !adjustAmountInfoMap.isEmpty()) {
            checkRebate = adjustAmountInfoMap.entrySet().stream()
                    .anyMatch(entry -> MathUtil.greaterThanZero(entry.getValue().getPreRebateValue()));
        }
        return checkSubGuar || checkRebate;
    }

    private ClsLoan getPreClsLoan(ClsLoan clsLoan) {
        ClsLoan preLoan = new ClsLoan();
        preLoan.fillValueFromBO(clsLoan.toBO());
        return preLoan;
    }

}
