package cn.caijiajia.channelcore.difference.didi.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DidiBindCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 2121212333130012L;

    /** 授信申请ID */
    private String applicationId;
}
