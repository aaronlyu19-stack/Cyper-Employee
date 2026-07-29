package cn.caijiajia.channelcore.difference.yqg.entity;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

/**
 * <pre>
 * 洋钱罐响应体
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/18
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class YqgResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -7258535712299704508L;
    /**
     * 响应code
     */
    private Integer code;
    /**
     * 响应信息
     */
    private String message;
    /**
     * 响应体
     */
    private JSONObject data;
}
