package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 代扣结果响应
 *
 * @date 2021-09-17 20:20
 */
@Setter
@Getter
public class UserPayPayGwResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 分账信息
     */
    private List<MulShareInfo> payChannelMulShareInfoList;

    /**
     * 同步响应非终态是否需要持久化到DB
     */
    private boolean unknownRespNeedSyncDB = false;

    /**
     * trans_log extend key 集合
     * bankTransSerial：银行流水号
     */
    private JSONObject extend;

    /**
     * 当前协议签约对应签约记录id
     */
    private String signContractOrderNo;

}
