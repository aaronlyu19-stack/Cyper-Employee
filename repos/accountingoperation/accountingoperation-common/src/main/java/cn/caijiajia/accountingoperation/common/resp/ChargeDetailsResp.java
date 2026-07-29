package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Date:2018/11/28
 * Time:下午2:15
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChargeDetailsResp {
    /*
     * 转账日期
     * */
    private String transDate;
    /*
     * 转账时间
     * */
    private String transTime;
    /*
     * 转账金额
     * */
    private Integer transAmount;
    /*
     * 摘要
     * */
    private String abstr;
    /*
     * 银行流水号
     * */
    private String bankSerial;
    /*
     * 付方名称
     * */
    private String paymentName;
    /*
     * 付方账号
     * */
    private String paymentAccount;

    /**
     * 付方银行
     */
    private String accountBank;

    /*
     * 付方账号加密
     * */
    private String paymentAccountMask;
    /*
     * 还款渠道
     * */
    private String channel;
    /*
     * 状态
     * */
    private String status;
    /*
     * 挂账日期
     * */
    private String chargeUpDate;
    /*
     * 挂账ID
     * */
    private String chargeUpId;
    /*
     * 入账金额
     * */
    private Integer enterAmount;
    /*
     * 退款金额
     * */
    private Integer refundAmount;
    /*
     * 溢缴款
     * */
    private Integer overFlowAmount;
    /*
     * 工单号
     * */
    private String workNo;
    /*
     * 销账日期
     * */
    private String  chargeOffDate;
    /*
     * 销账Id
     * */
    private String chargeOffId;
    /*
     * 销账流水号
     * */
    private String transSerial;

    /**
     * 备注
     */
    private String remark;

    //用户的uid
    private String uid;

    private String repayUid;

    /*
     * 流水备注
     * */
    private String matchRemark;

    /*
     * 流水备注加密
     * */
    private String matchRemarkMask;

    /**
     * 修改时间
     */
    private Date updatedAt;

    /**
     * 管控状态
     */
    private String flowStatus;

    /**
     * bpm工单号
     */
    private String taskNo;
}
