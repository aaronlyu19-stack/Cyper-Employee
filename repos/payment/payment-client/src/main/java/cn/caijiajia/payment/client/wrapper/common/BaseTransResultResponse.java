package cn.caijiajia.payment.client.wrapper.common;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

/**
 * 交易结果公共响应
 *
 * @date 2021-10-31 15:24
 */
public class BaseTransResultResponse {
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

    public TransResultStatus getTransResultStatusEnum() {
        return transResultStatusEnum;
    }

    public void setTransResultStatusEnum(TransResultStatus transResultStatusEnum) {
        this.transResultStatusEnum = transResultStatusEnum;
    }

    public String getThirdPartyCode() {
        return thirdPartyCode;
    }

    public void setThirdPartyCode(String thirdPartyCode) {
        this.thirdPartyCode = thirdPartyCode;
    }

    public String getThirdPartySerial() {
        return thirdPartySerial;
    }

    public void setThirdPartySerial(String thirdPartySerial) {
        this.thirdPartySerial = thirdPartySerial;
    }

    public String getThirdPartyMessage() {
        return thirdPartyMessage;
    }

    public void setThirdPartyMessage(String thirdPartyMessage) {
        // todo: 对应 trans_log 中 message 字段，该字段长度为：200
        this.thirdPartyMessage = StringUtils.left(thirdPartyMessage, 200);
    }

    public Date getThirdPartyFinishTime() {
        return thirdPartyFinishTime;
    }

    public void setThirdPartyFinishTime(Date thirdPartyFinishTime) {
        this.thirdPartyFinishTime = thirdPartyFinishTime;
    }

}
