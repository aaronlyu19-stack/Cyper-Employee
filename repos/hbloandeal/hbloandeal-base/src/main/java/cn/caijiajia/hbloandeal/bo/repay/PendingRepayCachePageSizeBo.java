package cn.caijiajia.hbloandeal.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 待还页页大小和缓存时间配置
 *
 * @author chenyeting
 * @date 2023/11/23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PendingRepayCachePageSizeBo {

    /**
     * 分页开关
     */
    private Boolean pageSizeSwitch = false;

    /**
     * 页大小 默认为8
     */
    private int pageSize = 8;

    /**
     * 缓存时间  秒数  默认66秒
     */
    private int cacheTime = 66;

}