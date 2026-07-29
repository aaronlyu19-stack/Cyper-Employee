package cn.caijiajia.hbloandeal.service.lendv4;

import cn.caijiajia.echo.common.resp.crm.spreadsheet.SpreadsheetLogsResp;
import cn.caijiajia.echo.feignclient.EchoFeignClient;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.bo.LightLendInfo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 电销在线借款
 *
 * @author gyk
 * @date 2022/10/21 10:30 AM
 */
@Slf4j
@Service
public class OnlineLendService {

    @Autowired
    private EchoFeignClient echoFeignClient;

    @Autowired
    private LendV2CacheService cacheService;


    /**
     * 电销自动试算
     *
     * @param scene 借款试算场景
     * @return 是否需要自动试算
     */
    public boolean onlineLendAutoTrial(LendSchemeSceneEnum scene) {
        return null != scene && LendSchemeSceneEnum.isCallBox(scene.name());
    }

    /**
     * 获取电销方案
     *
     * @param uid 用户编码
     * @param fromCache 是否从缓存获取
     * @return SpreadsheetLogsResp 电销方案
     */
    public SpreadsheetLogsResp queryOnlineLend(String uid, boolean fromCache) {
        SpreadsheetLogsResp resp = null;
        try {
            if (BooleanUtils.isTrue(fromCache)) {
                //先从缓存获取
                resp = cacheService.queryOnLineLendPlan(uid);
                if (null == resp) {
                    //实时调用
                    resp = echoFeignClient.getSpreadsheetRecord(uid, LendSchemeSceneEnum.CALLBOX.name(), null);
                    log.info("实时获取电销方案");
                }
            } else {
                resp = echoFeignClient.getSpreadsheetRecord(uid, LendSchemeSceneEnum.CALLBOX.name(), null);
            }
            log.info("电销方案:{}", JSON.toJSONString(resp));
        } catch (Exception e) {
            log.error("获取电销方案异常:{}", uid);
        }
        return resp;
    }

    /**
     * T0接口电销借款-轻重类型
     *
     * @param uid   用户编码
     * @param scene 借款场景
     * @return 是否需要自动试算
     */
    public String initOnlineLendForT0(String uid, LendSchemeSceneEnum scene) {
        try {
            //是否是电销借款
            if (BooleanUtils.isTrue(onlineLendAutoTrial(scene))) {
                //获取电销借款方案
                SpreadsheetLogsResp spreadsheetLogsResp = queryOnlineLend(uid, false);
                //借款第0步调用，每次发起借款就重新覆盖缓存
                cacheService.cacheOnLineLendPlan(uid, spreadsheetLogsResp);
                if (null != spreadsheetLogsResp && null != spreadsheetLogsResp.getLendAmount()) {
                    //认为是经过了轻资产试算
                    if (StringUtil.isNotEmpty(spreadsheetLogsResp.getAssetBank())) {
                        return AccountType.ACCOUNT_TYPE_LIGHT;
                    } else {
                        return AccountType.ACCOUNT_TYPE_HEAVY;
                    }
                }
            }
        } catch (Exception e) {
            log.info("处理T0接口电销借款-轻重类型异常:{}", uid);
        }
        return null;
    }


    /**
     * 处理电销试算
     *
     * @param req 借款入参
     * @return 是否需要自动试算
     */
    public void dealOnlineLendScheme(TrialSchemeV2Req req) {
        try {
            if (BooleanUtils.isNotTrue(onlineLendAutoTrial(req.getScene()))) {
                return;
            }
            //获取电销方案
            SpreadsheetLogsResp resp = queryOnlineLend(req.getUid(), true);
            if (null == resp || null == resp.getLendAmount()) {
                return;
            }
            //覆盖借款金额、借款期限、还款方式、轻资产资金包
            req.setStage(Integer.valueOf(resp.getLendStage()));
            req.setLendAmount(resp.getLendAmount());
            req.setRepaymentWayType(resp.getRepayType());
            if (StringUtil.isNotEmpty(req.getLightOfBankAndAssetId())) {
                if (StringUtil.isNotEmpty(resp.getAssetBank()) && StringUtil.isNotEmpty(resp.getAssetProductId())) {
                    req.setLightOfBankAndAssetId(resp.getAssetBank() + "#" + resp.getAssetProductId());
                }
            }
            log.info("电销试算覆盖借款方案:原方案,金额-{},期限-{},还款方式-{},覆盖后的金额-{},期限-{},还款方式-{},轻资产资方-{}",
                    req.getLendAmount(), req.getStage(), req.getRepaymentWayType(),
                    resp.getLendAmount(), resp.getLendStage(), resp.getRepayType(), resp.getAssetBank() + "#" + resp.getAssetProductId());
        } catch (Exception e) {
            log.error("处理电销试算异常:{}", req.getLoanLifeToken());
        }
    }

}
