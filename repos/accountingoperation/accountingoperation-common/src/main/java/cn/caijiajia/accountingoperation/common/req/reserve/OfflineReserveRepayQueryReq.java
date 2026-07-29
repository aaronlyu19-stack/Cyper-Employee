package cn.caijiajia.accountingoperation.common.req.reserve;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author maxinyu
 * @description:
 * @date 2023-10-12 18:43
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineReserveRepayQueryReq implements Serializable {
    private static final long serialVersionUID = 603939580296830139L;

    @ApiModelProperty("用户id")
    protected String uid;
    @ApiModelProperty("姓名")
    protected String name;
    @ApiModelProperty("手机号")
    protected String mobile;
    @ApiModelProperty("预约号")
    protected String reserveNo;
    @ApiModelProperty("预约渠道")
    protected String reserveChannel;
    @ApiModelProperty("预约状态")
    protected List<String> reserveStatus;
    @ApiModelProperty("预约起始日期")
    protected Date reserveStartDate;
    @ApiModelProperty("预约结束日期")
    protected Date reserveEndDate;
    @ApiModelProperty("操作人")
    protected String operator;
    @ApiModelProperty("外部操作人")
    private String extraOperator;

}
