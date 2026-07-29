package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 账务代偿明细文件
 * Description: 账务代偿明细文件
 * Copyright: 数禾科技 Copyright(c) 2025-09-05
 *
 * @author firekylin
 */


@Getter
@Setter
@Table(name = "loan_compensate_detail_file")
public class LoanCompensateDetailFilePo extends BasePo{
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
