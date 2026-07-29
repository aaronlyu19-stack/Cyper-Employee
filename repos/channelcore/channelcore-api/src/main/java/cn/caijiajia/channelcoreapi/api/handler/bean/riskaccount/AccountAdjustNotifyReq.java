package cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * 额度调价结果通知请求
 *
 * @author wangtaotao
 * @date 2025/10/01 16:37
 */
@Getter
@Setter
@Accessors(chain = true)
public class AccountAdjustNotifyReq extends BaseReq {

    private static final long serialVersionUID = 7784785150836363400L;
    /**
     * 业务流水号
     */
    @NotEmpty(message = "业务流水号不能为空")
    private String bizSerial;
    /**
     * 调整状态
     */
    @NotNull(message = "调整状态不能为空")
    private AccountAdjustStatus adjustStatus;
    /**
     * 调整code
     */
    private ResponseEnum code;
    /**
     * 调整msg
     */
    private String msg;
}
