package cn.sunline.cls.own.batch.negotiate;

import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import cn.hutool.json.JSONUtil;
import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.context.NegotiateInfo;
import cn.sunline.cls.base.facility.loan.interest.IntRecoverManager;
import cn.sunline.cls.base.facility.manager.NegotiateManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.tfb.txnadj.TxnAdjustBizService;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.datamigrate.bo.LoanNegotiateRevokeExternalData;
import cn.sunline.cls.own.batch.utils.SchedulerUtils;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegResp;
import cn.sunline.cls.own.service.api.tfb.proto.TxnAdj;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentConfirmReq;
import cn.sunline.cls.param.enums.NegotiateStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import com.querydsl.jpa.impl.JPAQuery;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 协商还款撤销相关服务
 *
 * @author wangtaotao
 */
@Service
public class NegotiateRevokeService {
    private Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private NegotiateInquirer negotiateInquirer;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private NegotiateManager negotiateManager;
    @Autowired
    private TxnAdjustBizService txnAdjustBizService;
    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private IntRecoverManager intRecoverManager;
    @Autowired
    private SystemStatusService globalManagementService;

    /**
     * 通过job处理协商还款逾期撤销
     *
     * @param externalData
     */
    public void processNegotiateRevoke(LoanNegotiateRevokeExternalData externalData) throws InterruptedException {
        Integer nThread = externalData.getnThread();
        SchedulerExt scheduler = getSchedulerExt(nThread);
        try {
            KC.threadLocal.setCurrentOrg(Constants.ORG);
            // 获取待处理数据
            List<NegotiateInfo> negotiateInfos = this.queryNeedHandleData(externalData);
            if (CollectionUtils.isEmpty(negotiateInfos)) {
                log.info("not find need NegotiateRevoke data");
            }
            // 执行协商还款逾期撤销
            for (NegotiateInfo negotiateInfo : negotiateInfos) {
                SchedulerUtils.scheduler(scheduler, negotiateInfo, this::handleRevoke);
            }
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
    }

    /**
     * 执行协商还款撤销
     * 1. 更新协商还款记录状态为R(撤销)
     * 2. 逻辑删除协商还款分期计划
     * 3. 执行调账撤销
     * 4. 更新原始分期出息出费标识
     *
     * @param negotiateInfo 协商还款记录
     */
    public void handleRevoke(NegotiateInfo negotiateInfo) {
        baseTxService.accept(negotiateInfo, (NegotiateInfo info) -> {
            KC.threadLocal.setCurrentOrg(Constants.ORG);
            KC.threadLocal.setUserId(Constants.USER_ID);
            // 更新协商还款状态
            final ClsNegotiateFlow loanNegotiateFlow = info.getLoanNegotiateFlow();
            final String billNo = loanNegotiateFlow.getBillNo();
            final List<ClsTermNegotiate> termNegotiateList = info.getTermNegotiateList();
            negotiateManager.handleRevoke(loanNegotiateFlow, termNegotiateList);
            final ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
            final BigDecimal schdTotalAmt = loan.getSchdTotalAmt();
            // 执行调账撤销
            final List<ClsTerm> termList = loanInquirer.findTermByBillNo(billNo);
            final String negotiateAdjustInfoStr = loanNegotiateFlow.getNegotiateAdjustInfo();
            if (StringUtils.isNotBlank(negotiateAdjustInfoStr) && JSONUtil.isJsonArray(negotiateAdjustInfoStr)) {
                final List<NegotiateRepaymentConfirmReq.NegotiateRepaymentAdjustInfo> negotiateAdjustInfos = JSONUtil.parseArray(negotiateAdjustInfoStr).toList(NegotiateRepaymentConfirmReq.NegotiateRepaymentAdjustInfo.class);
                // 已结清的原始分期不再调账
                final List<String> settleTermIds = termList.stream().filter(term -> term.getTermStatus().isEnd()).map(ClsTerm::getTermId).distinct().collect(Collectors.toList());
                final List<TxnAdj> txnAdjList = negotiateAdjustInfos.stream().filter(negotiateAdjustInfo -> !settleTermIds.contains(negotiateAdjustInfo.getStagePlanNo()))
                        .map(adjustInfo -> negotiateManager.convertTxnAdj(adjustInfo, true)).flatMap(Collection::stream).collect(Collectors.toList());
                final BigDecimal totalAdjustAmt = txnAdjList.stream().map(TxnAdj::getTxnAmt).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
                if (totalAdjustAmt.compareTo(BigDecimal.ZERO) > 0) {
                    TFBTxnAdjRegReq req = new TFBTxnAdjRegReq();
                    req.setTxnAdjList(txnAdjList);
                    req.setExTxnSeq(loanNegotiateFlow.getBizSerial() + "_NR_REVOKE");
                    req.setBillNo(billNo);
                    ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp> txnContext = new ClsTxnContext<>();
                    txnContext.setReqInfo(req);
                    txnContext.setLoanInfo(new LoanInfo());
                    txnAdjustBizService.process(txnContext);
                    // 检查是否调成功
                    final BigDecimal add = MathUtil.add(schdTotalAmt, totalAdjustAmt);
                    final ClsLoan postLoan = loanInquirer.findLoanByBillNo(billNo);
                    if (postLoan.getSchdTotalAmt().compareTo(add) != 0) {
                        RespCode.E_998.exception("协商还款订单调账金额不正确:" + billNo);
                    }
                }
            }
            // 更新原始分期出息出费标识
            termList.forEach(term -> term.setTermDealType(null));
            // 补罚息
            termNegotiateList.stream()
                    .filter(term -> !term.getTermStatus().isEnd() && term.getPmtDueDate() != null)
                    .min(Comparator.comparing(ClsTermNegotiate::getPmtDueDate))
                    .map(ClsTermNegotiate::getPmtDueDate)
                    .ifPresent(lastIntCalculationDate -> intRecoverManager.recoverPen(loan, termList, lastIntCalculationDate));
            // 发送通知
            negotiateManager.handleNegotiateNotice(loanNegotiateFlow);
        });
    }

    /**
     * 加载待处理数据
     *
     * @param externalData
     * @return
     */
    public List<NegotiateInfo> queryNeedHandleData(LoanNegotiateRevokeExternalData externalData) {
        final JPAQuery<String> stringJPAQuery = negotiateInquirer.queryOverdueClsTermNegotiate(globalManagementService.getSystemStatus().getBizDate(), externalData.getLimit(),
                externalData.getShardingTotal(), externalData.getShardingItem());
        final List<String> keys = stringJPAQuery.fetch();
        if (CollectionUtils.isNotEmpty(keys)) {
            return keys.stream().map(this::loadItemByKey).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    /**
     * 加载协商还款撤销上下对象
     *
     * @param keys 订单号
     * @return
     */
    public List<NegotiateInfo> loadItemByKeys(List<String> keys) {
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        if (CollectionUtils.isNotEmpty(keys)) {
            return keys.stream().map(this::loadItemByKey).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    /**
     * 加载协商还款撤销上下对象
     *
     * @param key 订单号
     * @return
     */
    public NegotiateInfo loadItemByKey(String key) {
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        NegotiateInfo info = new NegotiateInfo();
        info.setProcessDate(globalManagementService.getSystemStatus().getBatchDate());
        info.setBizDate(globalManagementService.getSystemStatus().getBizDate());
        // 协商还款成功记录
        final ClsNegotiateFlow negotiateFlow = negotiateInquirer.queryClsNegotiateFlow(key, NegotiateStatus.S);
        info.setLoanNegotiateFlow(negotiateFlow);
        // 协商还款分期计划
        final List<ClsTermNegotiate> termNegotiateList = negotiateInquirer.queryClsTermNegotiates(negotiateFlow.getBizSerial(), Indicator.N.name());
        info.setTermNegotiateList(termNegotiateList);
        return info;
    }

    /**
     * 构建异步调度对象
     *
     * @param nThread
     * @return
     */
    private SchedulerExt getSchedulerExt(Integer nThread) {
        SchedulerExt scheduler = null;
        if (nThread > 1) {
            scheduler = new SchedulerExt(nThread, 500);
        }
        return scheduler;
    }
}
