package cn.sunline.cls.own.batch.datafix.impl;

import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.infrastructure.server.repos.*;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.datafix.IDataFixService;
import cn.sunline.cls.own.batch.datamigrate.DataMigrateTaskService;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateDetailStatus;
import cn.sunline.cls.own.batch.datamigrate.exception.DataMigrateException;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * <pre>
 * 表uid修复
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/30
 */
@Service
public class TableUidFixService implements IDataFixService {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;
    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private RClsLoanExt rClsLoanExt;
    @Autowired
    private RClsLoanTag rClsLoanTag;
    @Autowired
    private RClsTermTag rClsTermTag;
    @Autowired
    private RClsLedgerSeq rClsLedgerSeq;
    @Autowired
    private RClsReturnFlow rClsReturnFlow;
    @Autowired
    private RClsRefundFlow rClsRefundFlow;
    @Autowired
    private RClsTxnAdjReg rClsTxnAdjReg;
    @Autowired
    private ROfflineRepayReserveDetail offlineRepayReserveDetail;

    private QClsLoan qClsLoan = QClsLoan.clsLoan;
    private QClsLoanExt qClsLoanExt = QClsLoanExt.clsLoanExt;
    private QClsLoanTag qClsLoanTag = QClsLoanTag.clsLoanTag;
    private QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;
    private QClsLedgerSeq qClsLedgerSeq = QClsLedgerSeq.clsLedgerSeq;
    private QClsReturnFlow qClsReturnFlow = QClsReturnFlow.clsReturnFlow;
    private QClsRefundFlow qClsRefundFlow = QClsRefundFlow.clsRefundFlow;
    private QClsTxnAdjReg qClsTxnAdjReg = QClsTxnAdjReg.clsTxnAdjReg;
    private QOfflineRepayReserveDetail qOfflineRepayReserveDetail = QOfflineRepayReserveDetail.offlineRepayReserveDetail;

