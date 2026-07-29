package cn.caijiajia.channelcore.req;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 融担渠道待还查询请求
 *
 * @author liuchenglong
 * @date 2025-10-10 13:31
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeUnpaidQueryRequest {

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
     * 渠道待还查询流水号
     */
    @NotBlank(message = "渠道待还查询流水号不能为空")
    private String requestSerial;
}
