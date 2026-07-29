package cn.caijiajia.hbloandeal.service.lendv2.trylend;

import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.configs.LendMaintainenceConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * MaintainenceLendResolver - maintainence
 *
 * @author: huang_jiangling
 * @date: 2019/11/13
 * @describle:系统在维护中逻辑处理 ====================================删除====================================
 **/
@Service
public class MaintainenceLendResolver implements LendResolver<TryLendV2Req, TryLendV2Resp> {

    @Autowired
    private Configs configs;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Override
    public TryLendV2Resp resolveLendProcess(TryLendV2Req tryLendV2Req) {
        // 前置判断模块记录
        LendPrepositionRecord record = recordService.initRecord(tryLendV2Req);

        LendMaintainenceConfig maintainenceConfig = configs.getLendMaintainenceConfig();
        boolean underMaintainence = maintainenceConfig != null && maintainenceConfig.isUnderMaintainence();
        if (!underMaintainence) {
            //放入缓存中，供借款第一步后续流程使用
            recordService.storageRecord(record);
            return null;
        }

        record.setReasonDesc("系统维护");
        recordService.sendMetricsLogger(record);
        TryLendResp.AlertInfo tipInfo = maintainenceConfig.getTipInfo();
        AlertInfo alertInfo = AlertInfo.builder().title(tipInfo.getTitle()).message(tipInfo.getMessage()).trackName(tipInfo.getTrackName()).build();
        return TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP)
                .alertInfo(alertInfo)
                .build();
    }
}
