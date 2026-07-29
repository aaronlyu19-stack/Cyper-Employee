package cn.caijiajia.lendfacade.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "借款门面通用请求")
public class LendFacadeBaseRequest {

    /**
     * 用户编号
     */
    @NotEmpty(message = "uid不能为空")
    @ApiModelProperty(value = "uid")
    private String uid;
    /**
     * 业务类型
     * 参见BizTypeCode
     */
    @ApiModelProperty(value = "业务类型\n" +
            "参见BizTypeCode")
    private String bizType;

    /**
     * 借款发起渠道
     */
    @NotEmpty(message = "lendSource不能为空")
    @ApiModelProperty(value = "借款发起渠道")
    private String lendSource;

}
