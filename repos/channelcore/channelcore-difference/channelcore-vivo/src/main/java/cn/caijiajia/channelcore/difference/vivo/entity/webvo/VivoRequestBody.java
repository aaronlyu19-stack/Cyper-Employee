package cn.caijiajia.channelcore.difference.vivo.entity.webvo;

import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import static cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode.BIZ_SUCCESS;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoRequestBody extends RestFulRequestBody {
	private static final long serialVersionUID = -6412275022869270539L;
	/**
     * 操作结果
     **/
    @Builder.Default
    private String resultCode = BIZ_SUCCESS.getCode();
    /**
     * 错误描述
     **/
    @Builder.Default
    private String errorMsg = BIZ_SUCCESS.getMsg();

    private Object data;


    public static VivoRequestBody success(Object data) {
        return VivoRequestBody.builder()
                .resultCode(BIZ_SUCCESS.getCode())
                .errorMsg(BIZ_SUCCESS.getMsg())
                .data(data)
                .build();
    }


    public static VivoRequestBody failure(String errorCode, String errorMsg) {
        return VivoRequestBody.builder()
                .resultCode(errorCode)
                .errorMsg(errorMsg)
                .build();
    }

    public static VivoRequestBody failure(RespVivoSysCode respVivoSysCode) {
        return VivoRequestBody.builder()
                .resultCode(respVivoSysCode.getCode())
                .errorMsg(respVivoSysCode.getMsg())
                .build();
    }


}
