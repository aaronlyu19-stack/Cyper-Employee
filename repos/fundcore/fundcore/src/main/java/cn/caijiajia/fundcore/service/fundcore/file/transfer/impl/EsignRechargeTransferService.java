package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 协议回灌
 *
 * @Author wangjingyuan
 * @Date 2019-06-26 07:50
 * @Version 1.0
 **/
@Slf4j
@Service
@FileGenType(FileGenTypeEnum.CONTRACTRECHARGE)
public class EsignRechargeTransferService extends FileGenAndTransferFlowService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private CreditInfoService creditInfoService;

    /**
     * 查询放款成功的订单
     *
     * @param bank
     * @param execDt
     * @return
     */
    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        List<StageOrder> orders = stageOrderService.getOrdersByHbStatusAndBizDate(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString()), execDt);
        return orders.stream().map(StageOrder::getStageOrderNo).collect(toList());
    }

    /**
     * 分页查询放款成功的订单
     *
     * @param bank
     * @param execDt
     * @param startPage
     * @param numPerPage
     * @return
     */
    @Override
    public Tuple<Boolean, List<String>> getGenInfos(String bank, Date execDt, int startPage, int numPerPage) {
        int startNum = numPerPage * (startPage - 1);
        String pageSplit = new StringBuilder().append(" limit ").append(startNum).append(",").append(numPerPage).toString();
        List<String> OrderStatusList = Lists.newArrayList(StageOrderStatus.LENDING.toString(), StageOrderStatus.PAY_OFF.toString());
        List<String> contratcList = commonConfigs.getCreditContratcRecharge();
        if (contratcList.contains(bank)) {
            OrderStatusList.add(StageOrderStatus.FAILED.toString());
        }
        List<StageOrder> orders = stageOrderService.getEsignRechargeOrders(OrderStatusList, new DateTime(execDt).withTimeAtStartOfDay().toDate(), pageSplit);
        log.info("getGenInfos_param{},{}_result{},bank{}", new DateTime(execDt).withTimeAtStartOfDay().toDate(), pageSplit, orders, bank);
        if (orders == null || orders.size() == 0) {
            return new Tuple<>(true, null);
        } else {
            List<String> orderNos = orders.stream().map(StageOrder::getStageOrderNo).collect(toList());
            return new Tuple<>(orderNos.size() != numPerPage, orderNos);
        }
    }
}
