package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.paymentengine.common.configuration.PaymentengineConfigs;
import cn.caijiajia.paymentengine.domain.bo.card.CardFeature;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.repository.dto.TCardFeature;
import cn.caijiajia.paymentengine.repository.dto.TCardFeatureExample;
import cn.caijiajia.paymentengine.repository.dto.TCardTrans;
import cn.caijiajia.paymentengine.repository.master.TCardFeatureMapper;
import cn.caijiajia.paymentengine.service.card.ICardFeatureService;
import cn.caijiajia.tradecommon.tradeutil.Args;
import com.alibaba.fastjson.JSON;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/08 11:51
 */
@Service
@Slf4j
public class CardFeatureServiceImpl implements ICardFeatureService {

    @Setter
    @Autowired
    private TCardFeatureMapper cardFeatureMapper;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private PaymentengineConfigs configs;

    @Override
    public boolean insert(CardFeature cardFeature) {
        Args.notNull(cardFeature, "cardFeature");
        TCardFeature record = new TCardFeature();
        modelMapper.map(cardFeature, record);
        record.setExtInfo(safetyExtInfo(cardFeature.getExtInfo()));
        record.setEdition(1);
        refreshFeatureLevel(record);
        int count = cardFeatureMapper.insertSelective(record);
        return count > 0;
    }

