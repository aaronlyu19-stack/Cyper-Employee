package cn.caijiajia.repayfront.audit.dto.repay.input;

import cn.caijiajia.repayfront.common.req.paging.RFBasePagingWithTimeReq;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2020/8/31
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RepayAuditResultInput extends RFBasePagingWithTimeReq {
//
//    @ApiModelProperty("还款审核提交号，全局唯一")
//    private String auditSubmitNo;
//
//    @ApiModelProperty("还款申请请求业务流水号，关联上游业务流程")
//    private String bizSerial;

    @ApiModelProperty("用户uid")
    private String uid;

    @ApiModelProperty("审核状态")
    private AuditStatus auditStatus;
//
//    @ApiModelProperty("还款类型")
//    private RepayCategory repayCategory;

    @ApiModelProperty("借款订单号或还享花账期")
    private String repayElementNo;
}
