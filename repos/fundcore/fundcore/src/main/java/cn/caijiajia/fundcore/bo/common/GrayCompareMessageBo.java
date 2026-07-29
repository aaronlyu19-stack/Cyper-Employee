package cn.caijiajia.fundcore.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 灰度对比消息
 *
 * @author 黄士民
 * @date 2025/12/3
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GrayCompareMessageBo {

    /**
     * 旧API返回结果的JSON字符串
     */
    private String oldResultJson;

    /**
     * 新API返回结果的JSON字符串
     */
    private String newResultJson;

    /**
     * 业务标识（用于日志）
     */
    private String bizIdentifier;

    /**
     * 用户UID
     */
    private String uid;

    /**
     * 银行/资金方标识
     */
    private String bank;

    /**
     * 资产ID
     */
    private String assetId;
}