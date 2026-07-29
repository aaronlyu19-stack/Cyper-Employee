package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019/9/30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaoFooCardVerifyReq {

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @NotBlank(message = "name 不能为空")
    private String name;

    private String mobile;

    @NotBlank(message = "idNo 不能为空")
    private String idNo;

    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotNull(message = "cardType 不能为空")
    private CardTypeEnum cardType;
}
