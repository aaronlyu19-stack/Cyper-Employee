package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DxmRightRecommendResponse extends DefaultResponseBody {
    /**
     * 是否推荐权益模式 0：不推荐 1：推荐
     */
    private String recommendPrime;



}
