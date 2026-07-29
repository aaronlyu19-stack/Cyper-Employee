package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * 交易结果
 *
 * 非 FullParam 结尾字段为上游系统传入原始信息
 * FullParam 结尾字段为 payment 填充参数
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class TransResultBo {

    /**
     * 交易结果 不能为空
     */
    private TransResultStatus transResultStatus;

    /**
     * 渠道返回的code , 数字类型
     */
    private Integer code;

    /**
     * 渠道返回的描述
     */
    private String message;

    /**
     * 根据渠道code转换后code
     */
    private Integer hbCode;

    /**
     * 根据渠道code转换后code
     */
    private String hbMessage;

    /**
     * 最后一个代收渠道
     */
    private ThirdPartyChannel lastThirdPartyChannel;

    /**
     * 最后一个代收渠道，包含业务场景的渠道编码
     */
    private ThirdPartyChannel lastRealChannel;

    /**
     * hb传给支付机构的交易流水号
     */
    private String merchSerial;

    /**
     * hb传给支付机构的商户号
     */
    private String merchId;

    /**
     * 交易日
     */
    private Date merchDate;

    /**
     * 渠道方返回流水号
     */
    private String thirdPartySerial;

    private JSONObject extend;

}
