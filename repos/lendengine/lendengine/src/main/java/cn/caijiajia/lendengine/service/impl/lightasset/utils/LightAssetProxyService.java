package cn.caijiajia.lendengine.service.impl.lightasset.utils;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.orderpayoff.IOrderPayOffService;
import cn.caijiajia.lendengine.service.orderpayoff.OrderPayOff;
import cn.caijiajia.lendengine.util.LightUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;


/**
 * @auther: HAN DIAN
 * @createTime: 2022年07月11日11:32 上午
 * @Description:
 */
@Service
@Slf4j
public class LightAssetProxyService {


    public static String UPDATE_BY = "payoff状态批量迁移";


    @Autowired
    private IOrderPayOffService orderPayOffService;

    @Autowired
    private Configs configs;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    public void handleForSingleLentStatus(LendApply lendApply) {
        List<TLendApply> lendApplies = Lists.newArrayList(modelMapper.map(lendApply, TLendApply.class));
        handleForLentStatus(lendApplies);
        if (Enums.getIfPresent(LendApplyStatus.class, lendApplies.get(0).getApplyStatus()).isPresent()) {
            lendApply.setApplyStatus(LendApplyStatus.valueOf(lendApplies.get(0).getApplyStatus()));
        }
    }

    public void handleForLentStatus(List<TLendApply> lendApplies) {
        if (CollectionUtils.isEmpty(lendApplies)) {
            return;
        }
        decorate(lendApplies);
    }

    public void lightOrderStatusSync(TLendApply lendApply) {
        GetStageOrderReq queryTradeReq = getStageOrderReq(lendApply);
        BankStageOrderBo queryResult = bankGatewayProxyService.getStageOrder(queryTradeReq);
        // 结清状态的订单进行数据处理
        if (queryResult != null && StageOrderStatus.PAY_OFF.name().equals(queryResult.getBankStatus())) {
            OrderPayOff orderPayOff = new OrderPayOff();
            orderPayOff.setUid(lendApply.getUid());
            orderPayOff.setOrderNo(lendApply.getOrderNo());
            orderPayOff.setOrderStatus(LendApplyStatus.payoff);
            orderPayOffService.saveNoError(orderPayOff);
            lendApply.setApplyStatus(LendApplyStatus.payoff.name());
        }
    }

    /**
     * @param lendApplies
     */
    private void decorate(List<TLendApply> lendApplies) {
        List<TLendApply> lightLendApples = lendApplies.stream()
                .filter(tLendApply -> LendApplyStatus.isLent(tLendApply.getApplyStatus()) || LendApplyStatus.isPayOff(tLendApply.getApplyStatus()))
                .filter(tLendApply -> LightUtils.accountTypes.contains(tLendApply.getAccountType())
                        || (BankEnum.BOC.name().equals(tLendApply.getAssetBank()) && BusinessTypeEnum.BALANCE_TRANSFER.name().equals(tLendApply.getAccountType())))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(lightLendApples)) {
            return;
        }
        List<TLendApply> tempLightLendApplies = copyLendApplies(lightLendApples);
        List<OrderPayOff> orderPayOffs = orderPayOffService.getByOrderNos(lightLendApples.stream().map(TLendApply::getOrderNo).collect(Collectors.toList()), LendApplyStatus.payoff.name());
        for (OrderPayOff orderPayOff : orderPayOffs) {
            for (TLendApply lendApply : lendApplies) {
                if (orderPayOff.getOrderNo().equals(lendApply.getOrderNo())) {
                    lendApply.setApplyStatus(LendApplyStatus.payoff.name());
                    lendApply.setStatusDesc(LendApplyStatus.payoff.getCaption());
                    break;
                }
            }
        }
    }


    /**
     * copy
     *
     * @param lendApplies
     * @return
     */
    private List<TLendApply> copyLendApplies(List<TLendApply> lendApplies) {
        List<TLendApply> tempLendApplies = Lists.newArrayList();
        for (TLendApply lendApply : lendApplies) {
            TLendApply temp = new TLendApply();
            modelMapper.map(lendApply, temp);
            tempLendApplies.add(temp);
        }
        return tempLendApplies;
    }

    private GetStageOrderReq getStageOrderReq(TLendApply lendApply) {
        GetStageOrderReq stageOrderReq = new GetStageOrderReq();
        stageOrderReq.setOrderNo(lendApply.getOrderNo());
        stageOrderReq.setUid(lendApply.getUid());
        stageOrderReq.setBank(lendApply.getAssetBank());
        stageOrderReq.setQueryBank(Boolean.FALSE);
        return stageOrderReq;
    }

}
