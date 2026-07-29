package cn.caijiajia.customercenter.migration.card.service;

import cn.caijiajia.customercenter.base.constant.CustomerConstant;
import cn.caijiajia.customercenter.base.enums.datamove.AllCardChannelEnums;
import cn.caijiajia.customercenter.card.bo.datamove.CardFeatureKeySplitBo;
import cn.caijiajia.customercenter.card.po.CardBindRelation;
import cn.caijiajia.customercenter.card.po.CardBusiness;
import cn.caijiajia.customercenter.card.repository.CardBindRelationRepo;
import cn.caijiajia.customercenter.card.repository.CardBusinessRepo;
import cn.caijiajia.customercenter.migration.enums.DataOperationEnums;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.paymentengine.po.CardFeature;
import cn.caijiajia.customercenter.migration.paymentengine.repository.CardFeatureRepo;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 卡特征信息迁移 来源数据：paymentengine.card_feature
 *
 * @author 黄昊
 * @date 2024/6/27 11:07 AM
 */
@Service
@Slf4j
public class CardFeatureDataMoveService implements IDataSynHandle<CardFeature> {

    private static final String FALSE_STR = "false";

    private static final String DEFAULT_CARD_SUFFIX = "_DEFAULT_REPAY_CARD";

    private static final String CARD_SUFFIX = "_CARD";

    private static final String CHAR_UNDERLINE_BAR = "_";

    private static final String BUSINESS_TYPE_BT = "BT";

    private static final String BUSINESS_TYPE_JXD = "JXD";

    private static final String BUSINESS_TYPE_API_LIGHT = "API_LIGHT";

    private static final String BUSINESS_TYPE_ENJOY_PAY = "ENJOY_PAY";

    private static final String BUSINESS_TYPE_API_ASSET = "API_ASSET";

    private static final String BANK_FOCUS_LOAN = "FOCUS_LOAN";

    private static final String BANK_FOCUS_LOAN_CORE = "FOCUS_LOAN_CORE";

    private static final String BANK_BQD_V2 = "BQD_V2";

    private static final String BANK_FENGJR_HEAVY = "FENGJR_HEAVY";

    private static final String BANK_BOSC_V2 = "BOSC_V2";

    private static final String BANK_HFB_V2 = "HFB_V2";

    private static final String BANK_SELF_P2P = "SELF_P2P";

    private static final String BANK_JXD_LIGHT = "JXD_LIGHT";

    private static final String BANK_SSJ_JXD = "SSJ_JXD";

    private static final String BANK_FOCUS_PETTY_LOAN = "FOCUS_PETTY_LOAN";

    private static final String BANK_SELF = "SELF";

    @Resource
    private CardFeatureRepo cardFeatureRepo;

    @Resource
    private CardBusinessRepo cardBusinessRepo;

    @Resource
    private CardBindRelationRepo cardBindRelationRepo;

    @Resource
    private CardFeatureDataMoveService proxy;

    private static final String TRUE = "true";

    private static final String FALSE = "false";

    @Override
    public List<CardFeature> fetchData(Long minId, Long maxId) {
        if (Objects.isNull(minId) || Objects.isNull(maxId) || minId > maxId) {
            return new ArrayList<>();
        }
        return cardFeatureRepo.findData(minId, maxId);
    }

