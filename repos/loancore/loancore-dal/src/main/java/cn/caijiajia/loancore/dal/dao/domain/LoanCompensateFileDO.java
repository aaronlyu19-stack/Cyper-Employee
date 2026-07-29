package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.CompensateType;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 代偿文件
 * @description: LoanCompensateFileDO
 * @author: zfl
 * @create: 2025-09-04 13:53
 **/

@Getter
@Setter
@Accessors(chain = true)
public class LoanCompensateFileDO extends BaseDO{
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
    private CompensateType compensateType;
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
