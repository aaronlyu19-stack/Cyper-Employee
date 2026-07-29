package cn.caijiajia.channelcore.entity.webvo;

import cn.caijiajia.channelcore.annotation.Signable;
import cn.caijiajia.channelcore.facade.Request;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 公参请求
 *
 * @author toyz
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestWrapper implements Serializable, Request {

    private static final long serialVersionUID = -4898478245487153332L;
    /**
     * 请求流水号
     **/
    @Signable
    @NotBlank(message = "请求流水号不能为空")
    private String requestNo;
    /**
     * 交易请求时间戳
     **/
    @Signable
    @NotNull(message = "交易请求时间戳不能为空")
    private Long requestTime;
    /**
     * 合作方编码
     **/
    @Signable
    @NotBlank(message = "合作方编码不能为空")
    private String partner;
    /**
     * 对业务数据进行RSA加密
     **/
    @Signable
    @NotBlank(message = "业务数据不能为空")
    private String bizContent;
    /**
     * 将返回值键值对
     **/
    @NotBlank(message = "sign签名不能为空")
    private String sign;
    /**
     * AES秘钥密文
     **/
    @Signable
    @NotBlank(message = "keyAES秘钥密文不能为空")
    private String key;
    /**
     * 合作方用户ID
     **/
    private String userId;
    /**
     * 还呗在合作方的产品ID
     **/
    private String productId;

    public JSONObject toRSAStrategyJSONObject() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("sign", this.sign);
        jsonObject.put("bizContent", this.bizContent);
        jsonObject.put("partner", this.partner);
        jsonObject.put("key", this.key);
        jsonObject.put("requestTime", this.requestTime);
        jsonObject.put("requestNo", this.requestNo);
        jsonObject.put("userId", this.userId);
        jsonObject.put("productId", this.productId);
        return jsonObject;
    }

}
