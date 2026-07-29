package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransResultQueryReq {

    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    @NotNull(message = "bizType 不能为空")
    private BizTypeEnum bizType;

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;
}
