package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.yillion.builder;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@ESignTemplateCode(value = {"ylyh_jkrzyxxts", "ylyxbank_jkrzyxxts"})
public class YillionJkrzyxxtsBuilder extends YillionBaseBuilder {


    @Autowired
    private FundWorkshopConfigClient configService;

    @Autowired
    private StageOrderService stageOrderService;
    /**
     * @param lendTransBo
     * @param exts
     * @return
     */
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList();
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        FundConfigBasicConfig basicConfig = configService.getBasicConfig(lendTransBo.getBank(), lendTransBo.getAssetId());
        if(basicConfig != null && basicConfig.getPartnerBasicConfigModule() != null) {
            PartnerBasicConfigModule partnerBasicConfigModule = basicConfig.getPartnerBasicConfigModule();
            resources.put("masterGuaranteeCpy", partnerBasicConfigModule.getGuaranteeCompany());
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getStageOrderNo());
        if (stageOrder == null) {
            log.warn("亿联重要提示协议生成申请订单信息缺失,{}", lendTransBo);
            return null;
        }
        resources.put("feeRate", String.valueOf(stageOrder.getFundInterestRate() != null ? stageOrder.getFundInterestRate().setScale(2, BigDecimal.ROUND_HALF_EVEN) : stageOrder.getFundInterestRate()));
        return resources;
    }
}
