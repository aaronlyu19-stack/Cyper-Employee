package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

/**
 * 申请开户响应
 *
 * @author: wuqingwu
 * @create: 2025/05/09 15:33
 */
@Setter
@Getter
public class ApplyOpenAccountResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 渠道账号
     */
    private String channelAccountNo;

    /**
     * 渠道会员号
     */
    private String channelMemberNo;

    /**
     * 待验证
     * 当返回结果为处理中时，才会判断该状态
     * false: 无需验证
     * true：待验证
     */
    private boolean pendingVerification = false;
}
