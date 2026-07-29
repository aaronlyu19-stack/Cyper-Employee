package cn.caijiajia.channelcoreapi.domain.riskaccount;

import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 账户调整响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
public class AccountAdjustResponse extends BaseChannelGwResult {

    /**
     * 用户id
     */
    private AccountAdjustStatus adjustStatus;

}
