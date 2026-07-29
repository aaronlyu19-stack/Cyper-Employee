package cn.caijiajia.channelcore.difference.jingdong.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongOutDTO extends RestFulResponseBody {
	private static final long serialVersionUID = 3888935110248803661L;
	/** 资方编号 **/
    @Builder.Default
    private String lenderId = "CRPLV2_HUANBEI";
    /** 接口编号 **/
    private String interfaceId;
    /** 报文信息
     * 响应出去的数据是 JingdongCommonMsg 转换 JSON **/
    private String commonMsg ;
}
