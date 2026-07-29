package cn.caijiajia.channelcore.difference.bairong.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaiRongBindCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 1121212333131112L;

    /** 业务状态码
     *
     * 3001-绑卡成功（无需验证码即绑定成功）
     * 3002-验证码发送成功
     * 3003-绑卡失败
     *
     * */
    private int status;

    /** 描述 */
    private String remark;
}
