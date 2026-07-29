package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.lendcontractupload;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * Created by huangshimin on 2020-02-11.
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.LOANCONTRACTUPLOAD)
public class LendContractUploadService extends FileGenAndTransferFlowService {

    @Autowired
    private StageOrderService stageOrderService;




    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        List<StageOrder> orders = stageOrderService.getOrdersByHbStatusAndBizDate(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString()), new DateTime(execDt).withTimeAtStartOfDay().toDate());
        return orders.stream().map(StageOrder::getStageOrderNo).collect(toList());
    }
}
