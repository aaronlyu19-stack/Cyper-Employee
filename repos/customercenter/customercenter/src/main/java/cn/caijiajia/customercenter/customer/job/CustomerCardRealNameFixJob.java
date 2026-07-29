package cn.caijiajia.customercenter.customer.job;

import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.customercenter.card.service.CardChangeLogService;
import cn.caijiajia.customercenter.card.service.CardService;
import cn.caijiajia.customercenter.customer.bo.CardRealNameQueryConfig;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 功能: 客户中心刷新实名卡信息
 *
 * @author 刘豪
 * @date 2025/9/23
 */
@JobInfo
@Slf4j
public class CustomerCardRealNameFixJob extends JobExecutor {

    @Resource
    private CustomerConfigs customerConfigs;

    @Autowired
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Autowired
    private CardRepo cardRepo;

    @Resource
    private RedisOperationHelper redisOperationHelper;

    @Autowired
    private CardService cardService;

    @Autowired
    private CardChangeLogService cardChangeLogService;
    
    public static final String CUSTOMER_CARD_REAL_NAME_MIN_ID = "customerCardRealNameFix::minId";



    /**
     * 执行任务
     *
     * @param externalData 外部数据,
     *                     格式：{"phoneType":"PHONE_TYPE_CONTACTS_1","dataNum":500}
     * @return {@link JobResult}
     */
    @Override
    public JobResult execute(String externalData) {
        // 1. 解析外部数据
        CardRealNameQueryConfig cardRealNameQueryConfig = customerConfigs.getCardRealNameQueryConfig();
        if (cardRealNameQueryConfig.isJobClose()) {
            return JobResult.success();
        }

        String lastIdStr =redisOperationHelper.get(CUSTOMER_CARD_REAL_NAME_MIN_ID);
        if (StringUtils.isNotBlank(lastIdStr)) {
            cardRealNameQueryConfig.setMinId(Integer.parseInt(lastIdStr));
        }

        // 2. 执行数据
        List<Card> cardInfos = cardRepo.getUnRealCard(cardRealNameQueryConfig.getMinId(),
                cardRealNameQueryConfig.getPageSize(),
                cardRealNameQueryConfig.getFromDate(),
                cardRealNameQueryConfig.getToDate());
        log.info("实名卡处理待处理卡数：{} ", cardInfos.size());
        if (!cardInfos.isEmpty()) {
            log.info("第一个实名卡处理要处理的用户是{},实名卡ID是{}", cardInfos.get(0).getUid(), cardInfos.get(0).getCardId());
            redisOperationHelper.set(CUSTOMER_CARD_REAL_NAME_MIN_ID,
                    String.valueOf(cardInfos.get(cardInfos.size() - 1).getId()), cardRealNameQueryConfig.getRedisTimeOut(), TimeUnit.MINUTES);
        }
        for (Card card : cardInfos) {
            handleCardRealNameCustomer(card);
        }
        return JobResult.success();
    }


    /**
     * 处理实名卡客户信息
     * <p>
     * 该方法用于处理实名卡客户的验证和信息更新逻辑。首先查询客户信息，
     * 然后验证客户是否满足实名认证条件，如果满足则更新卡片信息。
     *
     * @param card 卡片对象，包含用户ID和证件号码等信息
     */
    public void handleCardRealNameCustomer(Card card) {
        // 查询客户信息
        CustomerMainInfo customerInfo = customerMainInfoRepo.findOneByUid(card.getUid());
        // 验证客户信息是否有效：客户存在、已实名认证、状态为激活、证件号码匹配
        if (customerInfo == null || !customerInfo.hasRealName() || !customerInfo.getStatus().equals("ACTIVE")
                || !customerInfo.getCertificateNo().equalsIgnoreCase(card.getCertificateNo())) {
            return;
        }
         // 更新卡片信息
        updateCardInfo(card, customerInfo);
    }



    /**
     * 更新卡片信息
     *
     * @param card 卡片对象，包含需要更新的卡片信息
     * @param customerInfo 客户主要信息，用于获取客户编号等信息
     */
    private void updateCardInfo(Card card, CustomerMainInfo customerInfo) {
        // 修改数据
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getId, card.getId())
                .andEqual(Card::getUpdatedAt, card.getUpdatedAt());
        card.setCustomerNo(customerInfo.getCustomerNo());
        card.setOwner(true);
        card.setUpdatedAt(new Date());
        try {
            // 执行更新操作，如果更新成功则记录变更日志
            if (cardRepo.update(card, condition) == 1) {
                log.info("实名卡处理客户{}，cardId:{}", card.getUid(), card.getCardId());
                // 插入卡实名变更记录
                cardChangeLogService.insertCardRealNameLog(customerInfo.getCustomerNo(), card);
            }
        } catch (Exception e) {
            log.error("实名卡更新失败，uid={},cardId={}", card.getUid(), card.getCardId(), e);
        }
    }


}
