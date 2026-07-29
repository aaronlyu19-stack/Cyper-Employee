package cn.caijiajia.channelcoreapi.api.handler.bean.contract;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.contract.ContractPageScene;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * 获取协议页面地址请求参数
 *
 * @author 黄士民
 * @date 2025/2/28 15:45
 */
@Getter
@Setter
@Accessors(chain = true)
public class ContractPageUrlReq extends BaseReq {

    private static final long serialVersionUID = 5418828458190870287L;
    /**
     * 协议页面
     */
    @NotNull(message = "协议页面不能为空")
    private ContractPageScene contractPage;

    /**
     * 渠道订单号，贷后页面必传
     */
    private String channelLoanId;
}
