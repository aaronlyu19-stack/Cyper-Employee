package cn.caijiajia.channelcore.difference.yqg.entity.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;


/**
 * <pre>
 * 洋钱罐授信绑卡响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class YqgBindCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 7083394859372076952L;
    /**
     * 验证码校验编号
     * 为空时不需要校验验证码，用户绑卡成功；不为空时机构需要给用户发送验证码
     */
    @JSONField(name = "code_verify_no")
    private String codeVerifyNo;

}
