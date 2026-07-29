package cn.caijiajia.payment.common.req.fetchdata.payconfig;

import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
@Data
public class MerchantIdInfoReq {

    @NotNull(message = "支付渠道不能为空")
    private ThirdPartyChannel thirdPartyChannel;

    @NotBlank(message = "商户号不能为空")
    private String merchantId;
}
