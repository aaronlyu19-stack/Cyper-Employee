package cn.caijiajia.channelcore.difference.yqg.entity.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2023/5/25 14:32
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqgRepaySubmitResponse extends RestFulResponseBody {
    private static final long serialVersionUID = -4963040285735930446L;
    /**
     * 验证码校验编号
     */
    @JSONField(name = "code_verify_no")
    private String codeVerifyNo;
}
