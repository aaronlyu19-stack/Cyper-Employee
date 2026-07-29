package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 账户日志
 *
 * @author: wuqingwu
 * @create: 2025/08/21 18:35
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户对象")
public class AccountLogVo {

    @ApiModelProperty("账户内部编号")
    private String accountId;

    @ApiModelProperty("操作类型")
    private String operationType;

    @ApiModelProperty("审批工单号")
    private String workOrderNo;

    @ApiModelProperty("BPM流程ID")
    private String processInstId;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

}
