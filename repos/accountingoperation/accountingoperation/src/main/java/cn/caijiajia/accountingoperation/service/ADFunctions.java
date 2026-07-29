package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.AssetChannelMappingBo;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateOrderNoBo;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.integration.CardProxy;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.lendengine.feignclient.LendEngineFunctionFeignClient;
import cn.caijiajia.loan.feignclient.service.ProductService;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.sunline.cls.param.sdk.ProductFactoryManager;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @program accountingoperation
 * @description:一些通用方法可以放在这里
 * @author: moruihai
 * @create: 2020/03/28 13:35
 */
@Component
@Slf4j
public class ADFunctions {

    @Autowired
    private CardProxy cardProxy;

    @Autowired
    private LendEngineFunctionFeignClient lendEngineFunctionFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private ProductService productProxyService;

    @Autowired
    private ProductFactoryManager productFactoryManager;

    public CardBo getCardsByCardId(String cardId) {
        CardWrapper card = cardProxy.getCard(cardId);
        if (Objects.isNull(card)) {
            return null;
        }
        return JSON.parseObject(JSONObject.toJSONString(card.getCard()), CardBo.class);
    }

    public RecreateOrderNoBo getRecreateOrderNo(String businessType, String uid){
        String orderNo = lendEngineFunctionFeignClient.generateOrderNo(businessType);
        Checker.checkArgument(StringUtils.isNotBlank(orderNo),"生成订单号失败："+uid+"，"+businessType);
        String cusOrderNo = lendEngineFunctionFeignClient.generateCusOrderNo(uid);
        Checker.checkArgument(StringUtils.isNotBlank(cusOrderNo),"生成客户订单号失败："+uid+"，"+businessType);
        return RecreateOrderNoBo.builder().cusOrderNo(cusOrderNo).orderNo(orderNo).build();
    }

    public  boolean isBillOrder(String businessType){
        ProductGroupMapping productGroupMapping = productProxyService.getProductGroupMapping(businessType);
        return productFactoryManager.isBillingByProductGroupCd(productGroupMapping.getProductGroup());

    }

    public AssetChannelMappingBo convertChannel(String channel){
        AssetChannelMappingBo mappingBo = null;
        Map<String, AssetChannelMappingBo>  assetChannelSysNoMap = configs.getAssetChannelSysNoMapping();
        if(StringUtils.isNotBlank(channel) && assetChannelSysNoMap.containsKey(channel)){
            mappingBo = assetChannelSysNoMap.get(channel);
        }
        return mappingBo;
    }

    public String getDeductCardCntnKey(String cardId, String dateStr) {
        StringBuffer key =  new StringBuffer()
                .append(Constants.SYSTEM_AO)
                .append(cardId)
                .append(dateStr);

        return key.toString();
    }

}
