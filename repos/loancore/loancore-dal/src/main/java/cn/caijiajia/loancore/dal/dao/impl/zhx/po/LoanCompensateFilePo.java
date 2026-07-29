package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 账务代偿文件
 * Description: 账务代偿文件
 * Copyright: 数禾科技 Copyright(c) 2025-09-05
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "loan_compensate_file")
public class LoanCompensateFilePo extends BasePo{

    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 代偿流水号
     */
    private String bizKey;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 代偿类型
     */
    private String compensateType;
    /**
     * 代偿日期
     */
    private Date compensateDate;
    /**
     * 代偿总金额
     */
    private Integer compensateAmount;
    /**
     * 执行状态：INIT（初始化）、PROCESSING（处理中）、SUCCESS（同步成功）、FAILED（同步失败）
     */
    private String handleStatus;
    /**
     * 错误信息
     */
    private String errorMsg;
}
