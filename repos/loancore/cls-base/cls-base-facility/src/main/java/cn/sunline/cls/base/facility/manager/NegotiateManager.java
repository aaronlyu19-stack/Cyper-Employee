package cn.sunline.cls.base.facility.manager;

import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;
import cn.sunline.cls.base.facility.message.dto.LoanNegotiateMsg;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.facility.trial.IncomeNegotiatePlanRevokeTrial;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.infrastructure.server.repos.RClsNegotiateFlow;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.server.repos.RClsTermNegotiate;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfb.proto.TxnAdj;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentConfirmReq.NegotiateRepaymentAdjustInfo;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeNegotiatePlanTrial;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 协商还款相关管理
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/11/21
 */
@Service
public class NegotiateManager {

    private Logger log = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private NegotiateInquirer negotiateInquirer;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private RClsTermNegotiate rClsTermNegotiate;
    @Autowired
    private RClsNegotiateFlow rClsNegotiateFlow;
    @Autowired
    private MessageCommonUtil messageCommonUtil;
    @Autowired
    private RClsOrder rClsOrder;
    @Autowired
    private TermManager termManager;
    @Autowired
    private SystemStatusService statusService;

    /**
     * 协商还款变更通知
     *
     * @param clsNegotiateFlow 协商还款记录
     */
    public void handleNegotiateNotice(ClsNegotiateFlow clsNegotiateFlow) {
        KC.threadLocal.setCurrentOrg(KC.threadLocal.getCurrentOrg());
        LoanNegotiateMsg loanNegotiateMsg = new LoanNegotiateMsg();
        loanNegotiateMsg.setUid(clsNegotiateFlow.getUid());
        loanNegotiateMsg.setBizSerial(clsNegotiateFlow.getBizSerial());
        loanNegotiateMsg.setOrderNo(clsNegotiateFlow.getBillNo());
        loanNegotiateMsg.setStatus(clsNegotiateFlow.getNegotiateStatus().toString());
        loanNegotiateMsg.setDesc(clsNegotiateFlow.getDesc());
        if (NegotiateStatus.S.equals(clsNegotiateFlow.getNegotiateStatus())) {
            loanNegotiateMsg.setNegotiateDate(KC.date.format(clsNegotiateFlow.getNegotiateDate(), KC.datetimePattern.DATETIME24_LINE));
            loanNegotiateMsg.setNegotiateAmount(clsNegotiateFlow.getNegotiateAmount());
            loanNegotiateMsg.setNegotiateStage(clsNegotiateFlow.getNegotiateStage());
        }
        if (NegotiateStatus.R.equals(clsNegotiateFlow.getNegotiateStatus())) {
            loanNegotiateMsg.setInvalidDate(KC.date.format(clsNegotiateFlow.getNegotiateInvalidDate(), KC.datetimePattern.DATETIME24_LINE));
        }
        messageCommonUtil.generateMessageRec(clsNegotiateFlow.getUid(), JSONObject.toJSONString(loanNegotiateMsg), MessageExcnangeConstant.LOAN_EXCHANGE_NEGOTIATE, null);
    }

    /**
     * 执行协商还款撤销
     * 1. 更新协商还款记录状态为R(撤销)
     * 2. 逻辑删除协商还款分期计划
     *
     * @param clsNegotiateFlow  协商还款记录
     * @param clsTermNegotiates 协商还款分期计划
     */
    public void handleRevoke(ClsNegotiateFlow clsNegotiateFlow, List<ClsTermNegotiate> clsTermNegotiates) {
        // 更新协商还款记录状态为R(撤销)
        clsNegotiateFlow.setNegotiateStatus(NegotiateStatus.R);
        clsNegotiateFlow.setNegotiateInvalidDate(new Date());
        rClsNegotiateFlow.save(clsNegotiateFlow);
        // 逻辑删除协商还款流水
        clsTermNegotiates.forEach(clsTermNegotiate -> clsTermNegotiate.setDelFlag(Indicator.Y.name()));
        rClsTermNegotiate.saveAll(clsTermNegotiates);
    }

