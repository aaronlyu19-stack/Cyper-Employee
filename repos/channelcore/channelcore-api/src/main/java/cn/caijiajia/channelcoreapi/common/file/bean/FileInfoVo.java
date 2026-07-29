package cn.caijiajia.channelcoreapi.common.file.bean;


import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import cn.caijiajia.channelcoreapi.domain.file.ContractInfoBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 文件信息
 * @Author: Xia Yu
 * @Date:Create: in 2024/8/30 16:11
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileInfoVo {


    @ApiModelProperty("文件类型枚举")
    @NotNull(message = "文件类型枚举不能为空")
    private ImageType fileTypeEnum;

    @ApiModelProperty("原始文件路径")
    @NotBlank(message = "原始文件路径不能为空")
    private String originalFilePath;

    @ApiModelProperty("供应商")
    private String supplier;

    @ApiModelProperty("对客采集时间")
    private Date collectAt;

    @ApiModelProperty("协议信息对象")
    private ContractInfoBO contractInfo;
}
