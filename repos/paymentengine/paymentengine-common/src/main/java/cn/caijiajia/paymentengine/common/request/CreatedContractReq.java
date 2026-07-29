package cn.caijiajia.paymentengine.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 创建协议请求对象
 * @author: wuqingwu
 * @create: 2023/12/05 11:17
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatedContractReq {

    @ApiModelProperty("业务唯一流水号")
    @NotBlank(message = "流水号不能为空")
    private String bizSerial;
    @ApiModelProperty("uid")
    @NotBlank(message = "uid不能为空")
    private String uid;
    @ApiModelProperty("协议编码")
    @NotBlank(message = "协议编码不能为空")
    private String contractCode;
    @ApiModelProperty("协议子编码")
    @NotBlank(message = "协议子编码不能为空")
    private String contractSubCode;
    @ApiModelProperty("签订日期")
    @NotNull(message = "签署日期不能为空")
    private Date signDate;
    @ApiModelProperty("协议参数")
    private Map<String, Object> sceneParamMap = new HashMap();

    @ApiModelProperty("扩展信息")
    private Map<String, Object> extInfo;

    @ApiModelProperty("生命周期,埋点使用")
    private String lifeToken;
}
