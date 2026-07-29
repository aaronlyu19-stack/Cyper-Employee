package cn.caijiajia.fundcore.infrustracture.mq.consumer.idcard;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.UUID;


/**
 * Created by huangshimin on 2021-02-03.
 */
@Slf4j
@Component
public class idCardPhotoModifyConsumer {

    private static final String UID = "uid";

    private static final String PSBCXJ_UPLOAD_IMAGE_DATA = "fundcore_psbcxj_idCard_modify";



    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    protected BizFlowFactory bizFlowFactory;
    @Autowired
    private TransLogService transLogService;

    /**
     * 中邮接受身份证更新消息
     * @param message
     */
    public void receivePsbcxjIdCardModify(@Payload Object message) {
        try {
            JSONObject json = JSON.parseObject(JSONObject.toJSONString(message));
            String uid = json.getString(UID);
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.PSBCXJ.name());
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(uid).bank(BankEnum.PSBCXJ.name())
                    /// 中邮资金包固定bank
                    .assetId(BankEnum.PSBCXJ.name()).build());
            if (creditInfo != null && CreditStatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
                String bizSerial = UUID.randomUUID().toString();
                LendForm lendForm = new LendForm();
                lendForm.setUid(uid);
                lendForm.setBank(BankEnum.PSBCXJ.name());
                lendForm.setBizSerial(bizSerial);
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("PsbcxjIdCardModify", true);

                LendTransBo lendTransBo = LendTransBo.builder()
                        .bank(BankEnum.PSBCXJ.name())
                        .bizSupport(BizSupportEnum.CREDIT)
                        .lendForm(lendForm)
                        .lendProcess(LendProcessParam.builder()
                                .creditApplyNo(creditInfo.getRsv1())
                                .build())
                        .dataJson(jsonObject)
                        .build();
                TransLog transLog = new TransLog();
                transLog.setTransSerial(bizSerial);
                transLog.setBizSerial(bizSerial);
                transLog.setSerialNo(creditInfo.getRsv1());
                transLog.setTransType("ID_CARD_MODIFY");
                transLog.setResult(TransResultStatus.UNKNOWN.name());
                transLog.setUid(uid);
                transLog.setBank(creditInfo.getChannel());
                transLogService.insertTransLog(transLog);
                bizFlowFactory.createBizFlow(PSBCXJ_UPLOAD_IMAGE_DATA, bizSerial, Maps.newHashMap(), lendTransBo);
            }
        } catch (Exception var5) {
            log.warn("receivePsbcxjIdCardModify error:" + JSONObject.toJSONString(message), var5);
            throw var5;
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
