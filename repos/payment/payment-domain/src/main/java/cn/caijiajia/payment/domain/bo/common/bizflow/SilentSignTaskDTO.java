package cn.caijiajia.payment.domain.bo.common.bizflow;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 活动引擎任务传进来的静默签约数据
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/7/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SilentSignTaskDTO {
    @NotBlank(message = "uid不能为空")
    private String uid;

    @NotBlank(message = "cardId不能为空")
    private String cardId;

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "validationChannel 不能为空")
    private String validationChannel;

    /**
     * 是否批次签约
     */
    private boolean batchSign;

}
