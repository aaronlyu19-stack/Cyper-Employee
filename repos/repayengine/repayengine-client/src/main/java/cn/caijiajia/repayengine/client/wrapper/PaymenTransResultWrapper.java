package cn.caijiajia.repayengine.client.wrapper;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymenTransResultWrapper {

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
}
