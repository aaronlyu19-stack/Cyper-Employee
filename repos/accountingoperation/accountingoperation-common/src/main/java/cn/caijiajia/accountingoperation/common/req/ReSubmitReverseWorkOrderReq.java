package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReSubmitReverseWorkOrderReq {


    /**
     * 任务号
     */
    @NotBlank
    private String taskId;

    /**
     * 冲销原因
     */
    @NotBlank
    private String reverseReason;

    /**
     * 冲销说明
     */
    @NotBlank
    private String reverseRemark;


    /**
     * 发起人
     */
    @NotBlank
    private String operator;

    @NotBlank
    private String workOrderNo;


}

