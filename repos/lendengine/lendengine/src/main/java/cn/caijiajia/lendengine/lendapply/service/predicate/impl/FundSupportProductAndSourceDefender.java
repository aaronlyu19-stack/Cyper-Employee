package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ISimpleOutputLendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 资方分期费率校验（重资产、还享花）
 *
 * @author fuxiaofei
 * at 2022/7/22 3:34 下午
 */
@Slf4j
@Service
public class FundSupportProductAndSourceDefender extends AbstractSimpleLendApplyDefenderForLendCommitService implements ISimpleOutputLendApplyDefenderForReselectBankService {

    @Autowired
    private LcConfigs lcConfigs;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        String assetId = commonInput.getAssetId();
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(commonInput.getBank(), assetId);
        // 支持渠道和产品校验
        if (!isChannelSupport(lendConfig, LendSourceService.transferToAlias(input.getCommonInput().getLendSource())) ||
                !isProductSupport(lendConfig, commonInput.getProductCd())) {

            // 校验不通过抛出异常
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.FUND_CONFIG_NOT_SUPPORT);
        }
        return buildPredicateOutputForPass();
    }

    /**
     * 是否支持该产品
     *
     * @param lendConfig 借款配置
     * @param productCd  productCd
     * @return true 支持 | false 不支持
     */
    private boolean isProductSupport(FundConfigLendConfig lendConfig, String productCd) {
        List<String> supportProducts = JSON.parseArray(lendConfig.getFundBasicConfigModule().getFinancialProducts()).toJavaList(String.class);
//        if (BizTypeTagCode.hasRepayAnyTag(bizTypeTag)) {
//            flag = Optional.ofNullable(lendConfig.getSupportLoanAndPay()).orElse(false) && supportProducts.contains(bizType.name());
//        }
        return StringUtils.isNotBlank(productCd) && supportProducts.contains(productCd);
    }

    /**
     * 是否支持该渠道
     *
     * @param lendConfig 借款配置
     * @param lendSource 渠道
     * @return true 支持 | false 不支持
     */
    private boolean isChannelSupport(FundConfigLendConfig lendConfig, String lendSource) {
        List<String> supportChannels = lendConfig.getFundBasicConfigModule().getSupportChannels();
        if (CollectionUtils.isEmpty(supportChannels)) {
            return false;
        }

        if (supportChannels.contains(lendSource)) {
            return true;
        }
        // 开关打开才会用channel在匹配一次，防止出现历史数据多别名对应一个channel:如HNB，APP，STAGESTOR都是HNB
        if (1 == lcConfigs.getLendSupportChannelSwitch()) {
            // 如果直接匹配失败，则通过渠道服务获取渠道名称进行匹配
            return supportChannels.stream().anyMatch(channel ->
                    LendSourceService.getChannel(channel).equalsIgnoreCase(LendSourceService.getChannel(lendSource)));
        }
        return false;
    }

}
