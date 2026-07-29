package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * LoanRepayFilePo
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@Table(name = "loan_repay_file")
public class LoanRepayFilePo extends BasePo{
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 还款流水号
     */
    private String repaySerialNo;
    /**
     * 扣款方式
     */
    private String deductType;
    /**
     * 还款场景
     */
    private String repayScene;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 还款时间
     */
    private Date repayTime;
    /**
     * 还款总金额
     */
    private Integer repayAmount;
    /**
     * 执行状态：INIT（初始化）、PROCESSING（处理中）、SUCCESS（同步成功）、FAILED（同步失败）
     */
    private String handleStatus;
    /**
     * 错误信息
     */
    private String errorMsg;
}

