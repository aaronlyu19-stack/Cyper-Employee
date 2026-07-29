package cn.caijiajia.channelcore.difference.liantong.entity.mqdto;

import cn.caijiajia.channelcore.facade.Request;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongNotifInDTO implements Request {

    /**
     * Api服务名称
     */
    private String api;
    /**
     * 业务接口版本
     */
    private String ver;
    /**
     * 沃账户号
     */
    private String userNo;
    /**
     * 请求流水号
     */
    private String transId;
    /**
     * 时间戳
     */
    private String ts;

    /**
     * 接口具体请求参数(json格式字符串加密后的密文串)
     */
    private String data;

    /**
     * 加密类型
     */
    private String type;

    /**
     * appkey
     */
    private String appkey;

    /**
     * 签名串
     */
    private String sign;

}
