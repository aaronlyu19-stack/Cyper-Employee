package cn.caijiajia.hbloandeal.service.cms;


import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.cms.LightBanksInfo;
import cn.caijiajia.hbloandeal.common.enums.LendMatchSceneEnums;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.req.LendMatchV2Req;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;


/**
 * 轻资产相关-CMS提供接口
 *
 * @author gyk
 * @date 2021/05/18
 */
@Service
public class CMSLightLendService {

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private Configs configs;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;


    public LightBanksInfo queryLightListInfo(String uid) {
        //先从缓存获取
        LendMatchV2Resp response = cacheService.queryLightLendMatch(uid);
        if (null == response) {
            //获取不到实时调用
            response = tryLendV4Manage.launchLendMatchV2(uid, true, buildLendMatchParamForCmsV2(uid,LendMatchSceneEnums.CMS.name()));
            //更新缓存
            cacheService.cacheLightLendMatch(uid, response);
        }
        //获取轻资产借款信息
        List<LightBanksInfo.LightBankInfo> result = Lists.newArrayList();
        if (null != response && null != response.getLightLendInfo() && CollectionUtils.isNotEmpty(response.getLightLendInfo().getBanksInfo())) {
            response.getLightLendInfo().getBanksInfo().forEach(x -> {
                LightBanksInfo.LightBankInfo lightBankInfo = LightBanksInfo.LightBankInfo.builder().build();
                lightBankInfo.setAccessAsset(x.isEnable());
                lightBankInfo.setAssetName(x.getAssetName());
                lightBankInfo.setAssetId(x.getAssetId());
                lightBankInfo.setBankCode(x.getBank());
                lightBankInfo.setBankName(x.getBankName());
                lightBankInfo.setJumpUrl(buildUrl(x.isEnable(), x.getAccountType(), x.getBank(), x.getAssetId()));
                result.add(lightBankInfo);
            });
        }
        return LightBanksInfo.builder().lightBanksInfo(result).build();
    }

    public LendMatchV2Req buildLendMatchParamForCmsV2(String uid,String entrySource) {
        LendMatchV2Req match = new LendMatchV2Req();
        match.setUid(uid);
        match.setBizType("CASH");
        match.setLendSource(HbloandealCommonConstant.CHANNEL_NAME_APP);
        match.setBizSerial(UUID.randomUUID().toString());
        match.setAssetType(AssetTypeEnum.LIGHT.name());
        match.setRejectLightPreLoan(true);
        match.setLendType(LendTypeEnum.LOAN.name());
        Map<String, Object> extInputField = Maps.newHashMap();
        extInputField.put("entrySource", entrySource);
        match.setExtInputField(extInputField);
        return match;
    }

    public String buildUrl(boolean enable, String accountType, String bank, String assetId) {
        Map<String, String> jumpUrlMap = configs.getCmsLightBankJumpUrl();
        //可用直接返回借款链接
        if (enable) {
            String url = jumpUrlMap.get(accountType);
            //针对识别不了的业务类型进行兜底返回
            if (StringUtil.isNullOrEmpty(url)) {
                return null;
            }
            if (url.contains("%s")) {
                return String.format(url, bank, assetId);
            } else {
                return url;
            }
        }
        //不可用，根据版本号返回提额链接
        Integer versionConfig = Integer.valueOf(jumpUrlMap.get("version"));
        Integer version = ParameterThreadLocal.getIv();
        if (version >= versionConfig) {
            return jumpUrlMap.get("up");
        } else {
            return jumpUrlMap.get("low");
        }
    }

}
