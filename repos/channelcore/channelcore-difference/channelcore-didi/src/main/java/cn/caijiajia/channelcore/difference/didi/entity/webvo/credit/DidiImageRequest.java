package cn.caijiajia.channelcore.difference.didi.entity.webvo.credit;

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
public class DidiImageRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 7419020802633331285L;

    private String applyId;
    private String type;
    private PhotoTypeEnum photoTypeEnum;

    public static DidiImageRequest build(String applyId, String type, PhotoTypeEnum photoTypeEnum) {
        return new DidiImageRequest(applyId, type, photoTypeEnum);
    }
}
