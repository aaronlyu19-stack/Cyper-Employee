package cn.caijiajia.payment.common.resp.creditcard;

import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-01-17
 */
@Data
public class CreditCardBaseResp implements ILogExtend {

    @ApiModelProperty("响应状态\n" +
        "cn.caijiajia.payment.global.TransResultStatus的枚举\n" +
        "SUCCESS(\"成功\"), FAILED(\"失败\"), UNKNOWN(\"未知\")")
    private String status;

    @ApiModelProperty("响应编码，可为null")
    private String respCode;

    @ApiModelProperty("响应描述，可为null")
    private String respMsg;

    @ApiModelProperty("响应描述信息，开发专用，不可在代码中进行业务解析，可为null")
    private Object developMsg;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> logExtendParams = Maps.newHashMap();

        logExtendParams.put("status", status);
        logExtendParams.put("respCode", respCode);
        logExtendParams.put("respMsg", respMsg);
        logExtendParams.put("devMsg", developMsg);

        return logExtendParams;
    }
}
