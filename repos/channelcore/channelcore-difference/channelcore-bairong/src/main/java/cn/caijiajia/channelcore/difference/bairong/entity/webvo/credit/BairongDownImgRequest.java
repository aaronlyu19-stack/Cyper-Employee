package cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BairongDownImgRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1121212333122217L;
    private Integer applyId;
    private String type;

}