    /**
     * 执行协商还款分期计划还款冲销
     * 1. 应还金额和未还金额取值试算返回结果
     * 2. 已还金额等于当前已还金额 + 试算还款金额(还款为正)
     * 3. 入账完成之后进行平衡性校验
     *
     * @param billNo
     * @param negotiatePlanTrials
     */
    public void handleRepay(String billNo, List<IncomeNegotiatePlanTrial> negotiatePlanTrials) {
        if (CollectionUtils.isNotEmpty(negotiatePlanTrials)) {
            final List<ClsTermNegotiate> clsTermNegotiates = negotiateInquirer.queryLoanClsTermNegotiates(billNo, Indicator.N.name());
            // 如果订单下同一期存在多条成功的协商还款分期,应该报错
            final Map<Integer, ClsTermNegotiate> clsTermNegotiateMap = clsTermNegotiates.stream().collect(Collectors.toMap(ClsTermNegotiate::getTermNo, clsTermNegotiate -> clsTermNegotiate));
            List<ClsTermNegotiate> clsTermNegotiatesModify = Lists.newArrayList();
            negotiatePlanTrials.stream()
                    .filter(incomeNegotiatePlanTrial -> incomeNegotiatePlanTrial.getRepayAmount() != null)
                    .forEach(incomeNegotiatePlanTrial -> {
                        final Integer termNo = incomeNegotiatePlanTrial.getTermNo();
                        final ClsTermNegotiate clsTermNegotiate = clsTermNegotiateMap.get(termNo);
                        if (clsTermNegotiate == null) {
                            RespCode.E_998.exception("协商还款订单分期计划不存在:" + billNo + "_" + termNo);
                        }
                        final String preTermStatus = clsTermNegotiate.getTermStatus().toString();
                        clsTermNegotiate.setSchdTotalAmt(MathUtil.intValue(incomeNegotiatePlanTrial.getAmount()));
                        clsTermNegotiate.setUnpaidAmt(MathUtil.intValue(incomeNegotiatePlanTrial.getLeftAmount()));
                        clsTermNegotiate.setPaidAmt(MathUtil.add(clsTermNegotiate.getPaidAmt(), MathUtil.intValue(incomeNegotiatePlanTrial.getRepayAmount())));
                        clsTermNegotiate.setTermStatus(this.fetchNegotiateTermStatus(clsTermNegotiate));
                        if (!TermStatus.S.toString().equals(preTermStatus) && TermStatus.S.equals(clsTermNegotiate.getTermStatus())) {
                            clsTermNegotiate.setPaidOutTime(statusService.getSystemStatus().getBizDateTime());
                        }
                        this.checkNegotiatePlanAmt(billNo, clsTermNegotiate);
                        clsTermNegotiatesModify.add(clsTermNegotiate);
                    });
            this.checkNegotiateLoanAmt(billNo, clsTermNegotiates);
            rClsTermNegotiate.saveAll(clsTermNegotiatesModify);
        }
    }

