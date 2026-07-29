package cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit;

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
public class YzfImageRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 7419020802633331285L;

    private String imgKey;

    private String imgId;

    private PhotoTypeEnum photoTypeEnum;

    public static YzfImageRequest build(String imgKey, String imgId, PhotoTypeEnum photoTypeEnum) {
        return new YzfImageRequest(imgKey, imgId, photoTypeEnum);
    }
}
