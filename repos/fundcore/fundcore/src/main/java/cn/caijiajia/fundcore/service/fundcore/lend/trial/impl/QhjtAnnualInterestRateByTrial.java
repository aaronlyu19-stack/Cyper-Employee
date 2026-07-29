package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.LendTrialBo;
import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import cn.caijiajia.fundcore.bo.common.PreLendCheckBo;
import cn.caijiajia.fundcore.bo.common.PreLendCheckResult;
import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.lend.check.CommonPreLendCheckService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.CommonAnnualInterestRateService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * 通过资方放款试算接口获取对客年化利率
 */
@SupportBank(value = BankEnum.QHJT)
@Service
public class QhjtAnnualInterestRateByTrial extends CommonAnnualInterestRateService {
    private static final Logger logger = LoggerFactory.getLogger(QhjtAnnualInterestRateByTrial.class);
    @Autowired
    private CommonPreLendCheckService commonPreLendCheckService;

    /**
     * 通过资方放款试算接口获取对客年化利率
     *
     * @param req 试算请求req
     * @return 对客年化利率
     */
    @Override
    public String getAnnualInterestRate(AnnualInterestReq req) {
        try {
            logger.info("通过资方放款试算接口获取对客年化利率req=[{}]", JSON.toJSONString(req));
            PreLendCheckResult preLendCheckResult=commonPreLendCheckService.preLendCheckEnable(
                    PreLendCheckBo.builder().bank(req.getBank()).uid(req.getUid()).assetId(req.getAssetId()).dataJson(
                            new JSONObject()).build());
            if(preLendCheckResult!=null&&preLendCheckResult.getYearRate()!=null){
                return String.valueOf(preLendCheckResult.getYearRate());
            }
        } catch (Exception e) {
            logger.warn("通过资方放款试算接口获取对客年化利率失败", e);
        }
        return null;
    }
}
