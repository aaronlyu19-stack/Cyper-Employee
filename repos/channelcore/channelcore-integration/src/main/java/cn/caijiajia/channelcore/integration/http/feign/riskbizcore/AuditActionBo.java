package cn.caijiajia.channelcore.integration.http.feign.riskbizcore;


import lombok.*;

import java.util.Map;

/**
 * 风险行为入参
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditActionBo {

    /**
     * 用户ID
     */
    private String uid;
    /**
     * 流水号(原lawId)
     */
    private String bizSerialNo;
    /**
     * 用户渠道
     */
    private String channel;
    /**
     * 审核场景
     */
    private String scene;
    /**
     * 扩展信息
     */
    private Map<String, Object> extInfo;
    /**
     * 跳过参数处理
     */
    private boolean skipFactHandler;
}