package cn.caijiajia.channelcore.req;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 融担代扣提交请求
 *
 * @author liuchenglong
 * @date 2025-10-15 11:18
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeDeductSubmitRequest {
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
     * 渠道代扣流水号
     */
    @NotBlank(message = "渠道代扣流水号不能为空")
    private String deductSerial;
}
