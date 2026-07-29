package cn.caijiajia.channelcore.openapi.entity.xykd;

import cn.caijiajia.channelcore.openapi.constant.xykd.QuotaChangeType;
import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 调额调价回调
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/14
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuotaChangeNotify implements Serializable {
    private static final long serialVersionUID = -988788369858744339L;

    /**
     * 授信订单号
     */
    private String applyNo;
    /**
     * 小赢用户标识
     */
    private String xyUserId;
    /**
     * 调整以后的新额度
     */
    private Integer newLimit;
    /**
     * 调整以前的旧额度
     */
    private Integer oldLimit;
    /**
     * 剩余可用额度
     */
    private Integer remainLimit;
    /**
     * 额度变更类型
     *
     * @see QuotaChangeType
     */
    private Integer limitChangeType;
    /**
     * 固定额度有效期,（单位：秒）
     */
    private Long expireDate;
}
