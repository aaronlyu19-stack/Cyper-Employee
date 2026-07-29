package cn.caijiajia.hbloandeal.card.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 相机权限许可
 *
 * @author sjh
 * @date 2021/11/5 5:08 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Permission {
    @ApiModelProperty("是否强制")
    private boolean isRequired;

    @ApiModelProperty("阻留信息")
    private String detainMessage;

    @ApiModelProperty("是否挽留")
    private boolean isDetain;

    @ApiModelProperty("开启相机权限引导语")
    private String guideToSettingMessage;

}
