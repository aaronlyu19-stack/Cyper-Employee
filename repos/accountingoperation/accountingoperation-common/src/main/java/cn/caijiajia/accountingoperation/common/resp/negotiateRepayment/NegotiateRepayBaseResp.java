package cn.caijiajia.accountingoperation.common.resp.negotiateRepayment;

import cn.caijiajia.accountingoperation.common.constants.NegotiateRepaymentResultEnum;
import lombok.*;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description: 协商还款返回码
 * @Date:Create: in 2023/11/16 15:01
 */
@Getter
@Setter
public class NegotiateRepayBaseResp implements Serializable {
    private static final long serialVersionUID = 9205260503155949076L;
    // 状态码
    private String code;
    // 状态信息
    private  String msg;

    public void setStatus( NegotiateRepaymentResultEnum statusCode) {
        this.code = statusCode.getCode();
        this.msg = statusCode.getMsg();
    }

    public void setCodeAndMsg(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

}
