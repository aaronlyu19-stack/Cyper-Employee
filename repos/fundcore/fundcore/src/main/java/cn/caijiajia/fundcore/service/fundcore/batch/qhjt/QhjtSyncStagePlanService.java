package cn.caijiajia.fundcore.service.fundcore.batch.qhjt;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class QhjtSyncStagePlanService extends LimitQueryService {

    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    private static final List<String> SUCCESS_STATUS_LIST = Lists.newArrayList(StageOrderStatus.LENDING.toString(),
            StageOrderStatus.PAY_OFF.toString());

    private static final String QHJT_TRANS_TYPE = "QHJT_PLAN_SYNC";

    public void execute(Date date) {
        execute0(date);
    }

    public void execute(Date startDate, Date endDate) {
        try {
            Date execDate = startDate;
            while (DateUtils.compareDate(execDate, endDate) < 1) {
                TransLogExample transLogExample = new TransLogExample();
                transLogExample.createCriteria().andMerchDateGreaterThanOrEqualTo(execDate).andTransTypeEqualTo(QHJT_TRANS_TYPE);
                List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
                if (CollectionUtils.isNotEmpty(transLogs)) {
                    List<Date> merchDates = Lists.transform(transLogs, TransLog::getMerchDate);
                    execDate = Collections.max(merchDates);
                    execDate = DateUtils.addDay(execDate, 1);
                    log.info("奇虎借条还款计划同步 execDate:{}", DateUtils.dateToString(execDate, DateStyle.YYYY_MM_DD));
                }
                //执行同步
                execute0(execDate);
                createTransLog(execDate);
            }
        } catch (Exception e) {
            log.warn("奇虎借条还款计划同步失败", e);
        }
    }

    @Override
    public Integer getCount(Date date) {
        return stageOrderMapper.countByExample(createStageOrderExample(date));
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StageOrderExample stageOrderExample = createStageOrderExample(date);
        List<StageOrder> stageOrders = stageOrderMapper.selectByExample(stageOrderExample);
        stageOrders.forEach(this::newPipelineTask);
    }

    @Override
    public Integer limit() {
        return 500;
    }

    private StageOrderExample createStageOrderExample(Date date) {
        StageOrderExample example = new StageOrderExample();
        example.createCriteria().andBizDateEqualTo(date).andHbStatusIn(SUCCESS_STATUS_LIST)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return example;
    }

    private void newPipelineTask(StageOrder stageOrder) {
        String bank = BankEnum.QHJT.name();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());

        LendForm lendForm = new LendForm();
        lendForm.setUid(stageOrder.getUid());
        lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
        lendForm.setTotalStage(stageOrder.getTotalStage());
        lendForm.setBank(bank);

        JSONObject dataJson = new JSONObject();
        dataJson.put("creditInfo", creditInfo);

        String bizSerial = UUID.randomUUID().toString();
        LendTransBo bo = LendTransBo.builder()
                .lendForm(lendForm)
                .lendProcess(LendProcessParam.builder().applyNo(stageOrder.getTransSerial()).loanNo(stageOrder.getLoanReceiptNo()).creditApplyNo(creditInfo.getRsv1()).build())
                .dataJson(dataJson)
                .build();
        bizFlowFactory.createBizFlow("fundcore_qihu360_sync_plan", bizSerial, Maps.newHashMap(), bo);
    }

    private void createTransLog(Date execDate) {
        String bizSerial = UUID.randomUUID().toString();
        TransLog settleLog = new TransLog();
        settleLog.setTransSerial(bizSerial);
        settleLog.setBizSerial(bizSerial);
        settleLog.setTransType(QHJT_TRANS_TYPE);
        settleLog.setSubTransType(QHJT_TRANS_TYPE);
        settleLog.setResult(TransResultStatus.SUCCESS.name());
        settleLog.setBank(BankEnum.QHJT.name());
        settleLog.setMerchDate(execDate);
        log.info("奇虎借条transLog:{}", JSONObject.toJSONString(settleLog));
        transLogMapper.insertSelective(settleLog);
    }
}
