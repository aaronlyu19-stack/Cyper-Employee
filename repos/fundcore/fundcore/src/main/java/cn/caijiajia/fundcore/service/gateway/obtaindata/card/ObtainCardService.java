package cn.caijiajia.fundcore.service.gateway.obtaindata.card;

import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 卡取数
 *
 * @Author wangjingyuan
 * @Date 2019-06-21 14:23
 * @Version 1.0
 **/
@Slf4j
@Service
@Deprecated
public class ObtainCardService {

    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;

    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    @Autowired
    private GrayReleaseService grayReleaseService;

    /**
     * 获取卡信息（支持两阶段灰度）
     * 直接调用 getCardInfoNew 方法
     *
     * @param cardNo 卡号
     * @return 卡信息
     */
    public CardVo getCardInfo(String cardNo) {
        if (StringUtils.isBlank(cardNo)) {
            return null;
        }

        // 先通过旧接口获取uid
        CardVo oldCardVo = getCardInfoOld(cardNo);
        String uid = oldCardVo != null ? oldCardVo.getUid() : null;

        // 使用uid走灰度逻辑
        return grayReleaseService.executeGrayByBizIdentifier(
                uid,                                                        // 使用从旧接口获取的uid做灰度判断
                () -> oldCardVo,                                           // 旧API结果（已获取，直接返回）
                () -> getCardInfoNew(cardNo),                              // 新API
                "根据银行卡获取卡信息-debitCardInfo"                                               // 业务标识
        );
    }

    /**
     * 获取卡信息 - 新API（客户中心）
     *
     * @param cardNo 卡号
     * @return 卡信息
     */
    private CardVo getCardInfoNew(String cardNo) {
        try {
            CustomerCardInfoBo cardInfo = fundCoreCustomerCardService.getCardByCardNo(null, cardNo);
            return cardInfo == null ? null : JSONObject.parseObject(JSONObject.toJSONString(cardInfo), CardVo.class);
        } catch (Exception e) {
            log.warn("[新API] 获取卡信息失败, cardNo={}", cardNo, e);
            return null;
        }
    }

    /**
     * 获取卡信息 - 旧API（待下线）
     * TODO 灰度完成后：删除此方法
     *
     * @param cardNo 卡号
     * @return 卡信息
     * @deprecated 使用新客户中心API替代
     */
    @Deprecated
    private CardVo getCardInfoOld(String cardNo) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("cardNo", cardNo);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.CARD_WITH_CLOSED_USER, params);
            JSONObject jsonObj = (JSONObject) ((JSONObject) json).get(FeatureKeyConstant.CARD_WITH_CLOSED_USER);
            Object cardVo = jsonObj.get("card");
            return JSONObject.parseObject(JSONObject.toJSONString(cardVo), CardVo.class);
        } catch (Exception e) {
            log.warn("[旧API] 获取卡信息失败, cardNo={}", cardNo, e);
            return null;
        }
    }

    /**
     * 根据uid获取卡信息（支持两阶段灰度）
     *
     * 直接调用 getCardInfoByUidNew 方法
     * @param uid 用户uid
     * @return 卡信息
     */
    public CardVo getCardInfoByUid(String uid) {
        return grayReleaseService.executeGrayByBizIdentifier(
                uid,                                                        // 用户UID
                () -> getCardInfoByUidOld(uid),                            // 旧API
                () -> getCardInfoByUidNew(uid),                            // 新API
                "根据uid获取用户储蓄卡信息-cardInfoByUid"                                          // 业务标识
        );
    }

    /**
     * 获取卡信息 - 新API（客户中心）
     *
     * @param uid 用户uid
     * @return 卡信息
     */
    private CardVo getCardInfoByUidNew(String uid) {
        try {
            CustomerCardInfoBo cardInfo = fundCoreCustomerCardService.getCardInfoFindOne(uid);
            return cardInfo == null ? null : JSONObject.parseObject(JSONObject.toJSONString(cardInfo), CardVo.class);
        } catch (Exception e) {
            log.warn("[新API] 获取卡信息失败, uid={}", uid, e);
            return null;
        }
    }

    /**
     * 获取卡信息 - 旧API（待下线）
     * TODO 灰度完成后：删除此方法
     *
     * @param uid 用户uid
     * @return 卡信息
     * @deprecated 使用新客户中心API替代
     */
    @Deprecated
    private CardVo getCardInfoByUidOld(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            params.put("allStatus", Boolean.FALSE.toString());
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.CARD_ALL_CARDS, params);
            JSONObject jsonObj = (JSONObject) ((JSONObject) json).get(FeatureKeyConstant.CARD_ALL_CARDS);
            JSONArray jsonArray = (JSONArray) jsonObj.get("cards");
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject cardVo = (JSONObject) jsonArray.get(i);
                CardVo vo = JSONObject.parseObject(JSONObject.toJSONString(cardVo), CardVo.class);
                if (StringUtils.equals("DEBIT", vo.getCardType().toString())) {
                    return vo;
                }
            }
            return null;
        } catch (Exception e) {
            log.warn("[旧API] 获取卡信息失败, uid={}", uid, e);
            return null;
        }
    }
}