package cn.caijiajia.fundcore.bo.ycbo.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

public class BuyBackRequest extends BaseRequest<BuyBackRequest.BuyBackReqBo> {
    @Getter
    @Setter
    @Builder
    public static class BuyBackReqBo {
        String tradeFlowNo;
        String loanNo;
        String channel;
        String certType;
        String certNo;
        BigDecimal buyBckAmt;
        BigDecimal buyBckIntAmt;
        String buybackDate;
    }
}
