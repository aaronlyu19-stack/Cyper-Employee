package cn.caijiajia.channelcore.difference.jingdong.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongInDTO extends RestFulRequestBody {
    private static final long serialVersionUID = 1121212333122256L;
    /** 资方编号 **/
    @Builder.Default
    private String lenderId = "CRPLV2_HUANBEI";
    /** 接口编号 **/
    @NotBlank(message="接口编号必填")
    private String interfaceId;
    /** 报文信息
     * 请求进来的数据是 JSON 转换 JingdongCommonMsg **/
    @NotBlank(message="报文信息必填")
    private String commonMsg;
}
