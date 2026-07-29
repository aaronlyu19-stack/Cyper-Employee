package cn.caijiajia.lendengine.lendcommonservice.service.input;

import cn.caijiajia.lendengine.common.config.InputConfig;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.metricplus.common.req.MetricRecordQueryReq;
import cn.caijiajia.metricplus.common.req.MetricRecordQueryReq.Condition;
import cn.caijiajia.metricplus.common.resp.MetricRecordQueryResp;
import cn.caijiajia.metricplus.feignclient.MetricplusFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;


import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class MetricPlusService {


	Logger logger = LoggerFactory.getLogger(MetricPlusService.class);

	private static final String DEFAULT_VALUE = "-999";
	private static final String BANK = "bank";
	private static final String ASSET_ID = "assetId";

	@Autowired
	private MetricplusFeignClient metricplusFeignClient;

	@Autowired
	private LcConfigs lcConfigs;

	/**
	 * 约定大于配置  默认sql的资方为bank assetId 切记
	 * 支持conflus批量取
	 * 取自定义输入项
	 *
	 * @param queryConfigMap 需要查询的指标
	 * @return facts输入项
	 */
	public Map<String, Object> getCustomerInputByBankAssetId(Map<String, ? extends InputConfig> queryConfigMap, boolean isNeedDefaultValue) {
		Map<String, Object> facts = new HashMap<>(512);
		boolean flag = false;
		MetricRecordQueryResp queryResp = queryCustomerMetricRecordQueryResp(queryConfigMap);
		try {
			if (!Objects.isNull(queryResp) && MapUtils.isNotEmpty(queryResp.getData())) {
				List<MetricRecord> metricRecords = buildMetricRecords(queryConfigMap, queryResp);
				metricRecords.forEach(metricRecord -> setInputValueToFactsMap(facts, metricRecord, queryConfigMap));
				flag = true;
			}
		} catch (Exception e) {
			logger.warn("getWeiNaInputByAssetBankAndAssetId error {}", JSON.toJSONString(queryConfigMap), e);
		} finally {
			if (!flag && isNeedDefaultValue) {
				setAllDefaultValueToFactsMap(facts, queryConfigMap);
			}
		}
		return facts;
	}


	/**
	 * 维纳输入项
	 * 第一版 后续请用自定义版本
	 *
	 * @return facts输入项
	 */
	@Deprecated
	public Map<String, Object> getWeiNaInputByAssetBankAndAssetId() {
		Map<String, Object> facts = new HashMap<>(512);
		validateWeNaConfConfig();
		MetricRecordQueryResp queryResp = queryMetricRecordQueryResp();
		try {
			if (!ObjectUtils.isEmpty(queryResp) && MapUtils.isNotEmpty(queryResp.getData())) {
				List<MetricRecord> metricRecords = buildMetricRecords(lcConfigs.getWeNaInputConfig(), queryResp);
				metricRecords.forEach(metricRecord -> setInputValueToFactsMap(facts, metricRecord, lcConfigs.getWeNaInputConfig()));
			} else {
				//给定全部默认值
				warnGrayLog(ErrorRspCode.WE_NA_METRIC_RESP_NOT_EXISTS);
				setAllDefaultValueToFactsMap(facts, lcConfigs.getWeNaInputConfig());
			}
		} catch (Exception e) {
			logger.warn("getWeiNaInputByAssetBankAndAssetId error", JSON.toJSONString(lcConfigs.getWeNaInputConfig()), e);
			setAllDefaultValueToFactsMap(facts, lcConfigs.getWeNaInputConfig());
		}
		return facts;


	}

	private void warnGrayLog(ErrorRspCode errorRspCode) {
		logger.warn(errorRspCode.getMsg());
	}

	private void setInputValueToFactsMap(Map<String, Object> facts, MetricRecord metricRecord, Map<String, ? extends InputConfig> inputConfigMap) {
		boolean flag = false;
		InputConfig config = MapUtils.getObject(inputConfigMap, metricRecord.getMetricKey());
		String prefix = StringUtils.isNotEmpty(config.getMappingPrefix()) ? config.getMappingPrefix() : "";
		String suffix = StringUtils.isNotEmpty(config.getMappingSuffix()) ? config.getMappingSuffix() : "";
		Map<String, MetricAsset> mapMetricAsset = metricRecord.getMetricAssetMap();
		if (MapUtils.isNotEmpty(mapMetricAsset)) {
			lcConfigs.getFundsPartnerConfig().forEach((k, v) -> {
						try {
							facts.put(Joiner.on("").skipNulls().join(prefix, v.getAssetId(), suffix),
									!ObjectUtils.isEmpty(mapMetricAsset.get(v.getAssetId()))
											? transValueToInteger(v.getAssetId(), mapMetricAsset.get(v.getAssetId()).getValue())
											: config.getDefaultValue());
						} catch (Exception e) {
							logger.warn("{} MetricPlusService.SetInputValueToFactsMap method set value error,give default value {}",v.getAssetId(),config.getDefaultValue());
							facts.put(Joiner.on("").skipNulls().join(prefix, v.getAssetId(), suffix), config.getDefaultValue());
						}
					}
			);
			flag = true;
		}
		if (!flag) {
			lcConfigs.getFundsPartnerConfig().forEach((k, v) -> facts.put(Joiner.on("").skipNulls().join(prefix, v.getAssetId(), suffix), config.getDefaultValue()));
		}

	}

	private Object transValueToInteger(String assetId, String value) {
		try {
			return new BigDecimal(value).intValue();
		} catch (Exception e) {
			logger.warn("资方{}转换金额{}异常", assetId, value, e.getMessage());
			return DEFAULT_VALUE;
		}
	}


	private void setAllDefaultValueToFactsMap(Map<String, Object> facts, Map<String, ? extends InputConfig> inputConfig) {
		inputConfig.forEach(
				(metricKye, config) ->
						lcConfigs.getFundsPartnerConfig().forEach((bankAsset, fundsPartner) ->
								facts.put(Joiner.on("").skipNulls().join(config.getMappingPrefix(), fundsPartner.getAssetId(), config.getMappingSuffix()),
										config.getDefaultValue())));
	}


	private List<MetricRecord> buildMetricRecords(Map<String, ? extends InputConfig> inputConfig, MetricRecordQueryResp queryResp) {
		Map<String, MetricRecordQueryResp.MetricData> data = queryResp.getData();
		List<MetricRecord> metricRecords = new ArrayList<>();
		inputConfig.forEach((name, config) -> {
			MetricRecord metricRecord = new MetricRecord();
			MetricRecordQueryResp.MetricData metricData = data.get(name);
			metricRecord.setMetricKey(name);
			if (CollectionUtils.isNotEmpty(metricData.getRecords())) {
				metricRecord.setMetricAssetMap(metricData.getRecords().stream().map(k -> {
					MetricAsset metricAsset = new MetricAsset();
					metricAsset.setBankAsset(Joiner.on("-").skipNulls().join(k.getLabels().get(BANK), k.getLabels().get(ASSET_ID)));
					metricAsset.setBank(k.getLabels().get(BANK));
					metricAsset.setAssetId(StringUtils.isNotEmpty(k.getLabels().get(ASSET_ID)) ? k.getLabels().get(ASSET_ID) : k.getLabels().get(BANK));
					metricAsset.setValue(StringUtils.isEmpty(k.getValue()) ? config.getDefaultValue() : k.getValue());
					metricAsset.setDefaultValue(config.getDefaultValue());
					return metricAsset;
				}).collect(Collectors.toMap(MetricAsset::getAssetId, s -> s, (v1, v2) -> v1)));
			}
			metricRecords.add(metricRecord);
			//validateAssetIsExists(lcConfigs.getFundsPartnerConfig().keySet(), metricRecord.getMetricAssetMap().keySet());

		});
		return metricRecords;
	}

	private MetricRecordQueryResp queryCustomerMetricRecordQueryResp(Map<String, ? extends InputConfig> queryConfig) {
		if (MapUtils.isEmpty(queryConfig)) {
			logger.warn("queryCustomerMetricRecordQueryResp paras queryConfig is empty!");
			return null;
		}
		try {
			List<Condition> conditions = queryConfig.keySet().stream()
					.map(m -> Condition.builder().metricName(m).build()).collect(Collectors.toList());
			MetricRecordQueryReq queryReq = MetricRecordQueryReq.builder().conditions(conditions).build();
			return metricplusFeignClient.queryMetricRecords(queryReq);
		} catch (Exception e) {
			logger.warn("queryMetricRecordQueryResp异常", e);
			return null;
		}
	}


	/**
	 * 维纳输入项
	 *
	 * @return @See MetricRecordQueryResp
	 */
	private MetricRecordQueryResp queryMetricRecordQueryResp() {
		return queryCustomerMetricRecordQueryResp(lcConfigs.getWeNaInputConfig());
	}

	private void validateWeNaConfConfig() {
		if (MapUtils.isEmpty(lcConfigs.getWeNaInputConfig())) {
			//throw new CjjClientException(ErrorRspCode.WE_NA_METRIC_MAP_NOT_EXISTS.getCode(), ErrorRspCode.WE_NA_METRIC_MAP_NOT_EXISTS.getMsg());
			warnGrayLog(ErrorRspCode.WE_NA_METRIC_MAP_NOT_EXISTS);
		}
	}

	@Data
	public static class MetricRecord {
		private String metricKey;
		private Map<String, MetricAsset> metricAssetMap = new HashMap<>(256);


	}

	@Data
	public static class MetricAsset {
		private String bankAsset;
		private String value;
		private String bank;
		private String assetId;
		private Map<String, String> labels;
		private String defaultValue;
	}
}
