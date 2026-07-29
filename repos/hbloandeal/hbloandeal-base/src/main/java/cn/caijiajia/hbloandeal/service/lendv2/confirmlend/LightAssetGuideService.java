package cn.caijiajia.hbloandeal.service.lendv2.confirmlend;

import cn.caijiajia.applycenter.common.bo.LightCreditChannelBo;
import cn.caijiajia.applycenter.common.constant.AcApplyTypeEnum;
import cn.caijiajia.applycenter.common.req.QueryLightCreditListReq;
import cn.caijiajia.applycenter.common.resp.QueryLightCreditListResp;
import cn.caijiajia.applycenter.common.resp.api.AcCreditLightChannelInfoResp;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.ApplyCenterFeignClient;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.common.LoanRiskResultsEnum;
import cn.caijiajia.hbloandeal.lend.v2.common.RiskResultNextStepEnum;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.LightAssetGuideResp;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.LoanRiskResultsReq;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.LoanRiskResultsResp;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.req.GetLendResultReq;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author shijiahui
 */
@Slf4j
@Service
public class LightAssetGuideService {

    @Autowired
    private Configs configs;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private ApplyCenterFeignClient applyCenterFeignClient;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    private static final String LIGHT_CHANNEL_LIST = ":LIGHT_CHANNEL_LIST";
    private static final String LIGHT_SUPPLEMENT_LIST = "LIGHT_SUPPLEMENT_LIST";
    private static final String PSBCXJ = "PSBCXJ";
    private static final String DEFAULT = "DEFAULT";


    /**
     * 获取贷中审核结果
     * 返回引流地址
     *
     * @param loanRiskResultsReq
     * @return
     */
    public LoanRiskResultsResp getLoanRiskResultsResp(LoanRiskResultsReq loanRiskResultsReq) {
        String uid = loanRiskResultsReq.getUid();
        String loanLifeToken = loanRiskResultsReq.getLoanLifeToken();

        LoanRiskResultsResp loanRiskResultsResp = LoanRiskResultsResp.builder().build();

        try {
            // 获取贷中审核结果
            GetLendResultReq lendResultReq = GetLendResultReq.builder()
                    .bizSerial(loanRiskResultsReq.getLoanLifeToken())
                    .orderNo(loanRiskResultsReq.getOrderNo())
                    .build();
            GetLendResultResp lendResult = lendEngineFeignClient.getLendResult(lendResultReq);

            //审核结果为空，判定为无审核结果
            if (lendResult == null){
                loanRiskResultsResp.setRiskResult(false);
                return loanRiskResultsResp;
            }

            //轻资产交易，直接返回到原流程
            if (assetBankConfigService.isLightAssetBank(lendResult.getAssetBank())){
                loanRiskResultsResp.setRiskResult(true);
                loanRiskResultsResp.setNextStep(RiskResultNextStepEnum.TO_NATIVE);
                log.debug("轻资产交易提交,资方：{},LoanLifeToken：{}",lendResult.getAssetBank(),loanRiskResultsReq.getLoanLifeToken());
                return loanRiskResultsResp;
            }

            //是否引导用户再次借款
            if (lendResult.isRiskGuideLoanFlag()){
                loanRiskResultsResp.setRiskResult(true);
                loanRiskResultsResp.setNextStep(RiskResultNextStepEnum.TO_NATIVE);
                return loanRiskResultsResp;
            }

            // 组装返回结果
            if (LoanRiskResultsEnum.auditing.name().equals(lendResult.getRealLendStatus())) {
                loanRiskResultsResp.setRiskResult(false);
            }
            else if (LoanRiskResultsEnum.audited.name().equals(lendResult.getRealLendStatus())) {
                loanRiskResultsResp.setRiskResult(true);
                loanRiskResultsResp.setNextStep(RiskResultNextStepEnum.TO_NATIVE);
            } else if (LoanRiskResultsEnum.rejected.name().equals(lendResult.getRealLendStatus())) {
                // 倒计时过程中，贷中风控返回拒绝，且有送审资方则跳转至轻资产引导页
                loanRiskResultsResp.setRiskResult(true);
                // 在此之前查询轻资产渠道缓存下来，在跳转到H5界面时使用
                List<String> channelList = getLightCreditApplyInfo(uid,loanLifeToken);
                if (CollectionUtils.isNotEmpty(channelList)) {
                    loanRiskResultsResp.setRejectedUrl(configs.getLoanRiskResulRefusedUrl());
                    loanRiskResultsResp.setNextStep(RiskResultNextStepEnum.TO_H5);
                }else {
                    loanRiskResultsResp.setNextStep(RiskResultNextStepEnum.TO_NATIVE);
                }
            }
        } catch (Exception e) {
            log.warn("获取贷中审核结果失败",loanRiskResultsReq.getLoanLifeToken(),e);
            loanRiskResultsResp.setRiskResult(true);
            loanRiskResultsResp.setNextStep(RiskResultNextStepEnum.TO_NATIVE);
        }
        return loanRiskResultsResp;
    }

