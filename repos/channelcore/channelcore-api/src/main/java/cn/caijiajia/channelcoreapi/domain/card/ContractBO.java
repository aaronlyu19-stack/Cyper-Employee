package cn.caijiajia.channelcoreapi.domain.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 协议信息
 *
 * @author: wuqingwu
 * @create: 2025/02/18 17:22
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ContractBO {

    /**
     * 共享资方
     */
    private String shareFund;
    /**
     * 协议号
     */
    private String contractNo;
    /**
     * 签约渠道
     * @see cn.caijiajia.payment.common.constant.ThirdPartyChannel
     */
    private String thirdPartyChannel;
    /**
     * 所属商户号
     */
    private String merchId;
}
