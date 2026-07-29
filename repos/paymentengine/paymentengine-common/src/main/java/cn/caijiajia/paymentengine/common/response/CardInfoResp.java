package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.common.vo.CardInfoVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/01/06 18:56
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardInfoResp extends BaseResp {

    @ApiModelProperty("卡信息列表")
    private List<CardInfoVo> cardInfoList;

}
