package cn.caijiajia.channelcore.difference.tckj.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * <pre>
 * 根据url转化为base64码值
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PicTransResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -7740744429844094335L;
    /**
     * 图片base64码值
     */
    private String image2Base64;
}
