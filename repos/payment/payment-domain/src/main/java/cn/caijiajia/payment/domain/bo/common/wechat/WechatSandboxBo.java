package cn.caijiajia.payment.domain.bo.common.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * Created by qmac on 17/4/9.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@XStreamAlias("xml")
public class WechatSandboxBo {

    @XStreamAlias("mch_id")
    private String mchId;

    @XStreamAlias("nonce_str")
    private String nonceStr;

    @XStreamAlias("sign")
    private String sign;
}
