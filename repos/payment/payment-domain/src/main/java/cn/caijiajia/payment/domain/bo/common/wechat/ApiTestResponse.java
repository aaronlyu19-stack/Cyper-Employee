package cn.caijiajia.payment.domain.bo.common.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LiLinZhi
 * @date 2018-05-17 上午9:45
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@XStreamAlias("xml")
public class ApiTestResponse {

    @XStreamAlias("return_code")
    private String returnCode;

    @XStreamAlias("return_msg")
    private String returnMsg;

    @XStreamAlias("mch_id")
    private String mchId;

    @XStreamAlias("sandbox_signkey")
    private String sandboxSignkey;

}