    /**
     * 执行协商还款分期计划还款冲销
     * 1. 应还金额和未还金额取值试算返回结果
     * 2. 已还金额等于当前已还金额 + 试算还款金额(撤销为负)
     * 3. 入账完成之后进行平衡性校验
     *
     * @param billNo
     * @param negotiatePlanRevokeTrials
     */
    public void handleRepayRevoke(String billNo, List<IncomeNegotiatePlanRevokeTrial> negotiatePlanRevokeTrials) {
        if (CollectionUtils.isNotEmpty(negotiatePlanRevokeTrials)) {
            final List<ClsTermNegotiate> clsTermNegotiates = negotiateInquirer.queryLoanClsTermNegotiates(billNo, Indicator.N.name());
            // 如果订单下同一期存在多条成功的协商还款分期,应该报错
            final Map<Integer, ClsTermNegotiate> clsTermNegotiateMap = clsTermNegotiates.stream().collect(Collectors.toMap(ClsTermNegotiate::getTermNo, clsTermNegotiate -> clsTermNegotiate));
            List<ClsTermNegotiate> clsTermNegotiatesModify = Lists.newArrayList();
            negotiatePlanRevokeTrials.stream()
                    .filter(incomeNegotiatePlanRevokeTrial -> incomeNegotiatePlanRevokeTrial.getRepayAmount() != null)
                    .forEach(incomeNegotiatePlanRevokeTrial -> {
                        final Integer termNo = incomeNegotiatePlanRevokeTrial.getTermNo();
                        final ClsTermNegotiate clsTermNegotiate = clsTermNegotiateMap.get(termNo);
                        if (clsTermNegotiate == null) {
                            RespCode.E_998.exception("协商还款订单分期计划不存在:" + billNo + "_" + termNo);
                        }
                        clsTermNegotiate.setSchdTotalAmt(MathUtil.intValue(incomeNegotiatePlanRevokeTrial.getAmount()));
                        clsTermNegotiate.setUnpaidAmt(MathUtil.intValue(incomeNegotiatePlanRevokeTrial.getLeftAmount()));
                        clsTermNegotiate.setPaidAmt(MathUtil.subtract(clsTermNegotiate.getPaidAmt(), MathUtil.intValue(incomeNegotiatePlanRevokeTrial.getRepayAmount())));
                        clsTermNegotiate.setTermStatus(this.fetchNegotiateTermStatus(clsTermNegotiate));
                        if (!TermStatus.S.equals(clsTermNegotiate.getTermStatus())) {
                            clsTermNegotiate.setPaidOutTime(null);
                        }
                        this.checkNegotiatePlanAmt(billNo, clsTermNegotiate);
                        clsTermNegotiatesModify.add(clsTermNegotiate);
                    });
            this.checkNegotiateLoanAmt(billNo, clsTermNegotiates);
            rClsTermNegotiate.saveAll(clsTermNegotiatesModify);
        }
    }

    /**
     * 订单金额自平衡校验
     *
     * @param billNo            订单号
     * @param clsTermNegotiates 协商还款分期计划
     */
    public void checkNegotiateLoanAmt(String billNo, List<ClsTermNegotiate> clsTermNegotiates) {
        ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
        final int sumUnpaidAmt = clsTermNegotiates.stream().mapToInt(ClsTermNegotiate::getUnpaidAmt).sum();
        if (MathUtil.intValue(loan.getUnpaidAmt()).compareTo(sumUnpaidAmt) != 0) {
            RespCode.E_998.exception("协商还款订单待还金额不平衡:" + billNo);
        }
    }

    /**
     * 分期计划金额自平衡校验
     *
     * @param billNo           订单号
     * @param clsTermNegotiate 协商还款分期计划
     */
    public void checkNegotiatePlanAmt(String billNo, ClsTermNegotiate clsTermNegotiate) {
        if (clsTermNegotiate.getSchdTotalAmt().compareTo(MathUtil.add(clsTermNegotiate.getUnpaidAmt(), clsTermNegotiate.getPaidAmt())) != 0) {
            RespCode.E_998.exception("协商还款订单分期计划金额不平衡:" + billNo + "_" + clsTermNegotiate.getTermNo());
        }
    }

    /**
     * 协商还款申请
     *
     * @param order            锁单记录
     * @param clsNegotiateFlow 协商还款业务数据
     */
    public void negotiateRepayApply(ClsOrder order, ClsNegotiateFlow clsNegotiateFlow) {
        // 保存锁单记录
        rClsOrder.save(order);
        // 保存协商还款业务数据
        rClsNegotiateFlow.save(clsNegotiateFlow);
    }


    /**
     * 协商还款确认
     *
     * @param clsNegotiateFlow
     * @param order
     * @param clsTermNegotiates
     */
    public void negotiateRepayConfirm(ClsNegotiateFlow clsNegotiateFlow, ClsOrder order, List<ClsTermNegotiate> clsTermNegotiates, List<ClsTerm> clsTermList) {
        //订单金额自平衡校验
        this.checkNegotiateLoanAmt(clsNegotiateFlow.getBillNo(), clsTermNegotiates);
        // 保存协商分期
        rClsTermNegotiate.saveAll(clsTermNegotiates);
        // 停息停费
        final List<Long> termIds = clsTermList.stream().map(ClsTerm::getId).distinct().collect(Collectors.toList());
        termManager.updateTermDealType(termIds, TermDealType.S);
        // 更新协商还款业务数据
        clsNegotiateFlow.setNegotiateStatus(NegotiateStatus.S);
        rClsNegotiateFlow.save(clsNegotiateFlow);
        // 更新锁单状态
        order.setOrderStatus(OrderStatus.S);
        order.setPostingFlag(PostingFlag.F00);
        rClsOrder.save(order);
        // 发送通知
        this.handleNegotiateNotice(clsNegotiateFlow);
    }

