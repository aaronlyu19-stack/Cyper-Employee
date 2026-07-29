package cn.caijiajia.channelcore.difference.jingdong.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongNotifOutDTO extends RestFulResponseBody {
    private static final long serialVersionUID = 1121212333122266L;
    /** 资方编号 **/
    private String lenderId;
    /** 接口编号 **/
    private String interfaceId;
    /** 报文信息
     * 返回回来的数据是 JSON 转换 JingdongCommonMsg **/
    private String commonMsg;

}
