package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.bo.h5.H5LendCacheInfo;
import cn.caijiajia.hbloandeal.bo.h5.H5LendTrialPageInfoBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.req.h5.H5TryLendReq;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.h5.H5PbcAgreementResp;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.lendfacade.common.req.LendConfirmRequest;
import cn.caijiajia.lendfacade.common.resp.LendConfirmResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.paymentengine.common.vo.CardInfoVo;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * h5 借款流程缓存相关服务类
 *
 * @author hh～～
 * @date 2022/2/22 下午3:22
 */
@Service
@Slf4j
public class H5LendCacheService {

    @Autowired
    private CacheService cacheService;

    @Autowired
    private Configs configs;

    private static final String H5_API_TRY_LEND_MATCH = "lendMatchV2Resp";

    public static final String H5_API_TRY_LEND_REQ = "h5TryLendReq";

    public static final String H5_API_CARD_LIST = "cardInfoList";

    public static final String H5_API_LEND_ROUTE_RESP = "lendRouteV3Resp";

    public static final String H5_API_LEND_TRIAL_PAGE_INFO_BO = "h5LendTrialPageInfoBo";

    public static final String H5_API_LEND_SCHEME_TRAIL_RESP = "lendSchemeTrailResp";

    public static final String H5_API_PRE_LEND_EXECUTION_ITEM_CODES = "executionItemCodes";

    public static final String H5_API_PRE_LEND_LEND_SUBMIT_EXECUTION_ITEM_CODES = "lendSubmitExecutionItemCodes";

    public static final String H5_API_PRE_LEND_LEND_SUBMIT_RESULT = "lendRouteV3Resp";

    public static final String H5_API_SURE_LEND_CONFIRM_REQ = "lendConfirmRequest";

    public static final String H5_API_SURE_LEND_CONFIRM_RESP = "lendConfirmResponse";

    public static final String H5_API_PRE_LEND_PEOPLE_CREDIT = "h5PbcAgreementResp";


    public H5TryLendReq getH5TryLendReq(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getH5TryLendReq();
    }

    private H5LendCacheInfo obtainCacheData(String loanLifeToken) {
        H5LendCacheInfo lendCacheInfo = JSON.parseObject(cacheService.get(needLoanLifeToken(loanLifeToken)), H5LendCacheInfo.class);
        if (Objects.isNull(lendCacheInfo)) {
            throw new CjjClientException(ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_CODE, ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_MSG);
        }
        return lendCacheInfo;
    }

    private String needLoanLifeToken(String loanLifeToken) {
        Preconditions.checkArgument(StringUtils.isNotBlank(loanLifeToken), "操作缓存，loanLifeToken不能为空");
        return loanLifeToken;
    }

    /**
     * 缓存trylend req
     *
     * @param loanLifeToken
     * @param req
     */
    public void cacheH5TryLendReq(String loanLifeToken, H5TryLendReq req) {
        updateCache(loanLifeToken, H5_API_TRY_LEND_REQ, req);
    }

    /**
     * 缓存获取到的卡列表信息
     *
     * @param loanLifeToken
     * @param cardInfoList
     */
    public void cacheCardList(String loanLifeToken, List<CardInfoVo> cardInfoList) {
        updateCache(loanLifeToken, H5_API_CARD_LIST, cardInfoList);
    }

    /**
     * 缓存借款撮合
     *
     * @param loanLifeToken
     * @param lendMatchV2Resp
     */
    public void cacheH5LendMatchResp(String loanLifeToken, LendMatchV2Resp lendMatchV2Resp) {
        updateCache(loanLifeToken, H5_API_TRY_LEND_MATCH, lendMatchV2Resp);
    }

    /**
     * 缓存借款路由结果信息
     *
     * @param loanLifeToken
     * @param lendRouteV3Resp
     */
    public void cacheLendRouteResp(String loanLifeToken, LendRouteV3Resp lendRouteV3Resp) {
        updateCache(loanLifeToken, H5_API_LEND_ROUTE_RESP, lendRouteV3Resp);
    }


