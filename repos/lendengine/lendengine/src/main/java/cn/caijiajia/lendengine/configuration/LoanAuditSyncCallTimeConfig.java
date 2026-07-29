package cn.caijiajia.lendengine.configuration;

import lombok.Data;

/**
 * @author zengxiaojie
 */
@Data
public class LoanAuditSyncCallTimeConfig {

    /**
     * 风控同步调用超时时间
     */
    private Integer connectTimeout = 5000;

    private Integer readTimeout = 5000;

}
