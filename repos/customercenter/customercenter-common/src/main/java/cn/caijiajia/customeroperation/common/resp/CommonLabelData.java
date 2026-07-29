package cn.caijiajia.customeroperation.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：前端展示字段基本信息
 *
 * @author 刘豪
 * @date 2024/6/21 13:51
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonLabelData {
    @ApiModelProperty("展示label")
    private String label;
    @ApiModelProperty("展示value")
    private String value;
}
