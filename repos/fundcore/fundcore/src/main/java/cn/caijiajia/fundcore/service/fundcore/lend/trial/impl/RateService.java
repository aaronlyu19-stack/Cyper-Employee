package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.AnnualInterestRateService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.CommonAnnualInterestRateService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description TODO
 * @Author zhuangyusong
 * @Date 2019/12/19 11:57 AM
 **/


@Service
public class RateService {

    @Autowired
    private List<AnnualInterestRateService> services;
    @Autowired
    private CommonAnnualInterestRateService commonAnnualInterestRateService;

    /**
     * 根据不同的资方调用不同的实现类 带默认实现
     * @param req 试算请求req
     * @return 年化利率
     */
    public  String getRate(AnnualInterestReq req){
        return  ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(req.getBank()),commonAnnualInterestRateService).getAnnualInterestRate(req);
    }

}
