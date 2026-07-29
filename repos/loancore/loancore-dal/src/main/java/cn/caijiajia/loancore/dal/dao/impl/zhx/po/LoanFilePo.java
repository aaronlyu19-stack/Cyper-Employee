package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * 账务文件Po
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@Table(name = "loan_file")
public class LoanFilePo extends BasePo{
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
     * 执行状态：INIT（初始化）、PROCESSING（处理中）、SUCCESS（同步成功）、FAILED（同步失败）
     */
    private String handleStatus;
    /**
     * 错误信息
     */
    private String errorMsg;
}

