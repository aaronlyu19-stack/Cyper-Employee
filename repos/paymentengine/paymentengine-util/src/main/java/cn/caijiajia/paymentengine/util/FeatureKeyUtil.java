package cn.caijiajia.paymentengine.util;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.configuration.PaymentengineConfigs;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.tradecommon.tradeutil.Args;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/08 14:28
 */
@Component
public class FeatureKeyUtil {
    private static final String REPAY = "REPAY";
    private static final String CARD = "CARD";
    private static final String BT = "BT";

    @Autowired
    private PaymentengineConfigs paymentengineConfigs;
    /**
     * 获取默认卡特殊key
     * eg : HB_BT_CREDITFLY_CREDITFLY_DEFAULT_REPAY_CARD
     * eg : HB_BT_SELF_DEFAULT_REPAY_CARD
     * @param businessType
     * @param systemNo
     * @param bankName
     * @param assetId
     * @return
     */
    public String getReapyFeatureKey(BusinessTypeEnum businessType, Function systemNo, BankEnum bankName, String assetId){
        Args.notNull(businessType,"businessType");
        Args.notNull(systemNo,"systemNo");
        StringBuilder featureKey = new StringBuilder();
        String bankKey = getBankKey(bankName,assetId);
        businessType = mappingBusinessType(businessType);
        featureKey.append(Function.BALANCE_TRANSFER == systemNo? CommonConst.HB :systemNo.name())
                  .append(CommonConst.CHAR_UNDERLINE_BAR)
                  .append(BusinessTypeEnum.BALANCE_TRANSFER == businessType ? BT : businessType.name())
                  .append(CommonConst.CHAR_UNDERLINE_BAR)
                  .append(bankKey)
                  .append(CommonConst.CHAR_UNDERLINE_BAR)
                  .append(CommonConst.DEFAULT)
                  .append(CommonConst.CHAR_UNDERLINE_BAR)
                  .append(REPAY)
                  .append(CommonConst.CHAR_UNDERLINE_BAR)
                  .append(CARD);
        return featureKey.toString();
    }

    private String getBankKey(BankEnum bankName, String assetId) {
        if(bankName == null || BankEnum.SELF == bankName || StringUtils.isBlank(assetId)){
            return BankEnum.SELF.name();
        }
        return bankName.name() + CommonConst.CHAR_UNDERLINE_BAR + assetId;
    }


    /**
     * 获取资方绑卡特征key
     * eg : HB_BT_CREDITFLY_CREDITFLY_CARD
     * @param businessType
     * @param systemNo
     * @param bankName
     * @param assetId
     * @return
     */
    public String getBankFeatureKey(BusinessTypeEnum businessType, Function systemNo, BankEnum bankName, String assetId){
        Args.notNull(businessType,"businessType");
        Args.notNull(systemNo,"systemNo");
        Args.notNull(bankName,"bankName");
        Args.notNull(assetId,"assetId");
        StringBuilder featureKey = new StringBuilder();
        String bankKey = getBankKey(bankName,assetId);
        businessType = mappingBusinessType(businessType);
        featureKey.append(Function.BALANCE_TRANSFER == systemNo? CommonConst.HB :systemNo.name())
                .append(CommonConst.CHAR_UNDERLINE_BAR)
                .append(BusinessTypeEnum.BALANCE_TRANSFER == businessType ? BT : businessType.name())
                .append(CommonConst.CHAR_UNDERLINE_BAR)
                .append(bankKey)
                .append(CommonConst.CHAR_UNDERLINE_BAR)
                .append(CARD);
        return featureKey.toString();
    }

    /**
     * 通过配置映射bizType
     * 可将多个不同的bizType映射成同一个bizType
     * @param businessType
     * @return
     */
    public BusinessTypeEnum mappingBusinessType(BusinessTypeEnum businessType){
        Map<String, List<String>> mappingMap = paymentengineConfigs.getMappingBusinessType();
        if(MapUtils.isNotEmpty(mappingMap)){
            for(Map.Entry<String,List<String>> entry : mappingMap.entrySet()){
                if(entry.getValue().contains(businessType.name())){
                    return BusinessTypeEnum.valueOf(entry.getKey());
                }
            }
        }
        return businessType;
    }

    /**
     * 通过配置映射bizType
     * 可将多个不同的bizType映射成同一个bizType
     * @param businessType
     * @return
     */
    public String transferBusinessType(BusinessTypeEnum businessType){
        BusinessTypeEnum businType = mappingBusinessType(businessType);
        return BusinessTypeEnum.BALANCE_TRANSFER == businType ? CommonConst.BT : businessType.name();
    }

    /**
     * 卡渠道转换
     * @param function 当前渠道
     * @return 转换后
     */
    public String transferCardChannel(Function function){
        return function == null || Function.BALANCE_TRANSFER == function ? CommonConst.HB : function.name();
    }
}
