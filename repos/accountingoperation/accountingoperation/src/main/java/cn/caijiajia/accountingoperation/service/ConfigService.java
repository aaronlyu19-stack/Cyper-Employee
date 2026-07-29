package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.PaymentTypeEnum;
import cn.caijiajia.accountingoperation.service.offlinerepay.ChannelService;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class ConfigService {

    @Autowired
    private Configs configs;

    @Autowired
    private ChannelService channelService;

    public Object getChargeConfigs(Boolean specialFlag) {
        JSONObject chargeConfigs = getChargeConfigs();
        if (specialFlag) {
            // 挂账页面，只允许挂最新的
            buildChagreUpPage(chargeConfigs);
        } else {
            // 查询页面，可以查询原来的
            buildQueryPage(chargeConfigs);
        }
        buildCommonConfig(chargeConfigs);
        return chargeConfigs;
    }

    private void buildCommonConfig(JSONObject chargeConfigs) {
        JSONObject jsonObject = new JSONObject();
        for (PaymentTypeEnum paymentTypeEnum : PaymentTypeEnum.values()) {
            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("CODE", paymentTypeEnum.getCode());
            jsonObject1.put("NAME", paymentTypeEnum.getName());
            jsonObject1.put("BIZ_NAME", paymentTypeEnum.getBizName());
            jsonObject.put(paymentTypeEnum.getBizName(), jsonObject1);
        }
        chargeConfigs.put("PAYMENT_TYPE", jsonObject);

        String offlinePaymentType = configs.getOfflineRepayCommonConfig().get("OFFLINE_PAYMENT_TYPE").toString();
        String[] split = offlinePaymentType.split(",");
        List<String> offlinePaymentTypes = new ArrayList<>(split.length);
        CollectionUtils.addAll(offlinePaymentTypes, split);
        chargeConfigs.put("PAYMENT_RULE", offlinePaymentTypes);
    }

    public JSONObject getChargeConfigs() {
        return JSONObject.parseObject(configs.getChargeConfigsV2().toString());
    }

    private void buildQueryPage(JSONObject chargeConfigs) {
        String enterprise = channelService.getEnterprise();
        chargeConfigs.remove(Constants.COLLECTION_ACCOUNT);
        switch (enterprise) {
            case Constants.SHUHE:
                JSONObject shuheJsonObject = chargeConfigs.getJSONObject("SHUHE");
                chargeConfigs.put(Constants.COLLECTION_ACCOUNT, shuheJsonObject);
                chargeConfigs.remove("SHUHE");
                chargeConfigs.remove("ZHIHE");
                break;
            case Constants.ZHIHE:
                JSONObject zhiheJsonObject = chargeConfigs.getJSONObject("ZHIHE");
                chargeConfigs.put(Constants.COLLECTION_ACCOUNT, zhiheJsonObject);
                chargeConfigs.remove("SHUHE");
                chargeConfigs.remove("ZHIHE");
                break;
            case Constants.SHUHE_ZHIHE:
                JSONObject zhiheJsonObject1 = chargeConfigs.getJSONObject("ZHIHE");
                JSONObject shuheJsonObject1 = chargeConfigs.getJSONObject("SHUHE");
                JSONObject tempJsonObject = new JSONObject();
                tempJsonObject.putAll(zhiheJsonObject1);
                tempJsonObject.putAll(shuheJsonObject1);
                chargeConfigs.put(Constants.COLLECTION_ACCOUNT, tempJsonObject);
                chargeConfigs.remove("SHUHE");
                chargeConfigs.remove("ZHIHE");
                break;
            default:
                break;
        }
    }

    private void buildChagreUpPage(JSONObject chargeConfigs) {
        String enterprise = channelService.getEnterprise();
        JSONObject jsonObject1 = chargeConfigs.getJSONObject(Constants.COLLECTION_ACCOUNT);
        chargeConfigs.remove(Constants.COLLECTION_ACCOUNT);

        Set<String> keySet = jsonObject1.keySet();
        switch (enterprise) {
            case Constants.SHUHE:
                JSONObject shuheJsonObject = chargeConfigs.getJSONObject("SHUHE");
                keySet.forEach(shuheJsonObject::remove);
                chargeConfigs.put(Constants.COLLECTION_ACCOUNT, shuheJsonObject);
                chargeConfigs.remove("SHUHE");
                chargeConfigs.remove("ZHIHE");
                break;
            case Constants.ZHIHE:
                JSONObject zhiheJsonObject = chargeConfigs.getJSONObject("ZHIHE");
                keySet.forEach(zhiheJsonObject::remove);
                chargeConfigs.put(Constants.COLLECTION_ACCOUNT, zhiheJsonObject);
                chargeConfigs.remove("SHUHE");
                chargeConfigs.remove("ZHIHE");
                break;
            case Constants.SHUHE_ZHIHE:
                JSONObject zhiheJsonObject1 = chargeConfigs.getJSONObject("ZHIHE");
                keySet.forEach(zhiheJsonObject1::remove);
                JSONObject shuheJsonObject1 = chargeConfigs.getJSONObject("SHUHE");
                keySet.forEach(shuheJsonObject1::remove);
                JSONObject tempJsonObject = new JSONObject();
                tempJsonObject.putAll(zhiheJsonObject1);
                tempJsonObject.putAll(shuheJsonObject1);
                chargeConfigs.put(Constants.COLLECTION_ACCOUNT, tempJsonObject);
                chargeConfigs.remove("SHUHE");
                chargeConfigs.remove("ZHIHE");
                break;
            default:
                break;
        }
    }
}
