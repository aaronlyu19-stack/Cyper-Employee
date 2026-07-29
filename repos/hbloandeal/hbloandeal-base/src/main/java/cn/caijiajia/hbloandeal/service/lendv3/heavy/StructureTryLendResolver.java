package cn.caijiajia.hbloandeal.service.lendv3.heavy;


import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.service.lendv4.LendAutoSchemeService;
import cn.caijiajia.hbloandeal.service.lendv4.riskBlock.RiskBlockSupportService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV2;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * @author gyk
 * @describle: 构建客户端页面
 */
@Slf4j
@Service
public class StructureTryLendResolver implements LendResolver<TryLendV2Req, TryLendV2Resp> {

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendMatchManage lendMatchManage;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private RiskBlockSupportService riskBlockSupportService;

    @Autowired
    private LendAutoSchemeService lendAutoSchemeService;

    @Autowired
    private LendSchemeConfigs schemeConfigs;


    @Override
    public TryLendV2Resp resolveLendProcess(TryLendV2Req req) {
        long startTime = System.currentTimeMillis();
        String loanLifeToken = req.getLoanLifeToken();
        String uid = req.getUid();
        String bizType = req.getBizType();
        String assetBank = req.getAssetBank();
        String lendType = req.getLendType() != null ? req.getLendType().name() : LendTypeEnum.LOAN.name();
        String accountType = req.getAccountType();
        String productCd = req.getProductCd();
        Boolean lendV5Flag = req.getLendV5Flag();

        //缓存productCd
        if (StringUtil.isNotEmpty(productCd)){
            cacheService.cacheProductCd(loanLifeToken,productCd);
        }

        //缓存获取lendMatch结果
        LendRouteV2Resp lendRouteV2Resp = copyLendRouteV2(cacheService.queryLendMatchV2(loanLifeToken));

        // 构建客户端参数；
        TryLendV2Info tryLendV2Info = lendMatchManage.buildTryLendV2InfoForTryLend(lendV5Flag, loanLifeToken, uid, bizType, assetBank, lendType, accountType, lendRouteV2Resp,req);
        if (StringUtils.isEmpty(req.getProduct())) {
            req.setProduct(lendRouteV2Resp.getProduct());
            cacheService.cacheTryLendV2Req(loanLifeToken, req);
        }

        //借款3.0重资产流程，走到这里，下一步会试算，故此时根据loanLifeToken缓存相关前置落表数据
        LendPrepositionRecord record = lendPrepositionRecordService.queryRecord();
        lendPrepositionRecordService.cacheAllLendRecord(LendPrepositionRecordService.TRY_LEND_RECORD_ALL,loanLifeToken,record);
        lendPrepositionRecordService.lendVersionAllRecord(loanLifeToken);
        lendPrepositionRecordService.accountTypeApiAllRecord(req.getLoanLifeToken());
        lendPrepositionRecordService.accountTypeLinkAllRecord(req.getLoanLifeToken());

        //组装正常借款返回
        TryLendV2Resp resp = TryLendV2Resp.builder()
                .lendInfo(tryLendV2Info)
                .nextStep(TryLendV2NextStep.NEXT_STEP_LEND_LOGIC)
                .needAutoTrialScheme(lendAutoSchemeService.autoSchemeManage(req))
                .autoTrialSchemeAmount(lendAutoSchemeService.autoSchemeLendAmount(req,tryLendV2Info.getAvailableMaxLend()))
                .build();
        //如果是前置补件，且单补通讯录的话，需要添加通讯录相关信息
        resp = riskBlockSupportService.preContactLendInfo(uid,loanLifeToken,resp,req);
        //重资产返回轻重类型
        resp.setAccountType(req.getAccountType());
        // 竞品对齐计划
        boolean isConvenientLend = null != req.getScene() && LendSchemeSceneEnum.isConvenientLend(req.getScene().name());
        resp.getLendInfo().setLendCompetingGray(BooleanUtils.isFalse(isConvenientLend) && schemeConfigs.getLendAlignmentCompetingProductsGray() == 1);
        // 打印耗时埋点日志，后续删除
        log.debug("trylend构建结果逻辑,资产类型:{},耗时：{}", req.getAccountType(), System.currentTimeMillis() - startTime);
        return resp;
    }


