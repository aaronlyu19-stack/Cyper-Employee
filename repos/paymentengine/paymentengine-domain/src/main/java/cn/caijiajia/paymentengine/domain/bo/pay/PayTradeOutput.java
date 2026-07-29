package cn.caijiajia.paymentengine.domain.bo.pay;

import cn.caijiajia.paymentengine.common.enums.PayTradeHandleStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @create 2019-02-12 15:22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayTradeOutput {

    private String submitTradeNo;

    private PayTradeHandleStatus handleStatus;

    private String handleDesc;

    private JSONObject payDigest;

    private Object resultParams;

}
