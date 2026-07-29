package cn.caijiajia.payment.vo.cbs;

import lombok.Getter;
import lombok.Setter;

/**
 * CBS联行号同步请求
 * 用于调用外部银行接口
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Getter
@Setter
public class CbsSyncRequest {

    /**
     * 本地库中最大的联行号ID
     * 查询起止ID，第一次查询请传0
     * 返回结果不包含该ID
     */
    private Long lastId;

    /**
     * 每页返回的记录数
     * 小于0按0处理，不传默认1000，大于10000按10000处理
     */
    private Integer limit;

    /**
     * 构建同步请求对象
     *
     * @param lastId 本地库中最大的联行号ID，首次查询传0
     * @param limit 每页返回的记录数
     * @return 构建完成的请求对象
     */
    public static CbsSyncRequest build(Long lastId, Integer limit) {
        CbsSyncRequest request = new CbsSyncRequest();
        request.setLastId(lastId);
        request.setLimit(limit);
        return request;
    }
}
