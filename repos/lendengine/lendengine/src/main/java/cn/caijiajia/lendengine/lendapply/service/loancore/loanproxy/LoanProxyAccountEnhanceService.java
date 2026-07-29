package cn.caijiajia.lendengine.lendapply.service.loancore.loanproxy;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.lendapply.service.loancore.dto.FeeRateProxyInfo;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loan.feignclient.service.AccountEnhanceService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.groupingBy;

/**
 * @author limingliang
 */
@Service
public class LoanProxyAccountEnhanceService {
    /**
     * 随借随还产品
     */
    private static final String ANY_REPAY_PRODUCT = "ANY_REPAY";

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    /**
     * 完全从以下方法复制而来
     * {@link AccountEnhanceService#getFeeRateInfo(String, String, String, String, String, String)}
     * 原方法为获取AccountType的费率信息，现改为获取指定ProductCd的费率信息
     */
    @SuppressWarnings("JavadocReference")
    public List<JSONObject> getFeeRateInfo(String uid, String productCd, String lendSource) {
        //排除ANY_REPAY产品的定价
        if (StringUtils.equals(ANY_REPAY_PRODUCT, productCd)) {
            throw ExceptionUtils.newClientException(ErrorRspCode.COMMON_ERROR_CODE);
        }
        List<JSONObject> feeRateInfoList = Lists.newArrayList();
        FeeRateProxyInfo feeRateProxyInfo = loanCorePricingProxyService.queryPricing(uid, productCd, lendSource);
        List<FeeRateProxyInfo.StagePricingBo> stagePricingBoList = feeRateProxyInfo.getStagePricingBoList();
        Map<String, List<FeeRateProxyInfo.StagePricingBo>> collectMapList = stagePricingBoList.stream()
                .collect(groupingBy(FeeRateProxyInfo.StagePricingBo::getStageNo));
        collectMapList.forEach((stage, stagePricingList) -> {
            JSONObject feeRate = new JSONObject();
            stagePricingList.forEach(stagePricingBo -> feeRate.put(stagePricingBo.getFeeType(), stagePricingBo.getFeeValue()));
            feeRate.put("stage", Integer.valueOf(stage));
            feeRateInfoList.add(feeRate);
        });

        return feeRateInfoList;
    }
}
