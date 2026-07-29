package cn.caijiajia.lendengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Name: cn.caijiajia.lendengine.bo<br>
 * Date: 2020-10-23<br>
 * Time: 16:03<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DirectSaleUserDefaultStageBo {
    /**
     * 直销长周期客户默认展示分期
     */
    private Integer longDirectSaleDefaultStage;
    /**
     * 直销客户默认展示分期
     */
    private Integer directSaleDefaultStage;
}
