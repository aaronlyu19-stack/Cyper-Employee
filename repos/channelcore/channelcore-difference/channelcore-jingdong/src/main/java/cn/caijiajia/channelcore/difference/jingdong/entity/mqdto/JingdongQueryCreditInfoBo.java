package cn.caijiajia.channelcore.difference.jingdong.entity.mqdto;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongQueryCreditInfoBo extends JingdongRequestBody {
    private static final long serialVersionUID = 8648405618655943861L;
    private String applyNo;
    private String userId;
}
