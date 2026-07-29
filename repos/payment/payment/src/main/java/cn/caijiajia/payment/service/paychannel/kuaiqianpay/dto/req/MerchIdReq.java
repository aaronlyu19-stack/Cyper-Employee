package cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.req;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019-05-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchIdReq {

    /**
     * 业务编码
     */
    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotNull(message = "bizType 不能为空")
    private BizTypeEnum bizType;
}
