package cn.caijiajia.payment.common.resp.corporatemerchpay;

import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-05-08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CorporateAccountQueryResp implements ILogExtend {

    @ApiModelProperty("金额")
    private Long amount;

    @ApiModelProperty("是否可提现")
    private Boolean canWithDraw;


    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> logExtendParams = Maps.newHashMap();

        logExtendParams.put("amount", amount);
        logExtendParams.put("canWithDraw", canWithDraw);

        return logExtendParams;
    }
}
