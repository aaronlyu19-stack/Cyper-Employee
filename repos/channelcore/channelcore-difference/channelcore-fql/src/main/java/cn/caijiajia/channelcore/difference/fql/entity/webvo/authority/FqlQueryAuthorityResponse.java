package cn.caijiajia.channelcore.difference.fql.entity.webvo.authority;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * @description: 查询鉴权
 * @author: xiajiyun
 * @createDate: 2023-04-06 10:33 上午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlQueryAuthorityResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -3773258146927361032L;
    /**
     * 鉴权方式
     * 1-需要短信鉴权
     * 2-需要活体鉴权
     * 3-不需要
     * 参考枚举： AuthTypeEnum
     */
    private Integer authType;

}
