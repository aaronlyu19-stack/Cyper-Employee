package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.srcbank;

import cn.caijiajia.bankgateway.common.bo.GetLoanUseResp;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.mapper.StageOrderExtendInfoMapper;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.DefaultBlankEsignService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.DefaultObtainEsignParams;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 上海农商银行个人借款合同
 *
 * @author 胡彪
 * @date 2019-09-28F
 */
@Slf4j
@Service
public class SrcbankGejkhtEsignService extends DefaultBlankEsignService {

    @Autowired
    private Configs configs;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private DefaultObtainEsignParams defaultObtainEsignParams;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private StageOrderExtendInfoMapper stageOrderExtendInfoMapper;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected Map<String, Object> buildEsignParam(LendTransBo lendTransBo) {


        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(lendForm.getUid());
        // 货款年利率
        String feeRate = configurationService.getInterestRate(lendForm.getBank(), lendForm.getAssetId());
        String stageOrderNo= lendForm.getStageOrderNo();
        StageOrder order=stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if(order!=null&&order.getFundInterestRate()!=null){
            feeRate=order.getFundInterestRate().toString();
        }
        // LPR 利率
        BigDecimal lprRate = defaultObtainEsignParams.getLprRate();
        // 如果协议对账值表有值，取值表LPR信息
        if(commonConfigs.getOrderExtendSupport().contains(lendTransBo.getBank())) {
            StageOrderExtendInfo stageOrderExtendInfo =stageOrderExtendInfoMapper.getLprStageOrderExtendInfo(lendTransBo.getStageOrderNo());
            if(stageOrderExtendInfo!=null){
                if(stageOrderExtendInfo.getBaseRate()!=null){
                    lprRate= new BigDecimal(stageOrderExtendInfo.getBaseRate()).multiply(ContractConstant.HUNDRED).setScale(2,BigDecimal.ROUND_HALF_DOWN);
                }
            }
            log.info("SrcbankGejkhtEsignService value = {},stageOrder={}", JSONObject.toJSONString(stageOrderExtendInfo),lendTransBo.getStageOrderNo());
        }
        // 浮动点数 = 货款年利率 - LPR利率
        String floatingRate = new BigDecimal(feeRate).subtract(lprRate).movePointRight(2).toString();
        Map<String, Object> params = Maps.newHashMap();

        params.put("contractNoNew", lendTransBo.getLendProcess().getLendResult().getContractNo());
        params.put("userName", resp.getName());
        params.put("userIdNo", resp.getIdentificationNo());
        params.put("principle", MoneyUtil.fen2Yuan(lendForm.getAmount()).toString());

        params.put("capitalPrinciple", FeeToMaxUtils.change(MoneyUtil.fen2Yuan(lendForm.getAmount()).doubleValue()));
        params.put("stage", Integer.toString(lendForm.getTotalStage()));
        params.put("lendCardNo", lendForm.getCreditCardNo());
        Date currentDate = order.getBizDate();
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        // 实际放款日期
        if(lendResult.getActualLendDt()!=null){
            currentDate=lendResult.getActualLendDt();
        }
        params.put("loanStartDate", DateUtils.dateToString(currentDate, DateStyle.YYYY_MM_DD_CN));
        int day = DateUtils.getDay(lendTransBo.getLendProcess().getLendApplyTime());
        params.put("repaymentDay", day > 28 ? "28" : day + "");
        params.put("loanEndDate", DateUtils.dateToString(DateUtils.addMonth(DateUtils.addDay(currentDate, Math.min(28 - day, 0)), lendForm.getTotalStage()), DateStyle.YYYY_MM_DD_CN));
        String loanUser = "其他";
        Map<String, List<GetLoanUseResp>> loanUseConfig = configs.getLoanUseConfig();
        if (MapUtils.isNotEmpty(loanUseConfig)) {
            List<GetLoanUseResp> loanUserList = loanUseConfig.get(lendForm.getBank());
            if (CollectionUtils.isNotEmpty(loanUserList)) {
                loanUser = loanUserList.stream().filter(obj -> obj.getKey().equals(lendForm.getComUseType())).map(GetLoanUseResp::getLabel).findFirst().orElse("其他");
            }
        }

        params.put("loanUse", loanUser);
        params.put("loanUsage",loanUser);
        params.put("feeRate", feeRate);
        params.put("quotationrate", lprRate.toString());
        params.put("interestrate", floatingRate);
        return params;
    }

}
