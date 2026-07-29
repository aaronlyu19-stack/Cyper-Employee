package cn.caijiajia.customeroperation.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotNull;

/**
 * 获取身份证正反面请求体
 *
 * @author 张能华
 * @date 2025/3/31 11:44
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetCardPhotosReq {
    @ApiModelProperty("用户uid")
    private String uid;
    @ApiModelProperty("客户号")
    private String customerNo;
    @ApiModelProperty("身份证号")
    private String idCardNo;
    /**
     * 当前第几页，从1开始
     */
    @ApiModelProperty("当前第几页，从1开始")
    @NotNull(message = "页码不能为空")
    private Integer currentPage = 1;

    /**
     * 当前每页条数
     */
    @ApiModelProperty("当前每页条数")
    @NotNull(message = "分页条数不能为空")
    private Integer pageSize = 5;

    public boolean checkParams(){
        return StringUtils.isBlank(this.getIdCardNo()) && StringUtils.isBlank(this.getCustomerNo())
                && StringUtils.isBlank(this.getUid());
    }
}
