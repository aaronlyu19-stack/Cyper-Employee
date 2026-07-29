package cn.caijiajia.channelcore.req;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 渠道代扣查询请求
 *
 * @author liuchenglong
 * @date 2025-10-10 16:01
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeDeductQueryRequest {

    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
    private String channel;

    /**
     * 渠道代扣流水号
     */
    @NotBlank(message = "渠道代扣流水号不能为空")
    private String deductSerial;


}
