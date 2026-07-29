package cn.caijiajia.payment.domain.bo.base;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 交易结果
 *
 * @date 2021-11-01 19:22
 */
@Setter
@Getter
public class BaseTransResult {

    /**
     * 交易结果
     */
    private TransResultStatus transResultStatusEnum;

    /**
     * 渠道方返回code
     */
    private String thirdPartyCode;

    /**
     * 渠道方返回交易流水号
     */
    private String thirdPartySerial;

    /**
     * 渠道方返回描述
     */
    private String thirdPartyMessage;

    /**
     * 渠道方返回的交易完成时间
     */
    private Date thirdPartyFinishTime;

}
