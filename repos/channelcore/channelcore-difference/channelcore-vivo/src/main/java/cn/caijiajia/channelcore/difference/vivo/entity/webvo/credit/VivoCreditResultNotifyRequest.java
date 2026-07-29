package cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit;


import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;


import static cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode.BIZ_SUCCESS;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoCreditResultNotifyRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 668644025723668458L;

    /**
     * 操作结果
     **/
    @Builder.Default
    private String resultCode =BIZ_SUCCESS.getCode();
    /**
     * 错误描述
     **/
    private String errorMsg =BIZ_SUCCESS.getMsg();

    private Object data;


    public static VivoCreditResultNotifyRequest success(Object data){
        return VivoCreditResultNotifyRequest.builder()
                .resultCode(BIZ_SUCCESS.getCode())
                .errorMsg(BIZ_SUCCESS.getMsg())
                .data(data)
                .build();
    }
}
