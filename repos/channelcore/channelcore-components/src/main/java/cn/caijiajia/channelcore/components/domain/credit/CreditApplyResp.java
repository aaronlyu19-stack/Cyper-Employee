package cn.caijiajia.channelcore.components.domain.credit;

import cn.caijiajia.channelcore.constants.enums.ApplyResultEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：申请相应参数
 *
 * @author 夏宇
 * @date 2024/8/5 16:35
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("申请响应")
public class CreditApplyResp {
    @ApiModelProperty("用户uid")
    private String uid;
    @ApiModelProperty("用户lawId")
    private String lawId;
    @ApiModelProperty("是否服务成功")
    private boolean success;
    @ApiModelProperty("异常编码")
    private String errorCode;
    @ApiModelProperty("异常消息 进件提交失败时返回失败原因")
    private String returnMessage;
    @ApiModelProperty("处理状态")
    private ApplyResultEnum processStatus;
    @ApiModelProperty("客户号")
    private String customerNo;

}
