package cn.caijiajia.lendengine.service.lend.v4.service.probizblock;

import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.config.ProductSupplementConfig;
import cn.caijiajia.lendengine.common.constant.ExecutionItemTypeV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.common.constant.LendBlockSupplierEnum;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.HttpFuseUtils;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseConfig;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseResp;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 产品补件阻断service
 *
 * @author 付晓飞
 * @date 2023/5/5 4:26 下午
 */
@Slf4j
@Service
public class ProductBizBlockV4Service implements InitializingBean {

    @Autowired
    private Configs configs;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private List<SupplementChecker> supplementCheckerList;

    private Map<String, SupplementChecker> supplementCheckerMap;

    private static LendRiskBlockOutputForLendSubmit buildDefaultProductBizBlockResultResp() {
        LendRiskBlockOutputForLendSubmit blockOutputForLendSubmit = new LendRiskBlockOutputForLendSubmit();
        blockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        return blockOutputForLendSubmit;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        supplementCheckerMap = new HashMap<>(supplementCheckerList.size());
        for (SupplementChecker supplementChecker : supplementCheckerList) {
            supplementCheckerMap.put(supplementChecker.supplement().name(), supplementChecker);
        }
    }

    public LendRiskBlockOutputForLendMatch doProductBlockSupplementForLendMatch(LendMatchV2Input input) {
        ProductSupplementInput productSupplementInput = new ProductSupplementInput(input.getUid(), input.getLendType(), input.getBizType(), input.getLendSource(), input.getUserAccType());
        LendRiskBlockOutputForLendSubmit riskBlockOutputForLendSubmit = doProductBlockSupplement(productSupplementInput, configs.getProductSupplementConfigListLendMatch());
        LendRiskBlockOutputForLendMatch lendMatch = new LendRiskBlockOutputForLendMatch();
        lendMatch.setRiskBlockType(LendRiskBlockType.PASS);
        lendMatch.setExecutionItemV2List(riskBlockOutputForLendSubmit.getExecutionItemV2List());
        return lendMatch;
    }

    public LendRiskBlockOutputForLendSubmit doProductBlockSupplementForSubmit(LendApplyInput input) {
        ProductSupplementInput productSupplementInput = new ProductSupplementInput(input.getUid(), input.getLendType(),
                input.getBizType(), input.getLendSource(), input.getUserAccTypeCode());
        return doProductBlockSupplement(productSupplementInput, configs.getProductSupplementConfigListSubmit());
    }

    public LendRiskBlockOutputForLendSubmit doProductBlockSupplement(ProductSupplementInput input, List<ProductSupplementConfig> productSupplementConfigList) {
        LendRouteV4Config.BizBlock bankBizBlock = configFunctions.lendRouteV4Config().fetchBankBizBlock();
        LendRouteV4Config.BizBlock.LendSubmitForBlock lendSubmitForBankBlock = bankBizBlock.fetchLendSubmitForBlock();
        HttpFuseResp<LendRiskBlockOutputForLendSubmit> resp = HttpFuseUtils.doPostWithFuse(
                () -> doSupplement(input, productSupplementConfigList),
                HttpFuseConfig.of(lendSubmitForBankBlock.getFusedTimeoutTime(), lendSubmitForBankBlock.getFused()),
                ProductBizBlockV4Service::buildDefaultProductBizBlockResultResp);
        LendRiskBlockOutputForLendSubmit result = resp.getData();
        if (resp.isFused()) {
            result.setFused(true);
        }
        return result;
    }

    public LendRiskBlockOutputForLendSubmit doSupplement(ProductSupplementInput input, List<ProductSupplementConfig> productSupplementConfigList) {
        // 1. 获取需要做补件校验的配置项
        LendRiskBlockOutputForLendSubmit blockOutputForLendSubmit = new LendRiskBlockOutputForLendSubmit();
        blockOutputForLendSubmit.setRiskBlockType(LendRiskBlockType.PASS);
        List<ProductSupplementConfig> supplements = getSupplements(input, productSupplementConfigList);
        if (CollectionUtils.isEmpty(supplements)) {
            return blockOutputForLendSubmit;
        }
        // 2. 对补件项进行校验
        List<ExecutionItemV2> needSupplements = supplements.stream()
                .filter(supplement -> {
                    String type = supplement.getType();
                    if (!StringUtils.equals(type, ExecutionItemTypeV2.FORCE.name()) && !StringUtils.equals(type, ExecutionItemTypeV2.COMMON.name())) {
                        LELog.warn(log, null, () -> LogPayLoad.of("补件项类型异常", supplement.getCode(), supplement.getType()));
                        return false;
                    }
                    return true;
                })
                .filter(supplement -> {
                    SupplementChecker supplementChecker = supplementCheckerMap.get(supplement.getCode());
                    if (supplementChecker == null) {
                        LELog.warn(log, null, () -> LogPayLoad.of("补件项缺失校验实现", supplement.getCode()));
                        return false;
                    }
                    return supplementChecker.needSupplement(input.getUid());
                }).map(x -> {
                    ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
                    executionItemV2.setSupplier(LendBlockSupplierEnum.PRODUCT.name());
                    executionItemV2.setCode(x.getCode());
                    executionItemV2.setType(x.getType());
                    return executionItemV2;
                }).collect(Collectors.toList());
        // 3. 对校验不通过的补件项进行包装返回
        blockOutputForLendSubmit.setExecutionItemV2List(needSupplements);
        return blockOutputForLendSubmit;
    }

    private List<ProductSupplementConfig> getSupplements(ProductSupplementInput input, List<ProductSupplementConfig> productSupplementConfigList) {
        if (CollectionUtils.isEmpty(productSupplementConfigList)) {
            return null;
        }
        List<ProductSupplementConfig> supplements = productSupplementConfigList.stream()
                .filter(x -> StringUtils.isNotBlank(x.getCode()))
                .filter(x -> StringUtils.isNotBlank(x.getType()))
                .filter(x -> CollectionUtils.isEmpty(x.getLendType()) || x.getLendType().contains(Optional.ofNullable(input.getLendType()).orElse(LendTypeCode.LOAN).name()))
                .filter(x -> CollectionUtils.isEmpty(x.getBizType()) || x.getBizType().contains(Optional.ofNullable(input.getBizType()).orElse(BizTypeCode.CASH).name()))
                .filter(x -> CollectionUtils.isEmpty(x.getChannel()) || x.getChannel().contains(Optional.ofNullable(input.getLendSource()).orElse(LendSourceCode.APP.name())))
                .filter(x -> CollectionUtils.isEmpty(x.getAssetType()) || x.getAssetType().contains(Optional.ofNullable(input.getUserAccTypeCode()).orElse(UserAccTypeCode.HEAVY_ASSET).name()))
                .collect(Collectors.toList());
        return supplements;
    }

    @Data
    @AllArgsConstructor
    private static class ProductSupplementInput {
        private String uid;
        private LendTypeCode lendType;
        private BizTypeCode bizType;
        private String lendSource;
        private UserAccTypeCode userAccTypeCode;
    }
}
