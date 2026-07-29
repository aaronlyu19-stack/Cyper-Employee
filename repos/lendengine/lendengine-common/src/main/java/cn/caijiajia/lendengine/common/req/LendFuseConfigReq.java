package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.common.req<br>
 * Date: 2020-07-17<br>
 * Time: 11:10<br>
 *
 * @author zhangzhiwei
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("熔断新增更新请求参数")
public class LendFuseConfigReq {


    @ApiModelProperty(value = "资方id,多个以逗号隔开")
    private String assetProductId;

    @ApiModelProperty(value = "hold账开关")
    private String fuseStatus;


    @ApiModelProperty(value = "查询页码")
    private int page;

    @ApiModelProperty(value = "页码资料数")
    private int pageSize;

    @ApiModelProperty(value = "Fuse类型")
    private String fuseType;

    @ApiModelProperty(value = "请求来源")
    private String source;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    @ApiModelProperty(value = "主键id")
    private Integer id;

    @ApiModelProperty(value = "更新类型")
    private String updateType;

    @ApiModelProperty(value = "预约时间段")
    private List<DatePeriod> reserveTimes;

    @ApiModelProperty(value = "冷静期")
    private Integer freezeTime;

    @ApiModelProperty(value = "观察期")
    private Integer observeTime;

    @Data
    public static class DatePeriod {

        @ApiModelProperty(value = "预约id")
        private Integer id;

        @ApiModelProperty(value = "预约开始时间")
        private String beginDate;

        @ApiModelProperty(value = "预约结束时间")
        private String endDate;

        @ApiModelProperty(value = "状态")
        private String status;
    }


}
