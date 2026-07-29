package cn.caijiajia.payment.common.req.fetchdata;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.TransType;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/12/6
 */
@Data
public class MerchantStatisticsReq {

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
