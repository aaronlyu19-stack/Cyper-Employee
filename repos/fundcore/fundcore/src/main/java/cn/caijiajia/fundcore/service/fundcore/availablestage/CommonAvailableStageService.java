package cn.caijiajia.fundcore.service.fundcore.availablestage;

import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zengxiaojie
 */
@Slf4j
@Service
public class CommonAvailableStageService {

    @Autowired
    private ConfigurationService configurationService;

    public List<GetAvailableStagesResp> getAvailableStageByFundAndConfigMixed(List<GetAvailableStagesResp> getAvailableStagesRespList, String bank, String assetId) {
        List<GetAvailableStagesResp> availableStagesByConfig = getAvailableStagesRespFromFundConfig(bank, assetId);

        return getAvailableStageByFundAndConfigMixed(getAvailableStagesRespList, availableStagesByConfig);
    }

    public List<GetAvailableStagesResp> getAvailableStageByFundAndConfigMixed(List<GetAvailableStagesResp> availableStagesFromFundResp, List<GetAvailableStagesResp> availableStagesFromFundConfig) {
        log.info("资方返回的期数信息是{}，资金配置中心配置的是{}，资方是{}", JSON.toJSONString(availableStagesFromFundResp),JSON.toJSONString(availableStagesFromFundConfig), DbKeyThreadlocalStore.getBankThreadLocal());
        if (CollectionUtils.isEmpty(availableStagesFromFundResp) && CollectionUtils.isEmpty(availableStagesFromFundConfig)) {
            return null;
        }

        // 如果资方没有返回，则取资金配置中心
        if (CollectionUtils.isEmpty(availableStagesFromFundResp)) {
            return availableStagesFromFundConfig;
        }
        // 如果资金配置中心为空，则资方返回
        if (CollectionUtils.isEmpty(availableStagesFromFundConfig)) {
            return availableStagesFromFundResp;
        }

        Map<String, GetAvailableStagesResp> fundConfigPeriodAmountMap = availableStagesFromFundConfig.stream()
                .collect(Collectors.toMap(GetAvailableStagesResp::getKey, Function.identity(), (v1, v2) -> v2));

        return availableStagesFromFundResp.stream()
                .filter(periodResp -> fundConfigPeriodAmountMap.containsKey(periodResp.getKey()))
                .sorted(Comparator.comparing(GetAvailableStagesResp::getKey))
                .map(availableStagesResp -> {
                    GetAvailableStagesResp availableStagesByConfig = fundConfigPeriodAmountMap.get(availableStagesResp.getKey());
                    // 小中取大  大中取小
                    GetAvailableStagesResp getAvailableStagesResp = new GetAvailableStagesResp();
                    getAvailableStagesResp.setMin(Math.max(availableStagesResp.getMin(), availableStagesByConfig.getMin()));
                    getAvailableStagesResp.setMax(Math.min(availableStagesResp.getMax(), availableStagesByConfig.getMax()));
                    getAvailableStagesResp.setKey(availableStagesResp.getKey());
                    getAvailableStagesResp.setText(availableStagesResp.getText());
                    getAvailableStagesResp.setIsDefault(availableStagesResp.getIsDefault());
                    return getAvailableStagesResp;
                }).collect(Collectors.toList());

    }

    /**
     * 获取资金配置中心期数配置，并转换为对外统一对象
     *
     * @param bank
     * @param assetId
     * @return
     */
    public List<GetAvailableStagesResp> getAvailableStagesRespFromFundConfig(String bank, String assetId) {
        // 如果资方没返回，查询资金配置中心
        List<PeriodAmountMapping> periodAmount = configurationService.getPeriodAmount(bank, assetId);
        if (CollectionUtils.isEmpty(periodAmount)) {
            return null;
        }
        int maxPeriod = periodAmount.stream().map(PeriodAmountMapping::getPeriod).max(Comparator.comparingInt(Integer::intValue)).orElse(periodAmount.get(0).getPeriod());

        return periodAmount.stream().map(mapping -> {
            GetAvailableStagesResp resp = new GetAvailableStagesResp();
            resp.setKey(mapping.getPeriod().toString());
            resp.setMax(Optional.ofNullable(mapping.getMaxAmt()).orElse(BigDecimal.ZERO).multiply(new BigDecimal(100)).intValue());
            resp.setMin(Optional.ofNullable(mapping.getMinAmt()).orElse(BigDecimal.ZERO).multiply(new BigDecimal(100)).intValue());
            resp.setText(mapping.getPeriod().toString() + "期");
            if (maxPeriod == mapping.getPeriod()) {
                resp.setIsDefault(true);
            } else {
                resp.setIsDefault(false);
            }
            return resp;
        }).collect(Collectors.toList());
    }
}
