package cn.caijiajia.payment.domain.bo.common.bizflow;

import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 静默签约流程需要的数据
 * @version 1.0.0
 * @since 2021/7/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SilentSignProcessBO {

    //静默签约必要的请求字段
    private SilentSignKeyData reqBody;

    // 活动引擎任务批次号
    private String batchCode;

    //UID
    @NotBlank(message = "uid 不能为空")
    private String uid;

    //业务编码
    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    //业务流水号
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    //主要验卡渠道
    @NotNull(message = "mainValidationChannel 不能为空")
    private ValidationChannel mainValidationChannel;

    //二级验卡渠道
    @NotNull(message = "secondaryValidationChannel 不能为空")
    private ValidationChannel secondaryValidationChannel;

    private String eventNo;
}
