package cn.sunline.cls.base.facility.hbase.table;

import cn.caijiajia.hbase.starter.annotation.HbaseColumn;
import cn.caijiajia.hbase.starter.annotation.HbaseTable;
import cn.sunline.cls.infrastructure.shared.model.*;


/**
 * 分期归档明细
 */
@HbaseTable(name = "cls_term_arch_info", schema = "ossplus", uniqueFamily = "f")
public class ClsTermArchInfo {

    public static final String TABLE_NAME = "ossplus:cls_term_arch_info";
    public static final String FAMILY = "f";
    public static final String BILL_COULUM = "bill_no";
    public static final String UID_COULUM = "uid";
    public static final String CUS_ORDER_NO_COULUM = "cus_order_no";

    @HbaseColumn(name = "term_id", family = "f")
    private String termId;
    @HbaseColumn(name = "bill_no", family = "f")
    private String billNo;
    @HbaseColumn(name = "uid", family = "f")
    private String uid;
    @HbaseColumn(name = "cus_order_no", family = "f")
    private String cusOrderNo;
    /**
     * 订单表
     */
    @HbaseColumn(name = "cls_loan", family = "f")
    private ClsLoan clsLoan;
    /**
     * 订单表注册表
     */
    @HbaseColumn(name = "cls_loan_reg", family = "f")
    private ClsLoanReg clsLoanReg;
    /**
     * 订单定义表
     */
    @HbaseColumn(name = "cls_loan_def", family = "f")
    private ClsLoanDef clsLoanDef;
    /**
     * 借款账户表
     */
    @HbaseColumn(name = "cls_loan_acct", family = "f")
    private ClsLoanAcct clsLoanAcct;
    /**
     * 订单标签表
     */
    @HbaseColumn(name = "cls_loan_tag", family = "f")
    private ClsLoanTag clsLoanTag;
    /**
     * 订单扩展表
     */
    @HbaseColumn(name = "cls_loan_ext", family = "f")
    private ClsLoanExt clsLoanExt;
    /**
     * 分期表
     */
    @HbaseColumn(name = "cls_term", family = "f")
    private ClsTerm clsTerm;
    /**
     * 分期标签表
     */
    @HbaseColumn(name = "cls_term_tag", family = "f")
    private ClsTermTag clsTermTag;
    /**
     * 分期扩展表
     */
    @HbaseColumn(name = "cls_term_ext", family = "f")
    private ClsTermExt clsTermExt;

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

    public ClsLoanReg getClsLoanReg() {
        return clsLoanReg;
    }

    public void setClsLoanReg(ClsLoanReg clsLoanReg) {
        this.clsLoanReg = clsLoanReg;
    }

    public ClsLoanDef getClsLoanDef() {
        return clsLoanDef;
    }

    public void setClsLoanDef(ClsLoanDef clsLoanDef) {
        this.clsLoanDef = clsLoanDef;
    }

    public ClsLoanAcct getClsLoanAcct() {
        return clsLoanAcct;
    }

    public void setClsLoanAcct(ClsLoanAcct clsLoanAcct) {
        this.clsLoanAcct = clsLoanAcct;
    }

    public ClsLoanExt getClsLoanExt() {
        return clsLoanExt;
    }

    public void setClsLoanExt(ClsLoanExt clsLoanExt) {
        this.clsLoanExt = clsLoanExt;
    }

    public ClsTermTag getClsTermTag() {
        return clsTermTag;
    }

    public void setClsTermTag(ClsTermTag clsTermTag) {
        this.clsTermTag = clsTermTag;
    }

    public ClsTermExt getClsTermExt() {
        return clsTermExt;
    }

    public void setClsTermExt(ClsTermExt clsTermExt) {
        this.clsTermExt = clsTermExt;
    }
}