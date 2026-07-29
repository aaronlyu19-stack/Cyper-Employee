package cn.caijiajia.fundcore.service.gateway.obtaindata.interest;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.InputItemSupportEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.InputItemReqResolverService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.impl.RateService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

/**
 * 获取放款年利率
 *
 * @Author wangjingyuan
 * @Date 2019-05-10 14:02
 * @Version 1.0
 **/
@Slf4j
@Service
public class ObtainAnnualInterestService {

    @Autowired
    private Configs configs;
    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private InputItemReqResolverService inputItemReqResolverService;
    @Autowired
    private RateService rateService;

    /**
     * 查询用户在资方对应的利率
     *
     * @param req
     * @return
     */
    public BigDecimal getAnnualInterest(AnnualInterestReq req) {
        // 增加轻资产的客户利率配置, 在放款试算接口从资方获取的客户年利率

        if (configs.getSupportLoanTrial().contains(req.getBank())) {
            return buildLightFundCustomerIrr(req);
        }

        String bank = req.getBank();
        Map<String, JSONObject> annualInterestConfigs = configs.getFundcoreAnnualInterestConfig();
        // 当未配置时则返回null
        if (annualInterestConfigs == null ||
                !annualInterestConfigs.keySet().contains(bank)) {
            return null;
        }
        try {
            String annualInterestTemplKey = configs.getAnnualInterestTemplate().get(bank);
            return getAnnualInterestByTempl(req, annualInterestTemplKey);
        } catch (Exception e) {
            log.warn("查询利率失败", e);
            throw new CjjClientException(ErrorResponse.RATE_NOT_EXIT_CODE, ErrorResponse.RATE_NOT_EXIT_MSG);
        }
    }

    private BigDecimal buildLightFundCustomerIrr(AnnualInterestReq req) {
        String customerIrr = null;
        try {
            customerIrr = redisSerivce.get(inputItemReqResolverService.covertRedisKey(InputItemSupportEnum.LOAN_INTEREST_RATE.getInputName(), req.getBank(), req.getUid(), req.getAssetId()));
            //redis获取不到利率 || 需要获取资方权益ID再次调资方试算接口
            if (StringUtils.isBlank(customerIrr) || needGetBenefitIdByLendTrail(req.getBank())) {
                customerIrr = rateService.getRate(req);
            }
        } catch (Exception e) {
            log.warn("放款接口获取客户利率异常", e);
        }
        return StringUtils.isBlank(customerIrr) ? null : new BigDecimal(customerIrr);
    }

    /**
     * 是否需要重新调试算获取权益ID
     *
     * @param bank
     * @return
     */
    public boolean needGetBenefitIdByLendTrail(String bank) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get("getBenefitIdByLendTrail"))
                .orElse(new ArrayList<>());
        return configBankList.contains(bank);
    }

    /**
     * 根据模板Id获取利率
     *
     * @param req
     * @param annualInterestTemplKey
     * @return
     */
    public BigDecimal getAnnualInterestByTempl(AnnualInterestReq req, String annualInterestTemplKey) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("businessTypes", req.getBizType());
            params.put("uid", req.getUid());
            params.put("addUpLimit", false);

            JSONObject result = (JSONObject) obtainDataAdaptor.obtainData(annualInterestTemplKey, params);
            if (result != null) {
                JSONArray feeArray = (JSONArray) ((JSONObject) result.get(annualInterestTemplKey)).get("feeList");
                List<JSONObject> feeList = feeArray.stream().map(obj -> (JSONObject) obj).collect(toList());
                if (CollectionUtils.isNotEmpty(feeList)) {
                    ImmutableMap<String, JSONObject> annualFeeRateMap = Maps.uniqueIndex(feeList,
                            account -> account.getString("stage") + account.getString("productId")
                    );
                    JSONObject jsonObject = annualFeeRateMap.get(req.getStageTerm() + configs.getProductIdConfig().get(req.getBizType()));
                    if (jsonObject != null) {
                        //等本等费字段 feeRate
                        //年化利率  annualFeeRate
                        return new BigDecimal(jsonObject.getString("feeRate")).multiply(new BigDecimal(12));
                    }
                }
            }
            throw new CjjClientException(ErrorResponse.RATE_NOT_EXIT_CODE, ErrorResponse.RATE_NOT_EXIT_MSG);
        } catch (Exception e) {
            log.warn("查询利率失败", e);
            throw new CjjClientException(ErrorResponse.RATE_NOT_EXIT_CODE, ErrorResponse.RATE_NOT_EXIT_MSG);
        }
    }
}
