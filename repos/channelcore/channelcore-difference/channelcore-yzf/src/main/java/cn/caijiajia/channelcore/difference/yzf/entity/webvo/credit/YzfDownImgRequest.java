package cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class YzfDownImgRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 668644073679668458L;
    private String faceReconImageId;
    private String certFrontImageId;
    private String certBackImageId;

}
