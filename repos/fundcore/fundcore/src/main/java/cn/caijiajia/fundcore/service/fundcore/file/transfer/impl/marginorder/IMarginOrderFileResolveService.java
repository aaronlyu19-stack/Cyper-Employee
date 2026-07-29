package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.marginorder;

import java.util.Date;
import java.util.List;

public interface IMarginOrderFileResolveService {

    /**
     * 根据执行日期查询代偿订单号
     *
     * @param execDt
     * @return
     */
    List<String> getMarginOrders(Date execDt);
}
