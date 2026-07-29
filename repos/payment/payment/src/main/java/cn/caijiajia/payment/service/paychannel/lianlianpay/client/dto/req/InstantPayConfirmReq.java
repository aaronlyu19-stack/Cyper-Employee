package cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019/9/2
 */
@Data
public class InstantPayConfirmReq {

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    @NotNull(message = "bizType 不能为空")
    private BizTypeEnum bizType;

    @Length(max = 32, message = "bizSerial 的长度不符合要求")
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 付款申请API返回的确认码
     */
    @NotBlank(message = "confirmCode 不能为空")
    private String confirmCode;
}
