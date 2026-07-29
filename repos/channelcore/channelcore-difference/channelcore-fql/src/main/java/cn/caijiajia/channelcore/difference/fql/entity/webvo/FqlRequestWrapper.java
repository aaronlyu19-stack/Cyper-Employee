package cn.caijiajia.channelcore.difference.fql.entity.webvo;

import cn.caijiajia.channelcore.facade.Request;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;


/**
 * 360数科智信公共请求参数
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlRequestWrapper implements Request, Serializable {

    private static final long serialVersionUID = -7314759613697338628L;
    /**
     * API名称
     */
    @NotEmpty(message = "方法名不能为空")
    private String method;
    /**
     * 商户唯一标识
     */
    @NotEmpty(message = "商户唯一标识不能为空")
    private String partner_id;
    /**
     * 签名
     * 由前面四个参数生成
     */
    @NotEmpty(message = "签名不能为空")
    private String sign;
    /**
     * 请求的业务参数（按key值排序后，组成字符串进行加密后的加密串）
     */
    @NotEmpty(message = "业务数据不能为空")
    private String params;
    /**
     * unix时间戳(单位毫秒)
     */
    @NotEmpty(message = "unix时间戳不能为空")
    private String timestamp;


}
