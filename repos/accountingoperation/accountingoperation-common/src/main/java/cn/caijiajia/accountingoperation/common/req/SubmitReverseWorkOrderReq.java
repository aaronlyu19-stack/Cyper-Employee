package cn.caijiajia.accountingoperation.common.req;

import cn.caijiajia.accountingoperation.common.bo.workorder.AttachmentBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author LiLinZhi
 * @date 2018-05-08 上午11:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubmitReverseWorkOrderReq {

    @NotNull(message = "incomeTradeReqList is not null!")
    private List<IncomeTradeReq> incomeTradeReqList;

    private String uid;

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
    private String operator;
    /**
     * 这个字段不要求前端传入 只是后端用的一个方便临时变量
     */
    private String workOrderNo;

    /**
     * 附件信息
     */
    private List<AttachmentBo> attachmentBos;

}
