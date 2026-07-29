package cn.caijiajia.channelcore.difference.eleme.entity.webvo;

import cn.caijiajia.channelcore.facade.Request;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElemeInDTO implements Request {

    private String data;

    private String requestId;

    private String productId;

    private String channelId;

    private String secretKey;

    private String sign;

}
