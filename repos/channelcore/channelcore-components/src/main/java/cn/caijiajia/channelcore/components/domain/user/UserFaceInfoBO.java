package cn.caijiajia.channelcore.components.domain.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 用户人脸信息
 * @author xiayu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("人脸对象")
public class UserFaceInfoBO {
    /**
     * 文件路径 不包含文件名
     */
    @ApiModelProperty("影像路径")
    @NotBlank(message = "影像路径不能为空")
    private String filePath;

    /**
     * 供应商
     */
    @ApiModelProperty("供应商")
    private String supplier;

    /**
     * 对客采集时间
     */
    @NotNull(message = "对客采集时间不能为空")
    @ApiModelProperty("对客采集时间")
    private Date collectAt;

}