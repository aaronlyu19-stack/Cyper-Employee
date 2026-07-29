package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 提前结清请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class  SettleAdvanceRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -613706062010976855L;
    private String cuid;
    private String channel;
    private String serial;
}
