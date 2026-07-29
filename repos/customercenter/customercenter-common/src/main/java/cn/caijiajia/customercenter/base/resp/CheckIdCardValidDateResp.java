package cn.caijiajia.customercenter.base.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 验证身份有效期接口返回实体类
 *
 * @author 陈敬轩
 * @date 2024/9/24 下午7:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("验证身份有效期接口返回实体")
public class CheckIdCardValidDateResp {

    /**
     * 是否失效，true为失效，false为有效
     */
    @ApiModelProperty("是否失效")
    private boolean invalid;

    /**
     * 失效原因
     */
    @ApiModelProperty("失效原因")
    private String reason;

    /**
     * 原因代码
     */
    @ApiModelProperty("原因代码")
    private int reasonCode;

}
