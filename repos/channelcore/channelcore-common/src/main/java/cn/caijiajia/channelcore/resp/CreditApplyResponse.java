package cn.caijiajia.channelcore.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 19:23
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@ApiModel("授信申请响应对象")
public class CreditApplyResponse extends BaseResp implements Serializable {


    private static final long serialVersionUID = 1226983705561286070L;

    @ApiModelProperty("授信申请号")
    private String applyNo;

    @ApiModelProperty("内部授信申请号")
    private String lawId;

    @ApiModelProperty("授信状态：INIT(提交成功),PROCESSING(提交处理中),SUBMIT_SUCCESS(提交审核成功),AUDITING(审核中),ACCEPT(审核通过),FAIL(处理失败),FINISH(处理完成)")
    private String creditStatus;

    @ApiModelProperty("小贷uid")
    private String uid;

}
