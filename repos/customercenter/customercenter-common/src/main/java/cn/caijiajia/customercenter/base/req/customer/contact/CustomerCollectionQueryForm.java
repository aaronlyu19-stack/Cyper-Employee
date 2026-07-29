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
 * 号码服务查询表单
 *
 * @author 黄士民
 * @date 2024/6/18 14:57
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerCollectionQueryForm {

    /**
     * uid集合
     */
    @ApiModelProperty("uid集合")
    @NotEmpty(message = "uid不能为空")
    private List<String> uids;
    /**
     * 号码类型
     */
    @ApiModelProperty("号码类型")
    @NotBlank(message = "号码类型不能为空")
    private String phoneType;
    /**
     * 时间类型 ONE_YEAR : 最近一年 USER_DEFINED ：用户自定义
     */
    @ApiModelProperty("时间类型")
    private String timeType;
    /**
     * 创建时间的开始时间
     */
    @ApiModelProperty("创建时间的开始时间")
    @NotBlank(message = "开始时间不能为空")
    private String createdStart;
    /**
     * 创建时间的结束时间
     */
    @ApiModelProperty("创建时间的结束时间")
    @NotBlank(message = "结束时间不能为空")
    private String createdEnd;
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
