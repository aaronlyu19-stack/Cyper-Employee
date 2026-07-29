package cn.caijiajia.paymentengine.common.configuration;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.paymentengine.common.configuration.entity.HBCodeConfParams;
import cn.caijiajia.paymentengine.common.configuration.entity.HBCodeConfig;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.HBCodeType;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.tradecommon.tradeutil.Args;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.github.biezhi.excel.plus.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @description: 配置处理类
 * @author: wuqingwu
 * @create: 2021/11/06 11:06
 */
@Slf4j
@Service
public class PaymentEngineConfigFunctions {

    @Autowired
    private PaymentengineConfigs configs;
    @Autowired
    private ConfClient confClient;


    /**
     * code转换为标准hbCode
     * @param code
     * @param hbCodeType
     * @return
     */
    @Deprecated
    public HBCodeConfig convertHBCode(Integer code, HBCodeType hbCodeType) {
        if(code == null || code == 0){
            return getDefaultHbCodeConfig();
        }
        List<HBCodeConfig> hbCodeList = getHBCodeList(hbCodeType.name());
        List<HBCodeConfig> collect = hbCodeList.stream().filter(item -> CollectionUtils.isNotEmpty(item.getCodeList()) && item.getCodeList().contains(code)).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(collect)){
            return collect.get(0);
        }
        return getDefaultHbCodeConfig();
    }


    /**
     * code转换为标准hbCode
     * @param code 绑卡渠道返回的 code，可能为 null
     * @param hbCodeType 支付渠道类型
     * @return
     */
    public Integer convert2HBCode(Integer code,String msg, HBCodeType hbCodeType) {
        if(code == null || code == 0){
            return convertHBCodeBymessage(msg,HBCodeType.DOCKING_COMMON_BIND_CARD);
        }
        //优先使用code找标准code
        Integer hbCode = convertHBCodeBymessage(String.valueOf(code), hbCodeType);
        if(hbCode != null && hbCode.equals(HBCode.HBCODE_DEFAULT_CODE.getCode())){
            //通过msg 找标准 Code
            return convertHBCodeBymessage(msg, HBCodeType.DOCKING_COMMON_BIND_CARD);
        }
        return hbCode;
    }

    /**
     * message转换为标准hbCode
     * @param msg
     * @param hbCodeType
     * @return
     */
    public Integer convertHBCodeBymessage(String msg, HBCodeType hbCodeType) {
        if(StringUtils.isBlank(msg)){
            return getDefaultHbCodeConfig().getHbCode();
        }
        Map<String,Integer> hbCodeMap = getHBCodeMap(hbCodeType.name());
        if(hbCodeMap.containsKey(msg)){
            return hbCodeMap.get(msg);
        }
        return getDefaultHbCodeConfig().getHbCode();
    }

    public Map<String,Integer> getHBCodeMap(String hbCodeType){
        Map<String, List<String>> failCodeConfigMap = configs.getPaymentengineFailCodeConfig();
        if(MapUtils.isEmpty(failCodeConfigMap)){
            return Maps.newHashMap();
        }
        List<String> codeConfigItem = failCodeConfigMap.get(hbCodeType);
        if(CollectionUtils.isEmpty(codeConfigItem)){
            return Maps.newHashMap();
        }
        Map<String,Integer> hbCodeMap = Maps.newHashMap();
        codeConfigItem.forEach(configItem -> {
            Map<String,Integer> hbCodeItemMap = confClient.getValueByKey(configItem, Map.class);
            if(MapUtils.isNotEmpty(hbCodeItemMap)){
                hbCodeMap.putAll(hbCodeItemMap);
            }
        });
        return hbCodeMap;
    }

    public List<HBCodeConfig> getHBCodeList(String hbCodeType){
        Map<String, List<String>> deductFailCodeConfigItem = configs.getPaymentengineFailCodeConfigItem();
        if(MapUtils.isEmpty(deductFailCodeConfigItem)){
            return Lists.newArrayList();
        }
        List<String> codeConfigItem = deductFailCodeConfigItem.get(hbCodeType);
        if(CollectionUtils.isEmpty(codeConfigItem)){
            return Lists.newArrayList();
        }
        List<HBCodeConfig> hbCodeConfigList = Lists.newArrayList();
        codeConfigItem.forEach(configItem -> {
            HBCodeConfParams hbCodeConfParams = confClient.getValueByKey(configItem, HBCodeConfParams.class);
            if(hbCodeConfParams != null && CollectionUtils.isNotEmpty(hbCodeConfParams.getHbCodeConfigList())){
                hbCodeConfigList.addAll(hbCodeConfParams.getHbCodeConfigList());
            }
        });
        return hbCodeConfigList;
    }

    public HBCodeConfig getDefaultHbCodeConfig(){
        return HBCodeConfig.builder().hbCode(HBCode.HBCODE_DEFAULT_CODE.getCode()).message(HBCode.HBCODE_DEFAULT_CODE.getMsg()).build();
    }

    public String mappingResultDesc(String desc){
        if (StringUtil.isEmpty(desc)) {
            return desc;
        }
        for (Map.Entry<String, String> kv : configs.getBizFlowDescMappingConfig().entrySet()) {
            desc = desc.replace(kv.getKey(), kv.getValue());
        }
        return desc;
    }

    public Optional<LendRule> fetchLendRule(String assetBank, String assetId) {
        Map<String, LendRule> lendRuleMap = configs.getFundsLendRule();
        if (lendRuleMap == null || StringUtils.isBlank(assetBank) || StringUtils.isBlank(assetId)) {
            return Optional.empty();
        }
        return Optional.ofNullable(lendRuleMap.get(assetBank + "-" + assetId));
    }


    public String getSceneTypeFromSceneCode(SceneCodeEnum sceneCode){
        Args.notNull(sceneCode,"sceneCode");
        Map<String, List<String>> sceneCodeMappingTypeConfigMap = configs.getSceneCodeMappingTypeConfig();
        for (Map.Entry<String, List<String>> entry : sceneCodeMappingTypeConfigMap.entrySet()) {
            if(entry.getValue().contains(sceneCode.name())){
                return entry.getKey();
            }
        }
        return null;
    }


    public Boolean checkContainPreLoanSubSceneCode(String subSceneCode) {
        List<String> preLoanSubSceneCodeList = configs.getPreLoanSubSceneCodeList();
        if(CollectionUtils.isNotEmpty(preLoanSubSceneCodeList) && preLoanSubSceneCodeList.contains(subSceneCode)){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    public Boolean grayNewFlowByUid(String uid){
        List<String> grayUidList = configs.getUseNewSubFlowGrayUidList();
        if(CollectionUtils.isNotEmpty(grayUidList) && grayUidList.stream().anyMatch(uid::startsWith)){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }


    /**
     * 是否需要查询资方卡进行回灌
     * 注：需要显式配置才可启用
     */
    public boolean needQueryFundCardInfo(BankEnum assetBank, String assetId) {
        return AssetBankConfig.needQueryFundCardInfo(assetBank, assetId, configs);
    }

    /**
     * 是否需要实时查询资方卡
     * 注：需要显式配置才可启用
     */
    public boolean needRealTimeQueryFundCardInfo(BankEnum assetBank, String assetId) {
        return AssetBankConfig.needRealTimeQueryFundCardInfo(assetBank, assetId, configs);
    }

    /**
     * 是否跳转资方页面视图进行绑卡
     * 注：需要显式配置才可启用
     */
    public boolean needFundViewBIndCard(BankEnum assetBank, String assetId) {
        return AssetBankConfig.needFundViewBIndCard(assetBank, assetId, configs);
    }

    /**
     * 资金配置中心，资方是否支持设置默认还款卡
     * @return
     */
    public boolean assetRepayCardConfigEnabled(BankEnum assetBank, String assetId) {
        if(assetBank == null || assetBank == BankEnum.SELF || StringUtils.isBlank(assetId)){
            return Boolean.FALSE;
        }
        Optional<LendRule> lendRuleOpt = fetchLendRule(assetBank.name(), assetId);
        return lendRuleOpt.isPresent() && BooleanUtils.isTrue(lendRuleOpt.get().getAssetRepayCardConfig());
    }


    /**
     * 获取资产类型
     *
     * @return 返回轻、重资产类型
     * "lightAsset"
     * "heavyAsset"
     */
    public String getAssetType(BankEnum assetBank, String assetId) {
        if(assetBank == null || assetBank == BankEnum.SELF || StringUtils.isBlank(assetId)){
            return null;
        }
        String key = assetBank + "-" + assetId;
        if (configs.getFundsPartnerConfig() != null && configs.getFundsPartnerConfig().containsKey(key)) {
            return configs.getFundsPartnerConfig().get(key).getAssetsAttribute();
        }
        return null;
    }

    /**
     * BizFlow迁移1.5新版本灰度校验
     * @param uid
     * @return
     */
    public boolean checkNewBizFlowByUid(String uid) {
        List<String> newBizFlowGrayUidConf = configs.getNewBizFlowGrayUidConf();
        return newBizFlowGrayUidConf.stream().anyMatch(uid::startsWith);
    }

    /**
     * 主动唤醒流程校验
     * @param uid
     * @return
     */
    public boolean checkManualNotifyFlowByUid(String uid) {
        if(configs.getManualNotifyFlowConf()){
            return true;
        }
        return checkNewBizFlowByUid(uid);
    }

    /**
     * BizFlow1.5新版本获取bizKey
     * @param bizFlowVersion
     * @return
     */
    public String getBizFlowBizkey(String bizFlowVersion) {
        return configs.getBizFlowBizKeyConf().get(bizFlowVersion);
    }


    /**
     * 协议生成灰度校验
     * @param type 类型
     * @param uid 用户表示
     * @return 结果
     */
    public boolean checkCreateContractGrayUid(String type,String uid) {
        Map<String, List<String>> createContractGrayUidMap = configs.getCreateContractGrayUidMap();
        List<String> uidList = createContractGrayUidMap.get(type);
        if(CollectionUtils.isEmpty(uidList)){
            return Boolean.TRUE;
        }
        return uidList.stream().anyMatch(uid::startsWith);
    }

    /**
     * 迁移客户中心写操作灰度校验
     * @param type 类型
     * @param uid 用户标识
     * @return 结果
     */
    public boolean checkCardToCustomercenterGrayUid(String type,String uid) {
        Map<String, List<String>> cardToCustomercenterGrayUidMap = configs.getCardToCustomercenterGrayUidMap();
        List<String> uidList = cardToCustomercenterGrayUidMap.get(type);
        if(CollectionUtils.isEmpty(uidList)){
            return Boolean.TRUE;
        }
        return uidList.stream().anyMatch(uid::startsWith);
    }

    /**
     * 校验是否灰度走客户中心
     * @param type 类型
     * @param uid 用户标识
     * @return 是否走客户中心
     */
    public boolean checkGrayCCUid(String type,String uid){
        Map<String, List<String>> grayCustomercenterUidConfigMap = configs.getGrayCustomercenterUidConfigMap();
        if(MapUtils.isEmpty(grayCustomercenterUidConfigMap)){
            return false;
        }

        List<String> uidList = grayCustomercenterUidConfigMap.get(type);
        if(CollectionUtils.isEmpty(uidList)){
            return false;
        }
        return uidList.stream().anyMatch(uid::startsWith);
    }
}
