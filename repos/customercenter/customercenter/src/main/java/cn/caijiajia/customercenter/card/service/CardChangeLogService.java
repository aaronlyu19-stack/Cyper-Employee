package cn.caijiajia.customercenter.card.service;

import cn.caijiajia.customercenter.base.enums.CardChangeSceneEnum;
import cn.caijiajia.customercenter.base.enums.CardChangeStatusEnum;
import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.msg.UserCloseMsg;
import cn.caijiajia.customercenter.base.req.card.CardMobileUpdateReq;
import cn.caijiajia.customercenter.base.req.card.CardPutReq;
import cn.caijiajia.customercenter.base.req.card.DefaultCardSetReq;
import cn.caijiajia.customercenter.base.req.card.RemoveBindRelationReq;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.po.CardChangeLog;
import cn.caijiajia.customercenter.card.repository.CardChangeLogRepo;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.hutool.core.bean.BeanUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;

/**
 * card_change_log表/卡变更记录log数据处理service
 *
 * @author 黄昊
 * @date 2024/5/10 3:52 PM
 */
@Service
public class CardChangeLogService {

    @Resource
    private CardChangeLogRepo cardChangeLogRepo;

    @Resource
    private CardRepo cardRepo;

    /**
     * 插入删除操作的记录
     *
     * @param card 卡信息
     */
    public void insertCardDeleteChangeLog(Card card) {
        CardChangeLog cardChangeLog = new CardChangeLog();
        cardChangeLogBaseInfo(cardChangeLog, card, UUID.randomUUID().toString());
        cardChangeLog.setUid(card.getUid());
        cardChangeLog.setChangeType(CardChangeTypeEnum.CARD_DELETE.name());
        cardChangeLog.setChangeScene(CardChangeSceneEnum.TEST_BEACON_DELETE.name());
        cardChangeLog.setReason(CardChangeSceneEnum.TEST_BEACON_DELETE.getDesc());
        cardChangeLog.setChangeSource(ParameterThreadLocal.getRequester());
        cardChangeLog.setChangeStatus(CardChangeStatusEnum.SUCCESS.name());
        cardChangeLogRepo.insertCardChangeLog(cardChangeLog);
    }

    /**
     * 插入手机号变更记录
     *
     * @param cardMobileUpdateReq 包含更新卡信息请求数据的对象
     * @param card                包含当前卡信息的对象
     * @param count               操作计数，用于判断变更状态（成功或失败）
     */
    public void insertMobileChangeLog(CardMobileUpdateReq cardMobileUpdateReq, Card card, Integer count) {
        CardChangeLog cardChangeLog = new CardChangeLog();
        cardChangeLogBaseInfo(cardChangeLog, card, cardMobileUpdateReq.getBizSerial());
        cardChangeLog.setUid(cardMobileUpdateReq.getUid());
        cardChangeLog.setOldMobile(card.getMobile());
        cardChangeLog.setNewMobile(cardMobileUpdateReq.getMobile());
        cardChangeLog.setChangeType(CardChangeTypeEnum.CHANGE_MOBILE.name());
        cardChangeLog.setChangeScene(cardMobileUpdateReq.getScene().name());
        cardChangeLog.setReason(cardMobileUpdateReq.getReason());
        cardChangeLog.setChangeStatus(0 < count ? CardChangeStatusEnum.SUCCESS.name() : CardChangeStatusEnum.FAIL.name());
        cardChangeLog.setChangeSource(ParameterThreadLocal.getRequester());
        cardChangeLogRepo.insertCardChangeLog(cardChangeLog);
    }


    /**
     * 卡变更记录的基础信息。
     *
     * @param cardChangeLog 卡变更日志对象，用于记录变更信息。
     * @param card          卡对象，包含卡的相关信息，如客户编号、卡ID、卡号和卡类型。
     * @param bizSerial     变更业务的序列号，用于标识具体的变更操作。
     */
    private void cardChangeLogBaseInfo(CardChangeLog cardChangeLog, Card card, String bizSerial) {
        cardChangeLog.setCustomerNo(card.getCustomerNo());
        cardChangeLog.setChangeSerial(bizSerial);
        cardChangeLog.setCardId(card.getCardId());
        cardChangeLog.setCardNo(card.getCardNo());
        cardChangeLog.setCardType(card.getCardType());
    }


