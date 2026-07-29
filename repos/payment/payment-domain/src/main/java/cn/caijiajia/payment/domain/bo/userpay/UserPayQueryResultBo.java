package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * userpay交易结果
 *
 * @date 2021-09-17 17:28
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPayQueryResultBo {

    /**
     * 交易结果
     */
    private TransResultStatus transResultStatusEnum;

    /**
     * payment 给支付机构的交易流水
     */
    private String merchSerial;

    /**
     * 商户号
     */
    private String merchId;

    /**
     * 交易日
     */
    private Date merchDate;

    /**
     * 代扣申请时间，payment_trans.created_at
     */
    private Date transChannelApplyTime;

    /**
     * 代扣交易完成时间，payment_trans.finish_at
     */
    private Date transChannelFinalTime;

    /**
     * payment系统code（payment根据自己的码表将渠道方返回的code转义成自己的code）
     */
    private Integer hbCode;

    /**
     * 最终交易渠道
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 最终交易渠道
     */
    private ThirdPartyChannel realChannel;

    /**
     * 外部支付机构返回的原始信息 --------------------------- begin
     */
    /**
     * 渠道方返回code
     */
    private String thirdPartyCode;

    /**
     * 渠道方返回交易流水号
     */
    private String thirdPartySerial;

    /**
     * 渠道方返回的 message
     */
    private String thirdPartyMessage;

    /**
     * 扩展信息
     */
    private JSONObject extend;
    /**
     * 外部支付机构返回的原始信息 --------------------------- end
     */
    
}
