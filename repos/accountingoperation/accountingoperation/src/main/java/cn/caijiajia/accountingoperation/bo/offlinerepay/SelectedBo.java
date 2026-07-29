package cn.caijiajia.accountingoperation.bo.offlinerepay;

import lombok.Data;

import java.util.Date;

/**
 * @description: offline_repay_reserve_process表match_bank_serial_info字段对象，预约单对应挂销账信息
 * @author: xiajiyun
 * @createDate: 2021-09-09 7:03 下午
 */
@Data
public class SelectedBo {

    /**
     * 银行流水
     */
    private String bankSerial;

    /**
     * 实还金额
     */
    private Integer repayAmount;

    /**
     * 挂账渠道信息
     */
    private String channel;
    /**
     * 还款人姓名
     */
    private String repayName;

    /**
     * 转账人姓名
     */
    private String paymentName;

    /**
     * 转账账号
     */
    private String paymentNo;

    /**
     * 是否他人代还
     */
    private Boolean selfPay;

    /**
     * 转账日期
     */
    private Date transDate;


}
