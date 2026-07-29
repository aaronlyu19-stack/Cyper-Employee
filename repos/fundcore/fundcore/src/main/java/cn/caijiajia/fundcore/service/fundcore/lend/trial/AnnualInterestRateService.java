package cn.caijiajia.fundcore.service.fundcore.lend.trial;


import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;

/**
 * @Description TODO
 * @Author zhuangyusong
 * @Date 2019/12/17 5:24 PM
 **/

public interface AnnualInterestRateService {

    /**
     * 获取资方年利率
     * @param req  试算请求req
     * @return
     */
     String getAnnualInterestRate(AnnualInterestReq req);


}
