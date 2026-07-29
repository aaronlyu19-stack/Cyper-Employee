package cn.sunline.feignclient.delegator;

import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV3;
import cn.caijiajia.framework.exceptions.HttpClientException;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.loan.feignclient.delegator
 * @date:2020/5/6
 **/
@Component("feecalculatorClientDelegator")
public class FeecalculatorEnhanceDelegator {
    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanTrialFeignClient loanTrialFeignClient;
    @Autowired
    private RepayTrialFeignClientV3 repayTrialFeignClientV3;

    /**
     * 借款试算
     *
     * @param rtnGoodsTrailReq
     * @return
     */
    public LoanTrialResp getLoanTrial(LoanTrialReq rtnGoodsTrailReq) {
        String reqJson = new Gson().toJson(rtnGoodsTrailReq);
        try {
            log.info("/feecalculator/loanTrial req {}", reqJson);
            return loanTrialFeignClient.getLoanTrial(rtnGoodsTrailReq);
        } catch (HttpClientException ex) {
            log.warn(String.format("/feecalculator/loanTrial HttpClientException by req %s", reqJson), ex);
        } catch (Exception ex) {
            log.error(String.format("/feecalculator/loanTrial Exception by req %s", reqJson), ex);
        }
        return null;
    }

    /**
     * 订单制入账试算
     * @param trialReqV3
     * @return
     */
    public RepaymentTrialRespV3 repayTrial(RepaymentTrialReqV3 trialReqV3) {
        return repayTrialFeignClientV3.repayTrial(trialReqV3);
    }

    /**
     * 账单制入账试算
     * @param trialReqV3
     * @return
     */
    public BillRepaymentTrialResp billRepayTrial(BillRepaymentTrialReq trialReqV3) {
        return repayTrialFeignClientV3.billRepayTrial(trialReqV3);
    }
}
