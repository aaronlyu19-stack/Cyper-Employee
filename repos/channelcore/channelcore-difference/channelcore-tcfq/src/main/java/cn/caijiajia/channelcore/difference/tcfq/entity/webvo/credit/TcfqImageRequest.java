package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import lombok.*;

/**
 * <pre>
 * 授信图像下载请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqImageRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 7419020802633331285L;

    private String imgKey;

    private String imgId;

    private PhotoTypeEnum photoTypeEnum;

    public static TcfqImageRequest build(String imgKey, String imgId, PhotoTypeEnum photoTypeEnum) {
        return new TcfqImageRequest(imgKey, imgId, photoTypeEnum);
    }
}