    /**
     * 协商还款取消
     *
     * @param clsNegotiateFlow
     * @param order
     */
    public void negotiateRepayCancel(ClsNegotiateFlow clsNegotiateFlow, ClsOrder order) {
        // 更新协商还款业务数据
        clsNegotiateFlow.setNegotiateStatus(NegotiateStatus.C);
        rClsNegotiateFlow.save(clsNegotiateFlow);
        // 更新锁单状态
        order.setOrderStatus(OrderStatus.C);
        order.setPostingFlag(PostingFlag.F00);
        rClsOrder.save(order);
        // 发送通知
        this.handleNegotiateNotice(clsNegotiateFlow);
    }


    /**
     * 借调，金额传正值；（调增）
     * 贷调，金额传负值；（调减）
     * G205|本金借调
     * G206|本金贷调
     * G207|利息借调
     * G208|利息贷调
     * G227|罚息借调
     * G228|罚息贷调
     * G547|担保费借调
     * G548|担保费贷调
     * G557|担保费-切点内子成分借调
     * G558|担保费-切点内子成分贷调
     * G559|担保费-切点外子成分借调
     * G560|担保费-切点外子成分贷调
     *
     * @param negotiateAdjustInfo
     * @return
     */
    public List<TxnAdj> convertTxnAdj(NegotiateRepaymentAdjustInfo negotiateAdjustInfo, boolean isRevoke) {
        List<TxnAdj> txnAdjList = Lists.newArrayList();
        final String stagePlanNo = negotiateAdjustInfo.getStagePlanNo();
        // 本金调增
        if (negotiateAdjustInfo.getPrincipalAdjust() != null && negotiateAdjustInfo.getPrincipalAdjust() != 0) {
            String bnyType = BnpTypeEnum.PRINCIPAL.getBnpType();
            BigDecimal txnAmt = new BigDecimal(negotiateAdjustInfo.getPrincipalAdjust());
            if (isRevoke) {
                txnAmt = txnAmt.negate();
            }
            String txnCode;
            if (txnAmt.compareTo(BigDecimal.ZERO) > 0) {
                txnCode = TxnCode.G205.name();
            } else {
                txnCode = TxnCode.G206.name();
            }
            txnAdjList.add(this.buildTxnAdj(stagePlanNo, bnyType, txnCode, txnAmt, isRevoke));
        }
        // 利息调增
        if (negotiateAdjustInfo.getInterestAdjust() != null && negotiateAdjustInfo.getInterestAdjust() != 0) {
            String bnyType = BnpTypeEnum.INTEREST.getBnpType();
            BigDecimal txnAmt = new BigDecimal(negotiateAdjustInfo.getInterestAdjust());
            if (isRevoke) {
                txnAmt = txnAmt.negate();
            }
            String txnCode;
            if (txnAmt.compareTo(BigDecimal.ZERO) > 0) {
                txnCode = TxnCode.G207.name();
            } else {
                txnCode = TxnCode.G208.name();
            }
            txnAdjList.add(this.buildTxnAdj(stagePlanNo, bnyType, txnCode, txnAmt, isRevoke));
        }
        // 罚息调增
        if (negotiateAdjustInfo.getPenAdjust() != null && negotiateAdjustInfo.getPenAdjust() != 0) {
            String bnyType = BnpTypeEnum.PENALTY.getBnpType();
            BigDecimal txnAmt = new BigDecimal(negotiateAdjustInfo.getPenAdjust());
            if (isRevoke) {
                txnAmt = txnAmt.negate();
            }
            String txnCode;
            if (txnAmt.compareTo(BigDecimal.ZERO) > 0) {
                txnCode = TxnCode.G227.name();
            } else {
                txnCode = TxnCode.G228.name();
            }
            txnAdjList.add(this.buildTxnAdj(stagePlanNo, bnyType, txnCode, txnAmt, isRevoke));
        }
        // 担保费调增
        if (negotiateAdjustInfo.getGuaranteeAdjust() != null && negotiateAdjustInfo.getGuaranteeAdjust() != 0) {
            String bnyType = BnpTypeEnum.GUARANTEE_FEE.getBnpType();
            BigDecimal txnAmt = new BigDecimal(negotiateAdjustInfo.getGuaranteeAdjust());
            if (isRevoke) {
                txnAmt = txnAmt.negate();
            }
            String txnCode;
            if (txnAmt.compareTo(BigDecimal.ZERO) > 0) {
                txnCode = TxnCode.G547.name();
            } else {
                txnCode = TxnCode.G548.name();
            }
            txnAdjList.add(this.buildTxnAdj(stagePlanNo, bnyType, txnCode, txnAmt, isRevoke));
            // 担保费1调增
            if (negotiateAdjustInfo.getGuaranteeInAdjust() != null && negotiateAdjustInfo.getGuaranteeInAdjust() != 0) {
                BigDecimal txnAmt1 = new BigDecimal(negotiateAdjustInfo.getGuaranteeInAdjust());
                if (isRevoke) {
                    txnAmt1 = txnAmt1.negate();
                }
                String txnCode1;
                if (txnAmt.compareTo(BigDecimal.ZERO) > 0) {
                    txnCode1 = TxnCode.G557.name();
                } else {
                    txnCode1 = TxnCode.G558.name();
                }
                txnAdjList.add(this.buildTxnAdj(stagePlanNo, bnyType, txnCode1, txnAmt1, isRevoke));
            }
            // 担保费2调增
            if (negotiateAdjustInfo.getGuaranteeOutAdjust() != null && negotiateAdjustInfo.getGuaranteeOutAdjust() != 0) {
                BigDecimal txnAmt2 = new BigDecimal(negotiateAdjustInfo.getGuaranteeOutAdjust());
                if (isRevoke) {
                    txnAmt2 = txnAmt2.negate();
                }
                String txnCode2;
                if (txnAmt.compareTo(BigDecimal.ZERO) > 0) {
                    txnCode2 = TxnCode.G559.name();
                } else {
                    txnCode2 = TxnCode.G560.name();
                }
                txnAdjList.add(this.buildTxnAdj(stagePlanNo, bnyType, txnCode2, txnAmt2, isRevoke));
            }
        }
        return txnAdjList;
    }