    @Override
    public CardFeature getByCardIdAndFeatureKey(String cardId, String featureKey,Boolean featureValue) {
        Args.notNull(cardId, "cardId");
        Args.notNull(featureKey, "featureKey");
        TCardFeatureExample example = new TCardFeatureExample();
        example.createCriteria().andCardIdEqualTo(cardId).andFeatureKeyEqualTo(featureKey)
        .andFeatureValueEqualTo(featureValue == null ? "true" : featureValue.toString());
        List<TCardFeature> tCardFeatureList = cardFeatureMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tCardFeatureList)) {
            return null;
        }
        return convertFeature(tCardFeatureList.get(0));
    }

    /**
     * 获取特征list
     * @param cardIdList cardIdList
     * @param featureKey featureKey
     * @param featureValue 为null时查询所有的
     * @return
     */
    @Override
    public List<CardFeature> getByCardIdListAndFeatureKey(List<String> cardIdList, String featureKey,Boolean featureValue) {
        Args.notEmpty(cardIdList, "cardIdList");
        Args.notNull(featureKey, "featureKey");
        TCardFeatureExample example = new TCardFeatureExample();
        TCardFeatureExample.Criteria criteria = example.createCriteria().andCardIdIn(cardIdList).andFeatureKeyEqualTo(featureKey);
        if(featureValue != null){
            criteria.andFeatureValueEqualTo(featureValue.toString());
        }
        List<TCardFeature> tCardFeatureList = cardFeatureMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tCardFeatureList)) {
            return Lists.newArrayList();
        }
        return convertFeature(tCardFeatureList);
    }

    @Override
    public List<CardFeature> getByCardIdAndFeatureKeyList(String cardId, List<String> featureKeyList, Boolean featureValue) {
        Args.notEmpty(cardId, "cardId");
        Args.notNull(featureKeyList, "featureKeyList");
        TCardFeatureExample example = new TCardFeatureExample();
        TCardFeatureExample.Criteria criteria = example.createCriteria().andCardIdEqualTo(cardId).andFeatureKeyIn(featureKeyList);
        if(featureValue != null){
            criteria.andFeatureValueEqualTo(featureValue.toString());
        }
        List<TCardFeature> tCardFeatureList = cardFeatureMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tCardFeatureList)) {
            return null;
        }
        return convertFeature(tCardFeatureList);
    }

    @Override
    public void deleteById(Long id) {
        cardFeatureMapper.deleteByPrimaryKey(id);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "paymentengineTransactionManager")
    public void bindDefaultCard(List<CardFeature> updCardFeatureList, List<CardFeature> insertCardFeatureList) {
        if(CollectionUtils.isNotEmpty(updCardFeatureList)){
            updCardFeatureList.forEach( cardFeature -> {
                TCardFeatureExample example = new TCardFeatureExample();
                example.createCriteria().andCardIdEqualTo(cardFeature.getCardId())
                        .andFeatureKeyEqualTo(cardFeature.getFeatureKey());
                TCardFeature updRecord = new TCardFeature();
                updRecord.setFeatureValue(cardFeature.getFeatureValue());
                cardFeatureMapper.updateByExampleSelective(updRecord,example);
            });
        }
        if(CollectionUtils.isNotEmpty(insertCardFeatureList)){
            insertCardFeatureList.forEach( cardFeature -> {
                TCardFeature record = new TCardFeature();
                modelMapper.map(cardFeature, record);
                record.setExtInfo(safetyExtInfo(cardFeature.getExtInfo()));
                record.setEdition(1);
                refreshFeatureLevel(record);
                cardFeatureMapper.insertSelective(record);
            });
        }
    }

    @Override
    public List<CardFeature> getByUidAndFeatureKey(String uid, String featureKey, Boolean featureValue) {
        Args.notEmpty(uid, "cardId");
        Args.notNull(featureKey, "featureKey");
        TCardFeatureExample example = new TCardFeatureExample();
        TCardFeatureExample.Criteria criteria = example.createCriteria().andUidEqualTo(uid).andFeatureKeyEqualTo(featureKey);
        if(featureValue != null){
            criteria.andFeatureValueEqualTo(featureValue.toString());
        }
        List<TCardFeature> tCardFeatureList = cardFeatureMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tCardFeatureList)) {
            return Lists.newArrayList();
        }
        return convertFeature(tCardFeatureList);
    }

    @Override
    public List<CardFeature> getByUidAndFeatureKeyList(String uid, List<String> featureKeyList, Boolean featureValue) {
        Args.notEmpty(uid, "cardId");
        TCardFeatureExample example = new TCardFeatureExample();
        TCardFeatureExample.Criteria criteria = example.createCriteria().andUidEqualTo(uid).andFeatureKeyIn(featureKeyList);
        if(featureValue != null){
            criteria.andFeatureValueEqualTo(featureValue.toString());
        }
        List<TCardFeature> tCardFeatureList = cardFeatureMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tCardFeatureList)) {
            return Lists.newArrayList();
        }
        return convertFeature(tCardFeatureList);
    }


    @Override
    public void updById(CardFeature cardFeature) {
        Args.notEmpty(cardFeature.getId(), "Id");
        TCardFeatureExample example = new TCardFeatureExample();
        example.createCriteria().andIdEqualTo(cardFeature.getId());
        TCardFeature updRecord = new TCardFeature();
        modelMapper.map(cardFeature, updRecord);
        updRecord.setId(null);
        cardFeatureMapper.updateByExampleSelective(updRecord,example);
    }

    private void refreshFeatureLevel(TCardFeature record) {
        TCardFeature cardFeature = getMaxLevelFeatureByCardId(record.getCardId());
        if(cardFeature == null){
            record.setFeatureLevel(configs.getFeatureLevelSize().get(0));
            return;
        }
        record.setFeatureLevel(cardFeature.getFeatureLevel() + configs.getFeatureLevelSize().get(1));
    }

    private TCardFeature getMaxLevelFeatureByCardId(String cardId) {
        List<TCardFeature> cardFeatureList = getByCardId(cardId);
        if(CollectionUtils.isEmpty(cardFeatureList)){
            return null;
        }
        cardFeatureList.sort(Comparator.comparing(TCardFeature::getFeatureLevel).reversed());
        return cardFeatureList.get(0);
    }

    private List<TCardFeature> getByCardId(String cardId) {
        TCardFeatureExample example = new TCardFeatureExample();
        example.createCriteria().andCardIdEqualTo(cardId);
        List<TCardFeature> tCardFeatureList = cardFeatureMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tCardFeatureList)) {
            return null;
        }
        return tCardFeatureList;
    }

    private String safetyExtInfo(Map<String, Object> extInfo) {
        if (MapUtils.isEmpty(extInfo)) {
            return "{}";
        }
        return JSON.toJSONString(extInfo);
    }

    private CardFeature convertFeature(TCardFeature tCardFeature) {
        CardFeature cardFeature = new CardFeature();
        modelMapper.map(tCardFeature, cardFeature);
        if(StringUtils.isNotBlank(tCardFeature.getExtInfo())){
            cardFeature.setExtInfo(JSON.parseObject(tCardFeature.getExtInfo()));
        }
        return cardFeature;
    }

    private List<CardFeature> convertFeature(List<TCardFeature> tSourceList) {
        List<CardFeature> targeList = Lists.newArrayList();
        tSourceList.forEach( item -> {
            CardFeature cardFeature = new CardFeature();
            modelMapper.map(item, cardFeature);
            if(StringUtils.isNotBlank(item.getExtInfo())){
                cardFeature.setExtInfo(JSON.parseObject(item.getExtInfo()));
            }
            targeList.add(cardFeature);
        });
        return targeList;
    }
}
