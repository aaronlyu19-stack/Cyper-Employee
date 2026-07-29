package cn.caijiajia.loancore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 上报记录查询
 * @author zfl
 * @date 2025/4/16 14:02
 */
@Getter
@Setter
@ApiModel("上报记录查询")
public class LoanReportQueryReq {
    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @NotBlank(message = "用户uid不能为空")
    private String uid;

    /**
     * 借据号
     */
    @ApiModelProperty(value = "借据号")
    private List<String> billNos;
}
