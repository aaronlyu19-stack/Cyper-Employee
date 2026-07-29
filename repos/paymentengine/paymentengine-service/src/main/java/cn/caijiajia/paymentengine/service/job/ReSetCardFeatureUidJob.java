package cn.caijiajia.paymentengine.service.job;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.domain.bo.card.CardFeature;
import cn.caijiajia.paymentengine.repository.master.TCardFeatureMapper;
import cn.caijiajia.paymentengine.service.card.ICardFeatureService;
import cn.caijiajia.paymentengine.service.redis.PaymentEngineRedisService;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.paymentengine.util.FeatureKeyUtil;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/07/22 15:26
 */
@Slf4j
@JobInfo(jobName = "reSetCardFeatureUidJob")
//@RestController
//@RequestMapping("/jobTest")
public class ReSetCardFeatureUidJob extends JobExecutor {

    @Autowired
    private TCardFeatureMapper cardFeatureMapper;
    @Autowired
    private ICardFeatureService cardFeatureService;

    @Autowired
    private FeatureKeyUtil featureKeyUtil;

    @Autowired
    private PaymentEngineRedisService redisService;

    public static final String COPY_DEFAULT_CARD_REDIS_KEY = "COPY_DEFAULT_CARD_JOB_REDIS_KEY_";

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        ReSetCardFeatureUidJob.SelectJobParams selectJobParams = StringUtils.isNotBlank(externalData) ?
                JSON.parseObject(externalData, ReSetCardFeatureUidJob.SelectJobParams.class) : new ReSetCardFeatureUidJob.SelectJobParams();
        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();
        selectJobParams.setShardingTotal(shardingTotal == null ? 1 : shardingTotal);
        selectJobParams.setShardingItem(shardingItem == null ? 0 : shardingItem);
        dealData(selectJobParams);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

//    @RequestMapping("/dojob")
//    public void dojob(@RequestBody SelectJobParams eventJobParams){
//        dealData(eventJobParams);
//    }

