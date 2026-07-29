package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;

/**
 * LoanRechargeTaskPo
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@Table(name = "loan_recharge_task")
public class LoanRechargeTaskPo extends BasePo{
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 文件类型
     */
    private String fileType;
    /**
     * 来源
     */
    private String source;
    /**
     * OSS桶
     */
    private String bucketName;
    /**
     * 执行状态：INIT（初始化）、PROCESSING（处理中）、SUCCESS（同步成功）、FAILED（同步失败）
     */
    private String handleStatus;
    /**
     * 总条数
     */
    private Integer totalCount;
}

