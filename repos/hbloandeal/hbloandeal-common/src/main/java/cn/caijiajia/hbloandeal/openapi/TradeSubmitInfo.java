package cn.caijiajia.hbloandeal.openapi;

import cn.caijiajia.tradeorder.common.req.trade.TradeSubmitReq;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * Created by Terry on 2019/8/29.
 */
@Getter
@Setter
public class TradeSubmitInfo {
    @NotNull
    private TradeSubmitReq tradeSubmitInfo;

    private VCodeInfo vCodeInfo;

    // OTP信息
    private String otp;

    @Getter
    @Setter
    public class VCodeInfo {

        private String seqNo;

        private String vcode;
    }

}
