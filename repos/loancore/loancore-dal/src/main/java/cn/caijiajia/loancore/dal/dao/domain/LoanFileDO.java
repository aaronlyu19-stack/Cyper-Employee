package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 账务账务文件DO
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@Accessors(chain = true)
public class LoanFileDO extends BaseDO{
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
     * 异常信息
     */
    private String errorMsg;
}
