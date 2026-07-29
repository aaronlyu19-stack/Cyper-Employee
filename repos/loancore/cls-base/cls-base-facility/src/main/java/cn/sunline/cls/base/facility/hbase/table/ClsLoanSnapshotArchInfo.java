package cn.sunline.cls.base.facility.hbase.table;

import cn.caijiajia.hbase.starter.annotation.HbaseColumn;
import cn.caijiajia.hbase.starter.annotation.HbaseTable;
import cn.sunline.cls.infrastructure.shared.model.*;


/**
 * 订单分期计划快照归档明细
 */
@HbaseTable(name = "cls_loan_snapshot_arch_info", schema = "ossplus", uniqueFamily = "f")
public class ClsLoanSnapshotArchInfo {

    public static final String FAMILY = "f";
    public static final String BILL_COULUM = "bill_no";

    @HbaseColumn(name = "bill_no", family = "f")
    private String billNo;
    /**
     * 订单快照表
     */
    @HbaseColumn(name = "cls_loan_snapshot", family = "f")
    private ClsLoanSnapshot clsLoanSnapshot;

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public ClsLoanSnapshot getClsLoanSnapshot() {
        return clsLoanSnapshot;
    }

    public void setClsLoanSnapshot(ClsLoanSnapshot clsLoanSnapshot) {
        this.clsLoanSnapshot = clsLoanSnapshot;
    }
}