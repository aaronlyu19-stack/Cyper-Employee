package cn.caijiajia.channelcore.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 17:27
 */
@Getter
@Setter
public class AdjustCreditLimitsQueryRequest {


    @ApiModelProperty("小贷uid")
    @NotBlank(message = "小贷uid不能为空")
    private String uid;

    /**
     * 产品码
     */
    @ApiModelProperty("产品列表")
    @NotEmpty(message = "产品列表不能为空")
    private List<String> productList;

}
