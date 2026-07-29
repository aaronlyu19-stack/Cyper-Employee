package cn.caijiajia.channelcore.components.domain.file;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/11/22 18:17
 */
@Getter
@Setter
public class SubHBLendFile extends HBLendFile{

    @ApiModelProperty("子订单号")
    private String subOrderNo;
    

    @ApiModelProperty("子资金包")
    @JsonProperty
    private String subAssetId;
}
