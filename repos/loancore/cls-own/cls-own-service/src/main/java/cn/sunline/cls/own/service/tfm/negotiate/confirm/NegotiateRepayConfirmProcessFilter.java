package cn.sunline.cls.own.service.tfm.negotiate.confirm;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.NegotiateManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.context.negotiate.ClsNegotiateRepayContext;
import cn.sunline.cls.base.service.tfb.txnadj.TxnAdjustBizService;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsNegotiateFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermNegotiate;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegResp;
import cn.sunline.cls.own.service.api.tfb.proto.TxnAdj;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentConfirmReq;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentResp;
import cn.sunline.cls.own.service.delegator.AccountingConfigDelegator;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 协商还款数据校验
 *
 * @author wuxiaoxing
 * @date 2023/11/24 10:13
 */
public class NegotiateRepayConfirmProcessFilter extends AbstractProcessFilter<ClsNegotiateRepayContext<NegotiateRepaymentConfirmReq, NegotiateRepaymentResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private NegotiateManager negotiateManager;
    @Autowired
    private LoadService loadService;
    @Autowired
    private TxnAdjustBizService txnAdjustBizService;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private AccountingConfigDelegator accountingConfigDelegator;

    @Override
    public ExecuteStatus process(ClsNegotiateRepayContext<NegotiateRepaymentConfirmReq, NegotiateRepaymentResp> context) {
        NegotiateRepaymentConfirmReq req = (NegotiateRepaymentConfirmReq) context.getReqInfo();
        ClsNegotiateFlow clsNegotiateFlow = context.getClsNegotiateFlow();
        final String billNo = clsNegotiateFlow.getBillNo();
        NegotiateRepaymentResp resp = new NegotiateRepaymentResp();
        try {

            List<ClsTerm> termBeforeAdjust = loadService.findTermBillNo(clsNegotiateFlow.getBillNo());
            JSONArray negotiateSnapshotInfo = new JSONArray();
            //分期计划快照
            for (ClsTerm clsTerm : termBeforeAdjust) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("schdTotalAmt",clsTerm.getSchdTotalAmt());
                jsonObject.put("paidAmt",clsTerm.getPaidAmt());
                jsonObject.put("unpaidAmt",clsTerm.getUnpaidAmt());
                jsonObject.put("termNo",clsTerm.getTermNo());
                jsonObject.put("termId",clsTerm.getTermId());
                negotiateSnapshotInfo.add(jsonObject);
            }
            clsNegotiateFlow.setNegotiateSnapshotInfo(JSON.toJSONString(negotiateSnapshotInfo));

            // 协商还款调账
            if (CollectionUtils.isNotEmpty(req.getNegotiateRepaymentAdjustInfoList())) {
                clsNegotiateFlow.setNegotiateAdjustInfo(JSON.toJSONString(req.getNegotiateRepaymentAdjustInfoList()));
                List<TxnAdj> txnAdjList = req.getNegotiateRepaymentAdjustInfoList().stream().map(adjustInfo -> negotiateManager.convertTxnAdj(adjustInfo, false))
                        .flatMap(Collection::stream).collect(Collectors.toList());
                TFBTxnAdjRegReq tfbTxnAdjRegReq = new TFBTxnAdjRegReq();
                tfbTxnAdjRegReq.setTxnAdjList(txnAdjList);
                tfbTxnAdjRegReq.setExTxnSeq(clsNegotiateFlow.getBizSerial());
                tfbTxnAdjRegReq.setBillNo(clsNegotiateFlow.getBillNo());
                ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp> txnContext = new ClsTxnContext<>();
                txnContext.setReqInfo(req);
                txnContext.setLoanInfo(new LoanInfo());
                ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp> txnAdjContext = new ClsTxnContext<>();
                txnAdjContext.setReqInfo(tfbTxnAdjRegReq);
                txnAdjContext.setLoanInfo(new LoanInfo());
                txnAdjustBizService.process(txnAdjContext);
                // 检查是否调成功
                final BigDecimal totalAdjustAmt = txnAdjList.stream().map(TxnAdj::getTxnAmt).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
                final BigDecimal add = MathUtil.add(new BigDecimal(clsNegotiateFlow.getSchdTotalAmt()), totalAdjustAmt);
                final ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
                if (loan.getSchdTotalAmt().compareTo(add) != 0) {
                    RespCode.E_998.exception("协商还款订单调账金额不正确:" + billNo);
                }
            }

            // 协商还款分期
            List<ClsTermNegotiate> clsTermNegotiates = Lists.newArrayList();
            for (NegotiateRepaymentConfirmReq.NegotiateStagePlan e : req.getNegotiateStagePlanList()) {
                ClsTermNegotiate clsTermNegotiate = new ClsTermNegotiate();
                clsTermNegotiate.setBizSerial(req.getBizSerial());
                clsTermNegotiate.setUid(clsNegotiateFlow.getUid());
                clsTermNegotiate.setBillNo(clsNegotiateFlow.getBillNo());
                clsTermNegotiate.setTermNo(e.getStageNo());
                clsTermNegotiate.setTermStatus(TermStatus.U);
                clsTermNegotiate.setSchdTotalAmt(e.getAmount());
                clsTermNegotiate.setPaidAmt(e.getPaidAmount());
                clsTermNegotiate.setUnpaidAmt(e.getLeftAmount());
                clsTermNegotiate.setPmtDueDate(e.getRepaymentDate());
                clsTermNegotiate.setDelFlag(Indicator.N.name());
                // 读取账务配置设置宽限期
                Date graceDate = e.getRepaymentDate();
                final Integer negotiateGracePeriod = accountingConfigDelegator.getNegotiateGracePeriod();
                if (negotiateGracePeriod != null) {
                    graceDate = KC.date.addDays(graceDate, negotiateGracePeriod);
                }
                clsTermNegotiate.setGraceDate(graceDate);
                clsTermNegotiates.add(clsTermNegotiate);
            }

            clsNegotiateFlow.setNegotiateDate(req.getNegotiateDate());
            List<ClsTerm> termAfterAdjust = loadService.findTermBillNo(clsNegotiateFlow.getBillNo());
            List<ClsTerm> clsTermList = termAfterAdjust.stream()
                    .filter(e -> !e.getTermStatus().isEnd())
                    .collect(Collectors.toList());

            // 协商还款确认
            negotiateManager.negotiateRepayConfirm(clsNegotiateFlow, context.getClsOrder(), clsTermNegotiates, clsTermList);
            resp.setCode(RespCode.S_000.name());
            resp.setMsg(RespCode.S_000.getDesc());
        } catch (Exception e) {
            logger.warn("NegotiateRepayConfirmProcessFilter occur Exception", e);
            throw e;
        }
        context.setRespInfo(resp);
        return ExecuteStatus.STOP;
    }

}
