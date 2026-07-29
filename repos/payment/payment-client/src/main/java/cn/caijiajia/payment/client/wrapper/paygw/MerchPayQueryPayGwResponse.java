package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

/**
 * 代付申请
 *
 * @date 2021-10-31 15:14
 */
@Setter
@Getter
public class MerchPayQueryPayGwResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 从渠道方返回结果中提取出的一些关键信息
     * payChannelRespCode：渠道方原始 code，数据类型：string
     */
    private JSONObject extend;

}