    /**
     * 构建调账对象
     *
     * @param stagePlanNo 分期号
     * @param bnyType     成分类型
     * @param txnCode     交易码
     * @param txnAmt      交易金额
     * @return
     */
    private TxnAdj buildTxnAdj(String stagePlanNo, String bnyType, String txnCode, BigDecimal txnAmt, boolean isRevoke) {
        if (StringUtils.isAnyBlank(bnyType, txnCode) || txnAmt == null) {
            RespCode.E_998.exception("协商还款调账异常:" + stagePlanNo);
        }
        TxnAdj txnAdj = new TxnAdj();
        txnAdj.setTxnAmt(txnAmt);
        txnAdj.setBnpType(bnyType);
        txnAdj.setTxnCode(txnCode);
        txnAdj.setTermId(stagePlanNo);
        txnAdj.setAuditResult(AuditResult.S);
        txnAdj.setAuditMemo("协商还款自动调账");
        if (isRevoke) {
            txnAdj.setAuditMemo("协商还款逾期撤销自动调账");
        }
        return txnAdj;
    }

    /**
     * 1. 无未还金额为结清
     * 2. 有未还金额且当前日期在应还款日之前为未到期还款
     * 3. 否则为未到期(放款中),协商还款分期无逾期状态,逾期会被撤销,宽限期内也不用逾期结转
     *
     * @param clsTermNegotiate
     * @return
     */
    private TermStatus fetchNegotiateTermStatus(ClsTermNegotiate clsTermNegotiate) {
        final Integer unpaidAmt = clsTermNegotiate.getUnpaidAmt();
        if (unpaidAmt == 0) {
            return TermStatus.S;
        }
        if (statusService.getSystemStatus().getBizDate().before(clsTermNegotiate.getPmtDueDate()) && clsTermNegotiate.getPaidAmt() > 0) {
            return TermStatus.X;
        }
        return TermStatus.U;
    }

}

