package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

/**
 * 代扣回调参数
 *
 * @date 2021-09-29 15:24
 */
@Setter
@Getter
public class UserPayCallBackRequest {

    /**
     * 回调接口版本
     */
    public static final String MESSAGE_BODY_VERSION_V2 = "V2";

    /**
     * 交易渠道，不能为空
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 渠道方返回流水号，不能为空
     */
    private String thirdPartyMerchSerial;

    /**
     * 交易结果，不能为空
     */
    private TransResultStatus thirdPartyResult;

    /**
     * 渠道方自己生成的交易流水号
     */
    private String thirdPartySerial;

    /**
     * 渠道方返回 code
     */
    private String thirdPartyCode;

    /**
     * 渠道方返回的描述
     */
    private String thirdPartyMessage;

    /**
     * 扩展字段
     */
    private JSONObject extend;

    /**
     * 新版回调逻辑
     */
    private String version;

    private EntityTypeEnum entityTypeEnum;

    public boolean isV2() {
        if (StringUtils.isBlank(this.getVersion())) {
            return false;
        }
        return MESSAGE_BODY_VERSION_V2.equals(this.getVersion());
    }
}
