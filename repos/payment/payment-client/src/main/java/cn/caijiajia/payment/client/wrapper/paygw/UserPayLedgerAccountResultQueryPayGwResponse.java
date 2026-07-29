package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

/**
 * 分账结果查询响应
 */
@Setter
@Getter
public class UserPayLedgerAccountResultQueryPayGwResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 从渠道方返回结果中提取出的一些关键信息
     */
    private JSONObject extend;

    /**
     * paygw 返回响应为 null
     * @return
     */
    public static UserPayLedgerAccountResultQueryPayGwResponse buildResponseIsNull() {
        UserPayLedgerAccountResultQueryPayGwResponse userPayLedgerAccountResultQueryPayGwResponse = new UserPayLedgerAccountResultQueryPayGwResponse();
        userPayLedgerAccountResultQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        return userPayLedgerAccountResultQueryPayGwResponse;
    }
}
