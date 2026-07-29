package cn.sunline.cls.base.service.tfb.txnadj;

import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.context.TxnInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.*;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.manager.LoanSettleMsgManager;
import cn.sunline.cls.base.facility.posting.Posting;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.util.ClsCollectionUtil;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegResp;
import cn.sunline.cls.own.service.api.tfb.proto.TxnAdj;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TxnAdjStatus;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


/**
 * 调账业务处理
 *
 * @author wangtaotao
 */
@Service
public class TxnAdjustBizService {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private SystemStatusService globalManagementService;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private Posting posting;
    @Autowired
    private ParamManager paramService;
    @Autowired
    private LoadService loadService;
    @Autowired
    private TxnManager txnManager;
    @Autowired
    private TxnAdjManager txnAdjManager;
    @Autowired
    private MessageCommonUtil messageCommonUtil;
    @Autowired
    private LoanCutMsgManager loanCutMsgManager;
    @Autowired
    private AccountService accountService;
    @Autowired
    private LoanSettleMsgManager loanSettleMsgManager;
    @Autowired
    private TxnInfoManager txnInfoManager;
    @Autowired
    private LedgerBusinessManager ledgerBusinessManager;

    /**
     * 执行调整业务
     *
     * @param context
     */
    public void process(ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp> context) {
        TFBTxnAdjRegReq req = context.getReqInfo();
        String loanAdjustId = req.getExTxnSeq();
        String logUnionId = UUID.randomUUID().toString();
        String billNo = req.getBillNo();
        logger.info("{},{} 批量调账开始", billNo, loanAdjustId);

        List<TxnAdj> txnAdjList = req.getTxnAdjList();

        // 调用台账处理逻辑，先获取调账前preLoan和preTerm
        List<String> termIds = txnAdjList.stream().map(TxnAdj::getTermId).distinct().collect(Collectors.toList());
        TxnInfo txnInfo = txnInfoManager.buildTxnInfo(billNo, termIds);
        final ClsLoan loan = txnInfo.getLoan();
        final ClsLoan preClsLoan = txnInfo.getPreClsLoan();

        LoanInfo info = context.getLoanInfo();
        info.setLoan(loan);
        info.setProcessDate(globalManagementService.getSystemStatus().getBizDate());
        // 加载借据信息
        loadService.loadContr(info, loan.getLoanAcctNo());
        // 加载期供信息
        loadService.retrieveTermAndTermFee(context, loan.getBillNo());
        final Map<Integer, ClsTerm> termMap = info.getTermMap();
        final Map<String, ClsTerm> clsTermMap = ClsCollectionUtil.toMap(termMap.values(), ClsTerm::getTermId, clsTerm -> clsTerm);
        txnInfo.setClsTermMap(clsTermMap);
        // 加载产品参数
        paramService.loadProdParam(loan.getProductCd(), loan.getProductSubCd(), info);
        KC.threadLocal.setCurrentOrg(KC.threadLocal.getCurrentOrg());
        // 执行调账
        for (TxnAdj txnadj : txnAdjList) {
            final String termId = txnadj.getTermId();
            ClsTerm clsTerm = MapUtil.getOptional(termId, clsTermMap).orElseThrow(() -> new ProcessException("调账申请异常 分期数据不存在 {}" + termId));
            // 初始化调账记录
            ClsTxnAdjReg adj = txnAdjManager.initClsTxnAdjReg(req, billNo, txnadj, clsTerm);
            // 保存交易流水
            ClsTxn txn = txnManager.saveTxn(loan, null, clsTerm, adj.getTxnCode(), adj.getTxnAmt(), info.getProcessDate(), info.getProcessTime());
            txn.setTxnAdjId(adj.getTxnAdjId());
            // 执行调账
            posting.txnPosting(info, txn, clsTerm, null);
            // 更新调整申请状态
            adj.setAdjResult("调账成功");
            adj.setTxnAdjStatus(TxnAdjStatus.S);
            txnAdjManager.updateClsTxnAdjReg(adj);
            // 记录调账审核事件
            loanManager.saveLoanEvent(info.getLoan(), LoanEventConstants.AUDIT, info.getProcessTime(),
                    "第" + clsTerm.getTermNo() + "期[" + adj.getTxnDesc() + "|" + adj.getBnpType() + "]调整[" + adj.getTxnAmt() + "]元");
        }
        // 更新loan
        loanManager.statLoan(context.getLoanInfo());
        // 推送台账
        ledgerBusinessManager.dealAdjustLog(loanAdjustId, logUnionId, txnInfo);
        //调账导致分期结清发送loan.exchange.repaySuccessInfoNew
        clsTermMap.forEach((termId, clsTerm) -> {
            if (clsTerm.getTermStatus() == TermStatus.S) {
                messageCommonUtil.sendRepaySuccessInfoNew(preClsLoan, clsTerm.getTermNo());
            }
        });
        // 发送账户变更调账消息
        loanCutMsgManager.sendLoanChangeAdjust(txnInfo.getLoan(),loanAdjustId,
                Lists.newArrayList(txnInfo.getPreClsTermMap().values()),Lists.newArrayList(txnInfo.getClsTermMap().values()));
        //调账发送loan.exchange.userExceed消息
        String uid = loan.getUid();
        List<ClsLoan> clsLoans = loanInquirer.findLoanByUid(uid);
        loanCutMsgManager.sendCutMsg(uid, Collections.singletonList(loan.getBusinessType()), clsLoans);
        //资产接入消息
        loanCutMsgManager.sendApiAssetMsg(uid, clsLoans);
        // ~ 更新账户预期状态，并发送消息
        accountService.updateAccountOverDueStatusAndSendMessage(uid, Lists.newArrayList(loan.getBusinessType()), clsLoans);
        accountService.updateApiAccountOverDueStatusAndSendMessage(uid, clsLoans);
        // 发送订单结清通知
        if (loan.getLoanStatus().isEnd()) {
            loanSettleMsgManager.sendLoanSettleNotice(loan.getBillNo(), loan, null, null);
        }
    }

}
