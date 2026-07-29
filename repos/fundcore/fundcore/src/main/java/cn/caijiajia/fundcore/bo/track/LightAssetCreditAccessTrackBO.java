package cn.caijiajia.fundcore.bo.track;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * LightAssetCreditAccessTrackBO
 *
 * @author huchen
 * @date 2025/07/07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LightAssetCreditAccessTrackBO {
    /**
     * uid
     */
    private String uid;
    /**
     * 准入结果
     */
    private String creditAccessResult;
    /**
     * 业务类型
     */
    private String transType;
    /**
     * 是否缓存
     */
    private boolean cache;

    /**
     * 资方
     */
    private String bank;

    /**
     * 请求时间
     */
    private Date requestTime;
}
