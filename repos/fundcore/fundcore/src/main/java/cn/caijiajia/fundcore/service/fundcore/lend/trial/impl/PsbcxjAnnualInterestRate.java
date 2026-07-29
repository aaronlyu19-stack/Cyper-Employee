package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.domain.AccountChangeLog;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.service.fundcore.common.AccountChangeService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.CommonAnnualInterestRateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @Description TODO
 * @Author zhuangyusong
 * @Date 2019/12/18 5:05 PM
 **/
@SupportBank(value = BankEnum.PSBCXJ)
@Service
public class PsbcxjAnnualInterestRate extends CommonAnnualInterestRateService {
    private final static Logger logger = LoggerFactory.getLogger(PsbcxjAnnualInterestRate.class);

    @Autowired
    private AccountChangeService accountChangeService;
    @Autowired
    private CreditInfoService creditInfoService;

    /**
     * 获取资方年化利率
     *
     * @param req 试算请求req
     * @return 资方年化利率
     */
    @Override
    public String getAnnualInterestRate(AnnualInterestReq req) {
        logger.info("查询资方年利率的请求参数为：req:{}", JSON.toJSONString(req));
        try {
            // 优先查找是否有调价信息
            AccountChangeLog changeRate = accountChangeService.queryAccountChangeLogByUid(req.getUid(), "CHANGE_RATE");
            if (changeRate != null) {
                return String.valueOf(changeRate.getChangeAfterRate());
            }

            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs((CreditInfoCondition.builder()
                    .uid(req.getUid()).bank(req.getBank())
                    .assetId(req.getAssetId()).build()));
            String responseInfo = creditInfo != null ? creditInfo.getResponseInfo() : null;
            if (StringUtils.isNotBlank(responseInfo) && responseInfo.contains("respJson") && responseInfo.contains("rateList")) {
                logger.info("轻资产，channel:{},授信信息为：responseInfo:{}", req.getBank(), responseInfo);
                return JSONObject.parseObject(JSONObject.parseObject(JSONObject.parseObject(responseInfo).get("respJson").toString()).get("rateList").toString()).get(req.getStageTerm()).toString();
            }
        } catch (Exception e) {
            logger.warn("轻资产查询资方年利率失败", e);
        }
        return null;
    }


}
