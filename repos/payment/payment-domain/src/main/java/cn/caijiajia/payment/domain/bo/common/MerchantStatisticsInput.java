package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/12/6
 */
@Data
public class MerchantStatisticsInput {

    @NotNull(message = "thirdPartyChannel 不能为空")
    private ThirdPartyChannel thirdPartyChannel;

    @NotNull(message = "merchantDate 不能为空")
    private Date merchantDate;

    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    @NotNull(message = "transType 不能为空")
    private TransType transType;

    @NotNull(message = "status 不能为空")
    private TransResultStatus status;
}
