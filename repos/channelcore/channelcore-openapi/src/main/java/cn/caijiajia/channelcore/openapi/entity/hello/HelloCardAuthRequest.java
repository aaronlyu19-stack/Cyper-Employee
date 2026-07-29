package cn.caijiajia.channelcore.openapi.entity.hello;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 卡鉴权
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
public class HelloCardAuthRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 501196691559951918L;

    /**
     * 渠道用户id
     */
    private String openId;
    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 卡id
     */
    private String checkId;

    /**
     * 订单号
     */
    private String loanApplyId;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 鉴权环节
     * LEND
     * REPAY
     */
    private String sceneType;



}
