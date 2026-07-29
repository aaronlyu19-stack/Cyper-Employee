package cn.caijiajia.channelcore.difference.vivo.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VivoBindCardResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1263646126009563623L;
    /** 是否由银行发送动码 */
    private Boolean isBankSendDynamic;

    /** 短信动态密钥 */
    private String dynamicKey;

}
