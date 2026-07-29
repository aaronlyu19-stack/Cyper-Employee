package cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit;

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
public class BairongImageRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 7419020802633331285L;

    private Integer applyId;
    private String type;
    private PhotoTypeEnum photoTypeEnum;

    public static BairongImageRequest build(Integer applyId, String type, PhotoTypeEnum photoTypeEnum) {
        return new BairongImageRequest(applyId, type, photoTypeEnum);
    }
}
