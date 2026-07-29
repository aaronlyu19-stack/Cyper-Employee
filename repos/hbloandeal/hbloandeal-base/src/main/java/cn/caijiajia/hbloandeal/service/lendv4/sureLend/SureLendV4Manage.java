package cn.caijiajia.hbloandeal.service.lendv4.sureLend;

import cn.caijiajia.hbloandeal.common.bo.CostDetailConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.EquityInfo;
import cn.caijiajia.hbloandeal.lend.v3.VipInfo;
import cn.caijiajia.hbloandeal.service.EquityCommonService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.confirmlend.ConfirmLendV2Service;
import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendfacade.common.req.LendConfirmRequest;
import cn.caijiajia.lendfacade.common.resp.LendConfirmResponse;
import cn.caijiajia.vipship.common.constant.VipProductClassEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 借款4.0 确认管理
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class SureLendV4Manage {

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private ConfirmLendV2Service confirmLendV2Service;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private Configs configs;


    /**
     * 调用借款确认流程管理
     *
     * @param req 借款确认入参
     * @return LendConfirmResponse
     */
    public LendConfirmResponse lendConfirmManage(ConfirmLendV2Req req) {
        LendConfirmRequest lendConfirmRequest = confirmLendV2Service.buildConfirmRequest(req);
        LendConfirmReq lendConfirmReq = JSON.parseObject(JSON.toJSONString(lendConfirmRequest), LendConfirmReq.class);

        // 填充权益信息
        fillVipInfo(req, lendConfirmReq);

        // REQ-34839 息费明细改造：传递露出的大列表
        fillRoutableFundList(req, lendConfirmReq);

        LendConfirmResp confirmResp = lendEngineFeignClient.confirmLend(lendConfirmReq);
        return JSON.parseObject(JSON.toJSONString(confirmResp), LendConfirmResponse.class);
    }

    private void fillVipInfo(ConfirmLendV2Req req, LendConfirmReq lendConfirmReq) {

        VipInfo vipInfo = req.getVipInfo();
        EquityInfo equityInfo = req.getEquityInfo();
        // 1. vipInfo 传参
        // 会员下沉到lendengine灰度判断
        if (Objects.nonNull(vipInfo) && !EquityCommonService.isEquityProduct(vipInfo.getVipProductClass())) {
            // 会员传参了并且不为权益产品时，判断灰度，灰度内构建会员创建参数
            if (switchConfigService.vipOpenUndertakesByLE()) {
                lendConfirmReq.setHasUsedEquity(vipInfo.getHasSelected());
                lendConfirmReq.setEquityToken(vipInfo.getToken());
                lendConfirmReq.setEquityProductCd(vipInfo.getVipProduct());
                lendConfirmReq.setSceneType(vipInfo.getSceneType());
                lendConfirmReq.setExposeEquityProductClass(vipInfo.getVipProductClass());
                lendConfirmReq.setCanUseEquity(vipInfo.getHasShowed());
            }
            return;
        }
        if (Objects.nonNull(vipInfo)) {
            lendConfirmReq.setHasUsedEquity(vipInfo.getHasSelected());
            lendConfirmReq.setEquityToken(vipInfo.getToken());
            lendConfirmReq.setEquityProductCd(vipInfo.getVipProduct());
            lendConfirmReq.setSceneType(vipInfo.getSceneType());
            lendConfirmReq.setExposeEquityProductClass(vipInfo.getVipProductClass());
            lendConfirmReq.setCanUseEquity(vipInfo.getHasShowed());
            return;
        }
        // 2. equityInfo 传参
        if (Objects.nonNull(equityInfo)) {
            // vipInfo 为空时，判断 equityInfo
            lendConfirmReq.setEquityProductCd(equityInfo.getEquityProductCd());
            lendConfirmReq.setHasUsedEquity(equityInfo.getHasSelectedEquity());
            lendConfirmReq.setEquityToken(equityInfo.getEquityToken());
            lendConfirmReq.setSceneType(equityInfo.getEquitySelectStep());
            lendConfirmReq.setExposeEquityProductClass(VipProductClassEnum.FEE_PACKAGE.name());
        }
        // 3. 两个都没有
        // 缓存获取是否能使用权益
        boolean canUseEquity = cacheService.queryCanUseEquity(req.getLoanLifeToken());
        if (canUseEquity) {
            boolean supportEquity = cacheService.querySupportEquity(req.getLoanLifeToken());
            lendConfirmReq.setCanUseEquity(true);
            lendConfirmReq.setSupportEquity(supportEquity);
            lendConfirmReq.setExposeEquityProductClass(VipProductClassEnum.FEE_PACKAGE.name());
        }
    }

    /**
     * REQ-34839 息费明细改造：将路由资方大列表传递给 lendengine
     * <p>
     * 灰度内从缓存读取试算阶段存入的路由资方列表，转为 JSON 字符串列表后设置到 lendengine 确认请求中。
     *
     * @param req             借款确认入参
     * @param lendConfirmReq  lendengine 确认请求
     */
    private void fillRoutableFundList(ConfirmLendV2Req req, LendConfirmReq lendConfirmReq) {
        CostDetailConfig costDetailConfig = configs.getCostDetailConfig();
        if (costDetailConfig == null || !costDetailConfig.isGrayEnabled()) {
            return;
        }
        List<RoutableFundBo> routableFundList = cacheService.getCostDetailRouteAssetList(req.getLoanLifeToken());
        if (CollectionUtils.isNotEmpty(routableFundList)) {
            lendConfirmReq.setRoutableFundList(
                    routableFundList.stream()
                            .map(RoutableFundBo::getAssetId)
                            .collect(Collectors.toList()));
        }
    }

    /**
     * 借款提交参数填充权益信息
     *
     * @param lendConfirmReq 借款提交参数
     */
    private void fillEquityInfo(ConfirmLendV2Req req, LendConfirmReq lendConfirmReq) {

        // 缓存获取是否能使用权益
        boolean canUseEquity = cacheService.queryCanUseEquity(req.getLoanLifeToken());
        boolean supportEquity = cacheService.querySupportEquity(req.getLoanLifeToken());
        lendConfirmReq.setCanUseEquity(canUseEquity);
        lendConfirmReq.setSupportEquity(supportEquity);
        EquityInfo equityInfo = req.getEquityInfo();
        if(Objects.isNull(equityInfo)){
            return;
        }
        lendConfirmReq.setEquityProductCd(equityInfo.getEquityProductCd());
        lendConfirmReq.setHasUsedEquity(equityInfo.getHasSelectedEquity());
        lendConfirmReq.setEquityToken(equityInfo.getEquityToken());
        lendConfirmReq.setSceneType(equityInfo.getEquitySelectStep());
    }
}
