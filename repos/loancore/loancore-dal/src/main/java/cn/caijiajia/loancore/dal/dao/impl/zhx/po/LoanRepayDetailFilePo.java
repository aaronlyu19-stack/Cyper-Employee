package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;

/**
 * 还款分期文件PO
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@Table(name = "loan_repay_detail_file")
public class LoanRepayDetailFilePo extends BasePo{
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 还款流水号
     */
    private String repaySerialNo;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 还款本金
     */
    private Integer repayPrin;
    /**
     * 还款利息
     */
    private Integer repayInt;
    /**
     * 还款保费
     */
    private Integer repayGuarfee;
    /**
     * 还款罚息
     */
    private Integer repayPen;
    /**
     * 还款提前结清手续费
     */
    private Integer repayPreFee;

    /**
     * 待偿状态：Y（代偿前还款）、N（代偿后还款）
     */
    private String compensated;
}

