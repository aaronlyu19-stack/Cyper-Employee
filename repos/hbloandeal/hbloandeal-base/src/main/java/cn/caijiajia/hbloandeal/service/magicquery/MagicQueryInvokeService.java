package cn.caijiajia.hbloandeal.service.magicquery;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.ExceptionCommonService;
import cn.caijiajia.hbloandeal.service.function.MagicQueryFunctions;
import cn.caijiajia.hbloandeal.service.lendv3.FeatureHubLendService;
import cn.caijiajia.hbloandeal.util.RepayAnyUtils;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class MagicQueryInvokeService {

    @Autowired
    private Configs configs;

    @Autowired
    private MagicQueryApiService magicQueryApiService;

    @Autowired
    private ExceptionCommonService exceptionCommonService;

    @Autowired
    private FeatureHubLendService featureHubLendService;

    @Autowired
    private MagicQueryFunctions magicQueryFunctions;

    public static String BIZ_CODE_MAGIC_BT = "off_usr_grp_act_anyrepay_bt_qua";

    public static String BIZ_CODE_MAGIC_CASH = "off_usr_grp_act_anyrepay_cash_qua";


    public boolean isCanRepaymentAnyByMagic(String uid,String businessType) {
        //是否开启随借随还
        boolean isEnabled = RepayAnyUtils.enabled(configs);
        if (!isEnabled) {
            return false;
        }
        String key = "";
        if (BizTypeCode.isBalanceTransfer(businessType)) {
            key = BIZ_CODE_MAGIC_BT;
        } else if (BizTypeCode.isCash(businessType)) {
            key = BIZ_CODE_MAGIC_CASH;
        } else {
            return false;
        }
        try {
            return featureHubForMagic(uid,Lists.newArrayList(key));
        } catch (Exception e) {
            log.warn("获取用户是否有随借随还的借款资格失败，默认无资格", e);
        }
        return false;
    }

    public Boolean lendCouponUserTagsByMagic(String uid,String key){
        if (1 == configs.getMagicQueryGrayConfig()){
            Boolean result = magicQueryFunctions.userDataByMagicV2(uid, key);
            log.info("lendCouponUserTagsByMagic : uid-{},key-{},result-{}", uid, key, result);
            return result;
        }
        Boolean result = false;
        try {
            Map<String,Object> params = Maps.newHashMap();
            params.put("uid",uid);
            CommonResponseV2 response = magicQueryApiService.getValuesV2(uid, Lists.newArrayList(key),params);
            if (response != null && response.getData() != null && response.getData().get(key) != null) {
                exceptionCommonService.dealMagicResp(response);
                result = (Boolean) response.getData().get(key).getValue();
            }
        } catch (Exception e) {
            log.warn("借款流程-营销优惠券，获取用户客群异常", e);
        }
        return result;
    }

    /**
     * 北斗下线 -> 改为特征标签调用
     */
    public boolean featureHubForMagic(String uid,List<String> keyLists) {
        try {
            if (CollectionUtils.isEmpty(keyLists)) {
                return true;
            }
            List<Map<String, String>> featureHubData = featureHubLendService.getFeatureValues(uid, keyLists, 1000);
            for (Map<String, String> map : featureHubData) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    if (keyLists.contains(entry.getKey()) && "1".equals(entry.getValue())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            log.info("特征标签调用异常:{}", uid);
        }
        return true;
    }
}