    /**
     * 插入by cardid 更新卡信息的操作记录
     *
     * @param cardPutReq 更新后的卡信息
     * @param card       当前要变更的卡信息
     */
    public void insertCardChangeLog(CardPutReq cardPutReq, Card card, boolean existCard, boolean channelNotChange) {
        String changeType = cardPutReq.getOperationType().name();
        if (existCard && changeType.equals(CardChangeTypeEnum.BIND.name())) {
            if (channelNotChange) {
                changeType = CardChangeTypeEnum.CARD_VERIFY.name();
            } else {
                changeType = CardChangeTypeEnum.ADD_BIND_CHANNEL.name();
            }
        }
        CardChangeLog cardChangeLog = new CardChangeLog();
        cardChangeLogBaseInfo(cardChangeLog, card, cardPutReq.getBizSerial());
        cardChangeLog.setUid(cardPutReq.getUid());
        cardChangeLog.setReason(cardPutReq.getReason());
        cardChangeLog.setChangeType(changeType);
        cardChangeLog.setChangeScene(cardPutReq.getScene().name());
        cardChangeLog.setChangeStatus(CardChangeStatusEnum.SUCCESS.name());
        cardChangeLog.setChangeChannel(cardPutReq.getBindChannel());
        cardChangeLog.setChangeSource(cardPutReq.getDataSource());
        if(Objects.nonNull(card.getCreatedAt())){
            cardChangeLog.setCreatedAt(card.getCreatedAt());
        }
        cardChangeLogRepo.insertCardChangeLog(cardChangeLog);
    }

    /**
     * 插入创建卡失败变更日志
     *
     * @param cardPutReq  设置卡请求对象
     * @param checkResult 校验结果
     */
    public void insertCreateFailChangeLog(CardPutReq cardPutReq, CodeEnum checkResult) {
        CardChangeLog cardChangeLog = new CardChangeLog();
        BeanUtil.copyProperties(cardPutReq, cardChangeLog);
        cardChangeLog.setChangeStatus(CardChangeStatusEnum.FAIL.name());
        cardChangeLog.setUid(cardPutReq.getUid());
        cardChangeLog.setChangeChannel(cardPutReq.getBindChannel());
        cardChangeLog.setReason(checkResult.getDesc());
        cardChangeLog.setChangeType(cardPutReq.getOperationType().name());
        cardChangeLog.setChangeScene(cardPutReq.getScene().name());
        cardChangeLog.setChangeSerial(cardPutReq.getBizSerial());
        cardChangeLog.setChangeSource(cardPutReq.getDataSource());
        cardChangeLogRepo.insertCardChangeLog(cardChangeLog);
    }


    /**
     * 记录卡片操作失败的信息变更日志。
     *
     * @param cardPutReq  包含卡片操作请求信息的对象，例如放置卡片时的请求信息。
     * @param card        包含卡片基本信息的对象，例如卡片的ID、类型等。
     * @param checkResult 表示操作失败的原因，从CodeEnum枚举中获取描述信息。
     */
    public void insertFailChangeLog(String cardId, CardPutReq cardPutReq, Card card, CodeEnum checkResult) {
        CardChangeLog cardChangeLog = new CardChangeLog();
        cardChangeLog.setCustomerNo(Objects.nonNull(card) ? card.getCustomerNo() : "");
        cardChangeLog.setCardId(cardId);
        cardChangeLog.setCardNo(cardPutReq.getCardNo());
        cardChangeLog.setCardType(Objects.nonNull(cardPutReq.getCardType()) ? cardPutReq.getCardType().name() : "");
        cardChangeLog.setChangeSerial(cardPutReq.getBizSerial());
        cardChangeLog.setUid(cardPutReq.getUid());
        cardChangeLog.setReason(checkResult.getDesc());
        cardChangeLog.setChangeType(cardPutReq.getOperationType().name());
        cardChangeLog.setChangeScene(cardPutReq.getScene().name());
        cardChangeLog.setChangeStatus(CardChangeStatusEnum.FAIL.name());
        cardChangeLog.setChangeChannel(cardPutReq.getBindChannel());
        cardChangeLogRepo.insertCardChangeLog(cardChangeLog);
    }


    /**
     * 用户注销删除卡操作记录信息
     *
     * @param card 删除的卡信息
     * @param msg  用户注销消息
     */
    public void accountCloseCardDeleteChangeLog(Card card, UserCloseMsg msg) {
        CardChangeLog cardChangeLog = new CardChangeLog();
        cardChangeLog.setUid(card.getUid());
        cardChangeLog.setCardId(card.getCardId());
        cardChangeLog.setCardNo(card.getCardNo());
        cardChangeLog.setCardType(card.getCardType());
        cardChangeLog.setCustomerNo(card.getCustomerNo());
        cardChangeLog.setChangeScene(StringUtils.isBlank(msg.getScene()) ? CardChangeSceneEnum.ACCOUNT_CLOSE_DELETE.name() : msg.getScene());
        cardChangeLog.setReason(msg.getReason());
        cardChangeLog.setChangeType(CardChangeSceneEnum.ACCOUNT_CLOSE_DELETE.name());
        cardChangeLog.setChangeSerial(msg.getBizSerial());
        cardChangeLog.setChangeStatus(CodeEnum.SUCCESS.name());
        cardChangeLogRepo.save(cardChangeLog);
    }


