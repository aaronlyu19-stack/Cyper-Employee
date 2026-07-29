package cn.sunline.cls.own.batch.datamigrate.arch;

import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.base.facility.hbase.HbaseService;
import cn.sunline.cls.base.facility.hbase.table.ClsLoanSnapshotArchInfo;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.datamigrate.DataMigrateTaskService;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateDetailStatus;
import cn.sunline.cls.own.batch.datamigrate.exception.DataMigrateException;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * <pre>
 * 订单快照归档服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/8/17
 */
@Service
public class LoanSnapshotArchService {
    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;
    @Autowired
    private HbaseService hbaseService;
    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    private final QClsLoan qClsLoan = QClsLoan.clsLoan;
    private final QClsLoanSnapshot qClsLoanSnapshot = QClsLoanSnapshot.clsLoanSnapshot;

    /**
     * 归档订单快照
     *
     * @param dataMigrateDetail
     */
    public void archLoanSnapshot(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                String billNo = detail.getBizKey();
                // 获取订单快照归档数据
                ClsLoanSnapshotArchInfo loanSnapshotArchInfo = this.getLoanSnapshotArchData(billNo);
                // 归档数据
                this.archData(billNo, loanSnapshotArchInfo);
                // 更新归档任务明细状态
                detail.setHandleStatus(DataMigrateDetailStatus.SYNC.name());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            } catch (DataMigrateException e) {
                log.warn("archLoanInfo error", e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            }
        });
    }

    /**
     * 删除订单快照
     *
     * @param dataMigrateDetail
     */
    public void deleteLoanSnapshot(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                String billNo = detail.getBizKey();
                // 校验订单数据已归档到hbase
                this.checkArchData(billNo);
                // 删除订单快照数据
                new JPAQueryFactory(clsEm).delete(qClsLoanSnapshot).where(qClsLoanSnapshot.billNo.eq(billNo)).execute();
                // 更新归档任务明细状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            } catch (DataMigrateException e) {
                log.warn("deleteLoanInfo error", e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            }
        });
    }

    /**
     * 校验订单是否已归档
     *
     * @param billNo
     */
    private void checkArchData(String billNo) {
        ClsLoanSnapshotArchInfo archInfo = hbaseService.getByRowKey(billNo, ClsLoanSnapshotArchInfo.class);
        if (archInfo == null) {
            throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s delete archLoan error by loan not arch", billNo));
        }
    }

    /**
     * 归档数据
     * 先查询是否已归档
     * 没有归档则保存数据
     *
     * @param billNo
     * @param loanSnapshotArchInfo
     */
    private void archData(String billNo, ClsLoanSnapshotArchInfo loanSnapshotArchInfo) {
        ClsLoanSnapshotArchInfo archInfo = hbaseService.getByRowKey(billNo, ClsLoanSnapshotArchInfo.class);
        if (archInfo == null) {
            try {
                hbaseService.saveByRowKey(billNo, loanSnapshotArchInfo);
            } catch (Exception e) {
                log.error("archData save hbase error", e);
                throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                        String.format("%s archData save hbase error by loan", billNo));
            }
        }
    }

    /**
     * 构建订单快照归档对象
     *
     * @param billNo
     * @return
     */
    private ClsLoanSnapshotArchInfo getLoanSnapshotArchData(String billNo) {
        ClsLoanSnapshotArchInfo loanSnapshotArchInfo = new ClsLoanSnapshotArchInfo();
        loanSnapshotArchInfo.setBillNo(billNo);
        // 校验订单快照存在
        ClsLoanSnapshot clsLoanSnapshot = new JPAQueryFactory(clsEm).selectFrom(qClsLoanSnapshot).where(qClsLoanSnapshot.billNo.eq(billNo)).fetchFirst();
        if (clsLoanSnapshot == null) {
            throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoanSnapshot error by cant loanSnapshot is null", billNo));
        }
        // 校验订单状态是终态
        ClsLoan clsLoan = new JPAQueryFactory(clsEm).selectFrom(qClsLoan).where(qClsLoan.billNo.eq(billNo)).fetchFirst();
        if (clsLoan == null) {
            throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoanSnapshot error by cant loan is null", billNo));
        }
        if (!clsLoan.getLoanStatus().isEnd()) {
            throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoanSnapshot error by not support  un_settle loan", billNo));
        }
        loanSnapshotArchInfo.setClsLoanSnapshot(clsLoanSnapshot);
        return loanSnapshotArchInfo;
    }
}
