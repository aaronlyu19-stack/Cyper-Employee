package cn.caijiajia.repayfront.common.req.repayaudit;

import cn.caijiajia.repayfront.common.constant.AuditStatusVoEnum;
import cn.caijiajia.repayfront.common.req.paging.RFBasePagingWithTimeReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 入参传参说明：
 * 1. 入参使用优先级：auditSubmitNo > bizSerial > 其他
 * 2. auditSubmitNo，bizSerial均不传时，uid必传
 * 3. 传auditStatus，repayElementNo时，必传uid
 * 4. 未传pageNum，pageSize时，会自动填充默认值
 * 5. 传auditStatus，repayElementNo，uid时，未传timeStart，默认查询最近7天的数据
 * 6. 查询的入参时间为还款审核发起的时间
 * 7. 返回的结果集按照还款审核发起的时间倒序排列、分页
 *
 * @author liMingLiang
 * @date 2020/8/31
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "还款审核结果查询请求")
public class RepayAuditResultReq extends RFBasePagingWithTimeReq {

    @ApiModelProperty("用户uid")
    private String uid;

    @ApiModelProperty("还款审核状态")
    private AuditStatusVoEnum auditStatus;

    @ApiModelProperty("借款订单号或还享花账期")
    private String repayElementNo;

//    @ApiModelProperty("还款审核提交号，全局唯一")
//    private String auditSubmitNo;

//    @ApiModelProperty("还款申请请求业务流水号，关联上游业务流程")
//    private String bizSerial;

//    @ApiModelProperty("还款类型")
//    private RepayCategory repayCategory;
}