    /**
     * 删除未实名卡信息
     *
     * @param operatorUid 操作人uid
     * @param card        需要删除的卡信息
     */
    public void deleteUnRealNameCardInfo(String operatorUid, Card card) {
        // 删除卡片
        cardRepo.delete(card.getId());
        CardChangeLog cardChangeLog = new CardChangeLog();
        cardChangeLog.setUid(card.getUid());
        cardChangeLog.setCardId(card.getCardId());
        cardChangeLog.setCardNo(card.getCardNo());
        cardChangeLog.setCardType(card.getCardType());
        cardChangeLog.setChangeScene(CardChangeSceneEnum.PDPA_DELETE.name());
        cardChangeLog.setReason(CardChangeSceneEnum.PDPA_DELETE.getDesc());
        cardChangeLog.setChangeStatus(CardChangeStatusEnum.SUCCESS.name());
        cardChangeLog.setChangeType(CardChangeSceneEnum.PDPA_DELETE.name());
        // 设置删除操作的序列号（使用操作者的UID）
        cardChangeLog.setChangeSerial(operatorUid);
        // 保存删除记录
        cardChangeLogRepo.save(cardChangeLog);
    }

    /**
     * 插入卡实名变更记录
     *
     * @param customerNo 客户号
     * @param card       卡信息
     */
    public void insertCardRealNameLog(String customerNo, Card card) {
        CardChangeLog cardChangeLog = new CardChangeLog();
        cardChangeLog.setUid(card.getUid());
        cardChangeLog.setCardId(card.getCardId());
        cardChangeLog.setCardNo(card.getCardNo());
        cardChangeLog.setCardType(card.getCardType());
        cardChangeLog.setCustomerNo(customerNo);
        cardChangeLog.setChangeScene(CardChangeSceneEnum.CARD_REAL_NAME.name());
        cardChangeLog.setReason(CardChangeSceneEnum.CARD_REAL_NAME.getDesc());
        cardChangeLog.setChangeStatus(CardChangeStatusEnum.SUCCESS.name());
        cardChangeLog.setChangeType(CardChangeSceneEnum.CARD_REAL_NAME.name());
        cardChangeLogRepo.save(cardChangeLog);
    }

    /**
     * 默认卡设置失败变更log
     *
     * @param req         默认卡设置req
     * @param checkResult 校验不通过原因
     */
    public void setDefaultCardFailChangeLog(DefaultCardSetReq req, CodeEnum checkResult, String changeStatus) {
        CardChangeLog cardChangeLog = new CardChangeLog();
        cardChangeLog.setCardId(req.getCardId());
        cardChangeLog.setChangeSerial(req.getBizSerial());
        cardChangeLog.setUid(req.getUid());
        cardChangeLog.setReason(checkResult.getDesc());
        cardChangeLog.setChangeType(CardChangeTypeEnum.DEFAULT_CARD_SET.name());
        cardChangeLog.setChangeScene(req.getScene().name());
        cardChangeLog.setChangeStatus(changeStatus);
        cardChangeLog.setAssetBank(req.getAssetBank());
        cardChangeLog.setAssetId(req.getAssetId());
        cardChangeLog.setBusinessType(req.getBusinessType());
        cardChangeLog.setAssetDefaultCard(req.getAssetDefaultCard());
        cardChangeLog.setBusinessDefaultCard(req.getBusinessDefaultCard());
        cardChangeLogRepo.insertCardChangeLog(cardChangeLog);
    }

    /**
     * 移除绑定渠道关系log
     *
     * @param req 移除绑定渠道参数
     */
    public void removeCardBindRelationsLog(RemoveBindRelationReq req, String cardId, String type) {
        CardChangeLog cardChangeLog = new CardChangeLog();
        cardChangeLog.setUid(req.getUid());
        cardChangeLog.setCardId(cardId);
        cardChangeLog.setChangeType(type);
        cardChangeLog.setChangeSource(req.getChannel());
        cardChangeLog.setReason(req.getReason());
        cardChangeLog.setChangeScene(req.getScene().name());
        cardChangeLog.setAssetBank(req.getAssetBank());
        cardChangeLog.setAssetId(req.getAssetId());
        cardChangeLog.setChangeChannel(req.getBindChannel());
        cardChangeLog.setCreatedAt(new Date());
        cardChangeLog.setUpdatedAt(new Date());
        cardChangeLogRepo.save(cardChangeLog);
    }

}
