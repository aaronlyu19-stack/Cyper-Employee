package cn.caijiajia.customeroperation.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 功能描述：客户中心查询模版信息Req
 *
 * @author 刘豪
 * @date 2024/5/02 16:40
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCenterTemplateReq {

    /**
     * 信息字段编码
     * 如果带了参数就会返回具体的字段及枚举信息
     */
    @ApiModelProperty("code")
    private List<String> code;


    /**
     * 信息分类
     *
     * @see cn.caijiajia.customeroperation.common.enums.TemplateTypeEnum
     */
    @NotEmpty(message = "信息分类不能为空")
    @ApiModelProperty("templateType")
    private List<String> templateType;

}
