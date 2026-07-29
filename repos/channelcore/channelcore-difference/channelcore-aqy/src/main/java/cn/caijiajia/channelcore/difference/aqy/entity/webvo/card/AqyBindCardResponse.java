package cn.caijiajia.channelcore.difference.aqy.entity.webvo.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;


/**
 * <pre>
 * 绑卡响应
 *
 * </pre>
 */
@Setter
@Getter
public class AqyBindCardResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 6592456632318054165L;

    /**
     * 短信验证码长度
     */
    @Builder.Default
    private Integer codeLength = 6;

    @Builder(builderMethodName = "aqyBindCardResponseBuilder")
    public AqyBindCardResponse(String result, String reasonCode, String reasonMsg, Integer codeLength) {
        super(result, reasonCode, reasonMsg);
        this.codeLength = codeLength;
    }
}
