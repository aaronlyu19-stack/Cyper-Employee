package cn.caijiajia.channelcore.difference.tckj.entity.webvo;

import cn.caijiajia.channelcore.difference.tckj.common.http.Signable;
import cn.caijiajia.channelcore.difference.tckj.constants.ResCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.*;


/**
 * 58同城公共响应参数
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjResponseWrapper implements Response {
    /**
     * 业务响应码
     */
    @Signable
    @Builder.Default
    private Integer code = ResCode.SUCCESS.getCode();
    /**
     * 响应描述
     */
    @Signable
    @Builder.Default
    private String msg = ResCode.SUCCESS.getMsg();
    /**
     * 响应业务数据 JSON
     */
    @Signable
    private String data;
    /**
     * AES KEY 通信对方公钥加密
     */
    @Signable
    private String key;
    /**
     * 签名
     */
    private String sign;
}
