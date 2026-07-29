package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.lend;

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
 * 放款文件生成
 *
 * @Author wangjingyuan
 * @Date 2019-06-12 11:35
 * @Version 1.0
 **/
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.LEND)
public class LendFileGenAndTransferService extends FileGenAndTransferFlowService {

    @Autowired
    private StageOrderService stageOrderService;



    /**
     * 查询需要生成文件的订单列表
     *
     * @param bank
     * @param execDt
     * @return
     */
    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        List<StageOrder> orders = stageOrderService.getOrdersByHbStatusAndBizDate(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString()), new DateTime(execDt).withTimeAtStartOfDay().toDate());
        return orders.stream().map(StageOrder::getStageOrderNo).collect(toList());
    }
}
