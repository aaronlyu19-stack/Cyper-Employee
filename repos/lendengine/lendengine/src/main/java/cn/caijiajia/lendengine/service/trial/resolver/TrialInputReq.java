package cn.caijiajia.lendengine.service.trial.resolver;

import lombok.Data;
import cn.caijiajia.productconfig.common.bo.Coupon;

/**
 * @Auther: handian
 * @Date: 2020/12/17 3:17 下午
 * @Description:
 */
@Data
public class TrialInputReq extends TrialInput {
    private Coupon coupon;
    private String actualAccType;

    /**
     * 周期间隔数
     */
    private Integer cycleInterval;

    /**
     * 周期间隔类型，Y: '年', M: '月', D: '日'，cycleInterval 传值时生效，不传默认是:D
     */
    private String cycleType;

    /**
     * 动态流程视图场景
     */
    private String flowScene;
}
