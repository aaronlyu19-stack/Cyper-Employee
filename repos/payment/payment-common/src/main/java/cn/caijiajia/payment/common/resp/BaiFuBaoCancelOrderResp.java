package cn.caijiajia.payment.common.resp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaiFuBaoCancelOrderResp {

    @JSONField(name = "response")
    private CancelOrderResponse response;

    @JSONField(name = "token")
    private String token;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CancelOrderResponse{
        @JSONField(name = "err_no")
        private Integer errNo;

        @JSONField(name = "err_msg")
        private String errMsg;
    }
}
