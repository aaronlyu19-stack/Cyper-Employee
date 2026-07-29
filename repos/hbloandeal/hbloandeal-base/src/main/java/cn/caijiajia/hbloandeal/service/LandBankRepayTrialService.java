package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.repay.EarlySettleService;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 大地保险实现类
 *
 * Created by gyk
 */
@Service
@Slf4j
public class LandBankRepayTrialService {

    @Autowired
    private EarlySettleService earlySettleService;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    public boolean landBankRepayTrial(String uid,List<String> repayList,String repaymentType){
        //特殊资方列表，此次针对：大地保险
        List<String> specialBanks = configs.getSpecialBanksForLandInsure();
        if(PendingRepaymentTypeEnum.TOTAL.name().equals(repaymentType)){
            //获取订单所有分期
            StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(uid, null,
                    repayList, null, false, false);
            return ordersInfo.getOrdersInfoList().stream().allMatch(orderInfo -> specialBanks.contains(orderInfo.getBank()));
        }else {
            List<StagePlanResp> stagePlanDtoList = earlySettleService.getStagePlanDtoList(uid, repayList);
            Map<String, List<StagePlanResp>> stagePlanDtoMap = stagePlanDtoList.stream().collect(Collectors.groupingBy(StagePlanResp::getOrderNo));
            List<String> orderNoList = new ArrayList<>(stagePlanDtoMap.keySet());
            StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(uid, null, orderNoList, null, false, false);
            return ordersInfo.getOrdersInfoList().stream().allMatch(orderInfo -> specialBanks.contains(orderInfo.getBank()));
        }
    }

    //根据 loanLifeToken 判断是当前资方是否是大地保险,如果是放入/更新缓存时间
    public void landBankForAgrSignTime(String loanLifeToken){
        String assetBank = lendV2CacheService.getAssetBank(loanLifeToken);
        List<String> specialBanks = configs.getSpecialBanksForLandInsure();
        if (specialBanks.contains(assetBank)){
            lendV2CacheService.landBankCacheDate();
        }
    }


}
