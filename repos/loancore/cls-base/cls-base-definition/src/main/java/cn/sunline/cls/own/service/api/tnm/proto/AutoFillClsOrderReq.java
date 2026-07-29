package cn.sunline.cls.own.service.api.tnm.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import java.util.List;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2023-05-06 17:23
 **/

@ApiModel("ClsOrder数据拉回请求")
public class AutoFillClsOrderReq extends ReqInfo {
    private static final long serialVersionUID = 5619224065594875829L;

    private List<ClsOrderBo> clsOrders;

    public List<ClsOrderBo> getClsOrders() {
        return clsOrders;
    }

    public void setClsOrders(List<ClsOrderBo> clsOrders) {
        this.clsOrders = clsOrders;
    }
}
