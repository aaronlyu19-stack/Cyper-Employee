package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Auther: handian
 * @Date: 2021/1/13 2:30 下午
 * @Description:
 */
@Data
public class OssLogReq {

    @ApiModelProperty(value = "用户编号")
    private String uid;

    @NotNull(message = "startDate不能为空")
    @ApiModelProperty(value = "开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;

    @NotNull(message = "endDate不能为空")
    @ApiModelProperty(value = "结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;

    @ApiModelProperty(value = "路由结果")
    private String result;

    @ApiModelProperty(value = "路由类型")
    private String type;


    @ApiModelProperty(value = "查询页码")
    private Integer page = 1;

    @ApiModelProperty(value = "页码资料数")
    private Integer pageSize = 20;



}
