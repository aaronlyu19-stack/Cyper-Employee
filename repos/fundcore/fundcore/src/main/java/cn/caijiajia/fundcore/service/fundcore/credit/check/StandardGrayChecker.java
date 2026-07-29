package cn.caijiajia.fundcore.service.fundcore.credit.check;

import cn.caijiajia.fundcore.configuration.Configs;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Created by huangshimin on 2024/1/24.
 */
@Slf4j
@Service
public class StandardGrayChecker {

    @Autowired
    private Configs configs;

    private static final String ALL_BANK = "ALL_BANK";

    /**
     * 业务场景灰度配置
     * <p>
     * "bank/assetId":[uid1,uid2]
     *
     * @param bank
     * @param uid
     * @return
     */
    public boolean support(String businessType, String bank, String uid, String assetId) {
        Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
        try {
            if (businessGrayBanks.containsKey(businessType)) {
                JSONObject jsonObject = businessGrayBanks.get(businessType);
                // 后续全部灰度完，配置了allBank就算全部开启
                if (jsonObject.containsKey(ALL_BANK)) {
                    return true;
                }
                // 是否包含bank/assetId
                if (jsonObject.containsKey(bank) || jsonObject.containsKey(assetId)) {
                    // 取灰度的uid
                    List<String> businessBankByUid = jsonObject.containsKey(bank) ? jsonObject.getJSONArray(bank).toJavaList(String.class) : jsonObject.getJSONArray(assetId).toJavaList(String.class);
                    // uid为空，或者匹配上，在灰度内
                    return CollectionUtils.isEmpty(businessBankByUid) || businessBankByUid.stream().anyMatch(v -> uid.indexOf(v) == 0);
                }
            }
        } catch (Exception e) {
            log.warn("灰度校验失败");
        }

        return false;
    }

    /**
     * 仅按资金包(assetId)判断是否命中灰度
     *
     * @param businessType 业务类型
     * @param assetId      资金包
     * @return true-命中灰度
     */
    public boolean supportByAssetId(String businessType, String assetId) {
        Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
        try {
            if (businessGrayBanks.containsKey(businessType)) {
                return businessGrayBanks.get(businessType).containsKey(assetId);
            }
        } catch (Exception e) {
            log.warn("灰度校验失败");
        }
        return false;
    }

    /**
     * 先从配置中获取它的共享模式
     * 例：
     * "bank":
     * {
     * "1":[assetId1,assetId2,产品]
     * }
     *
     * @param bank 资方
     * @param value bizType
     * @return 共享模式
     */
    public String queryShareGroup(String bank, String value) {
        String creditMode = null;
        if (StringUtils.isBlank(bank) || StringUtils.isBlank(value)) {
            return creditMode;
        }

        Map<String, Map<String, List<String>>> creditModeConf = configs.getShareGroupConf();
        if (creditModeConf.containsKey(bank)) {
            Map<String, List<String>> stringListMap = creditModeConf.get(bank);
            Optional<Map.Entry<String, List<String>>> entry1 = stringListMap.entrySet().stream()
                    .filter(entry -> entry.getValue().contains(value))
                    .findFirst();
            if (entry1.isPresent()) {
                creditMode = entry1.get().getKey();
            }
//            for (Map.Entry<String, List<String>> entry : stringListMap.entrySet()) {
//                if (entry.getValue().contains(assetId)) {
//                    creditMode = entry.getKey();
//                }
//            }
        }
        return creditMode;
    }

    /**
     * 根据共享组，查出相关联的assetIdList
     *
     * @param bank
     * @param key
     * @return
     */
    public List<String> queryAssetIdByShareGroup(String bank, String key) {
        Map<String, Map<String, List<String>>> creditModeConf = configs.getShareGroupConf();
        if (creditModeConf.containsKey(bank)) {
            Map<String, List<String>> stringListMap = creditModeConf.get(bank);
            return stringListMap.get(key);
        }
        return null;
    }

    /**
     * 根据配置的产品，获取资金包，针对共享组里只有一个资金包的场景
     *
     * @param bank
     * @param value
     * @return
     */
    public String queryAssetIdByValue(String bank, String value) {
        Map<String, Map<String, List<String>>> creditModeConf = configs.getShareGroupConf();
        if (creditModeConf.containsKey(bank)) {
            Map<String, List<String>> stringListMap = creditModeConf.get(bank);
            Optional<Map.Entry<String, List<String>>> entry1 = stringListMap.entrySet().stream()
                    .filter(entry -> entry.getValue().contains(value))
                    .findFirst();
            if (entry1.isPresent()) {
                return entry1.get().getValue().stream().filter(v -> v.contains(bank)).findFirst().get();
            }
        }
        return null;
    }

