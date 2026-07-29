package cn.caijiajia.channelcore.difference.jingdong.entity.mqdto;

import cn.caijiajia.channelcore.facade.Request;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongNotifInDTO implements Request {
	/** 资方编号 **/
	@Builder.Default
    private String lenderId="CRPLV2_HUANBEI";
    /** 接口编号 **/
    private String interfaceId;
    /** 报文信息
     * 请求进来的数据是 JingdongCommonMsg 转换 JSON **/
    private String commonMsg;
}
