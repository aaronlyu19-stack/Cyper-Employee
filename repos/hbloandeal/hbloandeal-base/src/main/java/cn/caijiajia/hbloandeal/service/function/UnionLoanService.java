package cn.caijiajia.hbloandeal.service.function;

import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.configs.UnionLoanBo;
import cn.caijiajia.hbloandeal.bo.loan.UnionLoanReq;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.hbloandeal.util.ThreadPoolUtil;
import cn.caijiajia.lendengine.common.req.PreLendApplyReq;
import cn.caijiajia.lendengine.common.resp.PreLendApplyResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @program: hbloandeal
 * @description: 联合贷相关服务类
 * @author: chenxinxin
 * @create: 2020-07-09 13:39
 **/
@Slf4j
@Service
public class UnionLoanService {

    public static final String UNION_LOAN = "UNION_LOAN";
    @Autowired
    private Configs configs;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private CardDelegator cardDelegator;

    private static ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(50, 102400);

    /**
     * 判断是否可用联合贷
     *
     * @return
     */
    public Boolean checkUnion(UnionLoanReq unionLoanReq) {
        String bank = unionLoanReq.getBank();
        Map<String, UnionLoanBo> unionLoanAssetMap = configs.getUnionLoanConfig();
        if (MapUtils.isEmpty(unionLoanAssetMap)) {
            return false;
        }
        if (StringUtils.isEmpty(bank)) {
            return false;
        }
        if (!unionLoanAssetMap.containsKey(bank)) {
            return false;
        }
        if (!AppVersionConfig.supported(AppVersionEnum.UNION_LOAN, configs)) {
            return false;
        }
        PreLendApplyResp preLendApplyResp = getOrFlashPreLendApplyResp(unionLoanReq);
        List<String> unionLoanAssetConfig = configs.getUnionLoanAssetConfig();
        if (CollectionUtils.isEmpty(unionLoanAssetConfig)) {
            return false;
        }
        if (preLendApplyResp != null && TransResultStatus.SUCCESS.name().equals(preLendApplyResp.getStatus())) {
            return unionLoanAssetConfig.contains(preLendApplyResp.getAssetId());
        }
        return false;
    }

    /**
     * 获取轻资产联合借款协议
     *
     * @return
     */
    public String getAssetProtocolUrl(UnionLoanReq unionLoanReq) {
        if (checkUnion(unionLoanReq)) {
            PreLendApplyResp preLendApplyResp = getOrFlashPreLendApplyResp(unionLoanReq);
            if (preLendApplyResp != null) {
                return preLendApplyResp.getUrl();
            }
        }
        return null;
    }

    /**
     * 获取轻资产联合借款assetId
     *
     * @return
     */
    public String getAssetId(UnionLoanReq unionLoanReq) {
        PreLendApplyResp preLendApplyResp = getOrFlashPreLendApplyResp(unionLoanReq);
        if (preLendApplyResp != null) {
            return preLendApplyResp.getAssetId();
        }
        return null;
    }

    /**
     * 联合贷 预请求接口
     * 获取资方协议 以及 是否支持联合贷
     * 支持缓存
     *
     * @return
     */
    public PreLendApplyResp getOrFlashPreLendApplyResp(UnionLoanReq unionLoanReq) {
        String key = UNION_LOAN + JSON.toJSONString(unionLoanReq);
        String value = cacheService.get(key);
        if (StringUtils.isNotBlank(value)) {
            return JSONObject.parseObject(value, PreLendApplyResp.class);
        } else {
            PreLendApplyResp preLendApplyResp = preLend(unionLoanReq);
            if (preLendApplyResp != null) {
                executorService.execute(() -> cacheService.set(key, JSON.toJSONString(preLendApplyResp), 1, TimeUnit.HOURS));
            }
            return preLendApplyResp;
        }
    }

    /**
     * 联合贷 预请求接口
     * 获取资方协议 以及 是否支持联合贷
     * 支持缓存
     *
     * @return
     */
    public PreLendApplyResp preLend(UnionLoanReq unionLoanReq) {
        PreLendApplyReq preLendApplyReq = PreLendApplyReq.builder()
                .amount(unionLoanReq.getAmount())
                .bank(unionLoanReq.getBank())
                .bizSerial(unionLoanReq.getLoanLifeToken())
                .stage(unionLoanReq.getStage())
                .uid(unionLoanReq.getUid())
                .build();
        // 轻资产预借款需求add LendType
        Map<String, Object> extMap = Maps.newHashMap();
        String lendType = queryLendTypeForLePreLend(unionLoanReq.getLendType(), unionLoanReq.getLoanLifeToken());
        if (StringUtil.isNotEmpty(lendType)) {
            extMap.put("lendType", lendType);
        }

        // 马消贷前协议需要lendCardNo
        String lendCardId = unionLoanReq.getLendCardId();
        if (StringUtils.isNotBlank(lendCardId)) {
            CardBo cardBo = cardDelegator.getCardsByCardId(lendCardId);
            if (Objects.nonNull(cardBo)) {
                extMap.put("lendCardNo", cardBo.getCardNo());
            }
        }

        // 扩展字段
        preLendApplyReq.setExtMap(extMap);
        try {
            return lendEngineFeignClient.preLend(preLendApplyReq);
        } catch (Exception e) {
            log.warn("联合贷 预请求接口失败,unionLoanReq:{}", JSON.toJSONString(unionLoanReq));
        }
        return PreLendApplyResp.builder().build();
    }

    private String queryLendTypeForLePreLend(String lendType, String loanLifeToken) {
        if (StringUtil.isNotEmpty(lendType)) {
            return lendType;
        }
        try {
            lendType = lendV2CacheService.getLendType(loanLifeToken);
        } catch (Exception e) {
            log.info("调用资金获取协议流程-从缓存获取lendType异常");
        }
        return lendType;
    }


}
