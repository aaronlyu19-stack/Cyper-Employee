package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.CompensateType;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * LoanCompensateDetailFileDO
 * @description: LoanCompensateDetailFilePo
 * @author: zfl
 * @create: 2025-09-05 10:12
 **/

@Getter
@Setter
@Accessors(chain = true)
public class LoanCompensateDetailFileDO extends BaseDO{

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
     * 期数
     */
    private Integer termNo;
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
     * 代偿本金
     */
    private Integer compensatePrin;
    /**
     * 代偿利息
     */
    private Integer compensateInt;
    /**
     * 代偿利息
     */
    private Integer compensateGuarFee;
    /**
     * 代偿罚息
     */
    private Integer compensatePen;
}
