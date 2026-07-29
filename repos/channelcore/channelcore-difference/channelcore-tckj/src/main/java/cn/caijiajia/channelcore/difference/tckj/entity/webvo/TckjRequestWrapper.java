package cn.caijiajia.channelcore.difference.tckj.entity.webvo;

import cn.caijiajia.channelcore.difference.tckj.common.http.Signable;
import cn.caijiajia.channelcore.facade.Request;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 58同城公共请求参数
 *
 * @author wangtaotao
 */
@Data
@NoArgsConstructor
public class TckjRequestWrapper implements Request {

    /**
     * 公共参数
     * 机构id，由58统一提供
     */
    @Signable
    private String appId;
    /**
     * 公共参数
     * 产品id，不同机构可能有多个产品，由58统一提供
     */
    @Signable
    private String productId;
    /**
     * 公共参数
     * 单位：毫秒(System.currentTimeMillis())，长度：13；该字段与服务方时间相差不能超过30分钟。
     */
    @Signable
    private Long _t;
    /**
     * RSA公钥加密后的AES秘钥，每次请求随机生成
     */
    @Signable
    private String key;
    /**
     * RAS签名，对公共请求参数中除sign字段的所有参数签名的结果
     */
    private String sign;
    /**
     * 用户唯一标识
     * 58不建议使用
     */
    @Signable
    private String uid;
    /**
     * 密文业务数据，为AES加密后的业务参数
     */
    @Signable
    private String params;

    /**
     * 转换RSA加密策略内容
     *
     * @return
     */
    public JSONObject toRSAStrategyJSONObject() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("sign", this.sign);
        jsonObject.put("params", this.params);
        jsonObject.put("appId", this.appId);
        jsonObject.put("key", this.key);
        jsonObject.put("_t", this._t);
        jsonObject.put("uid", this.uid);
        jsonObject.put("productId", this.productId);
        return jsonObject;
    }
}
