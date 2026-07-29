package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.enums.PayTradeHandleStatus;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @create 2019-01-30 14:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("支付接口响应参数")
public class PayTradeResp {

    @ApiModelProperty("交易流水号")
    private String submitTradeNo;

    @ApiModelProperty("处理状态，具体参⻅枚举定义")
    private PayTradeHandleStatus handleStatus;

    @ApiModelProperty("处理说明，⼀般是失败原因")
    private String handleDesc;

    @ApiModelProperty("支付结果摘要")
    private JSONObject payDigest;

    @ApiModelProperty("扩展信息，一般是上层需要的信息")
    private Object resultParams;
}
