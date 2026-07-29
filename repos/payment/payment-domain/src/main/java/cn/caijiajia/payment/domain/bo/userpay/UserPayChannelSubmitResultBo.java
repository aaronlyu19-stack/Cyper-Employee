package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * user pay提交响应
 *
 * @date 2021-08-31 10:27
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserPayChannelSubmitResultBo {

    /**
     * 当前渠道
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 当前渠道
     */
    private ThirdPartyChannel realChannel;

    /**
     * 交易结果
     */
    private TransResultStatus transResultStatus;

    /**
     * payment 传给支付渠道流水号
     */
    private String merchSerial;

    /**
     * 商户号
     */
    private String merchId;

    /**
     * 渠道放返回流水号
     */
    private String thirdPartySerial;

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
     * 扩展属性
     */
    private JSONObject extend;

    /**
     * 分账信息
     */
    private List<MulShareInfo> payChannelMulShareInfo;

    /**
     * 如果是协议支付，则对应协议签约记录id
     */
    private String signContractOrderNo;

    /**
     * TransLogInfo 转换为 UserPaySubmitResultBo
     *
     * @param transLogInfo
     */
    public static UserPayChannelSubmitResultBo buildTransLogInfo2This(TransLogInfo transLogInfo) {
        UserPayChannelSubmitResultBo userPaySubmitResultBo = new UserPayChannelSubmitResultBo();

        userPaySubmitResultBo.setTransResultStatus(transLogInfo.getResult());
        userPaySubmitResultBo.setThirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
        userPaySubmitResultBo.setRealChannel(transLogInfo.getRealChannel());
        userPaySubmitResultBo.setMerchSerial(transLogInfo.getMerchSerial());
        userPaySubmitResultBo.setMerchId(transLogInfo.getMerchId());
        userPaySubmitResultBo.setThirdPartySerial(transLogInfo.getThirdPartySerial());
        userPaySubmitResultBo.setCode(transLogInfo.getCode());
        userPaySubmitResultBo.setMessage(transLogInfo.getMessage());
        userPaySubmitResultBo.setHbCode(transLogInfo.getHbCode());

        return userPaySubmitResultBo;
    }

}
