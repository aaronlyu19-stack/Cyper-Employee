package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.req.paging.BasePagingReq;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@ApiModel(value = "日志列表查询入参")
public class MgrLogReq extends BasePagingReq {

    @NotBlank(message = "bizNo不能为空")
    private String bizNo;
    @NotBlank(message = "bizType不能为空")
    private String bizType;
}
