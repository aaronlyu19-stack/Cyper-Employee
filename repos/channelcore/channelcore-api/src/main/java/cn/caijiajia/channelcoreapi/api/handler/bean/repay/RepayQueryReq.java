package cn.caijiajia.channelcoreapi.api.handler.bean.repay;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 还款结果查询请求
 *
 * @author: wuqingwu
 * @create: 2025/02/12 11:19
 */
@Getter
@Setter
@Accessors(chain = true)
public class RepayQueryReq extends BaseReq {

    private static final long serialVersionUID = 5581755441553219763L;

    /**
     * 还款流水号
     */
    @NotBlank(message = "还款流水号不能为空")
    private String channelRepaySerial;


}
