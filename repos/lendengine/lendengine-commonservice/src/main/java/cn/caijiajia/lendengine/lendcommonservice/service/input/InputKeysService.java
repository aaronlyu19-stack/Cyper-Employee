package cn.caijiajia.lendengine.lendcommonservice.service.input;

import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.lendengine.common.util.DateUtil;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.NewCacheService;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.ILendFuseConfigService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 输入项
 */
@Slf4j
@Service
public class InputKeysService {

	@Autowired
	private LcConfigs lcConfigs;

	@Autowired
	private ILendFuseConfigService lendFuseConfigService;

	/**
	 * 缓存key，缓存所有资方的熔断配置
	 */
	public static final String CACHE_KEY = "LENDENGINE:INPUTKEYS:FUSE:";

	private static String ASSET_ID_SUFFIX = "_FUSE_FLAG";

	@Autowired
	private NewCacheService newCacheService;

	/**
	 * 返回资方熔断信息
	 * key: bank-assetId
	 * value: boolean
	 *
	 * @return
	 */
	public Map<String, Boolean> getFusingKeysByBankAndAssetId() {
		return queryFuseByAssetId(true);
	}

	/**
	 * 返回资方熔断信息
	 * key:assetId_FUSEFLAG
	 * value:true/false
	 *
	 * @return
	 */
	public Map<String, String> getFusingKeysByAssetId() {
		Map<String, String> fusInputMap = new HashMap<>();
		Map<String, Boolean> fuseMap = queryFuseByAssetId(false);
		Optional.ofNullable(fuseMap).orElse(new HashMap<>()).forEach((key, value) -> fusInputMap.put(key.concat(ASSET_ID_SUFFIX), value.toString()));

		return fusInputMap;
	}

	private Map<String, Boolean> queryFuseByAssetId(boolean isIncludeBank) {
		// 从资金配置中心获取所有的资方
		Map<String, FundsPartner> fundsPartnerMap = lcConfigs.getFundsPartnerConfig();
		Map<String, Boolean> fuseMap = new HashMap<>();

		if (MapUtils.isEmpty(fundsPartnerMap)) {
			log.warn("bankAndAssetId is null");
			return null;
		}

		fundsPartnerMap.forEach((bankAndAssetId, fundPartner) -> {
			boolean fusFlag = getFusingStatusByAssetId(fundPartner.getAssetId());
			fuseMap.put(isIncludeBank ? bankAndAssetId : fundPartner.getAssetId(), fusFlag);
		});

		return fuseMap;
	}

	/**
	 * 根据assetId查询熔断信息
	 *
	 * @return
	 */
	private boolean getFusingStatusByAssetId(String assetId) {
		return lendFuseConfigService.isAssetFuse(assetId);
	}

	/**
	 * 获取所有资方熔断信息
	 *
	 * @param fetchCache		是否从缓存中获取
	 * @return		所有资方熔断信息
	 */
	public Map<String, Boolean> getFusingKeysByAllAssetId(boolean fetchCache) {
		String cacheKey = CACHE_KEY.concat(DateUtil.convert2Str(new Date()));
		String v = fetchCache ? newCacheService.get(cacheKey) : null;
		try {
			if (StringUtils.isEmpty(v)) {
				Map<String, Boolean> fuseByAssetId = queryFuseByAssetId(true);
				newCacheService.set(cacheKey, JSON.toJSONString(fuseByAssetId), 60, TimeUnit.SECONDS);
				return fuseByAssetId;
			}
			return JSON.parseObject(v, Map.class);
		} catch (Exception e) {
			log.error("get fuse config by assetId error.", e);
			try {
				return queryFuseByAssetId(false);
			} catch (Exception exception) {
				return null;
			}
		}
	}
}
