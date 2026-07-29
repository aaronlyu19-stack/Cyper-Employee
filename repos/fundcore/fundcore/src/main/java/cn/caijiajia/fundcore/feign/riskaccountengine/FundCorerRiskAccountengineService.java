package cn.caijiajia.fundcore.feign.riskaccountengine;

import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoreCollectionUtils;
import cn.caijiajia.fundcore.util.RemoteCallConvertUtil;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.req.RiskAccountReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.common.resp.RiskAccountResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 额度引擎服务
 * @author 黄士民
 * @date 2025/11/4 16:50
 */
@Slf4j
@Service
public class FundCorerRiskAccountengineService {

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    /**
     * 根据uid + 业务类型获取最大的授信额度
     * @param uid 用户uid
     * @param businessTypes 业务类型
     * @return 最大的授信额度
     */
    public Integer getCreditLimit(String uid, List<String> businessTypes) {
        List<GetLimitResp> limitsByBizType = getCustomCreditLimitsByBizType(uid, businessTypes);
        return Optional.ofNullable(limitsByBizType)
                .filter(CollectionUtils::isNotEmpty)
                .flatMap(list -> list.stream()
                        .max(Comparator.comparingInt(GetLimitResp::getRiskCreditAcl)))
                .map(GetLimitResp::getRiskCreditAcl)
                .orElse(null);
    }


    /**
     * 获取用户LV0层额度信息
     *
     * @param uid 用户ID
     * @return 用户LV0层授信额度
     */
    public Integer getHbLv0CreditLimitWith(String uid) {
        List<String> businessTypes = Lists.newArrayList("HB_LV0");
        List<GetLimitResp> limitsByBizType = getCustomCreditLimitsByBizType(uid, businessTypes);
        return Optional.ofNullable(limitsByBizType)
                .filter(CollectionUtils::isNotEmpty)
                .flatMap(list -> list.stream()
                        .max(Comparator.comparingInt(GetLimitResp::getRiskCreditAcl)))
                .map(GetLimitResp::getRiskCreditAcl)
                .orElse(null);
    }

    /**
     * 获取用户初次授信时间
     *
     * 特征逻辑 r_riskaccountengine_r_heavyAssetFirstCreditTime
     * import java.text.SimpleDateFormat
     * if (RESPONSE != null) {
     *     def formatter = new SimpleDateFormat('yyyy-MM-dd HH:mm:ss')
     *     def createDates = RESPONSE.findAll {
     *         it.assetsType == 'HEAVY' && it.leafAccount == true
     *     }.collect {
     *         formatter.format(new Date(it.createdDate))
     *     }
     *     if (createDates != null && createDates.size() > 0) {
     *         return createDates.min();
     *     }
     * }
     * return 'D#999'
     *
     *
     * @param uid
     * @return
     */
    public String getHeavyAssetFirstCreditTime(String uid) {
        List<GetLimitResp> limitsByBizType = getCustomCreditLimitsByBizType(uid, null);
        if (CollectionUtils.isNotEmpty(limitsByBizType)) {
            return limitsByBizType.stream().filter(item -> "HEAVY".equals(item.getAssetsType()) && BooleanUtils.isTrue(item.getLeafAccount()) && item.getCreatedDate() != null)
                    .sorted(Comparator.comparing(GetLimitResp::getCreatedDate, Comparator.nullsLast(Comparator.naturalOrder())))
                    .map(item -> DateUtils.dateToString(item.getCreatedDate(), DateStyle.YYYY_MM_DD_HH_MM_SS))
                    .filter(StringUtils::isNotBlank).findFirst().orElse("D#999");
        }
        return "D#999";
    }

