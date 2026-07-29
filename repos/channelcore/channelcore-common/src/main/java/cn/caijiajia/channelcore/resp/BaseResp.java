package cn.caijiajia.channelcore.resp;

import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author 夏宇
 * @date 2024/8/14
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BaseResp {

    // 1. 业务
    // 2. exception系统异常（外部异常、配置异常、系统异常）
    @ApiModelProperty("响应码")
    private String code = RespChannelCoreCode.SUCCESS.getCode();

    @ApiModelProperty("响应信息")
    private String msg = RespChannelCoreCode.SUCCESS.getMsg();

    public static BaseResp fail(String code, String desc) {
        return new BaseResp(code, desc);
    }

    public  BaseResp success() {
        return new BaseResp(RespChannelCoreCode.SUCCESS.getCode(), RespChannelCoreCode.SUCCESS.getMsg());
    }
}
