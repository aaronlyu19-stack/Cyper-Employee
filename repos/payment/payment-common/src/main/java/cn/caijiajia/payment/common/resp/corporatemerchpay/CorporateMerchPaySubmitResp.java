package cn.caijiajia.payment.common.resp.corporatemerchpay;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-05-08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CorporateMerchPaySubmitResp implements ILogExtend {

    @NotBlank
    @ApiModelProperty("业务流水号，外部传人")
    private String bizSerial;

    @NotNull
    @ApiModelProperty("处理状态")
    private PayStatus payStatus;

    @ApiModelProperty("处理说明")
    private String payDesc;

    @ApiModelProperty("下游交易流水号")
    private String backendTradeNo;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> logExtendParams = Maps.newHashMap();

        logExtendParams.put("payStatus", payStatus);
        logExtendParams.put("respMsg", payDesc);

        return logExtendParams;
    }

}
