package cn.sunline.cls.own.batch.datafix.impl;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.common.BaseTxService;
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
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsRepayPlanRecon;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.server.repos.RClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.datafix.IDataFixService;
import cn.sunline.cls.own.batch.datafix.bo.TxnAdjustFixData;
import cn.sunline.cls.own.batch.datamigrate.DataMigrateTaskService;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateDetailStatus;
import cn.sunline.cls.own.batch.datamigrate.exception.DataMigrateException;
import cn.sunline.cls.own.service.api.tfb.proto.TxnAdj;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.CaseFormat;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

import static cn.sunline.cls.param.constants.BucketConstants.normalBnps;

/**
 * 补调账
 * @author zfl
 * @date 2025/5/17 07:03
 */
@Service
public class AdjustFixServiceImpl implements IDataFixService {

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
    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;
    public Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void doFix(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                // 订单uid修复数据
                String dynamicFields = detail.getDynamicFields();
                TxnAdjustFixData txnAdjustFixData = JSONObject.parseObject(JSONObject.toJSONString(transferObj(dynamicFields)), TxnAdjustFixData.class);
                process(txnAdjustFixData, dataMigrateDetail);
                // 更新归档任务明细状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            } catch (DataMigrateException e) {
                logger.warn("fix pen error", e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            }
        });
    }

    public void process(TxnAdjustFixData txnAdjustFixData,DataMigrateDetail dataMigrateDetail) {
        try {

            KC.threadLocal.setUserId(Constants.USER_ID);
            KC.threadLocal.setCurrentOrg(Constants.ORG);

            LoanInfo info = new LoanInfo();

            String loanAdjustId = UUID.randomUUID().toString();
            List<Integer> termNos = Lists.newArrayList();

            ClsLoan preLoan = loanInquirer.findLoanByBillNo(txnAdjustFixData.getBillNo());
            ClsLoan loan = new ClsLoan();
            loan.fillValueFromBO(preLoan.toBO());
            info.setLoan(loan);

            ClsTerm clsTerm = loanInquirer.findCurrTermByBillNo(txnAdjustFixData.getBillNo(),txnAdjustFixData.getTermNo() );
            ClsTerm preTerm = new ClsTerm();
            preTerm.fillValueFromBO(clsTerm.toBO());

            Date currentTime = batchStatusFacility.getSystemStatus().getBizDateTime();
            Date batchDate = batchStatusFacility.getSystemStatus().getBizDate();
            List<TxnAdj> txnAdjList = Lists.newArrayList();

            if (clsTerm.getTermStatus().isEnd()) {
                dataMigrateDetail.setComment("分期已结清无法修复");
                logger.warn("分期已结清无法修复");
                return;
            }

            if ("Y".equals(clsTerm.getPayFlag())) {
                dataMigrateDetail.setComment("分期支付中");
                return;
            }
            // 应还罚息和原始值不一致，忽略
            if (txnAdjustFixData.getPostSchdTotalPen() != MathUtil.intValue(clsTerm.getSchdTotalPen())) {
                dataMigrateDetail.setComment("传入后值不等于数据库值");
                logger.warn("传入后值不等于数据库值");
                return;
            }
            if (txnAdjustFixData.getPostSchdTotalPen() - txnAdjustFixData.getPreSchdTotalPen() <= 0) {
                dataMigrateDetail.setComment("后值不大于前值，不调整");
                logger.warn("后值不大于前置，不调整");
                return;
            }
            // ~ 罚息调减对象构造
            generateTxnAdj(TxnCodeEnum.INTEREST_DOWN, TxnCodeEnum.INTEREST_DOWN,MathUtil.bigDecimalValue(txnAdjustFixData.getPostSchdTotalPen()) ,MathUtil.bigDecimalValue(txnAdjustFixData.getPreSchdTotalPen()), clsTerm.getTermId(), txnAdjList);
            if (CollectionUtils.isEmpty(txnAdjList)) {
             logger.warn("没有调整值");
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
            standingBookCom.generateTermLog(preTerm, clsTerm, AdjustType.ADJUST, loanAdjustId, null, loanAdjustId);
            termNos.add(clsTerm.getTermNo());


            rClsLoan.save(loan);
            // 20201105 修改出息出费事件为调账事件
            standingBookCom.generateLoanLog(preLoan, loan,
                    null, AdjustType.ADJUST, loanAdjustId, null, loanAdjustId, null, termNos);
            // 联合贷拆分子借据
            jointLoanService.generateJointLoanSubLoan(loanAdjustId, loan);
            //调账发送loan.exchange.userExceed消息
            String uid = loan.getUid();
            List<ClsLoan> clsLoans = loanInquirer.findLoanByUid(uid);
            clsLoans.replaceAll(s -> s.getBillNo().equals(loan.getBillNo()) ? loan : s);
            loanCutMsgManager.sendCutMsg(uid, Lists.newArrayList(loan.getBusinessType()), clsLoans);
            //资产接入消息
            loanCutMsgManager.sendApiAssetMsg(uid, clsLoans);

            accountService.updateAccountOverDueStatusAndSendMessage(uid, Lists.newArrayList(loan.getBusinessType()), clsLoans);
            accountService.updateApiAccountOverDueStatusAndSendMessage(uid, clsLoans);

            //发送loan.exchange.stagePlanCutDay消息  只有出息出费才发送
            CutMessageItem messageItem = new CutMessageItem();
            messageItem.setBank(loan.getBank());
            messageItem.setStageOrderNo(loan.getBillNo());
            messageItem.setUid(loan.getUid());
            messageItem.setStagePlanNo(clsTerm.getTermId());
            messageCommonUtil.generateMessageRec(loan.getUid(), JSONObject.toJSONString(messageItem), MessageExcnangeConstant.LOAN_EXCHANGE_STAGEPLANCUTDAY, null);

            //调账导致分期结清发送loan.exchange.repaySuccessInfoNew
            if (clsTerm.getTermStatus() == TermStatus.S) {
                messageCommonUtil.sendRepaySuccessInfoNew(loan, clsTerm.getTermNo());
            }
        } catch (Exception e) {
            logger.error("正常还款计划对账异常", e);
            // throw e;
        }
    }

    private void generateTxnAdj(TxnCodeEnum txnCodeEnumUp, TxnCodeEnum txnCodeEnumDown,
                                BigDecimal preAmount, BigDecimal postAmount, String termId,
                                List<TxnAdj> txnAdjList) {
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
        } else {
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
        clsTxnAdjReg.setApplyUserName("dp");
        return clsTxnAdjReg;
    }

    /**
     * 数据库字段转换驼峰 & 去除空值
     *
     * @param str json字符串
     * @return json对象
     */
    private JSONObject transferObj(String str) {
        JSONObject loanJson = JSONObject.parseObject(str);
        // 数据库字段转换驼峰 & 去除空值
        JSONObject loanMap = new JSONObject();
        for (Map.Entry<String, Object> entry : loanJson.entrySet()) {
            if (("\\N".equals(entry.getValue()) ? null : entry.getValue() ) != null) {
                loanMap.put(CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, entry.getKey()), entry.getValue());
            }
        }
        return loanMap;
    }
}
