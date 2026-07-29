package cn.caijiajia.fundcore.job.esign.htbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ESignMsgSendCompositeService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/***
 * 华通协议重新推送esign
 */
@JobInfo(jobName = "htbankESignByJsonRepushJob")
@Slf4j
public class HtESignByStrRepushJob extends FundcoreJobExecutor {

    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;
    @Autowired
    private ESignMsgSendCompositeService eSignMsgSendCompositeService;

    @Override
    protected void executeInternal(String externalData) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        List<EsignConfig.BankEsignInfo> eSignInfos = eSignConfigAnalysisService.getTmplCodeInfo("TEMP_" + bank);
        if (eSignInfos == null || eSignInfos.size() == 0) {
            log.warn("本应用不支持或未配置资方：" + bank);
            return;
        }
        // 获取待处理的esign的接口Id及模板Code
        Map<String, String> idCodeMappings = eSignInfos.stream()
                .collect(Collectors.toMap(EsignConfig.BankEsignInfo::getTemplateCode, EsignConfig.BankEsignInfo::getInterfaceId));
        JSONObject jsonObject = JSON.parseObject(externalData);
        try {
            LendForm lendForm = new LendForm();
            lendForm.setStageOrderNo(jsonObject.getString("stageOrderNo"));
            lendForm.setUid(jsonObject.getString("uid"));
            lendForm.setCreditCardNo(jsonObject.getString("cardNo"));
            lendForm.setCreditTime(jsonObject.getDate("time"));
            lendForm.setPurpose(jsonObject.getString("lpr"));
            lendForm.setProjNo(jsonObject.getString("contractNo"));
            lendForm.setTotalStage(jsonObject.getInteger("totalStage"));
            lendForm.setAmount(jsonObject.getInteger("amount"));
            LendTransBo lendTransBo = LendTransBo.builder().lendForm(lendForm).build();
            eSignMsgSendCompositeService.pushESignMsg(Lists.newArrayList(idCodeMappings.values()), lendTransBo);
        } catch (Exception e) {
            log.warn("htbankESignByStrRepushJob error", e);
        }
    }


    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HTBANK.name());
        return externalData;
    }
}
