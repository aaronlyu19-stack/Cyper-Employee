package cn.caijiajia.channelcore.difference.fql.entity.webvo.register;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * @description: 注册
 * @author: xiajiyun
 * @createDate: 2023-04-06 10:33 上午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlRegisterResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -3497703279727046811L;

    /**
     * 1000-注册成功
     * 1002-注册业务拒绝(注册失败)
     * 1003-分期乐渠道已注册
     */
    private Integer registerState;

    /**
     * 合作方用户类型，默认为新户
     * 1-合作方新户
     * 2-合作方老户
     */
    private Integer partnerUserType;

}
