package cn.caijiajia.customercenter.base.req.customer.contact;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 查询号码服务最新的记录请求参数
 *
 * @author 黄士民
 * @date 2024/6/18 13:48
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerCollectionLatestReq {

    /**
     * 查询uid
     */
    @ApiModelProperty("查询uid")
    @NotEmpty(message = "uid不能为空")
    private List<String> uidList;
    /**
     * 查询系统
     */
    @ApiModelProperty("查询系统")
    @NotBlank(message = "查询系统不能为空")
    private String querySystem;
    /**
     * 使用场景
     */
    @ApiModelProperty("使用场景")
    @NotBlank(message = "使用场景不能为空")
    private String useScene;
}
