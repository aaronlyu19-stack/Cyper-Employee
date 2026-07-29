package cn.caijiajia.lendengine.common.bo;

/**
 * @author liMingLiang
 * @date 2018/10/30
 * @description
 */

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 按业务类型分类额度
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BizTypeLimit {
    /**
     * 业务类型
     */
    private String bizType;
    /**
     * 汇总额度
     */
    private LimitComponent totalLimit;
    /**
     * 轻资产账户额度
     */
    private LimitComponent lightLimit;
    /**
     * 重资产账户额度
     */
    private LimitComponent heavyLimit;
    /**
     * 开户时间
     */
    private Date openTime;
}
