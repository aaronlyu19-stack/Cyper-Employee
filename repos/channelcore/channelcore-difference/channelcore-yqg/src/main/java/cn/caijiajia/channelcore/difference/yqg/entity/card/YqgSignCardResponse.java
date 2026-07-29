package cn.caijiajia.channelcore.difference.yqg.entity.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;


/**
 * <pre>
 * 洋钱罐授信绑卡签约响应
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
public class YqgSignCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 6564286221258447706L;
    /**
     * 状态
     */
    @JSONField(name = "status")
    private Integer status;
    /**
     * 信息
     * 验证码校验失败下非空
     */
    @JSONField(name = "message")
    private String message;

}
