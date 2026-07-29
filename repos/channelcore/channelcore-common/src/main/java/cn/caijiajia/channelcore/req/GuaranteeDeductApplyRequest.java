package cn.caijiajia.channelcore.req;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.List;

/**
 * 融担代扣申请请求
 *
 * @author liuchenglong
 * @date 2025-10-10 14:47
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeDeductApplyRequest {

    /**
     * 中禾信Uid
     */
    @NotBlank(message = "中禾信uid不能为空")
    private String uid;

    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
    private String channel;

    /**
     * 内部订单号
     */
    @NotBlank(message = "内部订单号不能为空")
    private String orderNo;

    /**
     * 渠道代扣流水号
     */
    @NotBlank(message = "渠道代扣流水号不能为空")
    private String deductSerial;

    /**
     * 扣款金额
     */
    @NotNull(message = "还款金额不能为空")
    @Positive(message = "还款金额必须大于0")
    private Integer deductAmount;

    /**
     * 期数
     */
    private List<Integer> stages;
}
