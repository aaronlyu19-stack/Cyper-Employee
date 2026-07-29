package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xianbank.builder;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.mapper.StageOrderExtendInfoMapper;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Created by huangshimin on 2020-08-17.
 */
@Slf4j
@Service
@ESignTemplateCode(value = "xayh_grjkht")
public class XianGrjkhtBuilder extends XianBankBaseBuilder {

    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    private Configs configs;

    @Resource(name = "fundcore")
    private RedisClient redisClient;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private StageOrderExtendInfoMapper stageOrderExtendInfoMapper;
    @Autowired
    private ConfigurationService configurationService;

    /**
     * @param lendTransBo
     * @param exts
     * @return
     */
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "loanNo",
                "userName",
                "userIdNo",
                "userMobile",
                "contactAddr",
                "userEmail",
                "principle",
                "stage",
                "lendCardName",
                "lendCardNo",
                "signDay"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        LendForm lendForm = lendTransBo.getLendForm();
        String xianRate = configurationService.getInterestRateByPeriods(lendForm.getBank(), lendForm.getAssetId(), lendForm.getTotalStage());
        BigDecimal feeRate = new BigDecimal(xianRate);
        resources.put("feeRate", feeRate.toString());
        // LPR浮动费率信息
        // 上线时间差的优化
        String lprKey = String.join(":", "fundcore", "lprInfo", BankEnum.XIANBANK.name());
        String lprValue = redisClient.get(lprKey);
        LprQueryResult lprResult;
        if (StringUtils.isNotBlank(lprValue)) {
            lprResult = JSONObject.parseObject(lprValue, LprQueryResult.class);
        } else {
            lprResult = defaultLprInfoResolveService.getLprInfo(BankEnum.AIBANK.name());
        }
        log.info("redisKey = {}, value = {}", lprKey, JSONObject.toJSONString(lprResult));
        // 如果协议对账值表有值，取值表LPR信息
        if(commonConfigs.getOrderExtendSupport().contains(lendTransBo.getBank())) {
            StageOrderExtendInfo stageOrderExtendInfo =stageOrderExtendInfoMapper.getLprStageOrderExtendInfo(lendTransBo.getStageOrderNo());
            if(stageOrderExtendInfo!=null){
                if(stageOrderExtendInfo.getBaseRate()!=null){
                    lprResult.setBaseRate(stageOrderExtendInfo.getBaseRate());
                }
                if(stageOrderExtendInfo.getFiveBaseRate()!=null){
                    lprResult.setFiveBaseRate(stageOrderExtendInfo.getFiveBaseRate());
                }
            }
            log.info("XianGrjkhtBuilder redisKey = {}, value = {},stageOrder={}", lprKey, JSONObject.toJSONString(lprResult),lendTransBo.getStageOrderNo());
        }
        // 根据借款期数判断，12以下包括12取一年期，12以上取5年期
        String lprRate = lendTransBo.getLendForm().getTotalStage() > 12 ? lprResult.getFiveBaseRate() : lprResult.getBaseRate();
        String baseRate = new BigDecimal(lprRate).multiply(new BigDecimal("100"))
                .setScale(2, BigDecimal.ROUND_HALF_EVEN).toString();
        resources.put("LPRValue", baseRate);
        resources.put("yearPeriod", lendTransBo.getLendForm().getTotalStage() <= 12 ? "一" : "五");
        // 浮动费率
        BigDecimal floatRate = feeRate.subtract(new BigDecimal(baseRate)).multiply(new BigDecimal(100))
                .setScale(0, BigDecimal.ROUND_HALF_EVEN);
        resources.put("interestrate", floatRate.intValue());
        BigDecimal amount = new BigDecimal(lendTransBo.getLendForm().getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        resources.put("capitalPrinciple", FeeToMaxUtils.change(amount.doubleValue()));
        return resources;
    }
}
