package cn.sunline.cls.own.batch.dataRecon.synchbinlog;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.batch.common.DataReconTypeEnum;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.message.CutMessageItem;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.posting.Posting;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsRepayPlanRecon;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.server.repos.RClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.dataRecon.common.PReconLoan;
import cn.sunline.cls.own.batch.dataRecon.common.ReconLoanInfoItem;
import cn.sunline.cls.own.service.api.tfb.proto.TxnAdj;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.sunline.cls.param.constants.BucketConstants.normalBnps;

/**
 * 正常还款计划更新loan表
 *
 *
 */
public class PSynchBinLogLoan extends PReconLoan {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private RClsLoan rClsLoan;
    @Autowired
    private RClsTerm rClsTerm;
    @Autowired
    private RClsRepayPlanRecon rClsRepayPlanRecon;
    @Autowired
    private LedgerCommonUtil standingBookCom;
    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private MessageCommonUtil messageCommonUtil;
    @Autowired
    private BatchStatusFacility batchStatusFacility;

    @Autowired
    private RClsTxnAdjReg rClsTxnAdjReg;

    @Autowired
    private ParamManager paramService;
    @Autowired
    private LoadService loadService;

    @Autowired
    private TermManager termManager;

    @Autowired
    private TxnManager txnManager;

    @Autowired
    private Posting posting;

    @Autowired
    private LoanManager loanManager;

    @Autowired
    private LoanInquirer loanInquirer;

    @Autowired
    private LoanCutMsgManager loanCutMsgManager;

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private AccountService accountService;

