package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repayplan.resolve;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
@Slf4j
public class DefaultRepayPlanResolveService implements IRepayPlanResolveService {

    @Autowired
    private StageOrderService stageOrderService;



    @Override
    public List<String> getStageOrder(Date date) {
        List<StageOrder> orders = stageOrderService.getOrdersByHbStatusAndBizDate(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString()), new DateTime(date).withTimeAtStartOfDay().toDate());
        return orders.stream().map(StageOrder::getStageOrderNo).collect(toList());
    }
}
