package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import cn.caijiajia.channelcoreapi.api.controller.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <pre>
 * 提审请求结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class UserCloseRegisterReq extends BaseReq {


    private static final long serialVersionUID = -1401485363380080293L;

    @ApiModelProperty("指定用户uid")
    @NotBlank(message = "uid(用户uid)不能为空")
    private String uid;

    @ApiModelProperty("流水号")
    private String serialNo;
}
