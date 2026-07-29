package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/02 17:40
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "一键绑卡支持的银行卡列表查询")
public class OneClickBindCardBankListReq {

    @ApiModelProperty("交易类型")
    @NotNull
    private TransTypeEnum transType;

    @ApiModelProperty("子交易类型")
    private List<SignCardTypeEnum> subTransTypeList;

    @ApiModelProperty("绑卡渠道")
    private PayChannelEnum payChannel;

    @ApiModelProperty("扩展信息")
    private Map<String,Object> reqExtInfo;
}
