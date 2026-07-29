package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganImageRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 3419020802633331285L;

    private String imgKey;

    private String imgId;

    private PhotoTypeEnum photoTypeEnum;

    public static ZhonganImageRequest build(String imgKey, String imgId, PhotoTypeEnum photoTypeEnum) {
        return new ZhonganImageRequest(imgKey, imgId, photoTypeEnum);
    }
}