    /**
     * 缓存借款试算流程组装数据
     *
     * @param loanLifeToken
     * @param h5LendTrialPageInfoBo
     */
    public void cacheH5LendTrialPageInfoBo(String loanLifeToken, H5LendTrialPageInfoBo h5LendTrialPageInfoBo) {
        updateCache(loanLifeToken, H5_API_LEND_TRIAL_PAGE_INFO_BO, h5LendTrialPageInfoBo);
    }

    /**
     * 缓存借款试算结果信息
     *
     * @param loanLifeToken
     * @param lendSchemeTrailResp
     */
    public void cacheLendSchemeTrailResp(String loanLifeToken, LendSchemeTrailResp lendSchemeTrailResp) {
        updateCache(loanLifeToken, H5_API_LEND_SCHEME_TRAIL_RESP, lendSchemeTrailResp);
    }

    /**
     * prelend 产品补件项code lendmatch
     *
     * @param loanLifeToken
     * @param executionItemCodes
     */
    public void cacheExecutionItemCodes(String loanLifeToken, List<String> executionItemCodes) {
        updateCache(loanLifeToken, H5_API_PRE_LEND_EXECUTION_ITEM_CODES, executionItemCodes);
    }

    /**
     * 缓存lendsubmit获取到的补件项
     *
     * @param loanLifeToken
     * @param lendSubmitExecutionItemCodes
     */
    public void cacheLendSubmitExecutionItemCodes(String loanLifeToken, List<String> lendSubmitExecutionItemCodes) {
        updateCache(loanLifeToken, H5_API_PRE_LEND_LEND_SUBMIT_EXECUTION_ITEM_CODES, lendSubmitExecutionItemCodes);

    }


    /**
     * 缓存lendsubmit结果
     *
     * @param loanLifeToken
     * @param lendRouteV3Resp
     */
    public void cacheH5LendSubmitResponse(String loanLifeToken, LendRouteV3Resp lendRouteV3Resp) {
        updateCache(loanLifeToken, H5_API_PRE_LEND_LEND_SUBMIT_RESULT, lendRouteV3Resp);
    }

    /**
     * 缓存lendconfirm返回结果
     *
     * @param loanLifeToken
     * @param lendConfirmResponse
     */
    public void cacheH5LendConfirmResp(String loanLifeToken, LendConfirmResponse lendConfirmResponse) {
        updateCache(loanLifeToken, H5_API_SURE_LEND_CONFIRM_RESP, lendConfirmResponse);
    }

    /**
     * 缓存lendconfiem请求参数
     *
     * @param loanLifeToken
     * @param lendConfirmRequest
     */
    public void cacheH5LendConfirmReq(String loanLifeToken, LendConfirmRequest lendConfirmRequest) {
        updateCache(loanLifeToken, H5_API_SURE_LEND_CONFIRM_REQ, lendConfirmRequest);
    }

    /**
     * surelend confirmlend调用时参数
     *
     * @param loanLifeToken
     * @return
     */
    public LendConfirmRequest getLendConfirmRequest(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getLendConfirmRequest();
    }

    /**
     * 缓存协议信息
     *
     * @param loanLifeToken
     * @param h5PbcAgreementResp
     */
    public void cachePbcAgreement(String loanLifeToken, H5PbcAgreementResp h5PbcAgreementResp) {
        updateCache(loanLifeToken, H5_API_PRE_LEND_PEOPLE_CREDIT, h5PbcAgreementResp);
    }

    /**
     * 获取协议信息
     *
     * @param loanLifeToken
     */
    public H5PbcAgreementResp queryH5PbcAgreementResp(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getH5PbcAgreementResp();
    }

    /**
     * 获取试算页面上信息
     *
     * @param loanLifeToken
     * @return
     */
    public H5LendTrialPageInfoBo h5LendTrialPageInfoBo(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getH5LendTrialPageInfoBo();
    }

    /**
     * 获取缓存中借款路由结果
     *
     * @param loanLifeToken
     * @return
     */
    public LendRouteV3Resp getLendRouteV3Resp(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getLendRouteV3Resp();
    }

    /**
     * 获取已缓存的补件code
     *
     * @param loanLifeToken
     * @return
     */
    public List<String> queryCacheExecutionItemCodes(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getExecutionItemCodes();
    }


