/**
 *
 */
package cn.caijiajia.paymentengine.domain.bo.pay;


import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.Data;

/**
 * @author roderickwang
 */
@Data
public class WeChatTransResult {

    private Integer code;

    private String message;

    private TransResultStatus result;

    private String transSerial;

    //恒丰专用借据号
    private String thirdInfo;

    private String merchSerial;

    private String transResultCode;

    private Integer successAmount;

    private Boolean useSuccessAmount;

    private String channel;

    private String failReason;

    private String bindCardNo;

    /** 海尔消金 */
    private BankStageOrderBo bankStageOrderBo;
}
