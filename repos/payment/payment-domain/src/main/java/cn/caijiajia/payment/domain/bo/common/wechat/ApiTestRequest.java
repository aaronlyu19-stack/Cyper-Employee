package cn.caijiajia.payment.domain.bo.common.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author LiLinZhi
 * @date 2018-05-17 上午9:43
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@XStreamAlias("xml")
public class ApiTestRequest {

    //商户号
    @NotBlank
    @XStreamAlias("mch_id")
    private String mchId;

    //随机字符串
    @XStreamAlias("nonce_str")
    private String nonceStr;

    //签名
    @XStreamAlias("sign")
    private String sign;

}