    /**
     * 获取借款撮合的结果
     *
     * @param loanLifeToken
     * @return
     */
    public LendMatchV2Resp queryLendMatch(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getLendMatchV2Resp();
    }

    /**
     * 获取借款试算结果信息
     *
     * @param loanLifeToken
     * @return
     */
    public LendSchemeTrailResp queryLendSchemeTrailResp(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getLendSchemeTrailResp();

    }

    /**
     * 获取是否进行过产品补件的缓存结果
     *
     * @param loanLifeToken
     * @return
     */
    public Boolean queryHadDealBusinessItem(String loanLifeToken) {
        H5LendCacheInfo h5LendCacheInfo = obtainCacheData(loanLifeToken);
        return Objects.nonNull(h5LendCacheInfo.getHadDealBusinessItem()) ? h5LendCacheInfo.getHadDealBusinessItem() : false;
    }

    /**
     * 获取是否进行过协议补件
     *
     * @param loanLifeToken
     * @return
     */
    public Boolean queryHadPeopleCredit(String loanLifeToken) {
        return obtainCacheData(loanLifeToken).getHadDealBusinessItem();
    }


    /**
     * 更新缓存中 指定属性名 的值为 指定值；
     *
     * @param loanLifeToken loanLifeToken；
     * @param propName      需要更新的属性名；
     * @param value         需要替换的新值；
     */
    public void updateCache(String loanLifeToken, String propName, Object value) {

        // 从缓存中获取数据；
        Preconditions.checkArgument(StringUtils.isNotBlank(propName), "更新缓存数据，属性名不能为空；");
        H5LendCacheInfo h5LendCacheInfo = JSON.parseObject(cacheService.get(needLoanLifeToken(loanLifeToken)), H5LendCacheInfo.class);
        h5LendCacheInfo = Optional.ofNullable(h5LendCacheInfo).orElse(new H5LendCacheInfo());

        // 给指定属性设置值；
        try {
            PropertyDescriptor propertyDescriptor = new PropertyDescriptor(propName, H5LendCacheInfo.class);
            Method writeMethod = propertyDescriptor.getWriteMethod();
            writeMethod.invoke(h5LendCacheInfo, value);
        } catch (Exception e) {
            log.error("h5借款缓存对象设置值出错，loanLifeToken:{},propNmae:{},value:{}", loanLifeToken, propName, value, e);
            throw new CjjClientException(ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_CODE, ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_MSG);
        }

        // 将数据重新放回缓存；
        cacheData(loanLifeToken, h5LendCacheInfo);
    }

    /**
     * 将给定的缓存对象存入redis中；
     *
     * @param loanLifeToken loanLifeToken；
     * @param lendCacheInfo 缓存对象；
     */
    public void cacheData(String loanLifeToken, H5LendCacheInfo lendCacheInfo) {
        cacheService.set(needLoanLifeToken(loanLifeToken), JSON.toJSONString(lendCacheInfo), configs.getH5LendCacheTimeout(), TimeUnit.SECONDS);
    }


    public Integer getLendAmount(String loanLifeToken) {
        H5LendTrialPageInfoBo h5LendTrialPageInfoBo = obtainCacheData(loanLifeToken).getH5LendTrialPageInfoBo();
        if (Objects.isNull(h5LendTrialPageInfoBo)) {
            return null;
        } else {
            return h5LendTrialPageInfoBo.getLendAmount();
        }

    }

    public Integer getStage(String loanLifeToken) {
        H5LendTrialPageInfoBo h5LendTrialPageInfoBo = obtainCacheData(loanLifeToken).getH5LendTrialPageInfoBo();
        if (Objects.isNull(h5LendTrialPageInfoBo)) {
            return null;
        } else {
            return h5LendTrialPageInfoBo.getStage();
        }
    }

    public String getRepaymentMethod(String loanLifeToken) {
        H5LendTrialPageInfoBo h5LendTrialPageInfoBo = obtainCacheData(loanLifeToken).getH5LendTrialPageInfoBo();
        if (Objects.isNull(h5LendTrialPageInfoBo)) {
            return null;
        } else {
            return h5LendTrialPageInfoBo.getRepayWay();
        }
    }


}
