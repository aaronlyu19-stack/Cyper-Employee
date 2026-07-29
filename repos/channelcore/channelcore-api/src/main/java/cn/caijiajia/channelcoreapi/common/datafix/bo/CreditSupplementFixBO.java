package cn.caijiajia.channelcoreapi.common.datafix.bo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * 融担授信补件业务参数
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/9
 */
@Getter
@Setter
@ToString
public class CreditSupplementFixBO {

    /**
     * 授信请求流水号
     */
    private List<String> requestSerialList;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 授信开始时间
     */
    private LocalDateTime startTime;

    /**
     * 授信结束时间
     */
    private LocalDateTime endTime;
}
