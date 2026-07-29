package cn.caijiajia.payment.vo.cbs;

import lombok.Getter;
import lombok.Setter;

/**
 * CBS渠道查询请求
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Getter
@Setter
public class CbsChannelQueryRequest {

    /**
     * 数据来源渠道标识
     */
    private String channel;

    /**
     * 上次查询的最大ID，首次传0
     */
    private Long lastId;

    /**
     * 每页返回的记录数
     */
    private Integer limit;

    /**
     * 构建渠道查询请求对象
     *
     * @param channel 数据来源渠道标识
     * @param lastId 上次查询的最大ID，首次查询传0
     * @param limit 每页返回的记录数
     * @return 构建完成的请求对象
     */
    public static CbsChannelQueryRequest build(String channel, Long lastId, Integer limit) {
        CbsChannelQueryRequest request = new CbsChannelQueryRequest();
        request.setChannel(channel);
        request.setLastId(lastId);
        request.setLimit(limit);
        return request;
    }
}