    @Override
    public void doFix(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                String billNo = detail.getBizKey();
                // 订单uid修复数据
                this.process(billNo);

                // 更新归档任务明细状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            } catch (DataMigrateException e) {
                log.warn("fixUid error", e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            }
        });
    }

    /**
     * 修复表无uid
     * cls_ledger_seq
     * cls_loan_ext
     * cls_refund_flow
     * cls_return_flow
     * cls_txn_adj_reg
     * offline_repay_reserve_detail
     * cls_term_tag
     * cls_loan_tag
     *
     * @param billNo 订单号
     */
    private void process(String billNo) {
        ClsLoan clsLoan = new JPAQueryFactory(clsEm).selectFrom(qClsLoan).where(qClsLoan.billNo.eq(billNo)).fetchFirst();
        if (clsLoan == null) {
            log.warn("loan {} not exist", billNo);
            return;
        }
        String uid = clsLoan.getUid();
        // 修复clsLoanExt
        List<ClsLoanExt> clsLoanExts = new JPAQueryFactory(clsEm).selectFrom(qClsLoanExt).where(qClsLoanExt.billNo.eq(billNo)).fetch();
        if (CollectionUtils.isNotEmpty(clsLoanExts)) {
            clsLoanExts.stream()
                    .filter(clsLoanExt -> StringUtils.isEmpty(clsLoanExt.getUid()))
                    .forEach(clsLoanExt -> {
                        clsLoanExt.setUid(uid);
                        rClsLoanExt.save(clsLoanExt);
                    });
        }
        // 修复ClsLoanTag
        List<ClsLoanTag> clsLoanTags = new JPAQueryFactory(clsEm).selectFrom(qClsLoanTag).where(qClsLoanTag.billNo.eq(billNo)).fetch();
        if (CollectionUtils.isNotEmpty(clsLoanTags)) {
            clsLoanTags.stream()
                    .filter(clsLoanTag -> StringUtils.isEmpty(clsLoanTag.getUid()))
                    .forEach(clsLoanTag -> {
                        clsLoanTag.setUid(uid);
                        rClsLoanTag.save(clsLoanTag);
                    });
        }
        // 修复ClsTermTag
        List<ClsTermTag> clsTermTags = new JPAQueryFactory(clsEm).selectFrom(qClsTermTag).where(qClsTermTag.billNo.eq(billNo)).fetch();
        if (CollectionUtils.isNotEmpty(clsTermTags)) {
            clsTermTags.stream()
                    .filter(clsTermTag -> StringUtils.isEmpty(clsTermTag.getUid()))
                    .forEach(clsTermTag -> {
                        clsTermTag.setUid(uid);
                        rClsTermTag.save(clsTermTag);
                    });
        }
        // 修复ClsLedgerSeq
        List<ClsLedgerSeq> clsLedgerSeqs = new JPAQueryFactory(clsEm).selectFrom(qClsLedgerSeq).where(qClsLedgerSeq.billNo.eq(billNo)).fetch();
        if (CollectionUtils.isNotEmpty(clsLedgerSeqs)) {
            clsLedgerSeqs.stream()
                    .filter(clsLedgerSeq -> StringUtils.isEmpty(clsLedgerSeq.getUid()))
                    .forEach(clsLedgerSeq -> {
                        clsLedgerSeq.setUid(uid);
                        rClsLedgerSeq.save(clsLedgerSeq);
                    });
        }
        // 修复ClsReturnFlow
        List<ClsReturnFlow> clsReturnFlows = new JPAQueryFactory(clsEm).selectFrom(qClsReturnFlow).where(qClsReturnFlow.billNo.eq(billNo)).fetch();
        if (CollectionUtils.isNotEmpty(clsReturnFlows)) {
            clsReturnFlows.stream()
                    .filter(clsReturnFlow -> StringUtils.isEmpty(clsReturnFlow.getUid()))
                    .forEach(clsReturnFlow -> {
                        clsReturnFlow.setUid(uid);
                        rClsReturnFlow.save(clsReturnFlow);
                    });
        }
        // 修复ClsRefundFlow
        List<ClsRefundFlow> clsRefundFlows = new JPAQueryFactory(clsEm).selectFrom(qClsRefundFlow).where(qClsRefundFlow.billNo.eq(billNo)).fetch();
        if (CollectionUtils.isNotEmpty(clsRefundFlows)) {
            clsRefundFlows.stream()
                    .filter(clsRefundFlow -> StringUtils.isEmpty(clsRefundFlow.getUid()))
                    .forEach(clsRefundFlow -> {
                        clsRefundFlow.setUid(uid);
                        rClsRefundFlow.save(clsRefundFlow);
                    });
        }
        // 修复ClsTxnAdjReg
        List<ClsTxnAdjReg> clsTxnAdjRegs = new JPAQueryFactory(clsEm).selectFrom(qClsTxnAdjReg).where(qClsTxnAdjReg.billNo.eq(billNo)).fetch();
        if (CollectionUtils.isNotEmpty(clsTxnAdjRegs)) {
            clsTxnAdjRegs.stream()
                    .filter(clsTxnAdjReg -> StringUtils.isEmpty(clsTxnAdjReg.getUid()))
                    .forEach(clsTxnAdjReg -> {
                        clsTxnAdjReg.setUid(uid);
                        rClsTxnAdjReg.save(clsTxnAdjReg);
                    });
        }
        // 修复OfflineRepayReserveDetail
        List<OfflineRepayReserveDetail> offlineRepayReserveDetails = new JPAQueryFactory(clsEm).selectFrom(qOfflineRepayReserveDetail).where(qOfflineRepayReserveDetail.billNo.eq(billNo)).fetch();
        if (CollectionUtils.isNotEmpty(offlineRepayReserveDetails)) {
            offlineRepayReserveDetails.stream()
                    .filter(reserveDetail -> StringUtils.isEmpty(reserveDetail.getUid()))
                    .forEach(reserveDetail -> {
                        reserveDetail.setUid(uid);
                        offlineRepayReserveDetail.save(reserveDetail);
                    });
        }
    }

}
