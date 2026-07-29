package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.paymentengine.common.vo.ContractChannelVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 卡绑定通道及资方要求通道对象
 *
 * @author: wuqingwu
 * @create: 2025/02/17 18:23
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CardContractChannelBO {

    @ApiModelProperty("签约渠道列表")
    private List<CardChannelBO> contractChannelVoList;
    @ApiModelProperty("资方要求签约渠道，入参有资方信息时读取资金配置返回")
    private List<String> fundSignChannelList;
}
