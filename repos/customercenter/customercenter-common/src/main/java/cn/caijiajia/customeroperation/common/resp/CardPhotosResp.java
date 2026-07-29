package cn.caijiajia.customeroperation.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 身份证信息
 *
 * @author 张能华
 * @date 2025/3/31 11:48
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardPhotosResp {

    @ApiModelProperty("身份证信息记录主键")
    private Long id;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("上传事件")
    private String event;

    @ApiModelProperty("上传时间")
    private Date uploadTime;

    @ApiModelProperty("身份证正面base64")
    private String frontImageBase64;

    @ApiModelProperty("身份证背面base64")
    private String backImageBase64;
}
