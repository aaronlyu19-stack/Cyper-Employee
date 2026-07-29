package cn.caijiajia.payment.common.bo.mgr.account;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * bpm响应
 *
 * @author: wuqingwu
 * @create: 2025/09/03 11:13
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountBpmResBo {

    @ApiModelProperty("BPM发起人uid")
    private String startUid;
    @ApiModelProperty("BPM流程ID")
    private String processInstId;
    @ApiModelProperty("BPM工单号")
    private String workOrderNo;
}
