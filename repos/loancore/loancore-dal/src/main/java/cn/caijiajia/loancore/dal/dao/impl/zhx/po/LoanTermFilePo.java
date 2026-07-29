package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * 账务分期文件PO
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@Table(name = "loan_term_file")
public class LoanTermFilePo extends BasePo{
    /**
     * 批次号
     */
    private String batchNo;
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
     * 应还款日
     */
    private Date pmtDueDate;
    /**
     * 应还本金
     */
    private Integer schdTotalPrin;
    /**
     * 应还利息
     */
    private Integer schdTotalInt;
    /**
     * 应还担保费
     */
    private Integer schdTotalGuarFee;
    /**
     * 应还罚息
     */
    private Integer schdTotalPen;
    /**
     * 应还提前结清手续费
     */
    private Integer schdTotalPreFee;
    /**
     * 文件标签
     */
    private String fileTag;
}

