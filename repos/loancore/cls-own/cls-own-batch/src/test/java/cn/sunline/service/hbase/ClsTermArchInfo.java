package cn.sunline.service.hbase;

import cn.caijiajia.hbase.starter.annotation.HbaseColumn;
import cn.caijiajia.hbase.starter.annotation.HbaseTable;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;


/**
 * 分期归档明细
 */
@HbaseTable(name = "cls_term_arch_info",schema = "ossplus",uniqueFamily = "f")
public class ClsTermArchInfo {

    @HbaseColumn(name = "term_id",family = "f")
    private String termId;
    @HbaseColumn(name = "bill_no",family = "f")
    private String billNo;
    @HbaseColumn(name = "uid",family = "f")
    private String uid;
    @HbaseColumn(name = "cus_order_no",family = "f")
    private String cusOrderNo;
    @HbaseColumn(name = "cls_loan",family = "f")
    private ClsLoan clsLoan;
    @HbaseColumn(name = "cls_loan_tag",family = "f")
    private ClsLoanTag clsLoanTag;
    @HbaseColumn(name = "cls_term",family = "f")
    private ClsTerm clsTerm;

    public String getTermId() {
        return termId;
    }

    public void setTermId(String termId) {
        this.termId = termId;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getCusOrderNo() {
        return cusOrderNo;
    }

    public void setCusOrderNo(String cusOrderNo) {
        this.cusOrderNo = cusOrderNo;
    }

    public ClsLoan getClsLoan() {
        return clsLoan;
    }

    public void setClsLoan(ClsLoan clsLoan) {
        this.clsLoan = clsLoan;
    }

    public ClsTerm getClsTerm() {
        return clsTerm;
    }

    public void setClsTerm(ClsTerm clsTerm) {
        this.clsTerm = clsTerm;
    }

    public ClsLoanTag getClsLoanTag() {
        return clsLoanTag;
    }

    public void setClsLoanTag(ClsLoanTag clsLoanTag) {
        this.clsLoanTag = clsLoanTag;
    }
}