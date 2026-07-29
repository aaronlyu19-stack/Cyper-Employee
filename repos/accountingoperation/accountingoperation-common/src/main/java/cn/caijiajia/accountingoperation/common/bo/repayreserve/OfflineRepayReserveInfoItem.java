package cn.caijiajia.accountingoperation.common.bo.repayreserve;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 线下预约还款预约信息
 * @author maxinyu
 * @description:
 * @date 2023-10-12 18:59
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRepayReserveInfoItem {
    /**用户id*/
    private String uid;
    /**用户名*/
    private String name;
    /**手机*/
    private String mobile;
    /**预约单号*/
    private String reserveNo;
    /**预约渠道*/
    private String reserveChannel;
    /**预约日期*/
    private Date reserveDate;
    /**预约状态*/
    private String reserveStatus;
    /**应还金额*/
    private Integer amount;
    /**实还金额*/
    private Integer repayAmount;
    /**是否调账*/
    private String isAccountAdjust;
    /**调账方向*/
    private String accountAdjustType;
    /**调账金额*/
    private Integer accountAdjustAmount;
    /**调账原因*/
    private String accountAdjustReason;
    /**调账组*/
    protected String adjustGroup;
    /**备注*/
    private String remark;
    /**扩展字段*/
    private String extend;
    /**创建人的uid*/
    private String creatorId;
    /**操作人*/
    private String operator;
    /**外部操作人*/
    private String extraOperator;
    /**错误码*/
    private String errorCode;
    /**错误信息*/
    private String errorMsg;
    /**是否部分还款*/
    protected String parRepaymentFlag;
    /**依赖预约单号*/
    protected String superiorReserveNo;
    /**预约单提交金额*/
    protected Integer submitAmount;
    /**交易类型*/
    protected String tradeType;
}
