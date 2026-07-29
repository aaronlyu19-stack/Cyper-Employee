package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repayplan.resolve;

import java.util.Date;
import java.util.List;

public interface IRepayPlanResolveService {

    /**
     * 查询指定日期内发生借款的订单
     * @return List<StageOrderNo>
     */
    List<String> getStageOrder(Date date);


}
