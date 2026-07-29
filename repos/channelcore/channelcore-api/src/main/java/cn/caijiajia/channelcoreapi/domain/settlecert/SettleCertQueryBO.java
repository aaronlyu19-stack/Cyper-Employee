package cn.caijiajia.channelcoreapi.domain.settlecert;

import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 结算证明查询业务对象
 *
 * @author liuchenglong
 * @date 2025-09-01 15:33
 */
@Getter
@Setter
@Accessors(chain = true)
public class SettleCertQueryBO extends BaseBO {

    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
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
     * 借款流水号
     */
    private String channelLendSerial;

}
