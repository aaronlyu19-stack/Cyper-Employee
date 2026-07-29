package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

/**
 * 用户行权前，获取用户 token，用于身份验证响应
 * @author lianting
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DxmQueryPrimeTokenResponse extends DefaultResponseBody {
        /**
         * 机构权益订单 ID
         */
        private String token;

}
