package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @version 1.0.0
 * @date 2021/11/2
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "支持绑卡的银行卡列表请求")
public class BindCardSupportBankListReq {
    @ApiModelProperty(value = "绑卡类型列表")
    @NotNull(message = "bindTypeList不可为空")
    private List<SignCardTypeEnum> bindTypeList;

    @ApiModelProperty(value = "绑卡渠道")
    @NotNull(message = "payChannel不可为空")
    private PayChannelEnum payChannel;

    @ApiModelProperty(value = "请求扩展域")
    private Map<String, Object> reqExtInfo;
}
