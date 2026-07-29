package cn.sunline.cls.own.batch.datamigrate.bo;

import cn.sunline.cls.infrastructure.shared.model.*;

/**
 * <pre>
 * 订单归档数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/14
 */
public class ClsLoanArchData {

    /**
     * 订单号
     */
    private String billNo;
    /**
     * 订单表
     */
    private ClsLoan clsLoan;
    /**
     * 订单表注册表
     */
    private ClsLoanReg clsLoanReg;
    /**
     * 订单定义表
     */
    private ClsLoanDef clsLoanDef;
    /**
     * 借款账户表
     */
    private ClsLoanAcct clsLoanAcct;
    /**
     * 订单标签表
     */
    private ClsLoanTag clsLoanTag;
    /**
     * 订单扩展表
     */
    private ClsLoanExt clsLoanExt;

    public ClsLoan getClsLoan() {
        return clsLoan;
    }

    public void setClsLoan(ClsLoan clsLoan) {
        this.clsLoan = clsLoan;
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

    public ClsLoanTag getClsLoanTag() {
        return clsLoanTag;
    }

    public void setClsLoanTag(ClsLoanTag clsLoanTag) {
        this.clsLoanTag = clsLoanTag;
    }

    public ClsLoanExt getClsLoanExt() {
        return clsLoanExt;
    }

    public void setClsLoanExt(ClsLoanExt clsLoanExt) {
        this.clsLoanExt = clsLoanExt;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }
}
