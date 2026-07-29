package cn.caijiajia.channelcore.difference.eleme.entity.mqdto;

import cn.caijiajia.channelcore.facade.Request;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElemeNotifInDTO implements Request {

    private String data;

    private String requestId;

    private String productId;

    private String channelId;

    private String secretKey;

    private String sign;

}
