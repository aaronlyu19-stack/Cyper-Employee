package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.common.vo.ContractChannelVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 签约渠道响应
 * @description: 签约渠道响应
 * @author: wuqingwu
 * @create: 2024/10/11 16:48
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractChannelResp extends BaseResp {

    @ApiModelProperty("签约渠道列表")
    private List<ContractChannelVo> contractChannelVoList;

    @ApiModelProperty("资方要求签约渠道，入参有资方信息时读取资金配置返回")
    private List<String> fundSignChannelList;

}
