package cn.sunline.cls.own.service.api.tnt.proto;

import cn.sunline.cls.own.service.api.common.PageReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;


/**
 * <pre>
 * 账单查询请求体
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/12/14
 */
@Getter
@Setter
@ApiModel(value = "账单查询请求体")
public class StmtDetailQueryReq extends PageReqInfo {

    private static final long serialVersionUID = -3704551654591975008L;
    /**
     * 用户ID
     */
    @ApiModelProperty(value = "用户ID")
    @NotBlank(message = "用户ID不能为空")
    @JsonProperty
    private String uid;
    /**
     * 产品组代码
     */
    @ApiModelProperty(value = "产品组代码")
    @NotBlank(message = "产品组代码不能为空")
    @JsonProperty
    private String productGroupCd;
    /**
     * 账单号
     */
    @JsonProperty
    @ApiModelProperty(value = "账单号")
    @NotBlank(message = "账单号不能为空")
    private String stmtNo;

    /**
     * 是否查询归档分期
     */
    @JsonProperty
    @ApiModelProperty(value="是否查询归档分期")
    private Boolean queryArch;
}
