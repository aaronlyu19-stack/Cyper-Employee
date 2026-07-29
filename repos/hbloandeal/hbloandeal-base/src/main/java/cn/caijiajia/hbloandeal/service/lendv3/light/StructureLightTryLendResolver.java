package cn.caijiajia.hbloandeal.service.lendv3.light;


import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.bo.BankInfoBo;
import cn.caijiajia.hbloandeal.service.lendv3.bo.LendMatchBo;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.service.lendv4.LendAutoSchemeService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.LightLendInfo;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


/**
 * @author gyk
 * @describle: 构建轻资产客户端页面
 */
@Slf4j
@Service
public class StructureLightTryLendResolver implements LendResolver<TryLendV2Req, TryLendV2Resp> {

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendMatchManage lendMatchManage;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private LendAutoSchemeService lendAutoSchemeService;

    @Autowired
    private LendSchemeConfigs schemeConfigs;

    @Override
    public TryLendV2Resp resolveLendProcess(TryLendV2Req req) {
        LendMatchBo lendMatchBo = new LendMatchBo();
        //缓存productCd
        if (StringUtil.isNotEmpty(req.getProductCd())){
            cacheService.cacheProductCd(req.getLoanLifeToken(),req.getProductCd());
        }
        //借款4.0
        LendMatchV2Resp lendMatchV2Resp = cacheService.queryLendMatchV2(req.getLoanLifeToken());
        if (lendMatchV2Resp.getLightLendInfo() != null) {
            LightLendInfo lightLendInfo = lendMatchV2Resp.getLightLendInfo();
            List<cn.caijiajia.lendengine.common.bo.BankInfoBo> banksInfo = lightLendInfo.getBanksInfo() != null ? lightLendInfo.getBanksInfo() : new ArrayList<>();
            List<BankInfoBo> bankInfoBos = JSON.parseArray(JSON.toJSONString(banksInfo), BankInfoBo.class);
            lendMatchBo.setBanksInfo(bankInfoBos);
            lendMatchBo.setAssetBank(lightLendInfo.getAssetBank());
            lendMatchBo.setAssetProductId(lightLendInfo.getAssetProductId());
            lendMatchBo.setAppLayout(lightLendInfo.getAppLayout());
            lendMatchBo.setResultNo(lightLendInfo.getResultNo());
            lendMatchBo.setLoanAllow(lightLendInfo.getLoanAllow());
            lendMatchBo.setLoanMsg(lightLendInfo.getLoanMsg());
        }
        lendMatchBo.setMinLend(lendMatchV2Resp.getMinLend());
        lendMatchBo.setMaxLend(lendMatchV2Resp.getMaxLend());
        lendMatchBo.setLendType(lendMatchV2Resp.getLendType());
        return newProcess(req, lendMatchBo);
    }

    private TryLendV2Resp newProcess(TryLendV2Req req, LendMatchBo lendMatchBo) {
        //轻资产重构需求 REQ-9211
        TryLendV2Info tryLendV2Info = lendMatchManage.buildLightTryLendV2InfoForTryLend(lendMatchBo, req);
        //借款3.0轻资产流程，走到这里，下一步会试算，故此时根据loanLifeToken缓存相关前置落表数据
        LendPrepositionRecord record = lendPrepositionRecordService.queryRecord();
        lendPrepositionRecordService.cacheAllLendRecord(LendPrepositionRecordService.TRY_LEND_RECORD_ALL, req.getLoanLifeToken(), record);
        lendPrepositionRecordService.lendVersionAllRecord(req.getLoanLifeToken());
        lendPrepositionRecordService.accountTypeApiAllRecord(req.getLoanLifeToken());
        lendPrepositionRecordService.accountTypeLinkAllRecord(req.getLoanLifeToken());
        // 竞品对齐计划
        boolean isConvenientLend = null != req.getScene() && LendSchemeSceneEnum.isConvenientLend(req.getScene().name());
        tryLendV2Info.setLendCompetingGray(BooleanUtils.isFalse(isConvenientLend) && schemeConfigs.getLendAlignmentCompetingProductsGray() == 1);
        // 返回结果；
        TryLendV2Resp resp = TryLendV2Resp.builder()
                .lendInfo(tryLendV2Info)
                .nextStep(TryLendV2NextStep.NEXT_STEP_LEND_LOGIC)
                .loanQuestions(null)
                .needAutoTrialScheme(lendAutoSchemeService.autoSchemeManage(req))
                .autoTrialSchemeAmount(lendAutoSchemeService.autoSchemeLendAmount(req, null))
                .build();
        // 返回轻重类型
        resp.setAccountType(req.getAccountType());
        return resp;
    }
}
