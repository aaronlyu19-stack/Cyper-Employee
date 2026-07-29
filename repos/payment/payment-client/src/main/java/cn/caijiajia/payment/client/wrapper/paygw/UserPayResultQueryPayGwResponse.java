package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

/**
 * 代扣结果响应
 *
 * @date 2021-09-17 20:20
 */
@Setter
@Getter
public class UserPayResultQueryPayGwResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 从渠道方返回结果中提取出的一些关键信息
     */
    private JSONObject extend;

}
