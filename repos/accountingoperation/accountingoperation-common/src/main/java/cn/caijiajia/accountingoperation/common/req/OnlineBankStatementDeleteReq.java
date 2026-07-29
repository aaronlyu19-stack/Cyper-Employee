package cn.caijiajia.accountingoperation.common.req;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "删除上传网银记录的请求参数")
public class OnlineBankStatementDeleteReq extends BaseReq {
    @ApiModelProperty("要删除网银记录的id集合")
    @NotEmpty(message = "id不能为空")
    List<Long> ids;

}
