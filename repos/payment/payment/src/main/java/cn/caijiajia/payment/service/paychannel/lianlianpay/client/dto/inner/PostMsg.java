package cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostMsg {

    /**
     * 商户号
     */
    @JSONField(name = "oid_partner")
    private String merchantId;

    /**
     * 负载
     */
    @JSONField(name = "pay_load")
    private String payLoad;
}
