package cn.caijiajia.channelcore.integration.http.feign.feecalculator;

import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductSubMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 借款试算相关代理类
 */
@Component
@Slf4j
public class FeeCalculatorDelegator {

    /**
     * 借款试算场景
     */
    private static final String LEND_TRIAL_SCENE = "LEND_TRIAL";

    @Resource
    private LoanTrialFeignClient loanTrialFeignClient;
    @Autowired
    private ProductMappingService productMappingService;

    /**
     * 借款试算
     *
     * @param serial        渠道流水号
     * @param channel       渠道
     * @param uid           用户id
     * @param principal     借款金额
     * @param totalStage    借款期数
     * @param annualFeeRate 年化利率
     * @param productCd     产品
     * @return 试算还款计划
     */
    public LoanTrialResp getLoanTrial(String serial, String channel, String uid, Integer principal, Integer totalStage, BigDecimal annualFeeRate, String productCd) {
        final String uuid = UUID.randomUUID().toString();
        LoanTrialReq loanTrialReq = new LoanTrialReq();
        loanTrialReq.setReqSerial(serial);
        loanTrialReq.setUid(StringUtils.defaultIfBlank(uid, uuid));
        loanTrialReq.setPrincipal(principal);
        loanTrialReq.setBusinessType(ApiBusinessTypeEnum.API_ASSET.name());
        loanTrialReq.setProductCd(productCd);
        loanTrialReq.setLendDate(new Date());
        loanTrialReq.setAnnualFeeRate(annualFeeRate);
        loanTrialReq.setTotalStage(totalStage);
        loanTrialReq.setLendTrialScene(LEND_TRIAL_SCENE);
        loanTrialReq.setFlowScene(channel);
        // 设置产品组编码和产品子编码
        final ProductGroupMapping productGroupMapping = productMappingService.mapProductGroup(BusinessTypeEnum.API_ASSET);
        if (productGroupMapping != null) {
            loanTrialReq.setProductGroupCd(productGroupMapping.getProductGroup());
            final List<ProductMapping> productMappings = productGroupMapping.getProductMappings();
            if (CollectionUtils.isNotEmpty(productMappings)) {
                final ProductMapping productMapping = productMappings.stream()
                        .filter(it -> it.getProductCd().equals(productCd)).findFirst()
                        .orElse(null);
                if (productMapping != null && CollectionUtils.isNotEmpty(productMapping.getSubMappings())) {
                    productMapping.getSubMappings().stream().filter(it -> it.getStage().equals(totalStage))
                            .findFirst().map(ProductSubMapping::getProductSubCd).ifPresent(loanTrialReq::setProductSubCd);
                }
            }
        }
        return loanTrialFeignClient.getLoanTrial(loanTrialReq);
    }

}