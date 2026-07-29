package cn.caijiajia.payment.domain.bo.common.card;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 绑卡交易参数返回
 * @version 1.0.0
 * @date 2021/11/2
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BindCardParamsOutputBo {

    private Integer hbCode;
    /**
     * code
     */
    private String code;

    /**
     * 提示信息
     */
    private String message;

    /**
     * 交易订单号
     */
    private String orderNo;

    /**
     * 和渠道方的交易流水号
     */
    private String merchSerial;

    /**
     * 渠道方的交易流水号
     */
    private String thirdPartySerial;

    /**
     * 提交状态
     */
    private String submitStatus;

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
