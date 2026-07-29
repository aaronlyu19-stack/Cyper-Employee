package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author : wangzhicheng
 * @create 2023/2/9 5:28 PM
 */
@Getter
@Setter
@ApiModel(description = "Ares人工扣款历史查询请求")
public class ManualDeductionAresHisQueryReq {

    @ApiModelProperty("客户号")
    private List<String> customerNoList;

    @ApiModelProperty("扣款订单号")
    private String orderNo;

    @ApiModelProperty("UID")
    private String uid;

    @ApiModelProperty("手机号")
    private String mobileNo;

    @ApiModelProperty("姓名")
    private String userName;

    @ApiModelProperty("扣款卡号")
    private String deductCardNo;

    @ApiModelProperty("经办Id")
    private List<String> operatorIdList;

    @ApiModelProperty("扣款状态,PROCESSING-处理中, SUCCESS-成功, PART_SUCCESS-部分成功, FAILURE-失败")
    private List<String> deductStatus;

    @ApiModelProperty("扣款方式")
    private String deductType;

    @ApiModelProperty("外部发起人")
    private List<String> extraOperatorList;

    @ApiModelProperty("扣款开始日期")
    @NotNull(message = "扣款开始日期不能为空")
    private Date deductDateStart;

    @ApiModelProperty("扣款结束日期")
    @NotNull(message = "扣款结束日期不能为空")
    private Date deductDateEnd;

    @NotNull(message = "当前页不能为空")
    @ApiModelProperty("当前页")
    private Integer currentPage;

    @NotNull(message = "页大小不能为空")
    @ApiModelProperty("页大小")
    private Integer pageSize;
}
