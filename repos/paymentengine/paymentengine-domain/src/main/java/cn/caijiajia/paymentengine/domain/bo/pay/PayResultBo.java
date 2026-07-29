package cn.caijiajia.paymentengine.domain.bo.pay;

import cn.caijiajia.paymentengine.common.enums.PayResultCode;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @create 2019-02-13 09:58
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayResultBo {
    private String payTradeNo;
    private PayResultCode payResultCode;
    private String message;
    private String backendBizNo;
    private JSONObject payDigest;
    private Object resultParams;
}
