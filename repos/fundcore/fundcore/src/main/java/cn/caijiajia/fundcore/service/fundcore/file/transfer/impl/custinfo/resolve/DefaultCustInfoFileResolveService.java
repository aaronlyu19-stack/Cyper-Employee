package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.custinfo.resolve;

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
import java.util.Set;

import static java.util.stream.Collectors.toSet;

/**
 * Created by huangshimin on 2019-11-21.
 */
@Slf4j
@Service
public class DefaultCustInfoFileResolveService implements ICustInfoFileResolveService {

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public List<String> getCustInfoData(Date execDt) {
        List<StageOrder> orders = stageOrderService.getOrdersByHbStatusAndBizDate(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString()), new DateTime(execDt).withTimeAtStartOfDay().toDate());
        Set<String> sets = orders.stream().map(StageOrder::getUid).collect(toSet());
        return Lists.newArrayList(sets);
    }
}
