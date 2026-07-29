package cn.caijiajia.customeroperation.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 功能描述：客户信息视图变更
 *
 * @author 刘豪
 * @date 2024/6/21 15:34
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerChangeLogResp {
    @ApiModelProperty("客户号")
    private String customerNo;
    @ApiModelProperty("信息名称")
    private String changeName;
    @ApiModelProperty("信息名称Code")
    private String changeCode;
    @ApiModelProperty("变更时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changeAt;
    @ApiModelProperty("变更类型")
    private String changeType;
    @ApiModelProperty("变更前值")
    private String beforeValue;
    @ApiModelProperty("变更后值")
    private String currentValue;
    @ApiModelProperty("上游流水号")
    private String bizSerial;
    @ApiModelProperty("变更渠道")
    private String channel;
    @ApiModelProperty("变更人")
    private String changeBy;
    @ApiModelProperty("变更业务场景")
    private String scene;

}