    private void dealData(SelectJobParams selectJobParams) {
//        if (selectJobParams.getSize() == null || selectJobParams.getSize() == 0 || StringUtils.isBlank(selectJobParams.getStartUpdDate())) {
//            log.warn("=========reSetCardFeatureUidJob，参数数据异常:{}",JSON.toJSON(selectJobParams));
//            return;
//        }
//        String redisKey = COPY_DEFAULT_CARD_REDIS_KEY + selectJobParams.getShardingItem();
//        List<TDefaultCard> defaultCardList = null;//defaultCardMapper.selectForCopyToFeature(startDateStr, DateUtil.getNowDateByFormat(DateUtil.PATTERN_ALL), selectJobParams.getSize(), selectJobParams.getShardingTotal(), selectJobParams.getShardingItem());
//        if(CollectionUtils.isEmpty(defaultCardList)){
//            log.warn("=========reSetCardFeatureUidJob,未查询到需要处理的数据");
//            return;
//        }
//        List<CardFeature> updCardFeatureList = Lists.newArrayList();
//        List<CardFeature> insertCardFeatureList = Lists.newArrayList();
//        defaultCardList.forEach(defaultCard ->{
//            String featureKey = featureKeyUtil.getReapyFeatureKey(BusinessTypeEnum.valueOf(defaultCard.getBizType()),
//                    SystemNoCode.HB.name().equals(defaultCard.getSystemNo()) ? Function.BALANCE_TRANSFER : Function.valueOf(defaultCard.getSystemNo()), null, null);
//            List<CardFeature> cardFeatureList = cardFeatureService.getByUidAndFeatureKey(defaultCard.getUid(), featureKey, null);
//            if(CollectionUtils.isEmpty(cardFeatureList)){
//                insertCardFeatureList.add(CardFeature.builder().uid(defaultCard.getUid()).cardId(defaultCard.getCardId()).featureKey(featureKey).featureValue(Boolean.TRUE.toString()).build());
//            } else {
//                List<CardFeature> cardFeatureTrueList = cardFeatureList.stream().filter(item -> Boolean.TRUE.toString().equals(item.getFeatureValue())).collect(Collectors.toList());
//                //存在为true的featurekey，
//                if(CollectionUtils.isNotEmpty(cardFeatureTrueList)){
//                    String spCardId = null;
//                    CardFeature cardFeature = cardFeatureTrueList.stream().max(Comparator.comparing(CardFeature::getUpdatedAt)).get();//取最新更新时间的记录
//                    //如果default的cardid和featurekey的cardid不同，且featurekey更新时间比default时间早，更新featurekey数据为false。
//                    if(!cardFeature.getCardId().equals(defaultCard.getCardId()) && cardFeature.getUpdatedAt().before(defaultCard.getUpdatedAt())){
//                        updCardFeatureList.add(CardFeature.builder().cardId(cardFeature.getCardId()).featureKey(featureKey).featureValue(Boolean.FALSE.toString()).build());
//                        //如果default的cardid同key已存在记录，更新为true，不存在则插入。
//                        if(cardFeatureList.stream().anyMatch(item -> item.getCardId().equals(defaultCard.getCardId()))){
//                            spCardId = defaultCard.getCardId();
//                            updCardFeatureList.add(CardFeature.builder().cardId(defaultCard.getCardId()).featureKey(featureKey).featureValue(Boolean.TRUE.toString()).build());
//                        }else{
//                            insertCardFeatureList.add(CardFeature.builder().uid(defaultCard.getUid()).cardId(defaultCard.getCardId()).featureKey(featureKey).featureValue(Boolean.TRUE.toString()).build());
//
//                        }
//                    }
//                    //其他的置为false
//                    if(cardFeatureTrueList.size() > 1){
//                        cardFeatureList.removeIf(item -> item.getId().equals(cardFeature.getId()));
//                        if(StringUtils.isNotBlank(spCardId)){
//                            String finalSpCardId = spCardId;
//                            cardFeatureList.removeIf(item -> item.getCardId().equals(finalSpCardId));
//                        }
//                        cardFeatureList.forEach(item ->{
//                            updCardFeatureList.add(CardFeature.builder().cardId(item.getCardId()).featureKey(featureKey).featureValue(Boolean.FALSE.toString()).build());
//                        });
//                    }
//                } else {
//                    //如果default的cardid同key已存在记录，更新为true，不存在则插入。
//                    if(cardFeatureList.stream().anyMatch(item -> item.getCardId().equals(defaultCard.getCardId()))){
//                        updCardFeatureList.add(CardFeature.builder().cardId(defaultCard.getCardId()).featureKey(featureKey).featureValue(Boolean.TRUE.toString()).build());
//                    }else{
//                        insertCardFeatureList.add(CardFeature.builder().uid(defaultCard.getUid()).cardId(defaultCard.getCardId()).featureKey(featureKey).featureValue(Boolean.TRUE.toString()).build());
//                    }
//                }
//
//            }
//        });
//        try {
//            cardFeatureService.bindDefaultCard(updCardFeatureList,insertCardFeatureList);
//            Date updatedAt = defaultCardList.stream().max(Comparator.comparing(TDefaultCard::getUpdatedAt)).get().getUpdatedAt();
//            redisService.setString(redisKey,DateUtil.toLongDateString(updatedAt),24);
//        } catch (Exception e){
//            log.error("reSetCardFeatureUidJob执行异常:{}",e.getMessage());
//        }
    }

    private String getStartDate(String redisKey, String startDate) {
        return StringUtils.isNotEmpty(redisService.getString(redisKey)) ? redisService.getString(redisKey) : startDate;
    }


    @Data
    protected static class SelectJobParams {
        private String startUpdDate;
        private Integer size;
        // 总分片数
        private Integer shardingTotal;
        // 当前分片
        private Integer shardingItem;
    }
}
