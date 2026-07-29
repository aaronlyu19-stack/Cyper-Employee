package cn.sunline.cls.own.surface.api.order;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.surface.api.order.protocol.OrderReq;
import cn.sunline.dbs.PageInfo;

/**
 * 服务接口
 */
public interface IOrderSurface {

    /**
     * 加载数据
     * 
     * @return PageInfo
     */
    PageInfo<ClsOrder> queryList(OrderReq queryParam, PageInfo<ClsOrder> pageInfo);

}
