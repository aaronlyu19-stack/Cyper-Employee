package cn.caijiajia.customercenter.base.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 存储客户职业信息请求实体
 *
 * @author 陈敬轩
 * @date 2024/9/25 17:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaveOccupationInfoReq {

    /**
     * 客户uid
     */
    @NotNull(message = "客户不能为空")
    @ApiModelProperty("客户uid")
    private String uid;

    /**
     * 职业编码
     */
    @NotNull(message = "职业编码不能为空")
    @ApiModelProperty("职业编码")
    private String occupationCode;

    /**
     * 职业描述
     */
    @NotNull(message = "职业描述不能为空")
    @ApiModelProperty("职业描述")
    private String occupationDesc;

}
