package cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 额度调价结果申请响应
 *
 * @author wangtaotao
 * @date 2025/10/01 16:37
 */
@Getter
@Setter
@Accessors(chain = true)
public class AccountAdjustApplyResp extends BaseResp {
    private static final long serialVersionUID = -7390479159104496319L;

    /**
     * 账户调整状态
     */
    private AccountAdjustStatus adjustStatus;
}
