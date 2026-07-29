package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayQueryBo;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 代扣结果查询请求
 *
 * @date 2021-09-17 20:20
 */
@Setter
@Getter
public class UserPayResultQueryPayGwRequest extends BasePayGwRequest {

    /**
     * 请求第三方渠道参数
     */
    private ThirdChannelForm thirdChannelForm;

    /**
     * 和第三方渠道交互参数
     */
    @Setter
    @Getter
    public static class ThirdChannelForm {

        private TransInfo transInfo;

        private MerchInfo merchInfo;

        private JSONObject extend;

    }

    /**
     * 交易信息
     */
    @Setter
    @Getter
    public static class TransInfo {

        /**
         * 交易流水号
         */
        private String merchSerial;

        /**
         * 交易创建时间，trans_log.created_at
         */
        private Date createdAt;

        private Date thirdPartyPayTime;

        /**
         * 分账信息
         */
        private List<MulShareInfo> mulShareInfoList;

        /**
         * 全局唯一值，用于宝付请求参数。每次请求都不能相同
         */
        private String transSerialNo;

        /**
         * 订单号
         */
        private String orderNo;

        /**
         * 扩展信息
         */
        private JSONObject extend;

    }

    /**
     * 商户信息
     */
    @Setter
    @Getter
    public static class MerchInfo {

        /**
         * 商户号
         */
        private String merchId;

        /**
         * 商户个性化配置信息
         */
        private String merchIdInfoJson;

        /**
         * 个性化配置信息
         */
        private JSONObject extend;

    }

    public static UserPayResultQueryPayGwRequest buildUserPayQueryBo2This(UserPayQueryBo userPayQueryBo, String appId, String interfaceId) {

        ChannelInfoBo channelInfoBo = userPayQueryBo.getChannelInfoBoFullParam();
        UserPayResultQueryPayGwRequest.MerchInfo uprqpgrMerchInfo = new UserPayResultQueryPayGwRequest.MerchInfo();
        uprqpgrMerchInfo.setMerchId(channelInfoBo.getMerchIdFullParam());
        uprqpgrMerchInfo.setMerchIdInfoJson(JSONObject.toJSONString(channelInfoBo.getMerchantIdInfoFullParam()));

        TransInfoBo transInfoBo = userPayQueryBo.getTransInfoBo();
        UserPayResultQueryPayGwRequest.TransInfo uprqpgrTransInfo = new UserPayResultQueryPayGwRequest.TransInfo();
        uprqpgrTransInfo.setMerchSerial(transInfoBo.getMerchSerialFullParam());

        // 新增查询参数 createdAt,thirdPartyPayTime,mulShareInfoList 王亦非
        uprqpgrTransInfo.setCreatedAt(transInfoBo.getCreatedAt());
        uprqpgrTransInfo.setThirdPartyPayTime(transInfoBo.getThirdPartyPayTime());
        uprqpgrTransInfo.setMulShareInfoList(transInfoBo.getMulShareInfoList());
        uprqpgrTransInfo.setOrderNo(transInfoBo.getOrderNo());

        // 扩展信息
        JSONObject extend = transInfoBo.getExtend();
        if (!Objects.isNull(extend)) {
            uprqpgrTransInfo.setExtend(extend);
        }

        UserPayResultQueryPayGwRequest.ThirdChannelForm thirdChannelForm = new UserPayResultQueryPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setMerchInfo(uprqpgrMerchInfo);
        thirdChannelForm.setTransInfo(uprqpgrTransInfo);

        UserPayResultQueryPayGwRequest userPayResultQueryPayGwRequest = new UserPayResultQueryPayGwRequest();
        userPayResultQueryPayGwRequest.setAppId(appId);
        userPayResultQueryPayGwRequest.setInterfaceId(interfaceId);
        userPayResultQueryPayGwRequest.setThirdChannelForm(thirdChannelForm);

        return userPayResultQueryPayGwRequest;
    }
}
