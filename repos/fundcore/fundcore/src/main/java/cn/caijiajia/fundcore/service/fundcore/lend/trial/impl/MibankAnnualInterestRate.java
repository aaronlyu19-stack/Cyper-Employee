package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CreditAccountResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.CommonAnnualInterestRateService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by huangshimin on 2021-05-11.
 */
@SupportBank(value = BankEnum.MIBANK)
@Service
public class MibankAnnualInterestRate extends CommonAnnualInterestRateService {
    private final static Logger logger = LoggerFactory.getLogger(PsbcxjAnnualInterestRate.class);

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 获取资方年化利率
     *
     * @param req 试算req
     * @return 年化利率
     */
    @Override
    public String getAnnualInterestRate(AnnualInterestReq req) {
        try {
            CreditInfo info = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(req.getUid()).bank(req.getBank())
                    .assetId(req.getAssetId()).build());
            if (info == null) {
                return null;
            }

            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.UID, req.getUid());
            dataJson.put(GwParamKeyConstant.CREDIT_NO, info.getRsv1());
            CreditAccountResult resp = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.CREDIT_LIMIT_QUERY, JSONObject.toJSONString(dataJson), CreditAccountResult.class);

            if (resp != null && StatusEnum.SUCCESS.equals(resp.getStatus()) && resp.getRate() != null) {
                return resp.getRate().toString();
            }

        } catch (Exception e) {
            logger.warn("轻资产查询资方年利率失败", e);
//            throw new CjjClientException(ErrorResponse.RATE_NOT_EXIT_CODE, ErrorResponse.RATE_NOT_EXIT_MSG);
        }
        return null;
    }
}
