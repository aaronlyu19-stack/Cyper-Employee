package cn.caijiajia.channelcore.difference.ppd.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PPdBindCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 11111112222223331L;
    @JSONField(name = "bind_status")
    private Integer bindStatus;

    @JSONField(name = "bind_card_flag")
    private Integer bindCardFlag;

}