    /**
     * 小贷根据产品去获取LV1层级额度
     * CASH/BT/API_ASSET = API_ASSET_LV1 HB_MICROCREDIT_LV1
     * ENJOY_PAY/FUN_PAY = HB_MICROCREDITBILL_LV1
     * DEFAULT = API_ASSET_LV1 HB_MICROCREDIT_LV1
     *
     * @param bizType
     * @return
     */
    public List<String> covertBusinessType(String bizType) {
        List<String> businessTypeList = new ArrayList<>();
        Map<String, List<String>> limitBusinessTypeMap = configs.getLimitBusinessTypeMap();
        List<String> businessList = limitBusinessTypeMap.getOrDefault(bizType, limitBusinessTypeMap.get("DEFAULT"));
        if (CollectionUtils.isEmpty(businessList)) {
            businessTypeList.add(bizType);
        } else {
            businessTypeList = businessList;;
        }

        return businessTypeList;
    }

    /**
     * 根据资方、资金包、订单号判断是否跳过推送资方
     *
     * @param businessType 业务类型
     * @param bank         资方
     * @param assetId      资金包
     * @param orderNo      订单号
     * @return true-跳过推送
     */
    public boolean skipPushIncome(String businessType, String bank, String assetId, String orderNo) {
        Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
        try {
            if (businessGrayBanks.containsKey(businessType)) {
                JSONObject jsonObject = businessGrayBanks.get(businessType);
                if (jsonObject.containsKey(bank) || jsonObject.containsKey(assetId)) {
                    List<String> orderList = jsonObject.containsKey(bank)
                            ? jsonObject.getJSONArray(bank).toJavaList(String.class)
                            : jsonObject.getJSONArray(assetId).toJavaList(String.class);
                    return CollectionUtils.isEmpty(orderList) || orderList.contains(orderNo);
                }
            }
        } catch (Exception e) {
            log.warn("推送入账灰度校验失败", e);
        }
        return false;
    }

    /**
     * 网关适配器灰度，FundGatewayAdaptor
     *
     * businessType = SEND_MESSAGE_GRAY
     * 有一个子业务类型的概念，by接口灰度，比如授信申请就是 = CREDIT_APPLY。看这个下面是否配置了bank/assetId
     *
     * 样例：{
     *     "SEND_MESSAGE_GRAY":{
     *         "AIBANK_LHD_ZSPH": []
     *         "CREDIT_APPLY":{
     *             "AIBANK_LHD_ZSPH": [] 表示授信申请走灰度内逻辑
     *         }
     *     }
     * }
     *
     *
     * @param bank
     * @param uid
     * @return
     */
    public boolean sendMessageGray(String businessType, String subBusinessType, String bank, String uid, String assetId) {
        Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
        try {
            JSONObject grayObj;
            if (businessGrayBanks.containsKey(businessType)) {
                JSONObject masterGrayObj = businessGrayBanks.get(businessType);
                // 后续全部灰度完，配置了allBank就算全部开启
                if (masterGrayObj.containsKey(ALL_BANK)) {
                    return true;
                }
                if (masterGrayObj.containsKey(subBusinessType)) {
                    grayObj = masterGrayObj.getJSONObject(subBusinessType);
                } else {
                    grayObj = masterGrayObj;
                }
                // 是否包含bank/assetId
                if (grayObj.containsKey(bank) || grayObj.containsKey(assetId)) {
                    // 取灰度的uid
                    List<String> businessBankByUid = grayObj.containsKey(bank) ? grayObj.getJSONArray(bank).toJavaList(String.class) : grayObj.getJSONArray(assetId).toJavaList(String.class);
                    // uid为空，或者匹配上，在灰度内
                    return CollectionUtils.isEmpty(businessBankByUid) || businessBankByUid.stream().anyMatch(v -> uid.indexOf(v) == 0);
                }
            }
        } catch (Exception e) {
            log.warn("灰度校验失败");
        }

        return false;
    }

}