    /**
     * 清除缓存；
     */
    public void clearAllCache(String... uid) {
        cacheService.delete(uid);
    }

    /**
     * 查询轻资产授信信息
     *
     * @param uid
     * @return
     */
    private List<String> getLightCreditApplyInfo(String uid,String loanLifeToken) {
        if (loanLifeToken != null){
            // 客户端发出请求时，每次清掉缓存，从新查询用户的轻资产授权情况；
            clearAllCache(uid + LIGHT_CHANNEL_LIST);
        }else {
            // 缓存获取
            String lightChannelList = cacheService.get(uid + LIGHT_CHANNEL_LIST);
            if (StringUtils.isNotEmpty(lightChannelList)) {
                return Arrays.asList(lightChannelList.split(","));
            }
        }

        // 获取查询用户的轻资产授权情况
        List<AcCreditLightChannelInfoResp> creditLightChannelInfoRespList = applyCenterFeignClient.queryLightChannelAuthorizeList(uid);
        if (CollectionUtils.isNotEmpty(creditLightChannelInfoRespList)) {

            // 查询用户当前可申请的轻资产列表（包含补件情况）
            QueryLightCreditListReq req = QueryLightCreditListReq.builder()
                    .uid(uid)
                    .applyType(AcApplyTypeEnum.RAISE_LIMIT.name())
                    .refresh(true)
                    .build();
            QueryLightCreditListResp queryLightCreditListResp = applyCenterFeignClient.queryLightCreditApplyInfo(req);
            if (queryLightCreditListResp == null) {
                return null;
            }

            //获取送审渠道列表
            List<String> channelList = getLightChannelList(queryLightCreditListResp);
            log.debug("获取送审渠道列表:{}，用户uid：{}", JSONObject.toJSONString(channelList),uid);
            String channelListString = Joiner.on(",").join(channelList);

            //获取补充资料
            List<String> lightSupplements = getSupplementList(queryLightCreditListResp);
            log.debug("获取补充资料:{},用户uid：{}", JSONObject.toJSONString(lightSupplements),uid);
            String lightSupplementString = Joiner.on(",").join(lightSupplements);


            if (CollectionUtils.isNotEmpty(channelList)) {
                cacheService.set(uid + LIGHT_CHANNEL_LIST, channelListString, configs.getLightGuideRedisTimeout(), TimeUnit.MINUTES);
                cacheService.set(uid + LIGHT_SUPPLEMENT_LIST, lightSupplementString, configs.getLightGuideRedisTimeout(), TimeUnit.MINUTES);
                return channelList;
            }
        }
        return null;
    }