    @Override
    public List<CardFeature> fetchDataByPk(IncrementDataSynTask task) {
        CardFeature cardFeature = cardFeatureRepo.findByPrimaryKey(Integer.valueOf(task.getDataPk()));
        return Objects.nonNull(cardFeature) ? Lists.newArrayList(cardFeature) : new ArrayList<>();
    }

    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class, noRollbackFor = SkipSynException.class, propagation = Propagation.REQUIRES_NEW)
    @Override
    public boolean synData(CardFeature data) throws SkipSynException {

        if (StringUtils.isBlank(data.getFeatureKey())) {
            throw SkipSynException.of("feature_key为空,跳过处理");
        }
        // feature_key解析
        CardFeatureKeySplitBo cardFeatureKeySplitBo = splitFeatureKey(data);

        // 如果是默认卡特征且feature_value=false 则跳过处理
        if (BooleanUtils.isTrue(cardFeatureKeySplitBo.getDefaultCard()) && FALSE_STR.equals(data.getFeatureValue())) {
            throw SkipSynException.of("默认卡特征且feature_value=false,跳过处理");
        }

        if (BooleanUtils.isTrue(cardFeatureKeySplitBo.getAssetBindRelation()) && StringUtils.isNotBlank(cardFeatureKeySplitBo.getAssetBank())) {
            // 当前要处理的这条数据是资方绑定关系,如果assetBank！=self，则assetid是一定存在的
            dealCardBindRelationMove(data, cardFeatureKeySplitBo);
            return true;
        }
        if (BooleanUtils.isTrue(cardFeatureKeySplitBo.getBusinessBindRelation()) && StringUtils.isNotBlank(cardFeatureKeySplitBo.getBusinessType())) {
            // 当前要处理的这条数据是资方绑定关系是业务绑定关系
            dealCardBusinessMove(data, cardFeatureKeySplitBo);
            return true;
        }
        throw new RuntimeException("数据未处理，需排查原因");
    }

    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class, noRollbackFor = SkipSynException.class, propagation = Propagation.REQUIRES_NEW)
    @Override
    public boolean synIncrementData(CardFeature data, String operationType) {
        if (DataOperationEnums.INSERT.name().equals(operationType)) {
            this.synData(data);
        } else if (DataOperationEnums.UPDATE.name().equals(operationType)) {
            dealUpdate(data);
        } else {
            throw SkipSynException.of("card_feature：预期之外的操作类型，跳过处理");
        }
        return true;
    }

    @Override
    public boolean compareData(CardFeature data, String pkType, Object pk) {
        if(Objects.isNull(data)){
            throw SkipSynException.of("查询原数据为空,跳过比对");
        }
        // feature_key解析
        CardFeatureKeySplitBo cardFeatureKeySplitBo = splitFeatureKey(data);

        /*
          比对以下几种情况：
          对于资方绑定关系，by cardid
          1.如果card_feature表（资方绑定关系）中eg:HB_BT_NJBANK_NJBANK_CARD，feature_value为true,需要查询cc中资方绑定关系数据，如果cc中对应的绑定关系不存在,或者存在多条
          那么数据异常.应当是1v1
          2.如果card_feature表（资方绑定关系）中eg:HB_BT_NJBANK_NJBANK_CARD，feature_value为false(按照现在业务逻辑，只有极融存在此种情况，业务上没有解绑资方绑定关系一说)，
          此情况下需要查询cc中资方绑定关系数据，如果cc中对应的绑定关系不存在,或者存在多条那么数据异常.应当是1v1
          3.如果card_feature表中（_DEFAULT_REPAY_CARD结尾，资方默认卡关系）eg：:HB_BT_NJBANK_NJBANK_DEFAULT_REPAY_CARD，feature_value为false为true/false,那么首先需要查询cc中资方绑定关系数据，如果cc中对应的绑定关系不存在,或者存在多条那么数据异常.应当是1v1,其次需要比对，cc中的default_card 的true/false 要与feature_value的一致
          对于业务默认卡，by cardid
          1.如果card_feature表（业务绑定关系）中eg:HB_BT_SELF_DEFAULT_REPAY_CARD，feature_value为true/false,需要查询cc中业务绑定关系数据，如果feature_value=false,cc中对应的绑定关系不存在属于正常（因为在历史迁移过程中只迁移了feature_value = true的数据）,如果查询出来cc业务表中存在多条，或者default_card = true,则异常。如果feature_value=true,那么在cc中应该仅且存在一条default_card = true的数据.
         */
        if (BooleanUtils.isTrue(cardFeatureKeySplitBo.getAssetBindRelation())) {
            // 资方绑定关系
            List<CardBindRelation> cardBindRelations = cardBindRelationRepo.getCardBindRelations(data.getUid(), cardFeatureKeySplitBo.getCardId(), cardFeatureKeySplitBo.getAssetBank(), cardFeatureKeySplitBo.getAssetId(), cardFeatureKeySplitBo.getChannel());
            if (cardBindRelations.size() > 1) {
                throw CompareException.of("cardFeature-资方绑定关系:目标表存在多条");
            }
            if (TRUE.equals(data.getFeatureValue()) && CollectionUtils.isEmpty(cardBindRelations)) {
                throw CompareException.of("cardFeature-资方绑定关系:源表存在，目标表不存在");
            }
            if (FALSE.equals(data.getFeatureValue()) && CollectionUtils.isNotEmpty(cardBindRelations)) {
                CardBindRelation cardBindRelation = cardBindRelations.get(0);
                if (BooleanUtils.isTrue(cardBindRelation.getDefaultCard())) {
                    throw CompareException.of("cardFeature-资方绑定关系:资方绑定关系源表为false,cc表为true");
                }
            }
        }

        if (BooleanUtils.isTrue(cardFeatureKeySplitBo.getBusinessBindRelation())) {
            // 业务绑定关系
            List<CardBusiness> cardBusinesses = cardBusinessRepo.getCardBusinessListCardId(cardFeatureKeySplitBo.getCardId(), cardFeatureKeySplitBo.getChannel(), cardFeatureKeySplitBo.getBusinessType());
            if (cardBusinesses.size() > 1) {
                throw CompareException.of("cardFeature-业务绑定关系:目标表存在多条");
            }
            if (TRUE.equals(data.getFeatureValue()) && CollectionUtils.isEmpty(cardBusinesses)) {
                throw CompareException.of("cardFeature-业务绑定关系:源表存在，目标表不存在");
            }
            if (FALSE.equals(data.getFeatureValue()) && CollectionUtils.isNotEmpty(cardBusinesses)) {
                CardBusiness cardBusiness = cardBusinesses.get(0);
                if (BooleanUtils.isTrue(cardBusiness.getDefaultCard())) {
                    throw CompareException.of("cardFeature-资方绑定关系:资方绑定关系源表为false,cc表为true");
                }
            }
        }
        return true;
    }

    /**
     * 处理card_feature增量数据变更binlog
     * card_feature的变更只存在将将feature_value变成true/false,其他字段不关注，feature_key不会发生变更
     *
     * @param data 变更后的card_feature数据
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class, noRollbackFor = SkipSynException.class, propagation = Propagation.REQUIRES_NEW)
    public void dealUpdate(CardFeature data) {

        if (!TRUE.equals(data.getFeatureValue()) && !FALSE.equals(data.getFeatureValue())) {
            throw SkipSynException.of("card_feature：预期之外的feature_value值，暂不处理");
        }

        // 如果修改成false,默认卡关系修改为false,现阶段没有卡与资方的绑定关系，或者与业务绑定关系解绑的情况
        // feature_key解析
        CardFeatureKeySplitBo cardFeatureKeySplitBo = splitFeatureKey(data);

        // 覆写默认卡状态，因为binlog中会有featureValue为false的数据需要处理，历史数据迁移中不用处理featureValue为false的数据
        cardFeatureKeySplitBo.setDefaultCard(TRUE.equals(data.getFeatureValue()));
        if (BooleanUtils.isTrue(cardFeatureKeySplitBo.getAssetBindRelation()) && StringUtils.isNotBlank(cardFeatureKeySplitBo.getAssetBank())) {
            // 当前要处理的这条数据是资方绑定关系,如果assetBank！=self，则assetid是一定存在的
            dealCardBindRelationMove(data, cardFeatureKeySplitBo);
            return;
        }
        if (BooleanUtils.isTrue(cardFeatureKeySplitBo.getBusinessBindRelation()) && StringUtils.isNotBlank(cardFeatureKeySplitBo.getBusinessType())) {
            // 当前要处理的这条数据是资方绑定关系是业务绑定关系
            dealCardBusinessMove(data, cardFeatureKeySplitBo);
            return;
        }
        log.info("未处理卡特征数据：{}", JSON.toJSONString(cardFeatureKeySplitBo));
        throw SkipSynException.of("当前卡特征数据未处理");
    }


    @Override
    public boolean dataRepair(CardFeature data, String dataPkType, String dataPk,String errMsg) {

        CardFeatureKeySplitBo cardFeatureKeySplitBo = splitFeatureKey(data);
        if(errMsg.contains("cardFeature-资方绑定关系:目标表存在多条")){
            // 删除资方绑定关系数据，重新走同步逻辑
            cardBindRelationRepo.deleteCardBindRelation(data.getUid(), cardFeatureKeySplitBo.getCardId(),cardFeatureKeySplitBo.getAssetBank(), cardFeatureKeySplitBo.getAssetId(), cardFeatureKeySplitBo.getChannel());

            proxy.synIncrementData(data, DataOperationEnums.INSERT.name());
        }else if(errMsg.contains("cardFeature-业务绑定关系:目标表存在多条")){
            // 删除业务绑定关系数据，重新走同步逻辑
            cardBusinessRepo.deleteCardBusiness(data.getUid(), cardFeatureKeySplitBo.getCardId(), cardFeatureKeySplitBo.getBusinessType(), cardFeatureKeySplitBo.getChannel());

            proxy.synIncrementData(data, DataOperationEnums.INSERT.name());
        }else {
            // 走增量同步数据重新同步一次
            proxy.synIncrementData(data, DataOperationEnums.UPDATE.name());
        }

        // 同步完成，重新对数
        compareData(data, null, null);

        return true;
    }

    /**
     * card-资方绑定关联关系迁移
     *
     * @param data                  需要迁移的数据
     * @param cardFeatureKeySplitBo 需要迁移数据解析后的结果
     */
    private void dealCardBindRelationMove(CardFeature data, CardFeatureKeySplitBo cardFeatureKeySplitBo) {
        CardBindRelation cardBindRelation = cardBindRelationRepo.getCardBindRelation(data.getUid(), cardFeatureKeySplitBo.getCardId(), cardFeatureKeySplitBo.getAssetBank(), cardFeatureKeySplitBo.getAssetId(), cardFeatureKeySplitBo.getChannel());
        if (Objects.isNull(cardBindRelation)) {
            cardBindRelation = new CardBindRelation();
            cardBindRelation.setUid(data.getUid());
            cardBindRelation.setCardId(cardFeatureKeySplitBo.getCardId());
            cardBindRelation.setBindChannel(cardFeatureKeySplitBo.getChannel());
            cardBindRelation.setAssetBank(cardFeatureKeySplitBo.getAssetBank());
            cardBindRelation.setAssetId(cardFeatureKeySplitBo.getAssetId());
            cardBindRelation.setDefaultCard(cardFeatureKeySplitBo.getDefaultCard());
            cardBindRelation.setCreatedAt(data.getCreatedAt());
            cardBindRelation.setUpdatedAt(data.getUpdatedAt());
            cardBindRelationRepo.save(cardBindRelation);
        } else {
            cardBindRelation.setDefaultCard(cardFeatureKeySplitBo.getDefaultCard());
            cardBindRelation.setUpdatedAt(data.getUpdatedAt());
            cardBindRelationRepo.updateByPrimaryKey(cardBindRelation);
            log.info("card-资方绑定关联关系已存在,{}", JSON.toJSONString(data));
        }
    }

    /**
     * card-业务关联关系迁移
     *
     * @param data                  需要迁移的数据
     * @param cardFeatureKeySplitBo 需要迁移数据解析后的结果
     */
    private void dealCardBusinessMove(CardFeature data, CardFeatureKeySplitBo cardFeatureKeySplitBo) {
        CardBusiness cardBusiness = cardBusinessRepo.getCardBusinessWithAll(data.getUid(), cardFeatureKeySplitBo.getCardId(), cardFeatureKeySplitBo.getBusinessType(), cardFeatureKeySplitBo.getChannel());
        if (Objects.isNull(cardBusiness)) {
            cardBusiness = new CardBusiness();
            cardBusiness.setUid(data.getUid());
            cardBusiness.setCardId(cardFeatureKeySplitBo.getCardId());
            cardBusiness.setBindChannel(cardFeatureKeySplitBo.getChannel());
            cardBusiness.setBusinessType(cardFeatureKeySplitBo.getBusinessType());
            cardBusiness.setDefaultCard(cardFeatureKeySplitBo.getDefaultCard());
            cardBusiness.setCreatedAt(data.getCreatedAt());
            cardBusiness.setUpdatedAt(data.getUpdatedAt());
            cardBusinessRepo.save(cardBusiness);
        } else {
            cardBusiness.setDefaultCard(cardFeatureKeySplitBo.getDefaultCard());
            cardBusiness.setUpdatedAt(data.getUpdatedAt());
            cardBusinessRepo.updateByPrimaryKey(cardBusiness);
            log.info("card-业务关联关系已存在,{}", JSON.toJSONString(data));
        }
    }

    // API_ASSET _ SELF _ ASSETID
    private CardFeatureKeySplitBo splitFeatureKey(CardFeature data) {

        CardFeatureKeySplitBo cardFeatureKeySplitBo = new CardFeatureKeySplitBo();
        String featureKey = data.getFeatureKey();
        // featureKey 格式中第一个下划线前面的是渠道
        String[] str = featureKey.split(CHAR_UNDERLINE_BAR);
        String channel = str[0];
        if (!AllCardChannelEnums.belongTo(channel)) {
            throw SkipSynException.of("featureKey渠道不匹配跳过处理");
        }
        cardFeatureKeySplitBo.setChannel(channel);
        String cardId = data.getCardId();
        if (cardId.startsWith(CustomerConstant.PRE_SUF)) {
            cardFeatureKeySplitBo.setCardId(cardId.replace(CustomerConstant.PRE_SUF, ""));
        } else {
            cardFeatureKeySplitBo.setCardId(cardId);
        }
        if (featureKey.endsWith(DEFAULT_CARD_SUFFIX)) {
            // 默认卡
            cardFeatureKeySplitBo.setDefaultCard(true);

            // 截取最前面的渠道与最后面的后缀，剩下是的 BYSINESSTYPE_ASSETBANK_ASSETID
            String newFeatureKey = StringUtils.substringBetween(featureKey, channel + CHAR_UNDERLINE_BAR, DEFAULT_CARD_SUFFIX);

            // 构建特征信息
            buildCardFeatureKeyBo(featureKey, cardFeatureKeySplitBo, newFeatureKey);
        } else {
            // 与资方/业务类型绑定但不是默认卡
            // 截取最前面的渠道与最后面的后缀，剩下是的 BYSINESSTYPE_ASSETBANK_ASSETID
            String newFeatureKey = StringUtils.substringBetween(featureKey, channel + "_", CARD_SUFFIX);

            // 构建特征信息
            buildCardFeatureKeyBo(featureKey, cardFeatureKeySplitBo, newFeatureKey);
        }
        if (BANK_SELF.equals(cardFeatureKeySplitBo.getAssetBank())) {
            // self的默认卡代表是业务默认卡，不需要朝资方表插入数据
            cardFeatureKeySplitBo.setBusinessBindRelation(true);
        } else {
            // 否则代表是资方关系卡，不需要朝业务关联表插入数据
            cardFeatureKeySplitBo.setAssetBindRelation(true);
        }
        return cardFeatureKeySplitBo;
    }

    /**
     * 解析卡特征信息
     *
     * @param featureKey            表中卡特征数据
     * @param cardFeatureKeySplitBo 需要返回的卡特征信息
     * @param newFeatureKey         截取channel和后缀后的特征信息
     */
    private void buildCardFeatureKeyBo(String featureKey, CardFeatureKeySplitBo cardFeatureKeySplitBo, String newFeatureKey) {

        // 获取业务类型
        String businessType = getBusinessType(newFeatureKey);
        cardFeatureKeySplitBo.setBusinessType(businessType);

        // 再截取businessType，剩下的是ASSETBANK_ASSETID
        newFeatureKey = StringUtils.substringAfter(newFeatureKey, businessType + CHAR_UNDERLINE_BAR);
        String assetBank = getAssetBank(newFeatureKey);
        cardFeatureKeySplitBo.setAssetBank(assetBank);

        // 再从头部截取assetBank剩下的则是assetId
        newFeatureKey = StringUtils.substringAfter(newFeatureKey, assetBank + CHAR_UNDERLINE_BAR);
        if (StringUtils.isNotBlank(newFeatureKey)) {
            cardFeatureKeySplitBo.setAssetId(newFeatureKey);
        }
    }

    /**
     * 获取资方信息
     *
     * @param newFeatureKey
     * @return
     */
    private String getAssetBank(String newFeatureKey) {
        String assetBank;
        if (newFeatureKey.startsWith(BANK_FOCUS_LOAN)) {
            assetBank = BANK_FOCUS_LOAN;
        } else if (newFeatureKey.startsWith(BANK_FOCUS_LOAN_CORE)) {
            assetBank = BANK_FOCUS_LOAN_CORE;
        } else if (newFeatureKey.startsWith(BANK_BQD_V2)) {
            assetBank = BANK_BQD_V2;
        } else if (newFeatureKey.startsWith(BANK_BOSC_V2)) {
            assetBank = BANK_BOSC_V2;
        } else if (newFeatureKey.startsWith(BANK_FENGJR_HEAVY)) {
            assetBank = BANK_FENGJR_HEAVY;
        } else if (newFeatureKey.startsWith(BANK_HFB_V2)) {
            assetBank = BANK_HFB_V2;
        } else if (newFeatureKey.startsWith(BANK_SELF_P2P)) {
            assetBank = BANK_SELF_P2P;
        } else if (newFeatureKey.startsWith(BANK_JXD_LIGHT)) {
            assetBank = BANK_JXD_LIGHT;
        } else if (newFeatureKey.startsWith(BANK_SSJ_JXD)) {
            assetBank = BANK_SSJ_JXD;
        } else if (newFeatureKey.startsWith(BANK_FOCUS_PETTY_LOAN)) {
            assetBank = BANK_FOCUS_PETTY_LOAN;
        } else {
            String[] newFeatureKeyStr = newFeatureKey.split(CHAR_UNDERLINE_BAR);
            assetBank = newFeatureKeyStr[0];
        }
        return assetBank;
    }

    /**
     * 获取业务类型
     *
     * @param newFeatureKey
     * @return
     */
    private String getBusinessType(String newFeatureKey) {
        String businessType;
        if (newFeatureKey.startsWith(BUSINESS_TYPE_BT)) {
            businessType = BUSINESS_TYPE_BT;
        } else if (newFeatureKey.startsWith(BUSINESS_TYPE_JXD)) {
            businessType = BUSINESS_TYPE_JXD;
        } else if (newFeatureKey.startsWith(BUSINESS_TYPE_API_LIGHT)) {
            businessType = BUSINESS_TYPE_API_LIGHT;
        } else if (newFeatureKey.startsWith(BUSINESS_TYPE_ENJOY_PAY)) {
            businessType = BUSINESS_TYPE_ENJOY_PAY;
        } else if (newFeatureKey.startsWith(BUSINESS_TYPE_API_ASSET)) {
            businessType = BUSINESS_TYPE_API_ASSET;
        } else {
            throw SkipSynException.of("featureKey意料之外的业务类型");
        }
        return businessType;
    }
}
