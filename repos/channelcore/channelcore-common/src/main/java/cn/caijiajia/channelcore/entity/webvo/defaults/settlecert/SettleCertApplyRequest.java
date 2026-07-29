package cn.caijiajia.channelcore.entity.webvo.defaults.settlecert;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 结清证明申请参数
 *
 * @author liuchenglong
 * @date 2025-09-02 17:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class SettleCertApplyRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -6863399223340428404L;

    /**
     * 渠道用户 id
     */
    private String cuid;

    /**
     * 内部用户 id
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 结清证明申请流水号
     */
    @NotBlank(message = "申请流水号不能为空")
    private String applySerial;

    /**
     * 渠道订单号
     */
    @NotBlank(message = "渠道订单号不能为空")
    private String channelLoanId;

    /**
     * 扩展信息
     */
    private SettleCertExtendRequest extendInfo;
}
