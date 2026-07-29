package cn.caijiajia.channelcoreapi.api.handler.bean.settlecert;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertExtendInfoBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 结清证明申请
 *
 * @author liuchenglong
 * @date 2025-09-01 11:28
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SettleCertApplyReq extends BaseReq {
    private static final long serialVersionUID = -3874260369457889963L;

    /**
     * 申请流水号
     */
    @NotBlank(message = "申请流水号不能为空")
    private String applySerial;

    /**
     * 借款流水号
     */
    private String channelLendSerial;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 结清证明扩展信息
     */
    private SettleCertExtendInfoBO extendInfo;

    /**
     * 订单号
     */
    private String orderNo;

}
