package cn.caijiajia.channelcore.difference.fql.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 查询用户已绑定的银行卡
 * </pre>
 *
 * @author admin
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlQueryCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -9219229595822912932L;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

    /**
     * 合作方授信流水号
     */
    private String creditFlowId;

    /**
     * 借款期数
     */
    private Integer fqNum;
}
