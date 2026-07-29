package cn.caijiajia.lendengine.lendapply.bizflow.dto.input;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 该类中的参数对应上游的入参，一般初始化后不进行变更
 *
 * @author liMingLiang
 */
@Data
public class LendApplyTerminateInput {

    /**
     * uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 业务流水号，关联交易，幂等
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 借款订单号
     */
    @NotBlank(message = "stageOrderNo 不能为空")
    private String stageOrderNo;

    /**
     * 借款来源，该字段在转化为枚举 {@linkplain LendApplyBo#getLendSource()} 后，则不应再使用
     */
    @NotBlank(message = "lendSource 不能为空")
    private String lendSource;

    /**
     * 取消放款的原因
     */
    @NotBlank(message = "reason 不能为空")
    private String reason;
}
