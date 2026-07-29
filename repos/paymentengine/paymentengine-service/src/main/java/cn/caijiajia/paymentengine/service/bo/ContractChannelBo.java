package cn.caijiajia.paymentengine.service.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 签约渠道
 * @description: 签约渠道
 * @author: wuqingwu
 * @create: 2024/10/12 10:50
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractChannelBo {

    @ApiModelProperty("卡号")
    private String cardNo;
    @ApiModelProperty("签约渠道")
    private String thirdPartyChannel;
    @ApiModelProperty("签约时间")
    private Date signAt;
    @ApiModelProperty("签约协议号")
    private String contractNo;
}
