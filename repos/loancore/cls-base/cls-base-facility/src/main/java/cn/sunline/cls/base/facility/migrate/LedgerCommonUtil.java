package cn.sunline.cls.base.facility.migrate;

import cn.caijiajia.loancore.function.util.DigitalUtils;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.context.SubLogContext;
import cn.sunline.cls.base.facility.datafix.constants.AdjustStatus;
import cn.sunline.cls.base.facility.datafix.constants.SyncStatus;
import cn.sunline.cls.base.facility.manager.CalculateAmount;
import cn.sunline.cls.infrastructure.server.repos.*;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.common.StringUtils;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.alibaba.fastjson.JSON;
import com.querydsl.jpa.impl.JPAQuery;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class LedgerCommonUtil {

    private static final Logger logger = LoggerFactory.getLogger(LedgerCommonUtil.class);
    @Autowired
    private RClsLoanLog rClsLoanLog;

    @Autowired
    private RClsTermLog rClsTermLog;

    private QClsLedgerSeq qClsLedgerSeq = QClsLedgerSeq.clsLedgerSeq;

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    @Autowired
    private RClsLedgerSeq rClsLedgerSeq;

    @Autowired
    private RClsTermExtLog rClsTermExtLog;

    private static final String JOINT_FLAG = ",";
    @Autowired
    private RClsSubLoanLog rClsSubLoanLog;
    @Autowired
    private RClsSubTermLog rClsSubTermLog;
    @Autowired
    private RClsSubTermExtLog rClsSubTermExtLog;
    @Autowired
    private RLoanLogSyncTask rLoanLogSyncTask;

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    /**
     * loan数据获取
     *
     * @param preClsLoan  前值
     * @param postClsLoan 后值
     * @param adjustType  交易类型
     * @param adjustId    订单流水号
     * @return
     * @throws Exception
     */
    public void generateLoanLog(ClsLoan preClsLoan, ClsLoan postClsLoan, ClsOrder clsOrder, AdjustType adjustType,
                                String adjustId, LoanLogSpecFiled filed, String logUnionId, LoanInfo info, List<Integer> termNos) {
        // 小贷无担保流程推送账务流水
        if (loanCoreAppConfig.getLoanLogSyncConfig().getSyncAssetIds().contains(postClsLoan.getAssetId())){
            saveLoanLogSyncTask(postClsLoan.getBillNo(), logUnionId);
        }
        generateLoanLogReturn(preClsLoan, postClsLoan, clsOrder, adjustType, adjustId, filed, logUnionId, info, termNos);
    }

    /**
     * 保存账务流水同步任务
     *
     * @param billNo 借据号
     * @param logUnionId 关联编号
     */
    private void saveLoanLogSyncTask(String billNo, String logUnionId){
        LoanLogSyncTask loanLogSyncTask = new LoanLogSyncTask();
        loanLogSyncTask.setBillNo(billNo);
        loanLogSyncTask.setLogUnionId(logUnionId);
        loanLogSyncTask.setSyncStatus(SyncStatus.INIT.name());
        rLoanLogSyncTask.save(loanLogSyncTask);
    }

    /**
     * loan数据获取
     *
     * @param preClsLoan  前值
     * @param postClsLoan 后值
     * @param adjustType  交易类型
     * @param adjustId    订单流水号
     * @return loanLog
     */
    public ClsLoanLog generateLoanLogReturn(ClsLoan preClsLoan, ClsLoan postClsLoan, ClsOrder clsOrder, AdjustType adjustType, String adjustId, LoanLogSpecFiled filed, String logUnionId, LoanInfo info, List<Integer> termNos) {
        ClsLoanLog loanLog = new ClsLoanLog();
        LoanLogExtInfo loanLogExtInfo = new LoanLogExtInfo();
        loanLog.setAdjustStatus("F");// 20201109,修改保存loanLog的AdjustStatus默认为F
        if(Objects.nonNull(postClsLoan.getIsJointLoan())){
            loanLog.setIsJointLoan(postClsLoan.getIsJointLoan().name());
        }
        if (CollectionUtils.isNotEmpty(termNos)) {
            loanLog.setAdjustTerm(StringUtils.join(termNos, JOINT_FLAG));
        }
        if (info != null) {
            ClsLedgerSeq ledgerSeq;
            ledgerSeq = info.getLedgerSeq();
            if (ledgerSeq != null) {
                ledgerSeq.setEventId(String.valueOf(Integer.parseInt(ledgerSeq.getEventId()) + 1));
            } else {
                ledgerSeq = new ClsLedgerSeq();
                ledgerSeq.setUid(postClsLoan.getUid());
                ledgerSeq.setBillNo(postClsLoan.getBillNo());
                ledgerSeq.setEventId("1");
                info.setLedgerSeq(ledgerSeq);
            }
            rClsLedgerSeq.save(ledgerSeq);
            loanLog.setEventId(ledgerSeq.getEventId());
        } else {
            JPAQuery<ClsLedgerSeq> query0 = new JPAQuery<ClsLedgerSeq>(em);
            ClsLedgerSeq ledgerSeq = query0.select(qClsLedgerSeq).from(qClsLedgerSeq)
                    .where(qClsLedgerSeq.billNo.eq(postClsLoan.getBillNo())).fetchFirst();
            if (ledgerSeq == null) {
                ledgerSeq = new ClsLedgerSeq();
                ledgerSeq.setUid(postClsLoan.getUid());
                ledgerSeq.setBillNo(postClsLoan.getBillNo());
                ledgerSeq.setEventId("1");
                rClsLedgerSeq.save(ledgerSeq);
            } else {
                ledgerSeq.setEventId(String.valueOf(Integer.parseInt(ledgerSeq.getEventId()) + 1));
                rClsLedgerSeq.save(ledgerSeq);
            }
            loanLog.setEventId(ledgerSeq.getEventId());
        }

        if (null != clsOrder) {
            loanLog.setOrderId(clsOrder.getOrderId());
            loanLog.setOrderCreateTime(clsOrder.getCreatedAt());
            loanLog.setCoupInfo(clsOrder.getCoupInfo());// 优惠券信息--2020年7月2日10:36:23
            // 台账需求新增
            if (AdjustType.REPAY.equals(adjustType)) {
                loanLog.setRepayAmount(clsOrder.getDealAmt());
                loanLog.setChannel(clsOrder.getPayChannel());
                loanLog.setInComeserial(clsOrder.getExtBizOrderId());
                loanLog.setWorkOrderType(clsOrder.getWorkOrderType());// 还款工单类型
            }
            if (AdjustType.REPAY_REVERSE.equals(adjustType)) {
                loanLog.setRepayAmount(clsOrder.getDealAmt());
                loanLog.setChannel(clsOrder.getPayChannel());
                loanLog.setInComeserial(clsOrder.getExtBizOrderId());
                if (StringUtils.isNotBlank(clsOrder.getWorkOrderType())) {
                    loanLog.setWorkOrderType(clsOrder.getWorkOrderType());// 还款工单类型
                }
            }

        }
        if (null != preClsLoan) {
            if (AdjustType.ORDER_LEND_REVERSE.equals(adjustType)) {
                loanLog.setCoupInfo(preClsLoan.getCoupInfo());
            }
            loanLog.setPreOverdueStatus(preClsLoan.getOverDueStage());
            if (null != preClsLoan.getLoanStatus()) {
                loanLog.setPreLoanStatus(preClsLoan.getLoanStatus().toString());
            }
            loanLog.setPreCutdayExceedStatus(preClsLoan.getCutOverDueStage());
        }

        loanLog.setBillNo(postClsLoan.getBillNo());

        loanLog.setAdjustId(adjustId);
        loanLog.setLogUnionId(logUnionId);
        loanLog.setAdjustType(adjustType);
        loanLog.setPostOverdueStatus(postClsLoan.getOverDueStage());
        if (null != postClsLoan.getLoanStatus()) {
            loanLog.setPostLoanStatus(postClsLoan.getLoanStatus().toString());
        }
        loanLog.setPostCutdayExceedStatus(postClsLoan.getCutOverDueStage());
        loanLog.setUid(postClsLoan.getCustId());
        loanLog.setLoanPrin(postClsLoan.getLoanPrin());
        loanLog.setBizType(postClsLoan.getBusinessType());
        loanLog.setBank(postClsLoan.getBank());
        loanLog.setProductCd(postClsLoan.getProductCd());
        loanLog.setInitTerm(postClsLoan.getInitTerm());
        loanLog.setIntRate(postClsLoan.getIntRate());
        loanLog.setLendingDate(postClsLoan.getWithdrawDate());
        loanLog.setAssetId(postClsLoan.getAssetId());
        loanLog.setLendFundId(postClsLoan.getLendFundId());
        loanLog.setOverdueDays(postClsLoan.getOverdueDays());// 逾期天数
        loanLog.setWhetherAmc(postClsLoan.getWhetherAmc());
        loanLog.setAmcCompany(postClsLoan.getAmcCompany());
        if (null != filed) {
            if (AdjustType.REFUND_AMOUNT.equals(adjustType)) {
                loanLog.setRefundedAmount(filed.getSchRefundAmt());
                loanLog.setTransDate(filed.getTransDate());
                loanLog.setRefundType(filed.getRefundType());
                loanLog.setRebateDetails(filed.getRebateDetails());
            }
            if (AdjustType.REFUNDED_AMOUNT.equals(adjustType)) {
                loanLog.setRefundedAmount(filed.getRefundAmt());
                loanLog.setRefundChannel(filed.getRefundChannel());
                loanLog.setTransDate(filed.getTransDate());
                loanLog.setRefundType(filed.getRefundType());
                loanLog.setRebateDetails(filed.getRebateDetails());
            }
            if (AdjustType.REPAY_REVERSE.equals(adjustType)) {
                loanLog.setInComeserial(filed.getIncomeSerial());
            }
            if (AdjustType.TAG.equals(adjustType)) {
                loanLog.setBatchNo(filed.getBatchNo());
            }
            if (AdjustType.CREATION.equals(adjustType)) {
                loanLogExtInfo.setInstantDiscountUse(filed.getInstantDiscountUse());
                loanLogExtInfo.setCollaborativeEntity(postClsLoan.getCollaborativeEntity());
                loanLogExtInfo.setReverseGuaranteeEntity(filed.getReverseGuaranteeEntity());
                loanLogExtInfo.setUnionMasterReverseGuaranteeEntity(filed.getUnionMasterReverseGuaranteeEntity());
                loanLogExtInfo.setUnionUnionReverseGuaranteeEntity(filed.getUnionUnionReverseGuaranteeEntity());

            }
            if (AdjustType.REFUND.equals(adjustType)) {
                loanLogExtInfo.setRefundType(filed.getRefundType());
                loanLogExtInfo.setMarketingRefundAmt(filed.getMarketingRefundAmt());
            }
            if (AdjustType.REPAY.equals(adjustType)) {
                loanLog.setDockingIncomeDate(filed.getDockingIncomeDate());
            }
            Optional.ofNullable(filed.isUseDoubleGuarantee()).ifPresent(loanLogExtInfo::setUseDoubleGuarantee);
        }
        loanLog.setExtInfo(JSON.toJSONString(loanLogExtInfo));
        rClsLoanLog.save(loanLog);
        return loanLog;
    }


    /**
     * 创建还款LoanLog
     *
     * @param preClsLoan preClsLoan
     * @param postClsLoan postClsLoan
     * @param clsOrder clsOrder
     * @param adjustType adjustType
     * @param adjustId adjustId
     * @param filed filed
     * @param logUnionId logUnionId
     * @param info info
     * @param termNos termNos
     * @return ClsLoanLog
     */
    public ClsLoanLog generateRepayLoanLogV2(ClsLoan preClsLoan, ClsLoan postClsLoan, ClsOrder clsOrder, AdjustType adjustType,
                                             String adjustId, LoanLogSpecFiled filed, String logUnionId, LoanInfo info, List<Integer> termNos) {
        // 小贷无担保流程推送账务流水
        if (loanCoreAppConfig.getLoanLogSyncConfig().getSyncAssetIds().contains(postClsLoan.getAssetId())){
            saveLoanLogSyncTask(postClsLoan.getBillNo(), logUnionId);
        }
        ClsLoanLog loanLog = new ClsLoanLog();
        LoanLogExtInfo loanLogExtInfo = new LoanLogExtInfo();
        loanLog.setAdjustStatus("F");// 20201109,修改保存loanLog的AdjustStatus默认为F
        if (CollectionUtils.isNotEmpty(termNos)) {
            loanLog.setAdjustTerm(StringUtils.join(termNos, JOINT_FLAG));
        }
        if (info != null) {
            ClsLedgerSeq ledgerSeq;
            ledgerSeq = info.getLedgerSeq();
            if (ledgerSeq != null) {
                ledgerSeq.setEventId(String.valueOf(Integer.parseInt(ledgerSeq.getEventId()) + 1));
            } else {
                ledgerSeq = new ClsLedgerSeq();
                ledgerSeq.setUid(postClsLoan.getUid());
                ledgerSeq.setBillNo(postClsLoan.getBillNo());
                ledgerSeq.setEventId("1");
                info.setLedgerSeq(ledgerSeq);
            }
            rClsLedgerSeq.save(ledgerSeq);
            loanLog.setEventId(ledgerSeq.getEventId());
        } else {
            JPAQuery<ClsLedgerSeq> query0 = new JPAQuery<ClsLedgerSeq>(em);
            ClsLedgerSeq ledgerSeq = query0.select(qClsLedgerSeq).from(qClsLedgerSeq)
                    .where(qClsLedgerSeq.billNo.eq(postClsLoan.getBillNo())).fetchFirst();
            if (ledgerSeq == null) {
                ledgerSeq = new ClsLedgerSeq();
                ledgerSeq.setUid(postClsLoan.getUid());
                ledgerSeq.setBillNo(postClsLoan.getBillNo());
                ledgerSeq.setEventId("1");
                rClsLedgerSeq.save(ledgerSeq);
            } else {
                ledgerSeq.setEventId(String.valueOf(Integer.parseInt(ledgerSeq.getEventId()) + 1));
                rClsLedgerSeq.save(ledgerSeq);
            }
            loanLog.setEventId(ledgerSeq.getEventId());
        }

        if (null != clsOrder) {
            loanLog.setOrderId(clsOrder.getOrderId());
            loanLog.setOrderCreateTime(clsOrder.getCreatedAt());
            loanLog.setCoupInfo(clsOrder.getCoupInfo());// 优惠券信息--2020年7月2日10:36:23
            // 台账需求新增
            if (AdjustType.REPAY.equals(adjustType)) {
                loanLog.setRepayAmount(clsOrder.getDealAmt());
                loanLog.setChannel(clsOrder.getPayChannel());
                loanLog.setInComeserial(clsOrder.getExtBizOrderId());
                loanLog.setWorkOrderType(clsOrder.getWorkOrderType());// 还款工单类型
            }
            if (AdjustType.REPAY_REVERSE.equals(adjustType)) {
                loanLog.setRepayAmount(clsOrder.getDealAmt());
                loanLog.setChannel(clsOrder.getPayChannel());
                loanLog.setInComeserial(clsOrder.getExtBizOrderId());
                if (StringUtils.isNotBlank(clsOrder.getWorkOrderType())) {
                    loanLog.setWorkOrderType(clsOrder.getWorkOrderType());// 还款工单类型
                }
            }

        }
        if (null != preClsLoan) {
            if (AdjustType.ORDER_LEND_REVERSE.equals(adjustType)) {
                loanLog.setCoupInfo(preClsLoan.getCoupInfo());
            }
            loanLog.setPreOverdueStatus(preClsLoan.getOverDueStage());
            if (null != preClsLoan.getLoanStatus()) {
                loanLog.setPreLoanStatus(preClsLoan.getLoanStatus().toString());
            }
            loanLog.setPreCutdayExceedStatus(preClsLoan.getCutOverDueStage());
        }

        loanLog.setBillNo(postClsLoan.getBillNo());

        loanLog.setAdjustId(adjustId);
        loanLog.setLogUnionId(logUnionId);
        loanLog.setAdjustType(adjustType);
        loanLog.setPostOverdueStatus(postClsLoan.getOverDueStage());
        if (null != postClsLoan.getLoanStatus()) {
            loanLog.setPostLoanStatus(postClsLoan.getLoanStatus().toString());
        }
        loanLog.setPostCutdayExceedStatus(postClsLoan.getCutOverDueStage());
        loanLog.setUid(postClsLoan.getCustId());
        loanLog.setLoanPrin(postClsLoan.getLoanPrin());
        loanLog.setBizType(postClsLoan.getBusinessType());
        loanLog.setBank(postClsLoan.getBank());
        loanLog.setProductCd(postClsLoan.getProductCd());
        loanLog.setInitTerm(postClsLoan.getInitTerm());
        loanLog.setIntRate(postClsLoan.getIntRate());
        loanLog.setLendingDate(postClsLoan.getWithdrawDate());
        loanLog.setAssetId(postClsLoan.getAssetId());
        loanLog.setLendFundId(postClsLoan.getLendFundId());
        loanLog.setOverdueDays(postClsLoan.getOverdueDays());// 逾期天数
        loanLog.setWhetherAmc(postClsLoan.getWhetherAmc());
        loanLog.setAmcCompany(postClsLoan.getAmcCompany());
        if (null != filed) {
            if (AdjustType.REFUND_AMOUNT.equals(adjustType)) {
                loanLog.setRefundedAmount(filed.getSchRefundAmt());
                loanLog.setTransDate(filed.getTransDate());
                loanLog.setRefundType(filed.getRefundType());
                loanLog.setRebateDetails(filed.getRebateDetails());
            }
            if (AdjustType.REFUNDED_AMOUNT.equals(adjustType)) {
                loanLog.setRefundedAmount(filed.getRefundAmt());
                loanLog.setRefundChannel(filed.getRefundChannel());
                loanLog.setTransDate(filed.getTransDate());
                loanLog.setRefundType(filed.getRefundType());
                loanLog.setRebateDetails(filed.getRebateDetails());
            }
            if (AdjustType.REPAY_REVERSE.equals(adjustType)) {
                loanLog.setInComeserial(filed.getIncomeSerial());
            }
            if (AdjustType.TAG.equals(adjustType)) {
                loanLog.setBatchNo(filed.getBatchNo());
            }
            if (AdjustType.CREATION.equals(adjustType)) {
                loanLogExtInfo.setInstantDiscountUse(filed.getInstantDiscountUse());
            }
            if (AdjustType.REFUND.equals(adjustType)) {
                loanLogExtInfo.setRefundType(filed.getRefundType());
                loanLogExtInfo.setMarketingRefundAmt(filed.getMarketingRefundAmt());
            }
            if (AdjustType.REPAY.equals(adjustType)) {
                loanLog.setDockingIncomeDate(filed.getDockingIncomeDate());
            }
            Optional.ofNullable(filed.isUseDoubleGuarantee()).ifPresent(loanLogExtInfo::setUseDoubleGuarantee);
        }
        loanLog.setExtInfo(JSON.toJSONString(loanLogExtInfo));
        return loanLog;
    }

    /**
     * loan数据获取
     *
     * @param preClsLoan  前值
     * @param postClsLoan 后值
     * @param adjustType  交易类型
     * @param adjustId    订单流水号
     * @return
     * @throws Exception
     */
    public void generateLoanLogFix(ClsLoan preClsLoan, ClsLoan postClsLoan, AdjustType adjustType,
                                   String adjustId, String logUnionId, LoanInfo info, String adjustStatus, String loanExtraContent, List<Integer> termNos) {

        ClsLoanLog loanLog = new ClsLoanLog();
        loanLog.setAdjustStatus(adjustStatus);
        if (CollectionUtils.isNotEmpty(termNos)) {
            loanLog.setAdjustTerm(StringUtils.join(termNos, JOINT_FLAG));
        }

        if (info != null && info.getLedgerSeq() != null) {
            loanLog.setEventId(info.getLedgerSeq().getEventId());
        } else {
            JPAQuery<ClsLedgerSeq> query0 = new JPAQuery<>(em);
            ClsLedgerSeq ledgerSeq = query0.select(qClsLedgerSeq).from(qClsLedgerSeq)
                    .where(qClsLedgerSeq.billNo.eq(postClsLoan.getBillNo())).fetchFirst();
            if (ledgerSeq == null) {
                ledgerSeq = new ClsLedgerSeq();
                ledgerSeq.setUid(postClsLoan.getUid());
                ledgerSeq.setBillNo(postClsLoan.getBillNo());
                ledgerSeq.setEventId("1");
                rClsLedgerSeq.save(ledgerSeq);
            } else {
                ledgerSeq.setEventId(String.valueOf(Integer.parseInt(ledgerSeq.getEventId()) + 1));
                rClsLedgerSeq.save(ledgerSeq);
            }
            loanLog.setEventId(ledgerSeq.getEventId());
        }

        if (null != preClsLoan) {
            loanLog.setPreOverdueStatus(preClsLoan.getOverDueStage());
            if (null != preClsLoan.getLoanStatus()) {
                loanLog.setPreLoanStatus(preClsLoan.getLoanStatus().toString());
            }
            loanLog.setPreCutdayExceedStatus(preClsLoan.getCutOverDueStage());
        }

        loanLog.setBillNo(postClsLoan.getBillNo());
        loanLog.setAdjustId(adjustId);
        loanLog.setLogUnionId(logUnionId);
        loanLog.setAdjustType(adjustType);
        loanLog.setPostOverdueStatus(postClsLoan.getOverDueStage());
        if (null != postClsLoan.getLoanStatus()) {
            loanLog.setPostLoanStatus(postClsLoan.getLoanStatus().toString());
        }
        loanLog.setPostCutdayExceedStatus(postClsLoan.getCutOverDueStage());
        loanLog.setUid(postClsLoan.getCustId());
        loanLog.setLoanPrin(postClsLoan.getLoanPrin());
        loanLog.setBizType(postClsLoan.getBusinessType());
        loanLog.setBank(postClsLoan.getBank());
        loanLog.setProductCd(postClsLoan.getProductCd());
        loanLog.setInitTerm(postClsLoan.getInitTerm());
        loanLog.setIntRate(postClsLoan.getIntRate());
        loanLog.setLendingDate(postClsLoan.getWithdrawDate());
        loanLog.setAssetId(postClsLoan.getAssetId());
        loanLog.setLendFundId(postClsLoan.getLendFundId());
        loanLog.setOverdueDays(postClsLoan.getOverdueDays());
        loanLog.setExtInfo(loanExtraContent);
        rClsLoanLog.save(loanLog);

    }

    /**
     * term数据获取
     *
     * @param preClsTerm  前值
     * @param postClsTerm 后值
     * @param adjustType  交易类型
     * @param adjustId    订单流水号
     * @param filed       账单字段
     * @param logUnionId  日志联合id
     */
    public void generateTermLog(ClsTerm preClsTerm, ClsTerm postClsTerm, AdjustType adjustType, String adjustId,
                                TermLogSpecFiled filed, String logUnionId) {
        generateTermLogReturn(preClsTerm, postClsTerm, adjustType, adjustId, filed, logUnionId);

    }

    /**
     * term数据获取
     *@param preClsTerm  前值
     *@param postClsTerm 后值
     * @param adjustType  交易类型
     * @param adjustId    订单流水号
     * @param filed       账单字段
     * @param logUnionId  日志联合id
     * @return 账单
     */
    public ClsTermLog generateTermLogReturn(ClsTerm preClsTerm, ClsTerm postClsTerm, AdjustType adjustType, String adjustId, TermLogSpecFiled filed, String logUnionId) {
        ClsTermLog termLog = new ClsTermLog();
        // 前值赋值
        if (null != preClsTerm) {
            termLog.setPreTermStatus(preClsTerm.getTermStatus());
            termLog.setPreOverdueStatus(preClsTerm.getOverDueStage());
            // 原始应还前值
            termLog.setPreOrigSchdComp(preClsTerm.getOrigSchdComp());
            termLog.setPreOrigSchdGuarFee(preClsTerm.getOrigSchdGuarFee());
            termLog.setPreOrigSchdInt(preClsTerm.getOrigSchdInt());
            termLog.setPreOrigSchdLateFee(preClsTerm.getOrigSchdLateFee());
            termLog.setPreOrigSchdPen(preClsTerm.getOrigSchdPen());
            termLog.setPreOrigSchdPrin(preClsTerm.getOrigSchdPrin());
            termLog.setPreOrigSchdPreFee(preClsTerm.getOrigSchdPreFee());
            termLog.setPreOrigSchdAmcFee(preClsTerm.getOrigSchdAmcFee());
            // 应还前值
            termLog.setPreSchdTotalPrin(preClsTerm.getSchdTotalPrin());
            termLog.setPreSchdTotalInt(preClsTerm.getSchdTotalInt());
            termLog.setPreSchdTotalGuarFee(preClsTerm.getSchdTotalGuarFee());
            termLog.setPreSchdTotalPen(preClsTerm.getSchdTotalPen());
            termLog.setPreSchdTotalLateFee(preClsTerm.getSchdTotalLateFee());
            termLog.setPreSchdTotalComp(preClsTerm.getSchdTotalComp());
            termLog.setPreSchdTotalPreFee(preClsTerm.getSchdTotalPreFee());
            termLog.setPreSchdTotalAmcFee(preClsTerm.getSchdTotalAmcFee());
            // 未还前值
            termLog.setPreUnpaidPrin(preClsTerm.getUnpaidPrin());
            termLog.setPreUnpaidInt(preClsTerm.getUnpaidInt());
            termLog.setPreUnpaidGuarFee(preClsTerm.getUnpaidGuarFee());
            termLog.setPreUnpaidPen(preClsTerm.getUnpaidPen());
            termLog.setPreUnpaidComp(preClsTerm.getUnpaidComp());
            termLog.setPreUnpaidLateFee(preClsTerm.getUnpaidLateFee());
            termLog.setPreUnpaidPreFee(preClsTerm.getUnpaidPreFee());
            termLog.setPreUnpaidAmcFee(preClsTerm.getUnpaidAmcFee());

            // 已还前值
            termLog.setPrePaidPrin(preClsTerm.getPaidPrin());
            termLog.setPrePaidInt(preClsTerm.getPaidInt());
            termLog.setPrePaidGuarFee(preClsTerm.getPaidGuaranteeFee());
            termLog.setPrePaidPen(preClsTerm.getPaidPen());
            termLog.setPrePaidComp(preClsTerm.getPaidComp());
            termLog.setPrePaidLateFee(preClsTerm.getPaidLateFee());
            termLog.setPrePaidPreFee(preClsTerm.getPaidPreFee());
            termLog.setPrePaidAmcFee(preClsTerm.getPaidAmcFee());

            // 优惠前值
            termLog.setPreCoupPrin(preClsTerm.getCoupPrin());
            termLog.setPreCoupInt(preClsTerm.getCoupInt());
            termLog.setPreCoupGuarFee(preClsTerm.getCoupGuarFee());
            termLog.setPreCoupAmcFee(preClsTerm.getCoupAmcFee());

            // 减免前值
            termLog.setPreWavPrin(preClsTerm.getWavPrin());
            termLog.setPreWavInt(preClsTerm.getWavInt());
            termLog.setPreWavGuarFee(preClsTerm.getWavGuaranteeFee());
            termLog.setPreWavPen(preClsTerm.getWavPen());
            termLog.setPreWavComp(preClsTerm.getWavComp());
            termLog.setPreWavLateFee(preClsTerm.getWavLateFee());

            // 调整前值
            termLog.setPreAdjPrin(preClsTerm.getAdjPrin());
            termLog.setPreAdjInt(preClsTerm.getAdjInt());
            termLog.setPreAdjGuarFee(preClsTerm.getAdjGuarFee());
            termLog.setPreAdjPen(preClsTerm.getAdjPen());
            termLog.setPreAdjComp(preClsTerm.getAdjComp());
            termLog.setPreAdjLateFee(preClsTerm.getAdjLateFee());
            termLog.setPreAdjPreFee(preClsTerm.getAdjPreFee());
            termLog.setPreAdjAmcFee(preClsTerm.getAdjAmcFee());

            // 退货前值
            termLog.setPreRefundPrin(preClsTerm.getRefundPrin());
            termLog.setPreRefundInt(preClsTerm.getRefundInt());
            termLog.setPreRefundGuarFee(preClsTerm.getRefundGuarFee());
            termLog.setPreRefundDepBal(preClsTerm.getReturnDepositBal());

        }
        // 后值赋值
        termLog.setAdjustId(adjustId);
        termLog.setLogUnionId(logUnionId);
        termLog.setTermId(postClsTerm.getTermId());
        termLog.setTermNo(postClsTerm.getTermNo());
        termLog.setAdjustType(adjustType);
        termLog.setBillNo(postClsTerm.getBillNo());
        termLog.setPmtDueDate(postClsTerm.getPmtDueDate());
        termLog.setGraceDate(postClsTerm.getGraceDate());
        termLog.setPostTermStatus(postClsTerm.getTermStatus());
        termLog.setPostOverdueStatus(postClsTerm.getOverDueStage());
        termLog.setTransTime(new Date());// 交易时间--暂定字段
        termLog.setOverdueDays(postClsTerm.getOverdueDays());
        termLog.setPostDueBal(postClsTerm.getDueBal());

        // 原始应还后值
        termLog.setPostOrigSchdComp(postClsTerm.getOrigSchdComp());
        termLog.setPostOrigSchdGuarFee(postClsTerm.getOrigSchdGuarFee());
        termLog.setPostOrigSchdInt(postClsTerm.getOrigSchdInt());
        termLog.setPostOrigSchdLateFee(postClsTerm.getOrigSchdLateFee());
        termLog.setPostOrigSchdPen(postClsTerm.getOrigSchdPen());
        termLog.setPostOrigSchdPrin(postClsTerm.getOrigSchdPrin());
        termLog.setPostOrigSchdPreFee(postClsTerm.getOrigSchdPreFee());
        termLog.setPostOrigSchdAmcFee(postClsTerm.getOrigSchdAmcFee());
        // 应还后值
        termLog.setPostSchdTotalPrin(postClsTerm.getSchdTotalPrin());
        termLog.setPostSchdTotalInt(postClsTerm.getSchdTotalInt());
        termLog.setPostSchdTotalGuarFee(postClsTerm.getSchdTotalGuarFee());
        termLog.setPostSchdTotalPen(postClsTerm.getSchdTotalPen());
        termLog.setPostSchdTotalLateFee(postClsTerm.getSchdTotalLateFee());
        termLog.setPostSchdTotalComp(postClsTerm.getSchdTotalComp());
        termLog.setPostSchdTotalPreFee(postClsTerm.getSchdTotalPreFee());
        termLog.setPostSchdTotalAmcFee(postClsTerm.getSchdTotalAmcFee());

        // 已还后值
        termLog.setPostPaidPrin(postClsTerm.getPaidPrin());
        termLog.setPostPaidInt(postClsTerm.getPaidInt());
        termLog.setPostPaidGuaranteeFee(postClsTerm.getPaidGuaranteeFee());
        termLog.setPostPaidPen(postClsTerm.getPaidPen());
        termLog.setPostPaidComp(postClsTerm.getPaidComp());
        termLog.setPostPaidLateFee(postClsTerm.getPaidLateFee());
        termLog.setPostPaidPreFee(postClsTerm.getPaidPreFee());
        termLog.setPostPaidAmcFee(postClsTerm.getPaidAmcFee());

        // 未还后值
        termLog.setPostUnpaidPrin(postClsTerm.getUnpaidPrin());
        termLog.setPostUnpaidInt(postClsTerm.getUnpaidInt());
        termLog.setPostUnpaidGuarFee(postClsTerm.getUnpaidGuarFee());
        termLog.setPostUnpaidPen(postClsTerm.getUnpaidPen());
        termLog.setPostUnpaidComp(postClsTerm.getUnpaidComp());
        termLog.setPostUnpaidLateFee(postClsTerm.getUnpaidLateFee());
        termLog.setPostUnpaidPreFee(postClsTerm.getUnpaidPreFee());
        termLog.setPostUnpaidAmcFee(postClsTerm.getUnpaidAmcFee());

        // 优惠后值
        termLog.setPostCoupPrin(postClsTerm.getCoupPrin());
        termLog.setPostCoupInt(postClsTerm.getCoupInt());
        termLog.setPostCoupGuarFee(postClsTerm.getCoupGuarFee());
        termLog.setPostCoupAmcFee(postClsTerm.getCoupAmcFee());

        // 减免后值
        termLog.setPostWavPrin(postClsTerm.getWavPrin());
        termLog.setPostWavInt(postClsTerm.getWavInt());
        termLog.setPostWavGuarFee(postClsTerm.getWavGuaranteeFee());
        termLog.setPostWavPen(postClsTerm.getWavPen());
        termLog.setPostWavComp(postClsTerm.getWavComp());
        termLog.setPostWavLateFee(postClsTerm.getWavLateFee());

        // 调整后值
        termLog.setPostAdjPrin(postClsTerm.getAdjPrin());
        termLog.setPostAdjInt(postClsTerm.getAdjInt());
        termLog.setPostAdjGuarFee(postClsTerm.getAdjGuarFee());
        termLog.setPostAdjPen(postClsTerm.getAdjPen());
        termLog.setPostAdjComp(postClsTerm.getAdjComp());
        termLog.setPostAdjLateFee(postClsTerm.getAdjLateFee());
        termLog.setPostAdjPreFee(postClsTerm.getAdjPreFee());
        termLog.setPostAdjAmcFee(postClsTerm.getAdjAmcFee());

        // 退货后值
        termLog.setPostRefundPrin(postClsTerm.getRefundPrin());
        termLog.setPostRefundInt(postClsTerm.getRefundInt());
        termLog.setPostRefundGuarFee(postClsTerm.getRefundGuarFee());
        termLog.setPostRefundDepBal(postClsTerm.getReturnDepositBal());
        // 调整值赋值
        // 原始应还调整值
        termLog.setOrigSchdCompAdjust(adjustValue(termLog.getPostOrigSchdComp(), termLog.getPreOrigSchdComp()));
        termLog.setOrigSchdGuarFeeAdjust(
                adjustValue(termLog.getPostOrigSchdGuarFee(), termLog.getPreOrigSchdGuarFee()));
        termLog.setOrigSchdIntAdjust(adjustValue(termLog.getPostOrigSchdInt(), termLog.getPreOrigSchdInt()));
        termLog.setOrigSchdLateFeeAdjust(
                adjustValue(termLog.getPostOrigSchdLateFee(), termLog.getPreOrigSchdLateFee()));
        termLog.setOrigSchdPenAdjust(adjustValue(termLog.getPostOrigSchdPen(), termLog.getPreOrigSchdPen()));
        termLog.setOrigSchdPrinAdjust(adjustValue(termLog.getPostOrigSchdPrin(), termLog.getPreOrigSchdPrin()));
        termLog.setOrigSchdPreFeeAdjust(
                adjustValue(termLog.getPostOrigSchdPreFee(), termLog.getPreOrigSchdPreFee()));
        termLog.setOrigSchdAmcFeeAdjust(
                adjustValue(termLog.getPostOrigSchdAmcFee(), termLog.getPreOrigSchdAmcFee()));
        // 应还调整值
        termLog.setSchdTotalCompAdjust(adjustValue(termLog.getPostSchdTotalComp(), termLog.getPreSchdTotalComp()));
        termLog.setSchdTotalGuarFeeAdjust(
                adjustValue(termLog.getPostSchdTotalGuarFee(), termLog.getPreSchdTotalGuarFee()));
        termLog.setSchdTotalIntAdjust(adjustValue(termLog.getPostSchdTotalInt(), termLog.getPreSchdTotalInt()));
        termLog.setSchdTotalLateFeeAdjust(
                adjustValue(termLog.getPostSchdTotalLateFee(), termLog.getPreSchdTotalLateFee()));
        termLog.setSchdTotalPenAdjust(adjustValue(termLog.getPostSchdTotalPen(), termLog.getPreSchdTotalPen()));
        termLog.setSchdTotalPrinAdjust(adjustValue(termLog.getPostSchdTotalPrin(), termLog.getPreSchdTotalPrin()));
        termLog.setSchdTotalPreFeeAdjust(
                adjustValue(termLog.getPostSchdTotalPreFee(), termLog.getPreSchdTotalPreFee()));
        termLog.setSchdTotalAmcFeeAdjust(
                adjustValue(termLog.getPostSchdTotalAmcFee(), termLog.getPreSchdTotalAmcFee()));

        // 已还调整值
        termLog.setPaidCompAdjust(adjustValue(termLog.getPostPaidComp(), termLog.getPrePaidComp()));
        termLog.setPaidGuarFeeAdjust(adjustValue(termLog.getPostPaidGuaranteeFee(), termLog.getPrePaidGuarFee()));
        termLog.setPaidIntAdjust(adjustValue(termLog.getPostPaidInt(), termLog.getPrePaidInt()));
        termLog.setPaidLateFeeAdjust(adjustValue(termLog.getPostPaidLateFee(), termLog.getPrePaidLateFee()));
        termLog.setPaidPenAdjust(adjustValue(termLog.getPostPaidPen(), termLog.getPrePaidPen()));
        termLog.setPaidPrinAdjust(adjustValue(termLog.getPostPaidPrin(), termLog.getPrePaidPrin()));
        termLog.setPaidPreFeeAdjust(adjustValue(termLog.getPostPaidPreFee(), termLog.getPrePaidPreFee()));
        termLog.setPaidAmcFeeAdjust(adjustValue(termLog.getPostPaidAmcFee(), termLog.getPrePaidAmcFee()));

        // 未还调整值
        termLog.setUnpaidCompAdjust(adjustValue(termLog.getPostUnpaidComp(), termLog.getPreUnpaidComp()));
        termLog.setUnpaidGuarFeeAdjust(adjustValue(termLog.getPostUnpaidGuarFee(), termLog.getPreUnpaidGuarFee()));
        termLog.setUnpaidIntAdjust(adjustValue(termLog.getPostUnpaidInt(), termLog.getPreUnpaidInt()));
        termLog.setUnpaidLateFeeAdjust(adjustValue(termLog.getPostUnpaidLateFee(), termLog.getPreUnpaidLateFee()));
        termLog.setUnpaidPenAdjust(adjustValue(termLog.getPostUnpaidPen(), termLog.getPreUnpaidPen()));
        termLog.setUnpaidPrinAdjust(adjustValue(termLog.getPostUnpaidPrin(), termLog.getPreUnpaidPrin()));
        termLog.setUnpaidPreFeeAdjust(adjustValue(termLog.getPostUnpaidPreFee(), termLog.getPreUnpaidPreFee()));
        termLog.setUnpaidAmcFeeAdjust(adjustValue(termLog.getPostUnpaidAmcFee(), termLog.getPreUnpaidAmcFee()));
        // 优惠调整值
        termLog.setCoupCompAdjust(adjustValue(termLog.getPostCoupComp(), termLog.getPreCoupComp()));
        termLog.setCoupGuarFeeAdjust(adjustValue(termLog.getPostCoupGuarFee(), termLog.getPreCoupGuarFee()));
        termLog.setCoupIntAdjust(adjustValue(termLog.getPostCoupInt(), termLog.getPreCoupInt()));
        termLog.setCoupLateFeeAdjust(adjustValue(termLog.getPostCoupLateFee(), termLog.getPreCoupLateFee()));
        termLog.setCoupPenAdjust(adjustValue(termLog.getPostCoupPen(), termLog.getPreCoupPen()));
        termLog.setCoupPrinAdjust(adjustValue(termLog.getPostCoupPrin(), termLog.getPreCoupPrin()));
        termLog.setCoupPreFeeAdjust(adjustValue(termLog.getPostCoupPreFee(), termLog.getPreCoupPreFee()));
        termLog.setCoupAmcFeeAdjust(adjustValue(termLog.getPostCoupAmcFee(), termLog.getPreCoupAmcFee()));

        // 减免调整值
        termLog.setWavCompAdjust(adjustValue(termLog.getPostWavComp(), termLog.getPreWavComp()));
        termLog.setWavGuarFeeAdjust(adjustValue(termLog.getPostWavGuarFee(), termLog.getPreWavGuarFee()));
        termLog.setWavIntAdjust(adjustValue(termLog.getPostWavInt(), termLog.getPreWavInt()));
        termLog.setWavLateFeeAdjust(adjustValue(termLog.getPostWavLateFee(), termLog.getPreWavLateFee()));
        termLog.setWavPenAdjust(adjustValue(termLog.getPostWavPen(), termLog.getPreWavPen()));
        termLog.setWavPrinAdjust(adjustValue(termLog.getPostWavPrin(), termLog.getPreWavPrin()));
        termLog.setWavPreFeeAdjust(adjustValue(termLog.getPostWavPreFee(), termLog.getPreWavPreFee()));

        // 调整调整值
        termLog.setAdjCompAdjust(adjustValue(termLog.getPostAdjComp(), termLog.getPreAdjComp()));
        termLog.setAdjGuarFeeAdjust(adjustValue(termLog.getPostAdjGuarFee(), termLog.getPreAdjGuarFee()));
        termLog.setAdjIntAdjust(adjustValue(termLog.getPostAdjInt(), termLog.getPreAdjInt()));
        termLog.setAdjLateFeeAdjust(adjustValue(termLog.getPostAdjLateFee(), termLog.getPreAdjLateFee()));
        termLog.setAdjPenAdjust(adjustValue(termLog.getPostAdjPen(), termLog.getPreAdjPen()));
        termLog.setAdjPrinAdjust(adjustValue(termLog.getPostAdjPrin(), termLog.getPreAdjPrin()));
        termLog.setAdjPreFeeAdjust(adjustValue(termLog.getPostAdjPreFee(), termLog.getPreAdjPreFee()));
        termLog.setAdjAmcFeeAdjust(adjustValue(termLog.getPostAdjAmcFee(), termLog.getPreAdjAmcFee()));

        // 退货调整值
        termLog.setRefundCompAdjust(adjustValue(termLog.getPostRefundComp(), termLog.getPreRefundComp()));
        termLog.setRefundGuarFeeAdjust(adjustValue(termLog.getPostRefundGuarFee(), termLog.getPreRefundGuarFee()));
        termLog.setRefundIntAdjust(adjustValue(termLog.getPostRefundInt(), termLog.getPreRefundInt()));
        termLog.setRefundLateFeeAdjust(adjustValue(termLog.getPostRefundLateFee(), termLog.getPreRefundLateFee()));
        termLog.setRefundPenAdjust(adjustValue(termLog.getPostRefundPen(), termLog.getPreRefundPen()));
        termLog.setRefundPrinAdjust(adjustValue(termLog.getPostRefundPrin(), termLog.getPreRefundPrin()));
        termLog.setRefundPreFeeAdjust(adjustValue(termLog.getPostRefundPreFee(), termLog.getPreRefundPreFee()));
        termLog.setRefundDepBalAdjust(adjustValue(termLog.getPostRefundDepBal(), termLog.getPreRefundDepBal()));

        // 特殊交易map赋值
        if (null != filed) {
            if (AdjustType.TAG.equals(adjustType)) {
                termLog.setTagContent(filed.getTagContent());
                termLog.setTagTime(filed.getTagTime() == null ? new Date() : filed.getTagTime());
                termLog.setTagType(filed.getTagType());
                termLog.setBatchNo(filed.getBatchNo());
            }
            if (AdjustType.REPAY.equals(adjustType)) {
                termLog.setTermRepayAmt(filed.getAmount());
                // 还款渠道赋值
                termLog.setPayChannel(filed.getPayChannel());

                // if(map.get("warrantyFee") instanceof BigDecimal){
                // termLog.setPostCoupGuarFee((BigDecimal)map.get("warrantyFee"));//TODO
                // }
                // if(map.get("fee") instanceof BigDecimal){
                // termLog.setPostCoupInt((BigDecimal)map.get("fee"));//TODO
                // }
            }
            // if(AdjustType.REFUND.equals(adjustType)){
            // if(map.get("refundPrincipal") instanceof BigDecimal){
            // termLog.setRefundPrincipal((BigDecimal)map.get("refundPrincipal"));
            // }
            // if(map.get("refundFee") instanceof BigDecimal){
            // termLog.setRefundFee((BigDecimal)map.get("refundFee"));
            // }
            // if(map.get("refundWarrantyFee") instanceof BigDecimal){
            // termLog.setRefundWarrantyFee((BigDecimal)map.get("refundWarrantyFee"));
            // }
            // if(map.get("returnDepositBal") instanceof BigDecimal){
            // termLog.setReturnDepositBal((BigDecimal)map.get("returnDepositBal"));
            // }
            // }
            if (AdjustType.REPAY_REVERSE.equals(adjustType)) {
                termLog.setAdjustCouponFeeReverse(filed.getAdjustCouponFeeReverse());
                termLog.setAdjustCouponWarrantyFeeReverse(filed.getAdjustCouponWarrantyFeeReverse());
                // if(map.get("prepaymentFee") instanceof BigDecimal){
                // termLog.setPrePrepaymentFee(BigDecimal.ZERO);
                // termLog.setPostPrepaymentFee((BigDecimal)map.get("prepaymentFee"));
                // }
            }

        }

        if (AdjustType.EXTEND_STAGE.equals(adjustType)) {
            if (null == preClsTerm) {
                termLog.setIsExtend(Indicator.Y);
            } else {
                termLog.setIsExtend(Indicator.N);
            }
        }
        termLog.setUid(postClsTerm.getUid());
        rClsTermLog.save(termLog);
        return termLog;
    }


    /**
     * 重载记录分期日志方法
     * 增加分期扩展信息
     *
     @param preClsTerm preClsTerm
      * @param postClsTerm postClsTerm
     * @param adjustType adjustType
     * @param adjustId adjustId
     * @param filed filed
     * @param logUnionId logUnionId
     * @param preTermExt preTermExt
     * @param postTermExt postTermExt
     */
    public void generateTermLog(ClsTerm preClsTerm, ClsTerm postClsTerm, AdjustType adjustType, String adjustId,
                                TermLogSpecFiled filed, String logUnionId, ClsTermExt preTermExt, ClsTermExt postTermExt) {
        generateTermLogReturn(preClsTerm, postClsTerm, adjustType, adjustId, filed, logUnionId, preTermExt, postTermExt);
    }

    /**
     * 记录分期日志 带返回值
     * @param preClsTerm preClsTerm
     * @param postClsTerm postClsTerm
     * @param adjustType adjustType
     * @param adjustId adjustId
     * @param filed filed
     * @param logUnionId logUnionId
     * @param preTermExt preTermExt
     * @param postTermExt postTermExt
     * @return ClsTermLog,ClsTermExtLog
     */
    public Pair<ClsTermLog, ClsTermExtLog> generateTermLogReturn(ClsTerm preClsTerm, ClsTerm postClsTerm, AdjustType adjustType, String adjustId, TermLogSpecFiled filed, String logUnionId, ClsTermExt preTermExt, ClsTermExt postTermExt) {
        ClsTermLog termLog = new ClsTermLog();
        // 前值赋值
        if (null != preClsTerm) {
            termLog.setPreTermStatus(preClsTerm.getTermStatus());
            termLog.setPreOverdueStatus(preClsTerm.getOverDueStage());
            // 原始应还前值
            termLog.setPreOrigSchdComp(preClsTerm.getOrigSchdComp());
            termLog.setPreOrigSchdGuarFee(preClsTerm.getOrigSchdGuarFee());
            termLog.setPreOrigSchdInt(preClsTerm.getOrigSchdInt());
            termLog.setPreOrigSchdLateFee(preClsTerm.getOrigSchdLateFee());
            termLog.setPreOrigSchdPen(preClsTerm.getOrigSchdPen());
            termLog.setPreOrigSchdPrin(preClsTerm.getOrigSchdPrin());
            termLog.setPreOrigSchdPreFee(preClsTerm.getOrigSchdPreFee());
            termLog.setPreOrigSchdAmcFee(preClsTerm.getOrigSchdAmcFee());
            // 应还前值
            termLog.setPreSchdTotalPrin(preClsTerm.getSchdTotalPrin());
            termLog.setPreSchdTotalInt(preClsTerm.getSchdTotalInt());
            termLog.setPreSchdTotalGuarFee(preClsTerm.getSchdTotalGuarFee());
            termLog.setPreSchdTotalPen(preClsTerm.getSchdTotalPen());
            termLog.setPreSchdTotalLateFee(preClsTerm.getSchdTotalLateFee());
            termLog.setPreSchdTotalComp(preClsTerm.getSchdTotalComp());
            termLog.setPreSchdTotalPreFee(preClsTerm.getSchdTotalPreFee());
            termLog.setPreSchdTotalAmcFee(preClsTerm.getSchdTotalAmcFee());
            // 未还前值
            termLog.setPreUnpaidPrin(preClsTerm.getUnpaidPrin());
            termLog.setPreUnpaidInt(preClsTerm.getUnpaidInt());
            termLog.setPreUnpaidGuarFee(preClsTerm.getUnpaidGuarFee());
            termLog.setPreUnpaidPen(preClsTerm.getUnpaidPen());
            termLog.setPreUnpaidComp(preClsTerm.getUnpaidComp());
            termLog.setPreUnpaidLateFee(preClsTerm.getUnpaidLateFee());
            termLog.setPreUnpaidPreFee(preClsTerm.getUnpaidPreFee());
            termLog.setPreUnpaidAmcFee(preClsTerm.getUnpaidAmcFee());

            // 已还前值
            termLog.setPrePaidPrin(preClsTerm.getPaidPrin());
            termLog.setPrePaidInt(preClsTerm.getPaidInt());
            termLog.setPrePaidGuarFee(preClsTerm.getPaidGuaranteeFee());
            termLog.setPrePaidPen(preClsTerm.getPaidPen());
            termLog.setPrePaidComp(preClsTerm.getPaidComp());
            termLog.setPrePaidLateFee(preClsTerm.getPaidLateFee());
            termLog.setPrePaidPreFee(preClsTerm.getPaidPreFee());
            termLog.setPrePaidAmcFee(preClsTerm.getPaidAmcFee());

            // 优惠前值
            termLog.setPreCoupPrin(preClsTerm.getCoupPrin());
            termLog.setPreCoupInt(preClsTerm.getCoupInt());
            termLog.setPreCoupGuarFee(preClsTerm.getCoupGuarFee());
            termLog.setPreCoupAmcFee(preClsTerm.getCoupAmcFee());

            // 减免前值
            termLog.setPreWavPrin(preClsTerm.getWavPrin());
            termLog.setPreWavInt(preClsTerm.getWavInt());
            termLog.setPreWavGuarFee(preClsTerm.getWavGuaranteeFee());
            termLog.setPreWavPen(preClsTerm.getWavPen());
            termLog.setPreWavComp(preClsTerm.getWavComp());
            termLog.setPreWavLateFee(preClsTerm.getWavLateFee());

            // 调整前值
            termLog.setPreAdjPrin(preClsTerm.getAdjPrin());
            termLog.setPreAdjInt(preClsTerm.getAdjInt());
            termLog.setPreAdjGuarFee(preClsTerm.getAdjGuarFee());
            termLog.setPreAdjPen(preClsTerm.getAdjPen());
            termLog.setPreAdjComp(preClsTerm.getAdjComp());
            termLog.setPreAdjLateFee(preClsTerm.getAdjLateFee());
            termLog.setPreAdjPreFee(preClsTerm.getAdjPreFee());
            termLog.setPreAdjAmcFee(preClsTerm.getAdjAmcFee());

            // 退货前值
            termLog.setPreRefundPrin(preClsTerm.getRefundPrin());
            termLog.setPreRefundInt(preClsTerm.getRefundInt());
            termLog.setPreRefundGuarFee(preClsTerm.getRefundGuarFee());
            termLog.setPreRefundDepBal(preClsTerm.getReturnDepositBal());

            // 分期扩展信息前值
            if (preTermExt != null) {
                termLog.setPreSchdTotalRebateAmt(preTermExt.getSchdTotalRebateAmt());
                termLog.setPreRebatedAmt(preTermExt.getRebatedAmt());
                termLog.setPreSchdTotalRebatePrin(preTermExt.getSchdTotalRebatePrin());
                termLog.setPreRebatedPrin(preTermExt.getRebatedPrin());
                termLog.setPreSchdTotalRebateInt(preTermExt.getSchdTotalRebateInt());
                termLog.setPreRebatedInt(preTermExt.getRebatedInt());
                termLog.setPreSchdTotalRebateGuarFee(preTermExt.getSchdTotalRebateGuarFee());
                termLog.setPreRebatedGuarFee(preTermExt.getRebatedGuarFee());
                termLog.setPreSchdTotalRebatePreFee(preTermExt.getSchdTotalRebatePreFee());
                termLog.setPreRebatedPreFee(preTermExt.getRebatedPreFee());
                termLog.setPreSchdTotalRebateAmcFee(preTermExt.getSchdTotalRebateAmcFee());
                termLog.setPreRebatedAmcFee(preTermExt.getRebatedAmcFee());
            }

        }
        // 后值赋值
        termLog.setAdjustId(adjustId);
        termLog.setLogUnionId(logUnionId);
        termLog.setTermId(postClsTerm.getTermId());
        termLog.setTermNo(postClsTerm.getTermNo());
        termLog.setAdjustType(adjustType);
        termLog.setBillNo(postClsTerm.getBillNo());
        termLog.setPmtDueDate(postClsTerm.getPmtDueDate());
        termLog.setGraceDate(postClsTerm.getGraceDate());
        termLog.setPostTermStatus(postClsTerm.getTermStatus());
        termLog.setPostOverdueStatus(postClsTerm.getOverDueStage());
        termLog.setTransTime(new Date());// 交易时间--暂定字段
        termLog.setOverdueDays(postClsTerm.getOverdueDays());
        termLog.setPostDueBal(postClsTerm.getDueBal());

        // 原始应还后值
        termLog.setPostOrigSchdComp(postClsTerm.getOrigSchdComp());
        termLog.setPostOrigSchdGuarFee(postClsTerm.getOrigSchdGuarFee());
        termLog.setPostOrigSchdInt(postClsTerm.getOrigSchdInt());
        termLog.setPostOrigSchdLateFee(postClsTerm.getOrigSchdLateFee());
        termLog.setPostOrigSchdPen(postClsTerm.getOrigSchdPen());
        termLog.setPostOrigSchdPrin(postClsTerm.getOrigSchdPrin());
        termLog.setPostOrigSchdPreFee(postClsTerm.getOrigSchdPreFee());
        termLog.setPostOrigSchdAmcFee(postClsTerm.getOrigSchdAmcFee());
        // 应还后值
        termLog.setPostSchdTotalPrin(postClsTerm.getSchdTotalPrin());
        termLog.setPostSchdTotalInt(postClsTerm.getSchdTotalInt());
        termLog.setPostSchdTotalGuarFee(postClsTerm.getSchdTotalGuarFee());
        termLog.setPostSchdTotalPen(postClsTerm.getSchdTotalPen());
        termLog.setPostSchdTotalLateFee(postClsTerm.getSchdTotalLateFee());
        termLog.setPostSchdTotalComp(postClsTerm.getSchdTotalComp());
        termLog.setPostSchdTotalPreFee(postClsTerm.getSchdTotalPreFee());
        termLog.setPostSchdTotalAmcFee(postClsTerm.getSchdTotalAmcFee());

        // 已还后值
        termLog.setPostPaidPrin(postClsTerm.getPaidPrin());
        termLog.setPostPaidInt(postClsTerm.getPaidInt());
        termLog.setPostPaidGuaranteeFee(postClsTerm.getPaidGuaranteeFee());
        termLog.setPostPaidPen(postClsTerm.getPaidPen());
        termLog.setPostPaidComp(postClsTerm.getPaidComp());
        termLog.setPostPaidLateFee(postClsTerm.getPaidLateFee());
        termLog.setPostPaidPreFee(postClsTerm.getPaidPreFee());
        termLog.setPostPaidAmcFee(postClsTerm.getPaidAmcFee());

        // 未还后值
        termLog.setPostUnpaidPrin(postClsTerm.getUnpaidPrin());
        termLog.setPostUnpaidInt(postClsTerm.getUnpaidInt());
        termLog.setPostUnpaidGuarFee(postClsTerm.getUnpaidGuarFee());
        termLog.setPostUnpaidPen(postClsTerm.getUnpaidPen());
        termLog.setPostUnpaidComp(postClsTerm.getUnpaidComp());
        termLog.setPostUnpaidLateFee(postClsTerm.getUnpaidLateFee());
        termLog.setPostUnpaidPreFee(postClsTerm.getUnpaidPreFee());
        termLog.setPostUnpaidAmcFee(postClsTerm.getUnpaidAmcFee());

        // 优惠后值
        termLog.setPostCoupPrin(postClsTerm.getCoupPrin());
        termLog.setPostCoupInt(postClsTerm.getCoupInt());
        termLog.setPostCoupGuarFee(postClsTerm.getCoupGuarFee());
        termLog.setPostCoupAmcFee(postClsTerm.getCoupAmcFee());

        // 减免后值
        termLog.setPostWavPrin(postClsTerm.getWavPrin());
        termLog.setPostWavInt(postClsTerm.getWavInt());
        termLog.setPostWavGuarFee(postClsTerm.getWavGuaranteeFee());
        termLog.setPostWavPen(postClsTerm.getWavPen());
        termLog.setPostWavComp(postClsTerm.getWavComp());
        termLog.setPostWavLateFee(postClsTerm.getWavLateFee());

        // 调整后值
        termLog.setPostAdjPrin(postClsTerm.getAdjPrin());
        termLog.setPostAdjInt(postClsTerm.getAdjInt());
        termLog.setPostAdjGuarFee(postClsTerm.getAdjGuarFee());
        termLog.setPostAdjPen(postClsTerm.getAdjPen());
        termLog.setPostAdjComp(postClsTerm.getAdjComp());
        termLog.setPostAdjLateFee(postClsTerm.getAdjLateFee());
        termLog.setPostAdjPreFee(postClsTerm.getAdjPreFee());
        termLog.setPostAdjAmcFee(postClsTerm.getAdjAmcFee());

        // 退货后值
        termLog.setPostRefundPrin(postClsTerm.getRefundPrin());
        termLog.setPostRefundInt(postClsTerm.getRefundInt());
        termLog.setPostRefundGuarFee(postClsTerm.getRefundGuarFee());
        termLog.setPostRefundDepBal(postClsTerm.getReturnDepositBal());

        // 分期扩展信息后值
        if (postTermExt != null) {
            termLog.setPostSchdTotalRebateAmt(postTermExt.getSchdTotalRebateAmt());
            termLog.setPostRebatedAmt(postTermExt.getRebatedAmt());
            termLog.setPostSchdTotalRebatePrin(postTermExt.getSchdTotalRebatePrin());
            termLog.setPostRebatedPrin(postTermExt.getRebatedPrin());
            termLog.setPostSchdTotalRebateInt(postTermExt.getSchdTotalRebateInt());
            termLog.setPostRebatedInt(postTermExt.getRebatedInt());
            termLog.setPostSchdTotalRebateGuarFee(postTermExt.getSchdTotalRebateGuarFee());
            termLog.setPostRebatedGuarFee(postTermExt.getRebatedGuarFee());
            termLog.setPostSchdTotalRebatePreFee(postTermExt.getSchdTotalRebatePreFee());
            termLog.setPostRebatedPreFee(postTermExt.getRebatedPreFee());
            termLog.setPostSchdTotalRebateAmcFee(postTermExt.getSchdTotalRebateAmcFee());
            termLog.setPostRebatedAmcFee(postTermExt.getRebatedAmcFee());
        }

        // 调整值赋值
        // 原始应还调整值
        termLog.setOrigSchdCompAdjust(adjustValue(termLog.getPostOrigSchdComp(), termLog.getPreOrigSchdComp()));
        termLog.setOrigSchdGuarFeeAdjust(
                adjustValue(termLog.getPostOrigSchdGuarFee(), termLog.getPreOrigSchdGuarFee()));
        termLog.setOrigSchdIntAdjust(adjustValue(termLog.getPostOrigSchdInt(), termLog.getPreOrigSchdInt()));
        termLog.setOrigSchdLateFeeAdjust(
                adjustValue(termLog.getPostOrigSchdLateFee(), termLog.getPreOrigSchdLateFee()));
        termLog.setOrigSchdPenAdjust(adjustValue(termLog.getPostOrigSchdPen(), termLog.getPreOrigSchdPen()));
        termLog.setOrigSchdPrinAdjust(adjustValue(termLog.getPostOrigSchdPrin(), termLog.getPreOrigSchdPrin()));
        termLog.setOrigSchdPreFeeAdjust(
                adjustValue(termLog.getPostOrigSchdPreFee(), termLog.getPreOrigSchdPreFee()));
        termLog.setOrigSchdAmcFeeAdjust(
                adjustValue(termLog.getPostOrigSchdAmcFee(), termLog.getPreOrigSchdAmcFee()));
        // 应还调整值
        termLog.setSchdTotalCompAdjust(adjustValue(termLog.getPostSchdTotalComp(), termLog.getPreSchdTotalComp()));
        termLog.setSchdTotalGuarFeeAdjust(
                adjustValue(termLog.getPostSchdTotalGuarFee(), termLog.getPreSchdTotalGuarFee()));
        termLog.setSchdTotalIntAdjust(adjustValue(termLog.getPostSchdTotalInt(), termLog.getPreSchdTotalInt()));
        termLog.setSchdTotalLateFeeAdjust(
                adjustValue(termLog.getPostSchdTotalLateFee(), termLog.getPreSchdTotalLateFee()));
        termLog.setSchdTotalPenAdjust(adjustValue(termLog.getPostSchdTotalPen(), termLog.getPreSchdTotalPen()));
        termLog.setSchdTotalPrinAdjust(adjustValue(termLog.getPostSchdTotalPrin(), termLog.getPreSchdTotalPrin()));
        termLog.setSchdTotalPreFeeAdjust(
                adjustValue(termLog.getPostSchdTotalPreFee(), termLog.getPreSchdTotalPreFee()));
        termLog.setSchdTotalAmcFeeAdjust(
                adjustValue(termLog.getPostSchdTotalAmcFee(), termLog.getPreSchdTotalAmcFee()));

        // 已还调整值
        termLog.setPaidCompAdjust(adjustValue(termLog.getPostPaidComp(), termLog.getPrePaidComp()));
        termLog.setPaidGuarFeeAdjust(adjustValue(termLog.getPostPaidGuaranteeFee(), termLog.getPrePaidGuarFee()));
        termLog.setPaidIntAdjust(adjustValue(termLog.getPostPaidInt(), termLog.getPrePaidInt()));
        termLog.setPaidLateFeeAdjust(adjustValue(termLog.getPostPaidLateFee(), termLog.getPrePaidLateFee()));
        termLog.setPaidPenAdjust(adjustValue(termLog.getPostPaidPen(), termLog.getPrePaidPen()));
        termLog.setPaidPrinAdjust(adjustValue(termLog.getPostPaidPrin(), termLog.getPrePaidPrin()));
        termLog.setPaidPreFeeAdjust(adjustValue(termLog.getPostPaidPreFee(), termLog.getPrePaidPreFee()));
        termLog.setPaidAmcFeeAdjust(adjustValue(termLog.getPostPaidAmcFee(), termLog.getPrePaidAmcFee()));

        // 未还调整值
        termLog.setUnpaidCompAdjust(adjustValue(termLog.getPostUnpaidComp(), termLog.getPreUnpaidComp()));
        termLog.setUnpaidGuarFeeAdjust(adjustValue(termLog.getPostUnpaidGuarFee(), termLog.getPreUnpaidGuarFee()));
        termLog.setUnpaidIntAdjust(adjustValue(termLog.getPostUnpaidInt(), termLog.getPreUnpaidInt()));
        termLog.setUnpaidLateFeeAdjust(adjustValue(termLog.getPostUnpaidLateFee(), termLog.getPreUnpaidLateFee()));
        termLog.setUnpaidPenAdjust(adjustValue(termLog.getPostUnpaidPen(), termLog.getPreUnpaidPen()));
        termLog.setUnpaidPrinAdjust(adjustValue(termLog.getPostUnpaidPrin(), termLog.getPreUnpaidPrin()));
        termLog.setUnpaidPreFeeAdjust(adjustValue(termLog.getPostUnpaidPreFee(), termLog.getPreUnpaidPreFee()));
        termLog.setUnpaidAmcFeeAdjust(adjustValue(termLog.getPostUnpaidAmcFee(), termLog.getPreUnpaidAmcFee()));
        // 优惠调整值
        termLog.setCoupCompAdjust(adjustValue(termLog.getPostCoupComp(), termLog.getPreCoupComp()));
        termLog.setCoupGuarFeeAdjust(adjustValue(termLog.getPostCoupGuarFee(), termLog.getPreCoupGuarFee()));
        termLog.setCoupIntAdjust(adjustValue(termLog.getPostCoupInt(), termLog.getPreCoupInt()));
        termLog.setCoupLateFeeAdjust(adjustValue(termLog.getPostCoupLateFee(), termLog.getPreCoupLateFee()));
        termLog.setCoupPenAdjust(adjustValue(termLog.getPostCoupPen(), termLog.getPreCoupPen()));
        termLog.setCoupPrinAdjust(adjustValue(termLog.getPostCoupPrin(), termLog.getPreCoupPrin()));
        termLog.setCoupPreFeeAdjust(adjustValue(termLog.getPostCoupPreFee(), termLog.getPreCoupPreFee()));
        termLog.setCoupAmcFeeAdjust(adjustValue(termLog.getPostCoupAmcFee(), termLog.getPreCoupAmcFee()));

        // 减免调整值
        termLog.setWavCompAdjust(adjustValue(termLog.getPostWavComp(), termLog.getPreWavComp()));
        termLog.setWavGuarFeeAdjust(adjustValue(termLog.getPostWavGuarFee(), termLog.getPreWavGuarFee()));
        termLog.setWavIntAdjust(adjustValue(termLog.getPostWavInt(), termLog.getPreWavInt()));
        termLog.setWavLateFeeAdjust(adjustValue(termLog.getPostWavLateFee(), termLog.getPreWavLateFee()));
        termLog.setWavPenAdjust(adjustValue(termLog.getPostWavPen(), termLog.getPreWavPen()));
        termLog.setWavPrinAdjust(adjustValue(termLog.getPostWavPrin(), termLog.getPreWavPrin()));
        termLog.setWavPreFeeAdjust(adjustValue(termLog.getPostWavPreFee(), termLog.getPreWavPreFee()));

        // 调整调整值
        termLog.setAdjCompAdjust(adjustValue(termLog.getPostAdjComp(), termLog.getPreAdjComp()));
        termLog.setAdjGuarFeeAdjust(adjustValue(termLog.getPostAdjGuarFee(), termLog.getPreAdjGuarFee()));
        termLog.setAdjIntAdjust(adjustValue(termLog.getPostAdjInt(), termLog.getPreAdjInt()));
        termLog.setAdjLateFeeAdjust(adjustValue(termLog.getPostAdjLateFee(), termLog.getPreAdjLateFee()));
        termLog.setAdjPenAdjust(adjustValue(termLog.getPostAdjPen(), termLog.getPreAdjPen()));
        termLog.setAdjPrinAdjust(adjustValue(termLog.getPostAdjPrin(), termLog.getPreAdjPrin()));
        termLog.setAdjPreFeeAdjust(adjustValue(termLog.getPostAdjPreFee(), termLog.getPreAdjPreFee()));
        termLog.setAdjAmcFeeAdjust(adjustValue(termLog.getPostAdjAmcFee(), termLog.getPreAdjAmcFee()));

        // 退货调整值
        termLog.setRefundCompAdjust(adjustValue(termLog.getPostRefundComp(), termLog.getPreRefundComp()));
        termLog.setRefundGuarFeeAdjust(adjustValue(termLog.getPostRefundGuarFee(), termLog.getPreRefundGuarFee()));
        termLog.setRefundIntAdjust(adjustValue(termLog.getPostRefundInt(), termLog.getPreRefundInt()));
        termLog.setRefundLateFeeAdjust(adjustValue(termLog.getPostRefundLateFee(), termLog.getPreRefundLateFee()));
        termLog.setRefundPenAdjust(adjustValue(termLog.getPostRefundPen(), termLog.getPreRefundPen()));
        termLog.setRefundPrinAdjust(adjustValue(termLog.getPostRefundPrin(), termLog.getPreRefundPrin()));
        termLog.setRefundPreFeeAdjust(adjustValue(termLog.getPostRefundPreFee(), termLog.getPreRefundPreFee()));
        termLog.setRefundDepBalAdjust(adjustValue(termLog.getPostRefundDepBal(), termLog.getPreRefundDepBal()));

        // 分期扩展参数调整值
        if (preTermExt != null || postTermExt != null) {
            termLog.setSchdTotalRebateAmtAdj(adjustValue(termLog.getPostSchdTotalRebateAmt(), termLog.getPreSchdTotalRebateAmt()));
            termLog.setRebatedAmtAdj(adjustValue(termLog.getPostRebatedAmt(), termLog.getPreRebatedAmt()));
            termLog.setSchdTotalRebatePrinAdj(adjustValue(termLog.getPostSchdTotalRebatePrin(), termLog.getPreSchdTotalRebatePrin()));
            termLog.setRebatedPrinAdj(adjustValue(termLog.getPostRebatedPrin(), termLog.getPreRebatedPrin()));
            termLog.setSchdTotalRebateIntAdj(adjustValue(termLog.getPostSchdTotalRebateInt(), termLog.getPreSchdTotalRebateInt()));
            termLog.setRebatedIntAdj(adjustValue(termLog.getPostRebatedInt(), termLog.getPreRebatedInt()));
            termLog.setSchdTotalRebateGuarFeeAdj(adjustValue(termLog.getPostSchdTotalRebateGuarFee(), termLog.getPreSchdTotalRebateGuarFee()));
            termLog.setRebatedGuarFeeAdj(adjustValue(termLog.getPostRebatedGuarFee(), termLog.getPreRebatedGuarFee()));
            termLog.setSchdTotalRebatePreFeeAdj(adjustValue(termLog.getPostSchdTotalRebatePreFee(), termLog.getPreSchdTotalRebatePreFee()));
            termLog.setRebatedPreFeeAdj(adjustValue(termLog.getPostRebatedPreFee(), termLog.getPreRebatedPreFee()));
            termLog.setSchdTotalRebateAmcFeeAdj(adjustValue(termLog.getPostSchdTotalRebateAmcFee(), termLog.getPreSchdTotalRebateAmcFee()));
            termLog.setRebatedAmcFeeAdj(adjustValue(termLog.getPostRebatedAmcFee(), termLog.getPreRebatedAmcFee()));
        }

        // 特殊交易map赋值
        if (null != filed) {
            if (AdjustType.TAG.equals(adjustType)) {
                termLog.setTagContent(filed.getTagContent());
                termLog.setTagTime(filed.getTagTime() == null ? new Date() : filed.getTagTime());
                termLog.setTagType(filed.getTagType());
                termLog.setBatchNo(filed.getBatchNo());
            }
            if (AdjustType.REPAY.equals(adjustType)) {
                termLog.setTermRepayAmt(filed.getAmount());
                // 还款渠道赋值
                termLog.setPayChannel(filed.getPayChannel());
            }
            if (AdjustType.REPAY_REVERSE.equals(adjustType)) {
                termLog.setAdjustCouponFeeReverse(filed.getAdjustCouponFeeReverse());
                termLog.setAdjustCouponWarrantyFeeReverse(filed.getAdjustCouponWarrantyFeeReverse());
            }

        }

        if (AdjustType.EXTEND_STAGE.equals(adjustType)) {
            if (null == preClsTerm) {
                termLog.setIsExtend(Indicator.Y);
            } else {
                termLog.setIsExtend(Indicator.N);
            }
        }
        termLog.setUid(postClsTerm.getUid());
        rClsTermLog.save(termLog);
        // 生成cls_term_ext_log
        if (preTermExt != null || postTermExt != null) {
            ClsTermExtLog clsTermExtLog = new ClsTermExtLog();
            clsTermExtLog.setUid(termLog.getUid());
            clsTermExtLog.setBillNo(termLog.getBillNo());
            clsTermExtLog.setTermId(termLog.getTermId());
            clsTermExtLog.setAdjustType(termLog.getAdjustType().toString());
            clsTermExtLog.setAdjustId(termLog.getAdjustId());
            clsTermExtLog.setLogUnionId(termLog.getLogUnionId());
            // 分期扩展信息前值
            if (preTermExt != null) {
                clsTermExtLog.setPreSchdTotalGuarFeeIn(preTermExt.getSchdTotalGuarFeeIn());
                clsTermExtLog.setPreSchdTotalGuarFeeOut(preTermExt.getSchdTotalGuarFeeOut());
                clsTermExtLog.setPreCoupGuarFeeIn(preTermExt.getCoupGuarFeeIn());
                clsTermExtLog.setPreCoupGuarFeeOut(preTermExt.getCoupGuarFeeOut());
                clsTermExtLog.setPreUnpaidGuarFeeIn(preTermExt.getUnpaidGuarFeeIn());
                clsTermExtLog.setPreUnpaidGuarFeeOut(preTermExt.getUnpaidGuarFeeOut());
            }
            // 分期扩展信息后值
            if (postTermExt != null) {
                clsTermExtLog.setPostSchdTotalGuarFeeIn(postTermExt.getSchdTotalGuarFeeIn());
                clsTermExtLog.setPostSchdTotalGuarFeeOut(postTermExt.getSchdTotalGuarFeeOut());
                clsTermExtLog.setPostCoupGuarFeeIn(postTermExt.getCoupGuarFeeIn());
                clsTermExtLog.setPostCoupGuarFeeOut(postTermExt.getCoupGuarFeeOut());
                clsTermExtLog.setPostUnpaidGuarFeeIn(postTermExt.getUnpaidGuarFeeIn());
                clsTermExtLog.setPostUnpaidGuarFeeOut(postTermExt.getUnpaidGuarFeeOut());
                clsTermExtLog.setOrigSchdGuarFeeIn(postTermExt.getOrigSchdGuarFeeIn());
                clsTermExtLog.setOrigSchdGuarFeeOut(postTermExt.getOrigSchdGuarFeeOut());
            }
            rClsTermExtLog.save(clsTermExtLog);
            return Pair.of(termLog, clsTermExtLog);
        }
        return Pair.of(termLog, null);

    }

    /**
     * 保存子log
     *
     * @param subLogContexts 子logs上下文
     */
    public void saveSubLog(List<SubLogContext> subLogContexts) {
        if (CollectionUtils.isEmpty(subLogContexts)) {
            return;
        }
        // ~ 保存子借据log
        List<ClsSubLoanLog> subLoanLogs = subLogContexts.stream()
                .map(SubLogContext::getClsSubLoanLog)
                .collect(Collectors.toList());
        rClsSubLoanLog.saveAll(subLoanLogs);
        // ~ 保存子分期log
        subLogContexts.forEach(subLogContext -> {
            if (CollectionUtils.isNotEmpty(subLogContext.getSubTermLogs())) {
                rClsSubTermLog.saveAll(subLogContext.getSubTermLogs());
            }
        });
        // ~ 保存子分期extlog
        subLogContexts.forEach(subLogContext -> {
            if (CollectionUtils.isNotEmpty(subLogContext.getSubTermExtLogList())) {
                rClsSubTermExtLog.saveAll(subLogContext.getSubTermExtLogList());
            }
        });
    }

    /**
     * 生成子log
     *
     * @param clsTermLogs     clsTermLogs
     * @param loanLog        主log
     * @param preSubLoanMap  preSubLoanMap
     * @param postubLoanMap  postubLoanMap
     * @return 子log
     */
    public List<SubLogContext> generateLogs(ClsLoanLog loanLog,
                                            List<ClsTermLog> clsTermLogs,
                                            Map<String, ClsSubLoan> preSubLoanMap,
                                            Map<String, ClsSubLoan> postubLoanMap) {
        return this.generateLogs( loanLog,clsTermLogs, preSubLoanMap,
                postubLoanMap, null, null, null, null);

    }

    /**
     * 生成子log
     *
     * @param clsTermLogs     clsTermLogs
     * @param loanLog        主log
     * @param preSubLoanMap  preSubLoanMap
     * @param postubLoanMap  postubLoanMap
     * @param preSubTermMap  preSubTermMap
     * @param postSubTermMap postSubTermMap
     * @return 子log
     */
    public List<SubLogContext> generateLogs(ClsLoanLog loanLog,
                                            List<ClsTermLog> clsTermLogs,
                                            Map<String, ClsSubLoan> preSubLoanMap,
                                            Map<String, ClsSubLoan> postubLoanMap,
                                            Map<String, List<ClsSubTerm>> preSubTermMap,
                                            Map<String, List<ClsSubTerm>> postSubTermMap) {
        return this.generateLogs(loanLog, clsTermLogs,preSubLoanMap,
                postubLoanMap, preSubTermMap, postSubTermMap, null, null);

    }

    /**
     * 生成子log
     * @param loanLog        主log
     * @param clsTermLogs     clsTermLogs
     * @param preSubLoanMap  preSubLoanMap
     * @param postubLoanMap  postubLoanMap
     * @param preSubTermMap  preSubTermMap
     * @param postSubTermMap postSubTermMap
     * @return 子log
     */
    public List<SubLogContext> generateLogs(ClsLoanLog loanLog,List<ClsTermLog> clsTermLogs,
                                            Map<String, ClsSubLoan> preSubLoanMap,
                                            Map<String, ClsSubLoan> postubLoanMap,
                                            Map<String, List<ClsSubTerm>> preSubTermMap,
                                            Map<String, List<ClsSubTerm>> postSubTermMap,
                                            Map<String, List<ClsSubTermExt>> preSubTermExtMap,
                                            Map<String, List<ClsSubTermExt>> postSubTermExtMap) {
        if (MapUtils.isEmpty(postubLoanMap)) {
            return null;
        }
        return postubLoanMap.values().stream()
                .map(subLoan -> {
                    String logUnionId = UUID.randomUUID().toString();
                    // ~ 生成分期log
                    List<ClsSubTermLog> subTermLogs = this.generateClsSubTermLogList(subLoan.getSubBillNo(), loanLog.getAdjustType(),
                            logUnionId, loanLog.getAdjustId(), loanLog, clsTermLogs,preSubTermMap, postSubTermMap);
                    // ~ 生成子借据log
                    ClsSubLoanLog clsSubLoanLog = this.generateSubLoanLog(preSubLoanMap.get(subLoan.getSubBillNo()),
                            subLoan, loanLog.getAdjustType(), loanLog.getAdjustId(), logUnionId, loanLog, subTermLogs);
                    // ~ 生成子分期扩展log
                    List<ClsSubTermExtLog> clsSubTermExtLogs = this.generateClsSubTermExtLogList(subLoan.getSubBillNo(), loanLog.getAdjustType(),
                            logUnionId, loanLog.getAdjustId(), loanLog, clsTermLogs, preSubTermExtMap, postSubTermExtMap);

                    return new SubLogContext(clsSubLoanLog, subTermLogs, clsSubTermExtLogs);
                }).collect(Collectors.toList());
    }

    /**
     * 生成子合同日志
     *
     * @param subBillNo      子借据编号
     * @param adjustType     事件类型
     * @param adjustId       调整编号
     * @param logUnionId     日志关联编号
     * @param loanLog        主借据日志
     * @param preSubTermMap  原始子分期
     * @param postSubTermMap 新子分期
     * @return 子分期变更日志
     */
    public List<ClsSubTermLog> generateClsSubTermLogList(String subBillNo, AdjustType adjustType,
                                                         String logUnionId, String adjustId, ClsLoanLog loanLog,
                                                         List<ClsTermLog> clsTermLogs,
                                                         Map<String, List<ClsSubTerm>> preSubTermMap,
                                                         Map<String, List<ClsSubTerm>> postSubTermMap) {
        if (MapUtils.isEmpty(preSubTermMap)) {
            return Collections.emptyList();
        }
        Map<Integer, ClsSubTerm> preSubTerm = preSubTermMap.get(subBillNo).stream()
                .collect(Collectors.toMap(ClsSubTerm::getTermNo, Function.identity()));
        Map<Integer, ClsTermLog> clsTermLogMap = clsTermLogs.stream().collect(Collectors.toMap(ClsTermLog::getTermNo, Function.identity()));
        return postSubTermMap.get(subBillNo).stream()
                .filter(postSubTerm->Objects.nonNull(clsTermLogMap.get(postSubTerm.getTermNo())))
                .map(postSubTerm -> generateSubTermLog(preSubTerm.get(postSubTerm.getTermNo()), postSubTerm,
                        adjustType, adjustId, logUnionId, loanLog,clsTermLogMap.get(postSubTerm.getTermNo())))
                .collect(Collectors.toList());
    }

    /**
     * 生成子合同日志
     *
     * @param subBillNo      子借据编号
     * @param adjustType     事件类型
     * @param adjustId       调整编号
     * @param logUnionId     日志关联编号
     * @param loanLog        主借据日志
     * @param preSubTermMap  原始子分期
     * @param postSubTermMap 新子分期
     * @return 子分期变更日志
     */
    public List<ClsSubTermExtLog> generateClsSubTermExtLogList(String subBillNo, AdjustType adjustType,
                                                         String logUnionId, String adjustId, ClsLoanLog loanLog,
                                                         List<ClsTermLog> clsTermLogs,
                                                         Map<String, List<ClsSubTermExt>> preSubTermMap,
                                                         Map<String, List<ClsSubTermExt>> postSubTermMap) {
        if (MapUtils.isEmpty(postSubTermMap)) {
            return Collections.emptyList();
        }
        Map<Integer, ClsSubTermExt> preSubTerm = getTermExtMapBySubBillNo(subBillNo, preSubTermMap);
        Map<Integer, ClsTermLog> clsTermLogMap = clsTermLogs.stream().collect(Collectors.toMap(ClsTermLog::getTermNo, Function.identity()));
        return postSubTermMap.get(subBillNo).stream()
                .filter(postSubTerm->Objects.nonNull(clsTermLogMap.get(postSubTerm.getTermNo())))
                .map(postSubTerm -> generateSubTermExtLog(preSubTerm.get(postSubTerm.getTermNo()), postSubTerm,
                        adjustType, adjustId, logUnionId, loanLog,clsTermLogMap.get(postSubTerm.getTermNo())))
                .collect(Collectors.toList());
    }

    /**
     * 获取子分期扩展
     *
     * @param subBillNo      子借据编号
     * @param preSubTermMap  原始子分期
     * @return 子分期扩展
     */
    private static Map<Integer, ClsSubTermExt> getTermExtMapBySubBillNo(String subBillNo,
                                                                        Map<String, List<ClsSubTermExt>> preSubTermMap) {
        if(MapUtils.isEmpty(preSubTermMap)){
            return new HashMap<>();
        }
        return preSubTermMap.get(subBillNo).stream()
                .collect(Collectors.toMap(ClsSubTermExt::getTermNo, Function.identity()));
    }


    /**
     * 生成子贷款日志
     *
     * @param preSubLoan     旧子贷款
     * @param postSubLoan    新子贷款
     * @param adjustType     调整类型
     * @param adjustId       调整ID
     * @param logUnionId     日志联合ID
     * @param loanLog        日志
     * @param clsSubTermLogs 子贷款日志
     */
    public ClsSubLoanLog generateSubLoanLog(ClsSubLoan preSubLoan, ClsSubLoan postSubLoan, AdjustType adjustType,
                                            String adjustId, String logUnionId, ClsLoanLog loanLog,
                                            List<ClsSubTermLog> clsSubTermLogs) {
        ClsSubLoanLog subLoanLog = new ClsSubLoanLog();
        subLoanLog.setUid(postSubLoan.getUid());
        subLoanLog.setSubBillNo(postSubLoan.getSubBillNo());
        subLoanLog.setMainLogUnionId(loanLog.getLogUnionId());
        subLoanLog.setEventId(loanLog.getEventId());
        subLoanLog.setLogUnionId(logUnionId);
        subLoanLog.setAdjustId(adjustId);
        subLoanLog.setAdjustType(adjustType.name());
        subLoanLog.setAdjustStatus(AdjustStatus.F.name());
        subLoanLog.setBank(postSubLoan.getBank());
        subLoanLog.setAssetId(postSubLoan.getAssetId());
        subLoanLog.setChannel(loanLog.getChannel());
        subLoanLog.setInComeserial(loanLog.getInComeserial());
        subLoanLog.setTransDate(loanLog.getTransDate());
        subLoanLog.setPreSchRefundAmt(preSubLoan.getSchRefundAmt());
        subLoanLog.setPreTotRefundAmt(preSubLoan.getTotRefundAmt());
        subLoanLog.setPreTotCompensateRefund(preSubLoan.getTotCompensateRefund());
        subLoanLog.setPostSchRefundAmt(postSubLoan.getSchRefundAmt());
        subLoanLog.setPostTotRefundAmt(postSubLoan.getTotRefundAmt());
        subLoanLog.setPostTotCompensateRefund(postSubLoan.getTotCompensateRefund());
        if (CollectionUtils.isNotEmpty(clsSubTermLogs)) {
            int repayAmount = clsSubTermLogs.stream()
                    .mapToInt(clsSubTermLog -> DigitalUtils.nullIsZero(clsSubTermLog.getTermRepayAmt())).sum();
            subLoanLog.setRepayAmount(repayAmount);
            List<Integer> termNos = clsSubTermLogs.stream()
                    .map(ClsSubTermLog::getTermNo).collect(Collectors.toList());
            subLoanLog.setAdjustTerm(StringUtils.join(termNos, JOINT_FLAG));
        }
        return subLoanLog;
    }


    /**
     * 生成子期日志
     *
     * @param preSubTerm  变更前子分期
     * @param postSubTerm 变更后子分期
     * @param adjustType  调整类型
     * @param adjustId    调整ID
     * @param logUnionId  关联id
     * @param loanLog     主借据变更日志
     * @param clsTermLog  子期变更日志
     * @return 子期日志
     */
    private ClsSubTermLog generateSubTermLog(ClsSubTerm preSubTerm, ClsSubTerm postSubTerm, AdjustType adjustType,
                                             String adjustId, String logUnionId, ClsLoanLog loanLog,ClsTermLog clsTermLog) {
        ClsSubTermLog subTermLog = new ClsSubTermLog();
        subTermLog.setLogUnionId(logUnionId);
        subTermLog.setMainLogUnionId(loanLog.getLogUnionId());
        subTermLog.setAdjustId(adjustId);
        subTermLog.setUid(postSubTerm.getUid());
        subTermLog.setTermId(postSubTerm.getTermId());
        subTermLog.setTermNo(postSubTerm.getTermNo());
        subTermLog.setAdjustType(adjustType.name());
        subTermLog.setSubBillNo(postSubTerm.getSubBillNo());
        subTermLog.setPreOrigSchdPrin(preSubTerm.getOrigSchdPrin());
        subTermLog.setPostOrigSchdPrin(postSubTerm.getOrigSchdPrin());
        subTermLog.setOrigSchdPrinAdjust(adjustValue(postSubTerm.getOrigSchdPrin(), preSubTerm.getOrigSchdPrin()));
        subTermLog.setPreOrigSchdInt(preSubTerm.getOrigSchdInt());
        subTermLog.setPostOrigSchdInt(postSubTerm.getOrigSchdInt());
        subTermLog.setOrigSchdIntAdjust(adjustValue(postSubTerm.getOrigSchdInt(), preSubTerm.getOrigSchdInt()));
        subTermLog.setPreOrigSchdGuarFee(preSubTerm.getOrigSchdGuarFee());
        subTermLog.setPostOrigSchdGuarFee(postSubTerm.getOrigSchdGuarFee());
        subTermLog.setOrigSchdGuarFeeAdjust(adjustValue(postSubTerm.getOrigSchdGuarFee(), preSubTerm.getOrigSchdGuarFee()));
        subTermLog.setPreOrigSchdPen(preSubTerm.getOrigSchdPen());
        subTermLog.setPostOrigSchdPen(postSubTerm.getOrigSchdPen());
        subTermLog.setOrigSchdPenAdjust(adjustValue(postSubTerm.getOrigSchdPen(), preSubTerm.getOrigSchdPen()));
        subTermLog.setPreOrigSchdPreFee(preSubTerm.getOrigSchdPreFee());
        subTermLog.setPostOrigSchdPreFee(postSubTerm.getOrigSchdPreFee());
        subTermLog.setOrigSchdPreFeeAdjust(adjustValue(postSubTerm.getOrigSchdPreFee(), preSubTerm.getOrigSchdPreFee()));
        subTermLog.setPrePaidPrin(preSubTerm.getPaidPrin());
        subTermLog.setPostPaidPrin(postSubTerm.getPaidPrin());
        subTermLog.setPaidPrinAdjust(adjustValue(postSubTerm.getPaidPrin(), preSubTerm.getPaidPrin()));
        subTermLog.setPrePaidInt(preSubTerm.getPaidInt());
        subTermLog.setPostPaidInt(postSubTerm.getPaidInt());
        subTermLog.setPaidIntAdjust(adjustValue(postSubTerm.getPaidInt(), preSubTerm.getPaidInt()));
        subTermLog.setPrePaidPen(preSubTerm.getPaidPen());
        subTermLog.setPostPaidPen(postSubTerm.getPaidPen());
        subTermLog.setPaidPenAdjust(adjustValue(postSubTerm.getPaidPen(), preSubTerm.getPaidPen()));
        subTermLog.setPrePaidGuarFee(preSubTerm.getPaidGuaranteeFee());
        subTermLog.setPostPaidGuaranteeFee(postSubTerm.getPaidGuaranteeFee());
        subTermLog.setPaidGuarFeeAdjust(adjustValue(postSubTerm.getPaidGuaranteeFee(), preSubTerm.getPaidGuaranteeFee()));
        subTermLog.setPrePaidPreFee(preSubTerm.getPaidPreFee());
        subTermLog.setPostPaidPreFee(postSubTerm.getPaidPreFee());
        subTermLog.setPaidPreFeeAdjust(adjustValue(postSubTerm.getPaidPreFee(), preSubTerm.getPaidPreFee()));
        subTermLog.setPreSchdTotalPrin(preSubTerm.getSchdTotalPrin());
        subTermLog.setPostSchdTotalPrin(postSubTerm.getSchdTotalPrin());
        subTermLog.setSchdTotalPrinAdjust(adjustValue(postSubTerm.getSchdTotalPrin(), preSubTerm.getSchdTotalPrin()));
        subTermLog.setPreSchdTotalInt(preSubTerm.getSchdTotalInt());
        subTermLog.setPostSchdTotalInt(postSubTerm.getSchdTotalInt());
        subTermLog.setSchdTotalIntAdjust(adjustValue(postSubTerm.getSchdTotalInt(), preSubTerm.getSchdTotalInt()));
        subTermLog.setPreSchdTotalGuarFee(preSubTerm.getSchdTotalGuarFee());
        subTermLog.setPostSchdTotalGuarFee(postSubTerm.getSchdTotalGuarFee());
        subTermLog.setSchdTotalGuarFeeAdjust(adjustValue(postSubTerm.getSchdTotalGuarFee(), preSubTerm.getSchdTotalGuarFee()));
        subTermLog.setPreSchdTotalPen(preSubTerm.getSchdTotalPen());
        subTermLog.setPostSchdTotalPen(postSubTerm.getSchdTotalPen());
        subTermLog.setSchdTotalPenAdjust(adjustValue(postSubTerm.getSchdTotalPen(), preSubTerm.getSchdTotalPen()));
        subTermLog.setPreSchdTotalPreFee(preSubTerm.getSchdTotalPreFee());
        subTermLog.setPostSchdTotalPreFee(postSubTerm.getSchdTotalPreFee());
        subTermLog.setSchdTotalPreFeeAdjust(adjustValue(postSubTerm.getSchdTotalPreFee(), preSubTerm.getSchdTotalPreFee()));
        subTermLog.setPreUnpaidPrin(preSubTerm.getUnpaidPrin());
        subTermLog.setPostUnpaidPrin(postSubTerm.getUnpaidPrin());
        subTermLog.setUnpaidPrinAdjust(adjustValue(postSubTerm.getUnpaidPrin(), preSubTerm.getUnpaidPrin()));
        subTermLog.setPreUnpaidInt(preSubTerm.getUnpaidInt());
        subTermLog.setPostUnpaidInt(postSubTerm.getUnpaidInt());
        subTermLog.setUnpaidIntAdjust(adjustValue(postSubTerm.getUnpaidInt(), preSubTerm.getUnpaidInt()));
        subTermLog.setPreUnpaidGuarFee(preSubTerm.getUnpaidGuarFee());
        subTermLog.setPostUnpaidGuarFee(postSubTerm.getUnpaidGuarFee());
        subTermLog.setUnpaidGuarFeeAdjust(adjustValue(postSubTerm.getUnpaidGuarFee(), preSubTerm.getUnpaidGuarFee()));
        subTermLog.setPreUnpaidPen(preSubTerm.getUnpaidPen());
        subTermLog.setPostUnpaidPen(postSubTerm.getUnpaidPen());
        subTermLog.setUnpaidPenAdjust(adjustValue(postSubTerm.getUnpaidPen(), preSubTerm.getUnpaidPen()));
        subTermLog.setPreUnpaidPreFee(preSubTerm.getUnpaidPreFee());
        subTermLog.setPostUnpaidPreFee(postSubTerm.getUnpaidPreFee());
        subTermLog.setUnpaidPreFeeAdjust(adjustValue(postSubTerm.getUnpaidPreFee(), preSubTerm.getUnpaidPreFee()));

        if (AdjustType.REPAY_REVERSE.equals(adjustType)) {
            subTermLog.setAdjustCouponFeeReverse(adjustValue(preSubTerm.getCoupInt(), postSubTerm.getCoupInt()));
            subTermLog.setAdjustCouponWarrantyFeeReverse(adjustValue(preSubTerm.getCoupGuarFee(), postSubTerm.getCoupGuarFee()));
        }
        subTermLog.setTransTime(clsTermLog.getTransTime());
        subTermLog.setPreCoupPrin(preSubTerm.getCoupPrin());
        subTermLog.setPostCoupPrin(postSubTerm.getCoupPrin());
        subTermLog.setPreCoupInt(preSubTerm.getCoupInt());
        subTermLog.setPostCoupInt(postSubTerm.getCoupInt());
        subTermLog.setPreCoupGuarFee(preSubTerm.getCoupGuarFee());
        subTermLog.setPostCoupGuarFee(postSubTerm.getCoupGuarFee());
        subTermLog.setCoupPrinAdjust(adjustValue(postSubTerm.getCoupPrin(), preSubTerm.getCoupPrin()));
        subTermLog.setCoupIntAdjust(adjustValue(postSubTerm.getCoupInt(), preSubTerm.getCoupInt()));
        subTermLog.setCoupGuarFeeAdjust(adjustValue(postSubTerm.getCoupGuarFee(), preSubTerm.getCoupGuarFee()));
        subTermLog.setPreAdjPrin(preSubTerm.getAdjPrin());
        subTermLog.setPostAdjPrin(postSubTerm.getAdjPrin());
        subTermLog.setAdjPrinAdjust(adjustValue(postSubTerm.getAdjPrin(), preSubTerm.getAdjPrin()));
        subTermLog.setPreAdjInt(preSubTerm.getAdjInt());
        subTermLog.setPostAdjInt(postSubTerm.getAdjInt());
        subTermLog.setAdjIntAdjust(adjustValue(postSubTerm.getAdjInt(), preSubTerm.getAdjInt()));
        subTermLog.setPreAdjGuarFee(preSubTerm.getAdjGuarFee());
        subTermLog.setPostAdjGuarFee(postSubTerm.getAdjGuarFee());
        subTermLog.setAdjGuarFeeAdjust(adjustValue(postSubTerm.getAdjGuarFee(), preSubTerm.getAdjGuarFee()));
        subTermLog.setPreAdjPen(preSubTerm.getAdjPen());
        subTermLog.setPostAdjPen(postSubTerm.getAdjPen());
        subTermLog.setAdjPenAdjust(adjustValue(postSubTerm.getAdjPen(), preSubTerm.getAdjPen()));
        subTermLog.setPreAdjPreFee(preSubTerm.getAdjPreFee());
        subTermLog.setPostAdjPreFee(postSubTerm.getAdjPreFee());
        subTermLog.setAdjPreFeeAdjust(adjustValue(postSubTerm.getAdjPreFee(), preSubTerm.getAdjPreFee()));
        subTermLog.setLogId(UUID.randomUUID().toString());

        if (AdjustType.REPAY.equals(adjustType)) {
            subTermLog.setTermRepayAmt(CalculateAmount.getRepayAmount(subTermLog));
        }
        return subTermLog;

    }

    /**
     * 生成子期日志
     *
     * @param preSubTerm  变更前子分期
     * @param postSubTerm 变更后子分期
     * @param adjustType  调整类型
     * @param adjustId    调整ID
     * @param logUnionId  关联id
     * @param loanLog     主借据变更日志
     * @param clsTermLog  子期变更日志
     * @return 子期日志
     */
    private ClsSubTermExtLog generateSubTermExtLog(ClsSubTermExt preSubTerm, ClsSubTermExt postSubTerm, AdjustType adjustType,
                                             String adjustId, String logUnionId, ClsLoanLog loanLog,ClsTermLog clsTermLog) {
        ClsSubTermExtLog subTermExtLog = new ClsSubTermExtLog();
        subTermExtLog.setLogId(UUID.randomUUID().toString());
        subTermExtLog.setUid(postSubTerm.getUid());
        subTermExtLog.setSubBillNo(postSubTerm.getSubBillNo());
        subTermExtLog.setTermId(postSubTerm.getTermId());
        subTermExtLog.setTermNo(postSubTerm.getTermNo());
        subTermExtLog.setMainLogUnionId(loanLog.getLogUnionId());
        subTermExtLog.setLogUnionId(logUnionId);
        subTermExtLog.setAdjustId(adjustId);
        subTermExtLog.setAdjustType(adjustType.name());
        if(Objects.nonNull(preSubTerm)){
            subTermExtLog.setPreOriginRebatePrin(preSubTerm.getOriginRebatePrin());
            subTermExtLog.setPreOriginRebateInt(preSubTerm.getOriginRebateInt());
            subTermExtLog.setPreOriginRebateGuarFee(preSubTerm.getOriginRebateGuarFee());
            subTermExtLog.setPreOriginRebatePreFee(preSubTerm.getOriginRebatePreFee());
            subTermExtLog.setPreOriginRebateAmt(preSubTerm.getOriginRebateAmt());
            subTermExtLog.setPreSchdTotalRebatePrin(preSubTerm.getSchdTotalRebatePrin());
            subTermExtLog.setPreSchdTotalRebateInt(preSubTerm.getSchdTotalRebateInt());
            subTermExtLog.setPreSchdTotalRebateGuarFee(preSubTerm.getSchdTotalRebateGuarFee());
            subTermExtLog.setPreSchdTotalRebatePreFee(preSubTerm.getSchdTotalRebatePreFee());
            subTermExtLog.setPreSchdTotalRebateAmt(preSubTerm.getSchdTotalRebateAmt());
            subTermExtLog.setPreRebatedPrin(preSubTerm.getRebatedPrin());
            subTermExtLog.setPreRebatedInt(preSubTerm.getRebatedInt());
            subTermExtLog.setPreRebatedGuarFee(preSubTerm.getRebatedGuarFee());
            subTermExtLog.setPreRebatedPreFee(preSubTerm.getRebatedPreFee());
            subTermExtLog.setPreRebatedAmt(preSubTerm.getRebatedAmt());
        }
        subTermExtLog.setPostOriginRebatePrin(postSubTerm.getOriginRebatePrin());
        subTermExtLog.setPostOriginRebateInt(postSubTerm.getOriginRebateInt());
        subTermExtLog.setPostOriginRebateGuarFee(postSubTerm.getOriginRebateGuarFee());
        subTermExtLog.setPostOriginRebatePreFee(postSubTerm.getOriginRebatePreFee());
        subTermExtLog.setPostOriginRebateAmt(postSubTerm.getOriginRebateAmt());
        subTermExtLog.setPostSchdTotalRebatePrin(postSubTerm.getSchdTotalRebatePrin());
        subTermExtLog.setPostSchdTotalRebateInt(postSubTerm.getSchdTotalRebateInt());
        subTermExtLog.setPostSchdTotalRebateGuarFee(postSubTerm.getSchdTotalRebateGuarFee());
        subTermExtLog.setPostSchdTotalRebatePreFee(postSubTerm.getSchdTotalRebatePreFee());
        subTermExtLog.setPostSchdTotalRebateAmt(postSubTerm.getSchdTotalRebateAmt());
        subTermExtLog.setPostRebatedPrin(postSubTerm.getRebatedPrin());
        subTermExtLog.setPostRebatedInt(postSubTerm.getRebatedInt());
        subTermExtLog.setPostRebatedGuarFee(postSubTerm.getRebatedGuarFee());
        subTermExtLog.setPostRebatedPreFee(postSubTerm.getRebatedPreFee());
        subTermExtLog.setPostRebatedAmt(postSubTerm.getRebatedAmt());
        return subTermExtLog;

    }


    /**
     * BigDecimal转Integer
     */
    public BigDecimal bigD2Int(BigDecimal bigDecimal) {
        BigDecimal inte = BigDecimal.ZERO;
        if (null == bigDecimal) {
            return inte;
        }
        return bigDecimal;
    }

    /**
     * 计算调账调账值
     *
     * @param pre
     * @param post
     */
    public BigDecimal adjustValue(BigDecimal post, BigDecimal pre) {
        BigDecimal preint = bigD2Int(pre);
        BigDecimal postint = bigD2Int(post);
        return postint.subtract(preint).setScale(0);
    }

    /**
     * 计算调账调账值
     *
     * @param pre
     * @param post
     */
    public int adjustValue(Integer post, Integer pre) {
        return ObjectUtils.defaultIfNull(post, 0) - ObjectUtils.defaultIfNull(pre, 0);
    }

    /**
     * 更新分期记录扩信息
     *
     * @param preTermExt
     * @param postTermExt
     */
    public void updateTermExt(ClsTermLog clsTermLog, ClsTermExt preTermExt, ClsTermExt postTermExt) {

        if (preTermExt != null) {

        }
    }

}
