package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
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
public class JingdongImageRequest extends JingdongRequestBody {

    private static final long serialVersionUID = 7419020802633331285L;

    private String userId;
    private String applyDate;
    private String type;
    private PhotoTypeEnum photoTypeEnum;

    public static JingdongImageRequest build(String userId, String applyDate, String type, PhotoTypeEnum photoTypeEnum) {
        return new JingdongImageRequest(userId, applyDate, type, photoTypeEnum);
    }
}
