package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.yillion.builder;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.mapper.StageOrderExtendInfoMapper;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 个人借款借据
 *
 * @Author wangjingyuan
 * @Date 2020/5/18 2:53 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@ESignTemplateCode(value = {"ylyh_grjkjj","ylyh_dbh","ylyh_dbh_ylc","ylyh_dbh_zhx","ylyh_dbh_zsph",
                            "ylyxbank_grjkjj","ylyxbank_dbh",})
public class YillionGrjkjjBuilder extends YillionBaseBuilder {

    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private StageOrderExtendInfoMapper stageOrderExtendInfoMapper;
    @Autowired
    private StageOrderService stageOrderService;
    /**
     * @param lendTransBo
     * @return
     */
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        LendForm lendForm = lendTransBo.getLendForm();
        List<String> resourceNames = Lists.newArrayList(
                "loanNo",
                "userMobile",
                "userName",
                "userIdNo",
                "bankCreditNo",
                "principle",
                "loanStartDate",
                "loanEndDate",
                "stage",
                "bankPlanRepayDate1",
                "lendCardName",
                "lendCardNo",
                "repayCardName",
                "repayCardNo",
                "signDay",
                "contactAddr"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        BigDecimal feeRate = new BigDecimal(configurationService.getInterestRate(lendForm.getBank(),lendForm.getAssetId()));
        String stageOrderNo= lendForm.getStageOrderNo();
        StageOrder order=stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if(order!=null&&order.getFundInterestRate()!=null){
            feeRate=order.getFundInterestRate();
        }
        log.info("亿联资金成本利率:{}", feeRate);
        resources.put("feeRate", feeRate.toString());
        // LPR浮动费率信息
        LprQueryResult lprResult = defaultLprInfoResolveService.getLprInfo("AIBANK");
        // 如果协议对账值表有值，取值表LPR信息
        if(commonConfigs.getOrderExtendSupport().contains(lendTransBo.getBank())) {
            StageOrderExtendInfo stageOrderExtendInfo =stageOrderExtendInfoMapper.getLprStageOrderExtendInfo(lendTransBo.getStageOrderNo());
            if(stageOrderExtendInfo!=null){
                if(stageOrderExtendInfo.getBaseRate()!=null){
                    lprResult.setBaseRate(stageOrderExtendInfo.getBaseRate());
                }
                if(stageOrderExtendInfo.getPublishDate()!=null){
                    lprResult.setPublishDate(stageOrderExtendInfo.getPublishDate());
                }
            }
            log.info("YillionGrjkjjBuilder value = {},stageOrder={}", JSONObject.toJSONString(lprResult),lendTransBo.getStageOrderNo());
        }
        // 发布日期
        String publishDate = lprResult.getPublishDate();
        resources.put("publishDate", DateUtils.stringToString(publishDate, DateStyle.YYYY_MM_DD, DateStyle.YYYY_MM_DD_CN));
        String baseRate = new BigDecimal(lprResult.getBaseRate()).multiply(new BigDecimal("100"))
                .setScale(2, BigDecimal.ROUND_HALF_EVEN).toString();
        resources.put("LPRValue", baseRate);
        // 浮动费率
        BigDecimal floatRate = feeRate.subtract(new BigDecimal(baseRate)).multiply(new BigDecimal(100))
                .setScale(0, BigDecimal.ROUND_HALF_EVEN);
        resources.put("interestrate", floatRate.intValue());
        resources.put("loanUsage", exts.get("loanUse"));
        resources.put("repaymentDay",order.getBizDate() != null ? String.valueOf(new DateTime(order.getBizDate()).getDayOfMonth()) : String.valueOf(new DateTime().getDayOfMonth()));
        resources.put("contractNoNew",resources.get("bankCreditNo").toString());
        if (lendTransBo.getLendForm() != null && lendTransBo.getLendForm().getAnnualFeeRate() != null) {
            resources.put("irrFeeRate",lendTransBo.getLendForm().getAnnualFeeRate().setScale(2, BigDecimal.ROUND_HALF_EVEN));
        }
        return resources;
    }


}
