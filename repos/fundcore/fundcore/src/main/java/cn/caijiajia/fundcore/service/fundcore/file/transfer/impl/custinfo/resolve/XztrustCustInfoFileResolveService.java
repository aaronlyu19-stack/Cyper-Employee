package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.custinfo.resolve;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toSet;

/**
 * Created by huangshimin on 2019-11-21.
 */
@Slf4j
@Service
@SupportBank(BankEnum.XZTRUSTV2)
public class XztrustCustInfoFileResolveService implements ICustInfoFileResolveService {

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public List<String> getCustInfoData(Date execDt) {
        List<StageOrder> orders = stageOrderService.getOrdersByHbStatusAndBizDate(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString(), StageOrderStatus.FAILED.toString()), new DateTime(execDt).withTimeAtStartOfDay().toDate());
        return orders.stream().map(StageOrder::getBizSerial).collect(Collectors.toList());
    }

    @Override
    public List<String> getCustInfoDataByAssetId(Date execDt,String assetId) {
        List<StageOrder> orders = stageOrderService.getOrdersByHbStatusAndBizDateAndAssetId(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString(), StageOrderStatus.FAILED.toString()), new DateTime(execDt).withTimeAtStartOfDay().toDate(),assetId);
        return orders.stream().map(StageOrder::getBizSerial).collect(Collectors.toList());
    }
}
