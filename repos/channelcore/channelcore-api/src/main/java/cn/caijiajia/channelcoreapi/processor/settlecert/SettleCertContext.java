package cn.caijiajia.channelcoreapi.processor.settlecert;

import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertApplyBO;
import cn.caijiajia.channelcoreapi.processor.IBizContext;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * 结清证明上下文
 *
 * @author liuchenglong
 * @date 2025/09/06/16:01
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SettleCertContext implements IBizContext {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 申请流水号
     */
    private String applySerial;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 结算证明申请业务对象
     */
    @JSONField(serialize = false)
    private SettleCertApplyBO settleCertApplyBO;
}
