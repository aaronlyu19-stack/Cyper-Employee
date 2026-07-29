package cn.caijiajia.channelcore.components.domain.credit;

import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 16:22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("授信结果同步请求对象")
public class SyncAuditResultBO implements Serializable {


    private static final long serialVersionUID = -2777342781351749366L;

    @ApiModelProperty("授信申请号")
    @NotBlank(message = "授信申请号不能为空")
    private String applyNo;

    /**
     * 渠道
     */
    @ApiModelProperty("渠道")
    @NotBlank(message = "渠道不能为空")
    private String channel;

    /**
     * 授信审核状态
     */
    @ApiModelProperty("授信审核状态：ACCEPT(审核通过),FAIL(审核失败)")
    @NotBlank(message = "授信审核状态不能为空")
    private SubmitStatusEnum creditStatus;

    /**
     * 审核被拒原因
     */
    @ApiModelProperty("审核被拒原因")
    private String rejectMsg;

    /**
     * 审核被拒CODE
     */
    @ApiModelProperty("审核被拒CODE")
    private String rejectCode;

    /**
     * 额度明细
     */
    @Valid
    @ApiModelProperty("额度明细对象")
    private List<AccountBalanceDetailBO> accountBalanceDetailList;

}
