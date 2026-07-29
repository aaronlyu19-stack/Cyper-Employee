package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaskReq {

    @NotNull
    @ApiModelProperty("脱敏字段")
    private String parameter;

    @NotNull
    @ApiModelProperty("脱敏类型")
    private String mask;
}
