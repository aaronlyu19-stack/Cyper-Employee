package cn.caijiajia.fundcore.infrustracture.mq.consumer.idcard;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 按照数禾标准文档来消费证件变更消息，同时通知资方做变更操作
 * 1.上传影像资料
 * 2.身份证更新通知
 * 3.身份证更新结果查询
 */
@Slf4j
@Component
public class CommonIdCardPhotoChangeConsumer {
    @Resource
    private Configs configs;
    @Resource
    private Environment environment;
    @Resource
    private CreditInfoService creditInfoService;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private TransLogService transLogService;
    @Resource
    private SequenceUtil sequenceUtil;
    private static final String APPLICATION_NAME = "spring.application.name";
    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 接收身份证更新消息
     *
     * @param message 变更消息
     */
    public void receiveIdCardPhotoChangeMsg(@Payload Object message) {
        try {
            Map<String, List<String>> notifyBanksMap = configs.getIdCardChangeNotifyBanks();
            Map<String, String> idCardChangeNotifyBzKeys = configs.getIdCardChangeNotifyBzKeys();
            String appName = environment.getProperty(APPLICATION_NAME);
            if (MapUtils.isEmpty(notifyBanksMap) || MapUtils.isEmpty(idCardChangeNotifyBzKeys) || StringUtils.isBlank(appName)) {
                log.warn("证件变更，未配置需要通知的资方列表，或者未配置bizKey，或者当前应用名为空");
                return;
            }
            List<String> notifyBanks = notifyBanksMap.get(appName);
            if (CollectionUtils.isEmpty(notifyBanks)) {
                log.warn("当前应用未配置需要通知的资方列表");
                return;
            }

            handleMsg(message, notifyBanks, idCardChangeNotifyBzKeys);
        } catch (Exception ex) {
            log.warn("消费证件变更消息发生异常", ex);
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "消费证件变更消息发生异常");
        }
    }

    private void handleMsg(Object message, List<String> notifyBanks, Map<String, String> bzKeys) {
        log.info("接收到用户身份证变更消息msg=[{}]", JSON.toJSONString(message));
        JSONObject msg = JSON.parseObject(JSON.toJSONString(message));
        try {
            for (String bank : notifyBanks) {
                String bzKey = bzKeys.containsKey(StringUtils.trim(bank)) ? bzKeys.get(StringUtils.trim(bank)) : bzKeys.get("DEFAULT");
                DbKeyThreadlocalStore.setBankThreadLocal(StringUtils.trim(bank));
                CreditInfo creditInfo = creditInfoService.queryCreditInfoByUid(msg.getString("uid"));

                List<StageOrder> stageOrders = stageOrderService.querySortStageOrderByUid(msg.getString("uid"));

                if (creditInfo != null && StringUtils.equals(CreditStatusEnum.SUCCESS.name(), creditInfo.getCreditStatus())) {
                    LendForm lendForm = new LendForm();
                    lendForm.setUid(msg.getString("uid"));
                    lendForm.setBank(StringUtils.trim(bank));

                    if (CollectionUtils.isNotEmpty(stageOrders)) {
                        StageOrder stageOrder = stageOrders.get(0);
                        lendForm.setDebitCardNo(stageOrder.getLendCardNo());
                        lendForm.setCreditCardNo(stageOrder.getLendCardNo());
                        lendForm.setAssetId(stageOrder.getAssetId());
                    }

                    String bizSerial = UUID.randomUUID().toString();
                    lendForm.setBizSerial(bizSerial);
                    String applyNo = sequenceUtil.getSeqNo(bank, BizSupportEnum.ID_CARD_CHANGE_NOTIFY);
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("creditInfo", JSON.toJSONString(creditInfo));
                    jsonObject.put("applyNo", applyNo);
                    jsonObject.put("idCardChangeApplyDate", DateUtils.dateToString(DateTime.now().toDate(), DateStyle.YYYY_MM_DD)); //申请时间
                    LendTransBo lendTransBo = LendTransBo.builder()
                            .bank(StringUtils.trim(bank)).bizSupport(BizSupportEnum.ID_CARD_CHANGE_NOTIFY).lendForm(lendForm)
                            .lendProcess(LendProcessParam.builder()
                                    .creditApplyNo(creditInfo.getRsv1())
                                    .creditResult(CreditApplyResult.builder().applyNo(creditInfo.getRsv1()).build())
                                    .applyNo(applyNo)
                                    .build())
                            .dataJson(jsonObject).build();

                    TransLog transLog = new TransLog();
                    transLog.setTransSerial(bizSerial);
                    transLog.setBizSerial(bizSerial);
                    transLog.setSerialNo(creditInfo.getRsv1());
                    transLog.setTransType(BizSupportEnum.ID_CARD_CHANGE_NOTIFY.name());
                    transLog.setResult(TransResultStatus.UNKNOWN.name());
                    transLog.setUid(msg.getString("uid"));
                    transLog.setBatchNo(applyNo);
                    transLog.setBank(bank);
                    transLogService.insertTransLog(transLog);
                    bizFlowFactory.createBizFlow(bzKey, bizSerial, Maps.newHashMap(), lendTransBo);
                }
            }
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
