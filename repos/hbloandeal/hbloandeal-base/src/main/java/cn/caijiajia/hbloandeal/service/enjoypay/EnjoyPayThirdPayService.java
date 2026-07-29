package cn.caijiajia.hbloandeal.service.enjoypay;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.RepayConfigs;
import cn.caijiajia.hbloandeal.service.loancore.LoanCoreUtil;
import cn.caijiajia.hbloandeal.service.repay.ThirdPayService;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.enjoypay
 * @date:2020/10/21
 **/
@Service
public class EnjoyPayThirdPayService {

    @Autowired
    private LoanCoreUtil loanCoreUtil;

    @Autowired
    private ThirdPayService thirdPayService;

    @Autowired
    private Configs configs;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    public boolean supportThirdPay(String uid, List<String> billCycleList) {
        List<RepayToolCheckWrapper> repayToolCheckWrapperList;
        repayToolCheckWrapperList = thirdPayService.getThirdPayListEnjoyPay(uid, billCycleList);
        boolean supportWeChatPay = thirdPayService.supportWeChatPay(repayToolCheckWrapperList);

        return null != configs.getEnjoyPayWeChatSwitch() && configs.getEnjoyPayWeChatSwitch() == 0 && supportWeChatPay;
    }
}
