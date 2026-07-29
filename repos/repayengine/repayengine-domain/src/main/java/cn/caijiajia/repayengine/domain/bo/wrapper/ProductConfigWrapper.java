package cn.caijiajia.repayengine.domain.bo.wrapper;

import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @desc: 还款分配试算需要所需配置信息
 * @date： 2019-08-26 11:02
 * @author: lizhenjie
 */
@Slf4j
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Deprecated
public class ProductConfigWrapper {

    /**
     * 允许使用的优惠券类型
     */
    private List<String> allowedCouponTypeList;

    /**
     * 允许使用优惠券的余额成分 null or empty 所有都允许(默认)
     */
    private List<ComponentsEnum> allowCouponComponentList;

    /**
     * 冲账顺序
     */
    private List<OrderedItem<ComponentsEnum>> incomeOrderList;

}
