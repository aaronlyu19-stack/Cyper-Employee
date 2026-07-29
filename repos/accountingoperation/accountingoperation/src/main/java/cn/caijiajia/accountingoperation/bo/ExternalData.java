package cn.caijiajia.accountingoperation.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * job参数
 * </pre>
 *
 * @author wangtaotao
 * @date 2020/12/17
 */
@Getter
@Setter
public class ExternalData {

    /**
     * 当前分片
     */
    private Integer shardingItem;
    /**
     * 分片总数
     */
    private Integer shardingTotal;
    /**
     * 异步线程数
     */
    private Integer nThread;
    /**
     * 批次数
     */
    private Integer limit;
    /**
     * 开始id
     */
    private Integer startId;
}