    @Override
    public ClsLoan process(LineItem<ReconLoanInfoItem> item) throws Exception {


        ReconLoanInfoItem reconLoanInfoItem = item.getLineObject();
        if(reconLoanInfoItem == null){
            return null;
        }
        String uid = reconLoanInfoItem.getClsLoan().getUid();
        if(binlogNewFlowSwitch(uid)){
            return processNew(item);
        }

        try {
            String loanAdjustId= UUID.randomUUID().toString();
            List<Integer> termNos = Lists.newArrayList();
            boolean ledgerFlag=false;
            Date batchDate = batchStatusFacility.getSystemStatus().getBatchDate();
            List<ClsTerm> termList = reconLoanInfoItem.getClsTermList();
            Map<Integer, ClsTerm> preTermMap=reconLoanInfoItem.getPreTermMap();
            ClsLoan clsLoan = reconLoanInfoItem.getClsLoan();
            Map<Integer, ClsTerm> termMap=reconLoanInfoItem.getTermMap();
            List<ClsRepayPlanRecon> clsRepayPlanReconList =reconLoanInfoItem.getClsRepayPlanReconList();
            if(CollectionUtils.isEmpty(clsRepayPlanReconList)){
                return null;
            }
            clsRepayPlanReconList.sort(Comparator.comparing(ClsRepayPlanRecon::getId));
            logger.info("---------款计划执行---------批量日期为:{},借据号为:{}", batchDate,clsLoan.getBillNo());
            HashSet<String> set = new HashSet<String>();
            //更新clsterm
            for(ClsRepayPlanRecon repayPlan:clsRepayPlanReconList){
                ClsTerm clsTerm = termMap.get(repayPlan.getStage());
                repayPlan.setOptFlag(DataReconTypeEnum.S.name());
                if("PAY_OFF".equals(repayPlan.getTermStatus())) {
                    if(!clsTerm.getTermStatus().isEnd()){
                        repayPlan.setOptFlag(DataReconTypeEnum.F.name());
                        repayPlan.setOptMsg("资方分期结清,数禾未结清");
                        continue;
                    }
                    repayPlan.setOptFlag(DataReconTypeEnum.S.name());
                    continue;
                }
                if(clsTerm.getTermStatus().equals(TermStatus.A)||clsTerm.getTermStatus().equals(TermStatus.S)){
                    repayPlan.setOptFlag(DataReconTypeEnum.E.name());
                    repayPlan.setOptMsg("资方分期未结清,数禾结清");
                    continue;
                }
                if("Y".equals(clsTerm.getPayFlag())){
                    repayPlan.setOptFlag(DataReconTypeEnum.E.name());
                    repayPlan.setOptMsg("数禾分期支付中");
                    continue;
                }
                // 系统和已还金额不一致,则把不处理,RetryFlag置为空，第二天删除
                if (!comparePaidAmt(repayPlan, clsTerm, true)) {
                    continue;
                }

                clsTerm=this.updateTerm(repayPlan, clsTerm);
                rClsTerm.save(clsTerm);
                //先判断是否调账
                if(preTermMap.get(repayPlan.getStage()).getSchdTotalPrin().compareTo(clsTerm.getSchdTotalPrin())!=0
                        ||(preTermMap.get(repayPlan.getStage()).getSchdTotalPen().compareTo(clsTerm.getSchdTotalPen())!=0)
                        || (preTermMap.get(repayPlan.getStage()).getSchdTotalInt().compareTo(clsTerm.getSchdTotalInt())!=0)
                        ||(preTermMap.get(repayPlan.getStage()).getSchdTotalPreFee().compareTo(clsTerm.getSchdTotalPreFee())!=0)){
                    ledgerFlag=true;
                    //调账事件
                    standingBookCom.generateTermLog(preTermMap.get(repayPlan.getStage()), clsTerm, AdjustType.ADJUST, loanAdjustId,null,loanAdjustId);
                    termNos.add(clsTerm.getTermNo());

                    //发送loan.exchange.stagePlanCutDay消息  只有出息出费才发送
                    CutMessageItem messageItem = new CutMessageItem();
                    messageItem.setBank(clsLoan.getBank());
                    messageItem.setStageOrderNo(clsLoan.getBillNo());
                    messageItem.setUid(clsLoan.getUid());
                    messageItem.setStagePlanNo(clsTerm.getTermId());
                    messageCommonUtil.generateMessageRec(clsLoan.getUid(), JSONObject.toJSONString(messageItem), MessageExcnangeConstant.LOAN_EXCHANGE_STAGEPLANCUTDAY, null);
                }
                //发送dataanalysis.exchange.planExceed消息  宽限日内也发送
                sendDataAnalysisPlanExceedMsg(clsLoan, clsTerm);

                ClsTerm preTerm = new ClsTerm();
                preTerm.fillValueFromBO(clsTerm.toBO());
                preTermMap.put(repayPlan.getStage(), preTerm);
            }
            rClsRepayPlanRecon.saveAll(clsRepayPlanReconList);
            //更新loan
            List<TermStatus> statusList = new ArrayList<TermStatus>();
            for (ClsTerm clsTerm : termList) {
                statusList.add(clsTerm.getTermStatus());
            }
            List<TermStatus> termStatus = statusList.stream().distinct().collect(Collectors.toList());
            if (termStatus.contains(TermStatus.O)) {
                clsLoan.setLoanStatus(LoanStatus.O);
            } else if (termStatus.size()==1 && termStatus.contains(TermStatus.S)) {
                clsLoan.setLoanStatus(LoanStatus.S);
            } else {
                clsLoan.setLoanStatus(LoanStatus.N);
            }
            clsLoan=this.updateLoan(termList, clsLoan);

            if(ledgerFlag){
                // 20201105 修改出息出费事件为调账事件
                standingBookCom.generateLoanLog(reconLoanInfoItem.getPreClsLoan(), clsLoan,
                        null, AdjustType.ADJUST, loanAdjustId,null,loanAdjustId,null,termNos);
                // 联合贷拆分子借据
                jointLoanService.generateJointLoanSubLoan(loanAdjustId, clsLoan);
            }

            rClsLoan.save(clsLoan);

        } catch (Exception e) {
            logger.error("正常还款计划对账异常",e);
           // throw e;
        }
        return null;
    }

