package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 借款字段处理
 *
 * @author wuxiaoxing
 * @date 2023/5/4 17:08
 */
@Getter
@Setter
public class LendFieldHandleVo {
    private String channel;
    private String loanPurpose;
    private String serial;
    private String loanStatus;
    private String lendStatus;
    private String stageStatus;
    private String exceedStatus;
    private String auditStatus;
    private Date repaymentDate;
    private Date repaidAt;
    private String message;
    private String uid;
    private BigDecimal annualFeeRate;
    private String assetBank;
    private Integer paidAmount;
    //逾期天数
    private Integer overDueDays;
    //绑卡序列号
    private String bankSerial;
    private String userId;
    private String outOrderNo;

}
