package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 卡过滤存储到缓存的信息
 *
 * @author hh～～
 * @date 2022/9/22 4:06 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardFilterCacheInfoBo {

    private Boolean available;

    private String msg;

    private String hitFeatureKey;

    private Integer lendAmt;


}
