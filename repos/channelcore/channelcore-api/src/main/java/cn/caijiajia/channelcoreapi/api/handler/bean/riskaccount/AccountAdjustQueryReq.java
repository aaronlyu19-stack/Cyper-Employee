package cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 渠道额度调价结果查询请求
 *
 * @author wangtaotao
 * @date 2025/10/01 16:37
 */
@Getter
@Setter
@Accessors(chain = true)
public class AccountAdjustQueryReq extends BaseReq {

    private static final long serialVersionUID = -2935725775938376919L;
    /**
     * 渠道额度调价申请流水号
     */
    @NotEmpty(message = "渠道额度调价申请流水号不能为空")
    private String adjustSerial;
    /**
     * 渠道用户Id
     */
    @NotNull(message = "渠道用户Id不能为空")
    private List<String> channelAccountIdList;

}
