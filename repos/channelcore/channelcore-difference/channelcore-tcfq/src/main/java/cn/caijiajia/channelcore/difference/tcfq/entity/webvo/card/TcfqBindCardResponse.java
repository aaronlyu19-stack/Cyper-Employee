package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;


/**
 * <pre>
 * 甜橙分期绑卡响应
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
public class TcfqBindCardResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -2065011533506305679L;
    /**
     * 短信验证码长度
     */
    @Builder.Default
    private Integer codeLength = 6;

    @Builder(builderMethodName = "tcfqBindCardResponseBuilder")
    public TcfqBindCardResponse(String result, String reasonCode, String reasonMsg, Integer codeLength) {
        super(result, reasonCode, reasonMsg);
        this.codeLength = codeLength;
    }
}
