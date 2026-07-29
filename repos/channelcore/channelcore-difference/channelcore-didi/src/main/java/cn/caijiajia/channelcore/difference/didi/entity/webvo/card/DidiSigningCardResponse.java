package cn.caijiajia.channelcore.difference.didi.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DidiSigningCardResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 22222212333101012L;

    /** 授信申请ID */
    private String applicationId;
}
