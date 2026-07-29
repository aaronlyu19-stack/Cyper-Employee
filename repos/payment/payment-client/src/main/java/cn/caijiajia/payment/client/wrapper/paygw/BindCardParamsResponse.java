package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * 获取绑卡交易申请参数响应
 * @version 1.0.0
 * @date 2021/11/4
 */
@Data
public class BindCardParamsResponse implements IBaseResult {
    /**
     * code
     */
    private String code;

    /**
     * 提示信息
     */
    private String message;

    /**
     * 渠道方的交易流水号
     */
    private String thirdPartySerial;

    /**
     * 提交状态
     */
    private String status;

    /**
     * 签约渠道申请地址
     */
    private String bankUrl;

    /**
     * 一键绑卡申请地址参数
     */
    private String bankParams;

    /**
     * 响应扩展域
     */
    private JSONObject extend;
}
