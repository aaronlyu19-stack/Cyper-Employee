package cn.caijiajia.channelcore.difference.tckj.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;


/**
 * <pre>
 * 根据url转化为base64码值
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PicTransReq extends RestFulRequestBody {

    private static final long serialVersionUID = 5311170884388340447L;
    /**
     * 图片url
     */
    private String url;
}
