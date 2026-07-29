package cn.caijiajia.channelcore.difference.zhx.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhxQueryCardRequest extends RestFulRequestBody {
    private String userId;
    private String bankCardType;

}
