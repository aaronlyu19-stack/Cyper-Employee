package cn.caijiajia.channelcore.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 16:22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("授信额度查询请求对象")
public class QueryCreditResultReq implements Serializable {


    private static final long serialVersionUID = 7450805032157623211L;

    @ApiModelProperty("授信申请号")
    @NotBlank(message = "授信申请号不能为空")
    private String applyNo;
    /**
     * 渠道
     */
    @ApiModelProperty("渠道")
    @NotBlank(message = "渠道不能为空")
    private String channel;

    /**
     * 产品列表
     */
    private List<String> productList;
}
