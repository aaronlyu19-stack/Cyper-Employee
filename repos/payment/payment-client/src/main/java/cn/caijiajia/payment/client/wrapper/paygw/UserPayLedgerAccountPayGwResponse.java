package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

/**
 * 分账结果响应
 */
@Setter
@Getter
public class UserPayLedgerAccountPayGwResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 从渠道方返回结果中提取出的一些关键信息
     */
    private JSONObject extend;

    /**
     * 支付渠道分账流水号
     */
    private String thirdPartySerial;

    /**
     * 当前分账交易对应的代扣交易流水号
     */
    private String userPayThirdPartySerial;

    /**
     * paygw 返回响应为 null
     * @return
     */
    public static UserPayLedgerAccountPayGwResponse buildResponseIsNull() {
        UserPayLedgerAccountPayGwResponse userPayLedgerAccountPayGwResponse = new UserPayLedgerAccountPayGwResponse();
        userPayLedgerAccountPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        return userPayLedgerAccountPayGwResponse;
    }
}
