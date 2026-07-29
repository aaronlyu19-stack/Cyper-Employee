package cn.caijiajia.channelcore.difference.aqy.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import lombok.*;

/**
 * <pre>
 * 授信图像下载请求
 * </pre>
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyImageRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 195583309347355118L;

    private String imgKey;

    private String imgId;

    private PhotoTypeEnum photoTypeEnum;

    public static AqyImageRequest build(String imgKey, String imgId, PhotoTypeEnum photoTypeEnum) {
        return new AqyImageRequest(imgKey, imgId, photoTypeEnum);
    }
}
