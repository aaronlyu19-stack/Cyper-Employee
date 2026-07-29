package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 账务还款文件DO
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@Accessors(chain = true)
public class LoanRepayFileDO extends BaseDO{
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
     * 还款场景（提前结清 到期还款等）
     */
    private String repayScene;

    /**
     * 用户uid
     */
    private String uid;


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
     * 异常信息
     */
    private String errorMsg;
}