    /**
     * 根据uid + 业务类型获取授信额度
     * @param uid 用户uid
     * @param businessTypes 业务类型
     * @return 多个业务类型的授信额度
     */
    public List<GetLimitResp> getCustomCreditLimitsByBizType(String uid, List<String> businessTypes) {
        GetLimitReq getLimitReq = new GetLimitReq();
        getLimitReq.setUid(uid);
        getLimitReq.setBusinessTypes(businessTypes);
        getLimitReq.setRequireMarketLimit(false);
        return RemoteCallConvertUtil.call(new Object[]{uid, businessTypes},
                "uid={}, businessTypes={}",
                () -> creditAccountFeignClient.listLimitsV1(getLimitReq),
                "获取客户授信额度异常");
    }


    /**
     * 获取HB_LV0产品额度
     *
     * 特征逻辑 r_fundcore_r_hb_credit_limit_API
     *
     * if(RESPONSE==null||RESPONSE.HBCreditLimit==null){
     *     return "null"
     * }
     * return RESPONSE.HBCreditLimit;
     *
     * 响应样例
     * 体系化取数返回:["r_fundcore_r_hb_credit_limit_API"],参数:{"r_fundcore_r_hb_credit_limit_API":{"cost":283,"featurehubDataEmptyFlag":false,
     * "platform":"MAGIC","result":{"HBCreditLimit":1240000},"resultCode":20000,"success":true,"successInclude21000":true}}
     *
     * @param uid 用户ID
     * @return 额度，JSON类型
     */
    public JSONObject getUserCreditLimit(String uid) {
        List<GetLimitResp> enjoyPayCreditLimit = getCustomCreditLimitsByBizType(uid, Collections.singletonList("HB_LV0"));
        GetLimitResp limitResp = MoreCollectionUtils.getFirst(enjoyPayCreditLimit);
        Integer limit = Optional.ofNullable(limitResp).map(GetLimitResp::getRiskCreditAcl).orElse(null);
        JSONObject limitJson = new JSONObject();
        limitJson.put("HBCreditLimit", limit);
        return limitJson;
    }

    /**
     * TODO 获取还享花产品额度, 暂时无地方使用
     *
     * 特征逻辑 r_fundcore_r_riskCreditAcl
     * def result = [:]
     * if (RESPONSE != null && RESPONSE.size() > 0 && RESPONSE[0] != null) {
     *     result.riskCreditAcl = RESPONSE[0].riskCreditAcl
     * }
     * return result
     *
     *
     * @param uid 用户ID
     * @return 额度
     */
    public Integer getEnjoyPayCreditLimit(String uid) {
        List<GetLimitResp> enjoyPayCreditLimit = getCustomCreditLimitsByBizType(uid, Collections.singletonList(BusinessTypeEnum.ENJOY_PAY.name()));
        GetLimitResp limitResp = MoreCollectionUtils.getFirst(enjoyPayCreditLimit);
        return Optional.ofNullable(limitResp).map(GetLimitResp::getRiskCreditAcl).orElse(null);
    }

    /**
     * 获取资金配置中心的额度配置
     * 后续流程通过额度系统计算，返回一个给资方的授信额度
     *
     * @param uid 用户ID
     * @param bank  银行
     * @param assetId 资金包
     * @param amount 借款金额
     * @return 额度
     */
    public Integer getCreditLimitByConf(String uid, String bank, String assetId, Integer amount) {
        return RemoteCallConvertUtil.call(
                new Object[]{uid, bank, assetId, amount},
                "uid={}, bank={}, assetId={}, amount={}",
                () -> creditAccountFeignClient.getDockingRiskLimit(uid, bank, assetId, amount),
                "获取资金配置中心授信额度异常"
        );
    }

    /**
     * 获取授信账户等级和授信账户分组
     * @param uid 用户ID
     * @param businessTypes 业务类型
     * @return 授信账户等级和授信账户分组
     */
    public List<RiskAccountResp> getRiskAccountLevelAndGroup(String uid, List<String> businessTypes) {
        return RemoteCallConvertUtil.call(
                new Object[]{uid, businessTypes},
                "uid={}, businessTypes={}",
                () -> creditAccountFeignClient.riskAccountList(RiskAccountReq.builder().uid(uid).businessTypes(businessTypes).build()),
                "获取授信账户等级和授信账户分组异常"
        );
    }
}
