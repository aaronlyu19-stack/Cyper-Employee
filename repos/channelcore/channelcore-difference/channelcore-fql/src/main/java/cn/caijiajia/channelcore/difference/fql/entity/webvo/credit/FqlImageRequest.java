package cn.caijiajia.channelcore.difference.fql.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import lombok.*;

/**
 * <pre>
 * 授信图像下载请求
 * </pre>
 * @author admin
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlImageRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 8835581612997214963L;
    private String imgKey;

    private String url;

    private PhotoTypeEnum photoTypeEnum;

    public static FqlImageRequest build(String imgKey, String imgId, PhotoTypeEnum photoTypeEnum) {
        return new FqlImageRequest(imgKey, imgId, photoTypeEnum);
    }
}
