package cn.caijiajia.channelcoreapi.domain.applycenter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AC 授信状态
 *
 * @author liuchenglong
 * @date 2025-08-12 19:36
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuditStatusBO {
    /**
     * 用户授信状态
     */
    private String auditStatus;
    /**
     * 重资产授信状态
     */
    private String heavyStatus;
    /**
     * 轻资产授信状态
     */
    private String lightStatus;
}