    /**
     * 获取送审渠道列表
     *
     * @param queryLightCreditListResp
     * @return
     */
    private List<String> getLightChannelList(QueryLightCreditListResp queryLightCreditListResp) {
        List<String> channelList = Lists.newArrayList();
        List<LightCreditChannelBo> lightCreditChannelList = queryLightCreditListResp.getLightCreditChannelList();
        if (CollectionUtils.isNotEmpty(lightCreditChannelList)) {
            lightCreditChannelList.stream()
                    .sorted(Comparator.comparing(LightCreditChannelBo::getAuditPriority))
                    .collect(Collectors.toList())
                    .stream()
                    .limit(configs.getLightApplyChannleNum())
                    .collect(Collectors.toList())
                    .forEach(lightCreditChannelBo -> channelList.add(lightCreditChannelBo.getChannel()));

        }
        return channelList;
    }

    /**
     * 获取补充资料
     *
     * @param queryLightCreditListResp
     * @return
     */
    private List<String> getSupplementList(QueryLightCreditListResp queryLightCreditListResp) {
        List<String> supplementList = Lists.newArrayList();
        List<LightCreditChannelBo> lightCreditChannelList = queryLightCreditListResp.getLightCreditChannelList();
        if (CollectionUtils.isNotEmpty(lightCreditChannelList)) {
            if (CollectionUtils.isNotEmpty(queryLightCreditListResp.getSupplementBaseList())) {
                supplementList.addAll(queryLightCreditListResp.getSupplementBaseList());
            }
            lightCreditChannelList.stream()
                    .sorted(Comparator.comparing(LightCreditChannelBo::getAuditPriority))
                    .collect(Collectors.toList()).stream()
                    .limit(configs.getLightApplyChannleNum())
                    .collect(Collectors.toList())
                    .forEach(lightCreditChannelBo -> {
                        if (lightCreditChannelBo.getNeedSupplement() && CollectionUtils.isNotEmpty(lightCreditChannelBo.getSupplementList())) {
                            supplementList.addAll(lightCreditChannelBo.getSupplementList());
                        }
                    });
        }
        return supplementList.stream().distinct().collect(Collectors.toList());
    }

    /**
     * 获取H5轻资产引流页信息
     *
     * @param uid
     * @return
     */
    public LightAssetGuideResp getLightAssetGuideResp(String uid) {
        // 授信渠道
        String loanLifeToken = null;
        List<String> lightChannelList = getLightCreditApplyInfo(uid,loanLifeToken);
        if (CollectionUtils.isEmpty(lightChannelList)) {
            throw new CjjClientException(ErrorResponseConstants.H5_GET_LIGHT_CHANNEL_LIST_ERROR,ErrorResponseConstants.H5_GET_LIGHT_CHANNEL_LIST_ERROR_MSG);
        }

        // 获取资信信息配置
        Map<String, LightAssetGuideResp> lightAssetGuideConfig = configs.getLightAssetGuideConfig();
        LightAssetGuideResp lightAssetGuideResp = lightAssetGuideConfig.get(DEFAULT);

        // 设置跳转地址
        setButtonUrl(uid, lightAssetGuideResp);

        return lightAssetGuideResp;
    }

    /**
     * 按钮链接获取
     *
     * @param uid
     * @param lightAssetGuideResp
     */
    private void setButtonUrl(String uid, LightAssetGuideResp lightAssetGuideResp) {
        String lightSupplementList = cacheService.get(uid + LIGHT_SUPPLEMENT_LIST);
        if (StringUtil.isNotEmpty(lightSupplementList)) {
            lightAssetGuideResp.setButtonUrl(lightAssetGuideResp.getSupplementButtonUrl());
            //通知H5,buttonUrl是否是调用接口，false是跳转
            lightAssetGuideResp.setCallInterface(false);
        } else {
            lightAssetGuideResp.setButtonUrl(lightAssetGuideResp.getNotSupplementButtonUrl());
            //通知H5,buttonUrl是否是调用接口，true是调接口
            lightAssetGuideResp.setCallInterface(true);
        }
    }
}
