package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.FixOrderIncomeData;
import cn.caijiajia.accountingoperation.domain.FixOrderIncomeDataExample;
import cn.caijiajia.accountingoperation.mapper.FixOrderIncomeDataMapper;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.loan.common.req.repay.LockPlanReq;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhangxin
 * @date 2019-12-22 15:45
 */
@Slf4j
@Service
public class FixOrderDataService {

    @Autowired
    private LoanFeignClient loanFeignClient;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private FixOrderIncomeDataMapper fixOrderIncomeDataMapper;

    @Autowired
    private Configs configs;

    /**
     * 还款入账
     */
    public void repayIncome() {
        List<FixOrderIncomeData> data = queryNotDealData();

        List<String> dealOrderList = configs.getFixOrderIncomeDataGray();

        List<String> bankList = configs.getFixOrderIncomeDataBankGray();

        if (CollectionUtils.isNotEmpty(data)) {
            data.forEach(fixOrderIncomeData -> {

                if(CollectionUtils.isNotEmpty(dealOrderList) && !dealOrderList.contains(fixOrderIncomeData.getOrderNo())){
                    return;
                }

                if(!bankList.contains(fixOrderIncomeData.getBank())){
                    return;
                }

                LockPlanReq lockPlanReq = getLockPlanReq(fixOrderIncomeData);
                try {
                    //锁订单
                    loanFeignClientProxy.lockPlans(lockPlanReq);
                    String[] repayComponentsEnumArray = fixOrderIncomeData.getRepayComponents().split(",");
                    List<ComponentsEnum> repayComponentsEnumList = BeanCopyUtil.listDepthCopy(repayComponentsEnumArray, ComponentsEnum.class);
                    //入账
                    IncomeReq incomeReq = IncomeReq.builder()
                            .uid(fixOrderIncomeData.getUid())
                            .channel(fixOrderIncomeData.getChannel())
                            .lockSerial(fixOrderIncomeData.getLockSerial())
                            .incomeSerial(fixOrderIncomeData.getIncomeSerial())
                            .amount(fixOrderIncomeData.getAmount())
                            .repayComponentsEnumList(repayComponentsEnumList)
                            .payType("DEBIT_CARD")
                            .build();
                    loanFeignClientProxy.income(incomeReq);
                    updateDataStatus(fixOrderIncomeData);
                }catch (Exception e){
                    updateDataStatusFail(fixOrderIncomeData);
                    log.warn("处理还款入账数据失败:" + fixOrderIncomeData.getOrderNo(), e);
                }finally {
                    loanFeignClientProxy.unlockPlans(fixOrderIncomeData.getLockSerial());
                }



            });
        }


    }

    private LockPlanReq getLockPlanReq(FixOrderIncomeData fixOrderIncomeData) {
        String[] stagePlanNoArray = fixOrderIncomeData.getStagePlanNo().split(",");

        List<String> stagePlanNoList= BeanCopyUtil.listDepthCopy(stagePlanNoArray, String.class);
        //先锁订单
        return LockPlanReq.builder()
                .lockSerial(fixOrderIncomeData.getLockSerial())
                .deductType(fixOrderIncomeData.getDeductType())
                .uid(fixOrderIncomeData.getUid())
                .stagePlanNoList(stagePlanNoList)
                .build();
    }


    private List<FixOrderIncomeData> queryNotDealData() {
        FixOrderIncomeDataExample example = new FixOrderIncomeDataExample();
        FixOrderIncomeDataExample.Criteria criteria = example.createCriteria();
        criteria.andStatusEqualTo("INIT");
        return fixOrderIncomeDataMapper.selectByExample(example);
    }

    private void updateDataStatus(FixOrderIncomeData fixOrderIncomeData){
        fixOrderIncomeData.setStatus("SUCCESS");
        fixOrderIncomeDataMapper.updateByPrimaryKeySelective(fixOrderIncomeData);
    }

    private void updateDataStatusFail(FixOrderIncomeData fixOrderIncomeData){
        fixOrderIncomeData.setStatus("FAIL");
        fixOrderIncomeDataMapper.updateByPrimaryKeySelective(fixOrderIncomeData);
    }
}