    public List<RepayTypeBo> copyRepayTypeBo(List<cn.caijiajia.lendfacade.common.bo.RepayTypeBo> repayTypList){
        return Optional.ofNullable(repayTypList).map(repayTypeBos ->
             repayTypeBos.stream().map(repayTypeBo -> {
                RepayTypeBo bo = modelMapper.map(repayTypeBo, RepayTypeBo.class);
                if (CollectionUtils.isNotEmpty(repayTypeBo.getStageBoList())){
                    List<StageBoV2> boV2s = repayTypeBo.getStageBoList().stream().map(stageBo -> modelMapper.map(stageBo, StageBoV2.class)).collect(Collectors.toList());
                    bo.setStageBoV2List(boV2s);
                }
                return bo;
            }).collect(Collectors.toList())
        ).orElse(Lists.newArrayList());
    }

    public List<RepayTypeBo> copyLendV4RepayTypeBo(List<RepayTypeBoV3> repayTypeList){
        return Optional.ofNullable(repayTypeList).map(repayTypeBos ->
                repayTypeBos.stream().map(repayTypeBo -> {
                    RepayTypeBo bo = modelMapper.map(repayTypeBo, RepayTypeBo.class);
                    if (CollectionUtils.isNotEmpty(repayTypeBo.getStageBoV3List())){
                        List<StageBoV2> boV3s = repayTypeBo.getStageBoV3List().stream().map(stageBo -> modelMapper.map(stageBo, StageBoV2.class)).collect(Collectors.toList());
                        bo.setStageBoV2List(boV3s);
                    }
                    return bo;
                }).collect(Collectors.toList())
        ).orElse(Lists.newArrayList());
    }

    private LendRouteV2Resp copyLendRouteV2(LendMatchV2Resp lendMatchV2Resp){
        //还款方式
        List<RepayTypeBo> repayTypeBos = Lists.newArrayList();
        //分期列表
        List<StageBoV3> stageBoV3List = Lists.newArrayList();
        if(CollectionUtils.isNotEmpty(lendMatchV2Resp.getRepayTypeList())){
            repayTypeBos = copyLendV4RepayTypeBo(lendMatchV2Resp.getRepayTypeList());
            //从还款方式列表里获取默认的分期列表
            RepayTypeBoV3 repayTypeBoV3 = lendMatchV2Resp.getRepayTypeList().stream().filter(x -> BooleanUtils.isTrue(x.isDefaultRepay())).findFirst().orElse(null);
            if (null != repayTypeBoV3){
                stageBoV3List = repayTypeBoV3.getStageBoV3List();
            }
        }
        //分期列表
        List<cn.caijiajia.lendengine.common.bo.StageBoV2> stageBos = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(stageBoV3List)){
            stageBoV3List.forEach(x->{
                cn.caijiajia.lendengine.common.bo.StageBoV2 stageBo = modelMapper.map(x,cn.caijiajia.lendengine.common.bo.StageBoV2.class);
                stageBos.add(stageBo);
            });
        }
        return LendRouteV2Resp.builder()
                .assetBank(null)
                .assetProductId(null)
                .lendAccountType(null)
                .maxLend(lendMatchV2Resp.getMaxLend())
                .minLend(lendMatchV2Resp.getMinLend())
                .repayTypList(repayTypeBos)
                .loanQuestions(null)
                .stageList(stageBos)
                .product(null)
                .availableMaxLend(lendMatchV2Resp.getAvailableMaxLend())
                .build();
    }
}
