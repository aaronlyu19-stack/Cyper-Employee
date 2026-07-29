package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

/**
 * Date:2018/11/20
 * Time:下午1:51
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class GetPendingByPageReq {
    /*
     * 批次号
     * */
    @NotBlank(message = "批次号不能为空！")
    @ApiModelProperty("批次号")
    private String bizSerial;
    /*
     * 页大小
     * */
    @ApiModelProperty("页大小")
    private Integer pageSize = 20;
    /*
     * 当前页数
     * */
    @ApiModelProperty("当前页数")
    private Integer currentPage = 1;
    /*
     * 是否只显示异常数据
     * */
    @ApiModelProperty("是否只显示异常")
    private boolean onlyShowErrorFlag;

}
