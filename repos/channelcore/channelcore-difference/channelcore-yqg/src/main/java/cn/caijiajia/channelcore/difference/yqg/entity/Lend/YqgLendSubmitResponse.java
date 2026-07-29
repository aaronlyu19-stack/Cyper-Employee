package cn.caijiajia.channelcore.difference.yqg.entity.Lend;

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
public class YqgLendSubmitResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -6501041754244745748L;
    /**
     * 机构订单编号
     */
    @JSONField(name = "agency_order_no")
    private String agencyOrderNo;

    /**
     * 验证码校验编号
     */
    @JSONField(name = "code_verify_no")
    private String codeVerifyNo;
}
