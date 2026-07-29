package cn.caijiajia.payment.common.resp.creditcard;

import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 信用卡还款交易
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardSignCardInfoResp implements ILogExtend {

    @ApiModelProperty("是否已签约，不为 null")
    private Boolean signed;

    @ApiModelProperty("响应描述，可为 null")
    private String respMsg;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> logExtendParams = Maps.newHashMap();

        logExtendParams.put("signed", signed);
        logExtendParams.put("respMsg", respMsg);

        return logExtendParams;
    }
}
