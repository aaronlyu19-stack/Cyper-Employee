package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xianbank.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2020-08-17.
 */
@Slf4j
@Service
@ESignTemplateCode(value = {"xayh_wtdbht", "xayh_wtdbht_zhx","xayh_wtdbht_zhx12","xayh_wtdbht_zhx24","xayh_wtdbht12","xayh_wtdbht24"})
public class XianWtdbhtBuilder extends XianBankBaseBuilder {

    @Autowired
    private ResourceMappingTool resourceMappingTool;

    /**
     * @param lendTransBo
     * @param exts
     * @return
     */
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userIdNo",
                "userMobile",
                "loanNo",
                "principle",
                "stage",
                "shuhefuwufeiall",
                "repayCardName",
                "repayCardNo",
                "contactAddr",
                "userEmail",
                "signDay"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        int GUARANTEE_FEE_IN = resourceMappingTool.getWarrantyFeeNew_D(lendTransBo.getUid(), lendTransBo.getStageOrderNo(), SubBnpTypeEnum.GUARANTEE_FEE_IN.name());
        int GUARANTEE_FEE_OUT = resourceMappingTool.getWarrantyFeeNew_D(lendTransBo.getUid(), lendTransBo.getStageOrderNo(), SubBnpTypeEnum.GUARANTEE_FEE_OUT.name());
        resources.put("guaranteeFee24", MoneyUtil.fen2Yuan(GUARANTEE_FEE_IN));
        resources.put("guaranteeFee12", MoneyUtil.fen2Yuan(GUARANTEE_FEE_OUT));
        return resources;
    }
}