    public ClsLoan processNew(LineItem<ReconLoanInfoItem> item){
        try {

            KC.threadLocal.setUserId(Constants.USER_ID);
            KC.threadLocal.setCurrentOrg(Constants.ORG);
            ReconLoanInfoItem reconLoanInfoItem = item.getLineObject();
            if(reconLoanInfoItem == null){
                return null;
            }
            List<ClsRepayPlanRecon> clsRepayPlanReconList = reconLoanInfoItem.getClsRepayPlanReconList();
            if(CollectionUtils.isEmpty(clsRepayPlanReconList)){
                return null;
            }
            clsRepayPlanReconList.sort(Comparator.comparing(ClsRepayPlanRecon::getId));
//            ClsLoan preClsLoan = reconLoanInfoItem.getClsLoan();
//            Map<Integer, ClsTerm> preTermMap=reconLoanInfoItem.getPreTermMap();

            for (ClsRepayPlanRecon repayPlan : clsRepayPlanReconList){
                LoanInfo info = new LoanInfo();

                String loanAdjustId= UUID.randomUUID().toString();
                List<Integer> termNos = Lists.newArrayList();

                ClsLoan preLoan = loanInquirer.findLoanByBillNo(repayPlan.getOrderId());
                ClsLoan loan = new ClsLoan();
                loan.fillValueFromBO(preLoan.toBO());
                info.setLoan(loan);

                ClsTerm clsTerm = loanInquirer.findCurrTermByBillNo(repayPlan.getOrderId(), repayPlan.getStage());
                ClsTerm preTerm = new ClsTerm();
                preTerm.fillValueFromBO(clsTerm.toBO());

                repayPlan.setOptFlag(DataReconTypeEnum.S.name());
                Date currentTime = batchStatusFacility.getSystemStatus().getBizDateTime();
                Date batchDate = batchStatusFacility.getSystemStatus().getBizDate();
                List<TxnAdj> txnAdjList = Lists.newArrayList();

                if("PAY_OFF".equals(repayPlan.getTermStatus())) {
                    if(clsTerm.getTermStatus().isEnd()){
                        repayPlan.setOptFlag(DataReconTypeEnum.I.name());
                        repayPlan.setOptMsg("资方分期结清,数禾结清");
                        continue;
                    }
                }
                if(clsTerm.getTermStatus().equals(TermStatus.A)||clsTerm.getTermStatus().equals(TermStatus.S)){
                    repayPlan.setOptFlag(DataReconTypeEnum.E.name());
                    repayPlan.setOptMsg("资方分期未结清,数禾结清");
                    continue;
                }
                if("Y".equals(clsTerm.getPayFlag())){
                    repayPlan.setOptFlag(DataReconTypeEnum.E.name());
                    repayPlan.setOptMsg("数禾分期支付中");
                    continue;
                }
                // 系统和已还金额不一致,则把不处理,RetryFlag置为空，第二天删除
                if (!comparePaidAmt(repayPlan, clsTerm, true)) {
                    continue;
                }
                // ~ 判断余额成分是否发生变化
                generateTxnAdj(TxnCodeEnum.PRINCIPAL_UP, TxnCodeEnum.PRINCIPAL_DOWN, clsTerm.getSchdTotalPrin(), repayPlan.getSchdPrin(), clsTerm.getTermId(),txnAdjList);
                generateTxnAdj(TxnCodeEnum.FEE_UP, TxnCodeEnum.FEE_DOWN, clsTerm.getSchdTotalInt(), repayPlan.getSchdInt(), clsTerm.getTermId(),txnAdjList);
                generateTxnAdj(TxnCodeEnum.INTEREST_UP, TxnCodeEnum.INTEREST_DOWN, clsTerm.getSchdTotalPen(), repayPlan.getSchdPen(), clsTerm.getTermId(),txnAdjList);
                generateTxnAdj(TxnCodeEnum.EARLY_SETTLE_FEE_UP, TxnCodeEnum.EARLY_SETTLE_FEE_DOWN, clsTerm.getSchdTotalPreFee(), repayPlan.getSchdPreFee(), clsTerm.getTermId(),txnAdjList);
                if(CollectionUtils.isEmpty(txnAdjList)){
                    repayPlan.setOptFlag(DataReconTypeEnum.I.name());
                    repayPlan.setOptMsg("没有调账");
                    continue;
                }
                for (TxnAdj txnadj : txnAdjList) {
                    ClsTxnAdjReg clsTxnAdjReg = generateClsTxnAdjReg(clsTerm, loanAdjustId, txnadj, currentTime);
                    try {
                        rClsTxnAdjReg.save(clsTxnAdjReg);
                    } catch (Exception e) {
                        throw new ProcessException("调账申请异常" + e.getMessage());
                    }
                    info.setProcessDate(batchDate);
                    // 加载借据信息
                    loadService.loadContr(info, loan.getLoanAcctNo());
                    // 加载产品参数
                    paramService.loadProdParam(loan.getProductCd(), loan.getProductSubCd(), info);
                    // 加载期供信息
                    loadService.retrieveTermAndTermFeeNew(info, loan.getBillNo());

                    // 获取调账期供费用，可以为空
                    ClsTermFee adjTermFee = null;
                    ClsTxn txn = null;
                    // 自定义费用调账
                    if (!normalBnps.contains(clsTxnAdjReg.getTxnCode().getLogicModule().getBucketType())) {
                        adjTermFee = info.getTermFeeMap().get(termManager.getTermFeeKey(clsTerm.getTermNo(), clsTxnAdjReg.getBnpType()));
                        if (adjTermFee == null) {

                            throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "无效余额成分类型["
                                    + clsTxnAdjReg.getBnpType() + "]，期数[" + clsTxnAdjReg.getTermNo() + "]");
                        }
                        txn = txnManager.saveTxn(loan, info.getOrder(), clsTxnAdjReg.getTxnCode(), clsTxnAdjReg.getTxnAmt(),
                                info.getProcessDate(), info.getProcessTime(), adjTermFee);
                    } else {
                        txn = txnManager.saveTxn(loan, null, clsTerm, clsTxnAdjReg.getTxnCode(), clsTxnAdjReg.getTxnAmt(),
                                info.getProcessDate(), info.getProcessTime());
                    }

                    posting.txnPosting(info, txn, clsTerm, adjTermFee);
                    // 更新txn上的调整字段
                    txn.setTxnAdjId(clsTxnAdjReg.getTxnAdjId());
                    // 更新loan
                    loanManager.statLoan(info);

                    // 记录调账审核事件
                    loanManager.saveLoanEvent(info.getLoan(), LoanEventConstants.AUDIT, info.getProcessTime(),
                            "第" + clsTxnAdjReg.getTermNo() + "期[" + clsTxnAdjReg.getTxnDesc() + "|" + clsTxnAdjReg.getBnpType() + "]调整["
                                    + clsTxnAdjReg.getTxnAmt() + "]元");
                }

                rClsTerm.save(clsTerm);
                standingBookCom.generateTermLog(preTerm, clsTerm, AdjustType.ADJUST, loanAdjustId,null,loanAdjustId);
                termNos.add(clsTerm.getTermNo());


                rClsLoan.save(loan);
                // 20201105 修改出息出费事件为调账事件
                standingBookCom.generateLoanLog(preLoan, loan,
                        null, AdjustType.ADJUST, loanAdjustId,null,loanAdjustId,null,termNos);
                // 联合贷拆分子借据
                jointLoanService.generateJointLoanSubLoan(loanAdjustId, loan);
                //调账发送loan.exchange.userExceed消息
                String uid = loan.getUid();
                List<ClsLoan> clsLoans = loanInquirer.findLoanByUid(uid);
                clsLoans.replaceAll(s -> s.getBillNo().equals(loan.getBillNo())? loan : s);
                loanCutMsgManager.sendCutMsg(uid, Lists.newArrayList(loan.getBusinessType()), clsLoans);
                //资产接入消息
                loanCutMsgManager.sendApiAssetMsg(uid,clsLoans);

                accountService.updateAccountOverDueStatusAndSendMessage(uid, Lists.newArrayList(loan.getBusinessType()),clsLoans);
                accountService.updateApiAccountOverDueStatusAndSendMessage(uid, clsLoans);

                //发送loan.exchange.stagePlanCutDay消息  只有出息出费才发送
                CutMessageItem messageItem = new CutMessageItem();
                messageItem.setBank(loan.getBank());
                messageItem.setStageOrderNo(loan.getBillNo());
                messageItem.setUid(loan.getUid());
                messageItem.setStagePlanNo(clsTerm.getTermId());
                messageCommonUtil.generateMessageRec(loan.getUid(), JSONObject.toJSONString(messageItem), MessageExcnangeConstant.LOAN_EXCHANGE_STAGEPLANCUTDAY, null);

                //调账导致分期结清发送loan.exchange.repaySuccessInfoNew
                if(clsTerm.getTermStatus()==TermStatus.S){
                    messageCommonUtil.sendRepaySuccessInfoNew(loan, clsTerm.getTermNo());
                }
                //发送dataanalysis.exchange.planExceed消息  宽限日内也发送
                sendDataAnalysisPlanExceedMsg(loan, clsTerm);
                rClsRepayPlanRecon.save(repayPlan);
            }
        }catch (Exception e) {
            logger.error("正常还款计划对账异常",e);
            // throw e;
        }
        return null;
    }

    private void generateTxnAdj(TxnCodeEnum txnCodeEnumUp, TxnCodeEnum txnCodeEnumDown,
                                  BigDecimal preAmount,BigDecimal postAmount,String termId,
                                  List<TxnAdj> txnAdjList){
        TxnAdj txnAdj = new TxnAdj();
        if (Objects.nonNull(postAmount) && postAmount.compareTo(preAmount) > 0) {
            txnAdj.setTxnAmt(postAmount.subtract(preAmount));
            txnAdj.setTxnCode(txnCodeEnumUp.getTxnCode());
            txnAdj.setAuditMemo(txnCodeEnumUp.getComment());
            txnAdj.setBnpType(txnCodeEnumUp.getBnpType());
        } else if (Objects.nonNull(postAmount) && postAmount.compareTo(preAmount) < 0) {
            txnAdj.setTxnAmt(postAmount.subtract(preAmount));
            txnAdj.setTxnCode(txnCodeEnumDown.getTxnCode());
            txnAdj.setAuditMemo(txnCodeEnumDown.getComment());
            txnAdj.setBnpType(txnCodeEnumDown.getBnpType());
        }else{
            return;
        }
        txnAdj.setTermId(termId);
        txnAdj.setAuditResult(AuditResult.S);
        txnAdjList.add(txnAdj);
    }

    private ClsTxnAdjReg generateClsTxnAdjReg(ClsTerm clsTerm,String adjustId,TxnAdj txnadj,Date currentTime){
        ClsTxnAdjReg clsTxnAdjReg = new ClsTxnAdjReg();
        clsTxnAdjReg.setUid(clsTerm.getUid());
        clsTxnAdjReg.setOrg(KC.threadLocal.getCurrentOrg());
        clsTxnAdjReg.setTxnAdjId(adjustId);
        clsTxnAdjReg.setBillNo(clsTerm.getBillNo());
        clsTxnAdjReg.setTermNo(clsTerm.getTermNo());
        clsTxnAdjReg.setApplyMemo(txnadj.getAuditMemo());
        clsTxnAdjReg.setApplyTime(currentTime);
        clsTxnAdjReg.setAuditResult(AuditResult.S);
        clsTxnAdjReg.setIsNeedAudit(Indicator.N);
        clsTxnAdjReg.setTxnAdjStatus(TxnAdjStatus.S);
        clsTxnAdjReg.setAuditTime(currentTime);
        clsTxnAdjReg.setAuditUserId(KC.threadLocal.getUserId());
        clsTxnAdjReg.setAuditUserName("");
        clsTxnAdjReg.setAuditMemo(txnadj.getAuditMemo());
        clsTxnAdjReg.setTxnCode(TxnCode.valueOf(txnadj.getTxnCode()));
        clsTxnAdjReg.setBnpType(clsTxnAdjReg.getTxnCode().getLogicModule().getBucketType());
        clsTxnAdjReg.setTxnDesc(clsTxnAdjReg.getTxnCode().getDesc());
        clsTxnAdjReg.setTxnAmt(txnadj.getTxnAmt().negate());
        clsTxnAdjReg.setApplyUserId(KC.threadLocal.getUserId());
        clsTxnAdjReg.setApplyUserName("binlog");
        return clsTxnAdjReg;
    }

    private boolean binlogNewFlowSwitch(String uid){
        if(loanCoreAppConfig.getReconJobCfgBo().isBinlogReconNewFlowSwitch() || loanCoreAppConfig.getReconJobCfgBo().getGrayUidPre().stream().anyMatch (ite -> uid.startsWith(ite))){
            return true;

        }
        return false;
    }

}
