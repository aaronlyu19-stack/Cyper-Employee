package cn.caijiajia.customercenter.card.service;

import cn.caijiajia.customercenter.base.bo.CardBindRelationBo;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.constant.CustomerConstant;
import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.msg.AddCardBindChannelMsg;
import cn.caijiajia.customercenter.base.msg.BindAndPreBindCardMsg;
import cn.caijiajia.customercenter.base.msg.RemoveCardBindChannelMsg;
import cn.caijiajia.customercenter.base.msg.UserCloseMsg;
import cn.caijiajia.customercenter.base.req.card.*;
import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.base.resp.CardDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.resp.card.DefaultCardQueryResp;
import cn.caijiajia.customercenter.base.service.TransactionWorker;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.base.vo.CardBindLogBo;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.customercenter.card.bo.BindChannelsSendMsgParamsBo;
import cn.caijiajia.customercenter.card.bo.PutCardResultBo;
import cn.caijiajia.customercenter.card.bo.QueryCardParamsBo;
import cn.caijiajia.customercenter.card.configuration.CardConfigs;
import cn.caijiajia.customercenter.card.po.*;
import cn.caijiajia.customercenter.card.producer.CardEventBuilder;
import cn.caijiajia.customercenter.card.producer.CardProducer;
import cn.caijiajia.customercenter.card.repository.*;
import cn.caijiajia.customercenter.customer.bo.CustomerCardRealNameDto;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.service.ICustomerContactCollectionService;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 卡相关操作 service
 *
 * @author 黄昊
 * @date 2024/4/29 5:01 PM
 */
@Service
@Slf4j
public class CardService {
    private static final String SPLIT_TAG = ",";
    @Resource
    private CardRepo cardRepo;
    @Resource
    private CardBinRepo cardBinRepo;
    @Resource
    private CardChangeLogRepo cardChangeLogRepo;
    @Resource
    private CardBackupRepo cardBackupRepo;
    @Resource
    private DataSourceTransactionManager transactionManager0;
    @Resource
    private CardConfigs configs;
    @Resource
    private CardBinService cardBinService;
    @Resource
    private CardProducer cardProducer;
    @Resource
    private ICustomerMainService customerMainService;
    @Resource
    private ICustomerContactCollectionService customerContactCollectionService;
    @Resource
    private CardBindRelationRepo cardBindRelationRepo;
    @Resource
    private CardChannelRepo cardChannelRepo;
    @Resource
    private CardBusinessRepo cardBusinessRepo;
    @Resource
    private CardChangeLogService cardChangeLogService;
    @Resource
    private ModelMapper modelMapper;
    @Resource
    private CardSignContractLogRepo cardSignContractLogRepo;

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private UserFeignClient userFeignClient;

    @Resource
    private CommonConfigs commonConfigs;

    @Resource
    private CustomerProducer customerProducer;

    public static final String CARD_OPERATE_KEY = "CARD_LOCK:";

    private static final String ASSET_SELF = "SELF";

    /**
     * 提供添加或更新卡信息的功能
     *
     * @param req 包含卡信息请求参数的对象，如卡号、用户ID等。
     * @return 返回一个包含操作结果的响应对象，其中cardId为操作后的卡ID。
     */
    public ResponseData<CardPutResp> create(CardPutReq req) {

        distributedLock.lock(CARD_OPERATE_KEY + req.getUid() + req.getCardNo());
        try {
            // putCard参数校验
            CodeEnum checkResult = putCardParamsCheck(req);
            if (Objects.nonNull(checkResult)) {
                cardChangeLogService.insertCreateFailChangeLog(req, checkResult);
                return ResponseUtil.fail(checkResult);
            }
            CardBin cardBin;
            Integer isCqxdOrZhx = commonConfigs.getIsCqxdOrZhx();
            if (isCqxdOrZhx == 1) {
                CardBin carbinDefault = new CardBin();
                carbinDefault.setCardBin("-");
                carbinDefault.setLength(req.getCardNo().length());
                carbinDefault.setDataSource("system");
                cardBin = carbinDefault;
            } else {
                // 获取卡片BIN信息
                cardBin = cardBinService.getCardBin(req.getCardNo(), req.getCardType().name(), true);
            }

            if (Objects.isNull(cardBin)) {
                cardChangeLogService.insertCreateFailChangeLog(req, CodeEnum.ERR_CARD_NO_INVALID);
                return ResponseUtil.fail(CodeEnum.ERR_CARD_NO_INVALID);
            }

            // 根据卡号和用户ID查询卡信息
            Card card = cardRepo.getCardByCardNo(req.getCardNo(), req.getUid());

            // 处理初始化绑定
            PutCardResultBo putCardResult = dealPutCard(req, cardBin, card);
            if (!CodeEnum.SUCCESS.equals(putCardResult.getResultCode())) {
                cardChangeLogService.insertCreateFailChangeLog(req, putCardResult.getResultCode());
                return ResponseUtil.fail(putCardResult.getResultCode());
            }
            return ResponseUtil.success(CardPutResp.builder()
                    .cardId(putCardResult.getCardId())
                    .build());
        } finally {
            distributedLock.unlock(CARD_OPERATE_KEY + req.getUid() + req.getCardNo());
        }

    }


    /**
     * 更新卡片信息。
     *
     * @param cardId 卡号，用于查询卡片信息。
     * @param req    包含要更新的卡片信息请求体。
     * @return 返回操作结果， SUCCESS 代表更新成功
     */
    public ResponseData<String> updateCardByCardId(String cardId, CardPutReq req) {
        Card card = cardRepo.getCardByCardId(cardId);

        // 数据校验
        CodeEnum checkResult = updateCardParamsCheck(card, req);
        if (Objects.nonNull(checkResult)) {
            // 落入操作失败记录
            cardChangeLogService.insertFailChangeLog(cardId, req, card, checkResult);
            return ResponseUtil.fail(checkResult);
        }

        // 处理卡信息更新
        CodeEnum updateCardResult = atomUpdateCardInfo(card, req);
        if (!CodeEnum.SUCCESS.equals(updateCardResult)) {
            return ResponseUtil.fail(updateCardResult);
        }

        // 发送新增/删除渠道的消息
        sendBindChannelsChangeMsg(req.getOperationType(), req.getBindChannel(), req.getDataSource(), card);


        return ResponseUtil.success(CodeEnum.SUCCESS.name());
    }

    /**
     * 设置默认卡 绑定/解绑
     *
     * @param req 默认卡设置
     * @return 默认卡设置结果
     */
    public ResponseData<String> setDefaultCard(DefaultCardSetReq req) {

        // 参数校验
        CodeEnum checkResult = setDefaultCardParamsCheck(req);
        if (Objects.nonNull(checkResult)) {
            // 落入操作失败记录
            cardChangeLogService.setDefaultCardFailChangeLog(req, checkResult, CardChangeStatusEnum.FAIL.name());
            return ResponseUtil.fail(checkResult);
        }

        CodeEnum result = atomSetDefaultCard(req);

        // 插入操作记录
        String changeStatus = CodeEnum.SUCCESS.equals(result) ? CardChangeStatusEnum.SUCCESS.name() : CardChangeStatusEnum.FAIL.name();
        cardChangeLogService.setDefaultCardFailChangeLog(req, result, changeStatus);

        if (!CodeEnum.SUCCESS.equals(result)) {
            return ResponseUtil.fail(result);
        }
        // todo 发送默认卡设置消息
        return ResponseUtil.success(CodeEnum.SUCCESS.name());
    }


    /**
     * 解绑卡绑定关系
     *
     * @param req 解绑卡绑定关系（此接口只做解绑）
     * @return 解绑卡绑定关系结果
     */
    public ResponseData<String> removeBindRelation(RemoveBindRelationReq req) {

        if (CollectionUtils.isEmpty(req.getBindRelations())) {
            return ResponseUtil.success();
        }
        // 参数校验
        CodeEnum checkResult = removeBindRelationParamsCheck(req);
        if (Objects.nonNull(checkResult)) {
            // 落入操作失败记录
            return ResponseUtil.fail(checkResult);
        }

        // 绑定关系移除处理
        req.getBindRelations().forEach(bindRelationEnums -> {
            if (BindRelationEnums.BIND_CHANNEL.equals(bindRelationEnums)) {
                // 移除卡绑定渠道关系
                removeCardChannel(req);
            } else if (BindRelationEnums.BIND_ASSET.equals(bindRelationEnums)) {
                // 移除卡资方默认卡关系
                removeCardBindRelations(req);
            } else if (BindRelationEnums.BIND_BUSINESS.equals(bindRelationEnums)) {
                // 移除卡-业务默认卡关系
                removeCardBusiness(req);
            }
        });
        return ResponseUtil.success();
    }

    /**
     * 移除卡-业务默认卡关系
     *
     * @param req 移除绑定关系请求
     */
    private void removeCardBusiness(RemoveBindRelationReq req) {
        List<CardBusiness> cardBusinesses;
        if (BooleanUtils.isTrue(req.getRemoveAll())) {
            cardBusinesses = cardBusinessRepo.getCardBusinessList(req.getUid());
        } else {
            cardBusinesses = cardBusinessRepo.getCardBusinessListWithNull(req.getUid(), req.getBindChannel(), req.getBusinessType());
        }
        if (CollectionUtils.isEmpty(cardBusinesses)) {
            return;
        }
        cardBusinesses.forEach(cardBusiness -> {
            cardBusiness.setDefaultCard(false);
            cardBusiness.setUpdatedAt(new Date());
            cardBusinessRepo.updateByPrimaryKey(cardBusiness);

            // 插入操作记录
            cardChangeLogService.removeCardBindRelationsLog(req, cardBusiness.getCardId(), CardChangeTypeEnum.DEFAULT_CARD_SET.name());
        });
    }

    /**
     * 移除卡-资方默认卡关系
     *
     * @param req 移除绑定关系请求
     */
    private void removeCardBindRelations(RemoveBindRelationReq req) {
        List<CardBindRelation> cardBindRelations;
        if (BooleanUtils.isTrue(req.getRemoveAll())) {
            cardBindRelations = cardBindRelationRepo.getCardBindRelations(req.getUid());
        } else {
            cardBindRelations = cardBindRelationRepo.getCardBindRelationsWithNull(req.getUid(), req.getAssetBank(), req.getAssetId(), req.getBindChannel());
        }
        if (CollectionUtils.isEmpty(cardBindRelations)) {
            return;
        }
        cardBindRelations.forEach(cardBindRelation -> {
            cardBindRelation.setDefaultCard(false);
            cardBindRelation.setUpdatedAt(new Date());
            cardBindRelationRepo.updateByPrimaryKey(cardBindRelation);

            // 插入操作记录
            cardChangeLogService.removeCardBindRelationsLog(req, cardBindRelation.getCardId(), CardChangeTypeEnum.DEFAULT_CARD_SET.name());
        });
    }

    /**
     * 移除卡绑定渠道关系
     *
     * @param req 移除绑定关系请求参数
     */
    private void removeCardChannel(RemoveBindRelationReq req) {
        List<CardChannel> cardChannels;
        if (BooleanUtils.isTrue(req.getRemoveAll())) {
            cardChannels = cardChannelRepo.getCards(req.getUid());
        } else {
            cardChannels = cardChannelRepo.getCards(req.getUid(), req.getBindChannel());
        }
        if (CollectionUtils.isEmpty(cardChannels)) {
            return;
        }
        cardChannels.forEach(cardChannel -> {
            cardChannel.setValid(false);
            cardChannel.setUpdatedAt(new Date());
            cardChannelRepo.updateByPrimaryKey(cardChannel);

            // 插入操作记录
            cardChangeLogService.removeCardBindRelationsLog(req, cardChannel.getCardId(), CardChangeTypeEnum.REMOVE_BIND_CHANNEL.name());
        });
    }

    /**
     * 移除绑定关系请求参数校验
     *
     * @param req 移除绑定关系请求参数
     */
    private CodeEnum removeBindRelationParamsCheck(RemoveBindRelationReq req) {

        // 如果是移除所有，则直接跳过校验
        if (BooleanUtils.isTrue(req.getRemoveAll())) {
            return null;
        }
        List<BindRelationEnums> bindRelations = req.getBindRelations();
        // 移除卡绑定渠道关系参数缺失
        if (bindRelations.contains(BindRelationEnums.BIND_CHANNEL) && StringUtils.isBlank(req.getBindChannel())) {
            return CodeEnum.REMOVE_BIND_RELATION_CHANNEL_DEFICIENCY_ERR;
        }
        // 移除卡资方默认卡关系参数缺失
        if (bindRelations.contains(BindRelationEnums.BIND_ASSET) && StringUtils.isBlank(req.getAssetBank())) {
            return CodeEnum.REMOVE_BIND_RELATION_ASSET_DEFICIENCY_ERR;
        }
        // 移除业务默认卡关系参数缺失
        if (bindRelations.contains(BindRelationEnums.BIND_BUSINESS) && StringUtils.isBlank(req.getBusinessType())) {
            return CodeEnum.REMOVE_BIND_RELATION_BUSINESS_DEFICIENCY_ERR;
        }
        return null;
    }

    /**
     * 处理默认卡设置
     *
     * @param req 默认卡设置信息
     */
    private CodeEnum atomSetDefaultCard(DefaultCardSetReq req) {
        boolean handleResult = new TransactionWorker() {
            @Override
            public void execute(Object t) {

                if (StringUtils.isNotBlank(req.getAssetBank())) {
                    // 更换资方默认卡，将原有的资方默认卡设置为false,插入新的默认卡
                    saveCardBindAssetRelation(req);
                }
                if (StringUtils.isNotBlank(req.getBusinessType())) {
                    // 更换业务默认卡，将原有的默认卡设置为false,插入新的默认卡
                    saveCardBusinessRelation(req);
                }
            }
        }.transactionWithResult(transactionManager0, null);
        if (!handleResult) {
            return CodeEnum.PUT_CARD_UPDATE_ERR;
        }
        return CodeEnum.SUCCESS;
    }

    /**
     * 默认卡设置参数校验
     *
     * @param req 需要设置的默认卡信息
     * @return 校验结果
     */
    private CodeEnum setDefaultCardParamsCheck(DefaultCardSetReq req) {

        if (Objects.nonNull(req.getAssetDefaultCard()) && (StringUtils.isBlank(req.getAssetBank()) || StringUtils.isBlank(req.getAssetId()))) {
            return CodeEnum.DEFAULT_CARD_SET_PARAMS_DEFICIENCY_ERR;
        }
        if (Objects.nonNull(req.getBusinessDefaultCard()) && StringUtils.isBlank(req.getBusinessType())) {
            return CodeEnum.DEFAULT_CARD_SET_PARAMS_DEFICIENCY_ERR;
        }
        return null;
    }

    /**
     * 根据卡ID获取卡信息
     *
     * @param cardId 卡的唯一标识符
     * @return 返回卡信息的响应对象，如果找不到卡信息则返回空的响应对象
     */
    public CardWrapperResp getCardByCardId(String cardId) {

        // 根据cardid查询卡数据
        Card card = cardRepo.getCardByCardId(cardId);
        if (Objects.isNull(card)) {
            return null;
        }

        // 根据card信息查询卡BIN信息
        CardBin cardBin = cardBinRepo.getCardBin(card.getCardBin(), card.getCardNo().length());

        // 查询卡有效的绑定关系信息
        List<CardChannel> cardChannels = cardChannelRepo.getCardChannels(cardId);

        // 根据card，cardin，cardBindRelation信息组装返回的卡详情信息
        return buildCardWrapperResp(card, cardBin, cardChannels);
    }


    /**
     * 根据卡号等信息获取卡片信息
     *
     * @param cardNo     卡号，必填参数。
     * @param uid        用户ID，可为空 ，与customerNo二选一必填
     * @param customerNo 客户号，可为空，与uid二选一必填
     * @param withPre    是否查询预绑卡信息
     * @param withClose  是否查询注销用户卡信息
     * @return 返回卡信息，如果找不到卡片或存在其他错误，则返回相应的错误信息。
     */
    public ResponseData<CardWrapperResp> queryCardByCardNo(String cardNo, String uid, String customerNo, Boolean
            withPre, Boolean withClose) {

        // 如果查询预绑卡，uid和customerNo，必须有一个非空
        if (BooleanUtils.isTrue(withPre) && StringUtils.isBlank(uid)) {
            return ResponseUtil.fail(CodeEnum.QUERY_PARAMS_MISSING_ERR);
        }

        // 查询可用的卡信息
        QueryCardParamsBo queryCardParamsBo = QueryCardParamsBo.builder()
                .cardNo(cardNo)
                .uid(uid)
                .withPre(withPre)
                .customerNo(customerNo)
                .build();
        CardWrapperResp cardWrapperResp = queryAvailableInfo(queryCardParamsBo);
        if (Objects.nonNull(cardWrapperResp)) {
            return ResponseUtil.success(cardWrapperResp);
        }
        // 如果可用卡为空，且要查询注销卡，则查询相关注销卡信息
        if (BooleanUtils.isTrue(withClose)) {
            cardWrapperResp = queryCloseBackupInfo(queryCardParamsBo);
        }
        return ResponseUtil.success(cardWrapperResp);
    }


    /**
     * 更新卡手机号
     *
     * @param req 包含要更新的卡信息和新手机号的请求对象
     * @return 返回操作结果，成功返回true，失败返回false
     */
    public ResponseData<String> updateCardMobile(CardMobileUpdateReq req) {

        // 根据卡id查询卡号
        Card card = cardRepo.getCardByCardId(req.getCardId());
        if (Objects.isNull(card)) {
            // 如果卡不存在，返回对应提示
            return ResponseUtil.fail(CodeEnum.ERR_CARD_NOT_EXISTS);
        }

        // 执行手机号变更
        int count = cardRepo.updateCardMobile(req);

        // 记录手机号变更的操作记录
        cardChangeLogService.insertMobileChangeLog(req, card, count);
        if (count == 0) {
            return ResponseUtil.fail(CodeEnum.ERR_CARD_NOT_EXISTS);
        }
        // 发送卡手机号变更事件
        cardProducer.sendCardEvent(CardEventBuilder.changeCardMobileEvent(req, card));
        // 更新成功，返回成功响应
        return ResponseUtil.success(CodeEnum.SUCCESS.name());
    }

    /**
     * 根据用户ID删除该用户的所有卡信息
     *
     * @param uid 用户唯一标识符。
     * @return 返回操作结果
     */
    public ResponseData<String> deleteAllCardInfoByUid(String uid) {

        // 获取用户的手机号
        UserVo userInfo = userFeignClient.getUserInfo(uid);
        if (!configs.getSafeIdList().contains(userInfo.getMobile())) {
            return ResponseUtil.fail(CodeEnum.ERR_UID_NOT_EXISTS);
        }

        // 根据uid查询对应的卡列表
        List<Card> cards = cardRepo.getCardByUid(uid, null, null, true);
        if (CollectionUtils.isEmpty(cards)) {
            return ResponseUtil.success(CodeEnum.SUCCESS.name());
        }

        // 遍历卡列表，对每张卡进行删除操作
        cards.forEach(card -> {
            //开启事务，避免删除成功，落记录失败
            new TransactionWorker() {
                @Override
                public void execute(Object t) {
                    // 删除卡数据
                    cardRepo.delete(card.getId());

                    // 删除卡对应的绑定渠道信息
                    cardChannelRepo.deleteByCardId(card.getCardId());

                    // 备份卡信息
                    cardBackUp(card, new Date());

                    // 插入删除操作的记录
                    cardChangeLogService.insertCardDeleteChangeLog(card);
                }
            }.transaction(transactionManager0, null);
        });

        // 所有卡信息删除完成后，返回成功
        return ResponseUtil.success(CodeEnum.SUCCESS.name());
    }

    /**
     * 获取用户的绑卡或解绑卡的变更信息。
     *
     * @param uid 用户唯一标识符。
     * @return 返回绑卡或解绑卡的变更记录列表
     */
    public List<CardBindLogBo> getBindOrUnbindInfo(String uid) {

        // 根据用户ID和指定的变更类型查询绑卡/解绑卡的变更记录
        List<CardChangeLog> cardChangeLogs = cardChangeLogRepo.getChangeLogByUidAndTypes(uid, CardChangeTypeEnum.cardBindOrUnbindTypes);
        if (CollectionUtils.isEmpty(cardChangeLogs)) {
            return Collections.emptyList();
        }
        // 遍历变更记录，转换为CardBindLogBo对象
        List<CardBindLogBo> cardBindLogBoList = Lists.newArrayList();
        cardChangeLogs.forEach(cardChangeLog -> cardBindLogBoList.add(CardBindLogBo.builder()
                .changeType(cardChangeLog.getChangeType())
                .createdAt(cardChangeLog.getCreatedAt())
                .changeChannel(cardChangeLog.getChangeChannel())
                .cardNo(cardChangeLog.getCardNo())
                .uid(cardChangeLog.getUid())
                .build()));
        return cardBindLogBoList;
    }

    /**
     * 卡实名-风险通过落入实名信息（填充客户号）
     *
     * @param uid        用户id
     * @param customerNo 该用户的客户号
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class, noRollbackFor = CjjClientException.class)
    public void dealCardRealName(String uid, String customerNo, String certificateNo) {

        if (StringUtils.isBlank(uid) || StringUtils.isBlank(customerNo) || StringUtils.isBlank(certificateNo)) {
            throw new CjjClientException(CodeEnum.CARD_REAL_NAME_PARAMS_DEFICIENCY_ERR.getCode(), CodeEnum.CARD_REAL_NAME_PARAMS_DEFICIENCY_ERR.getDesc());
        }
        // 获取卡列表
        List<Card> cardList = cardRepo.getAllCardByUid(uid);
        if (CollectionUtils.isEmpty(cardList)) {
            return;
        }
        // 处理未实名卡的实名认证逻辑
        unRealNameCardHandle(cardList, uid, customerNo, certificateNo);
        // 处理实名卡的实名认证逻辑
        realNamedCardHandle(cardList, certificateNo);

    }


    /**
     * 处理已实名卡的逻辑，防止客户证件变了，已实名卡还是用的旧的信息，需要处理为未实名
     *
     * @param cardList      需要处理的卡列表
     * @param certificateNo 证件号码，用于实名认证验证
     */
    private void realNamedCardHandle(List<Card> cardList, String certificateNo) {
        // 根据uid查询需要实名的卡列表
        List<Card> handleList = cardList.stream().filter(card -> StringUtils.isNotBlank(card.getCustomerNo())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(handleList)) {
            return;
        }
        // 实名处理-更新卡的客户号
        handleList.forEach(card -> haveRealNameCardHandle(certificateNo, card));
    }


    /**
     * 处理未实名卡的实名认证逻辑
     *
     * @param cardList      需要处理的卡列表
     * @param uid           用户ID，用于查询需要实名认证的卡列表
     * @param customerNo    客户号，用于更新卡的客户信息
     * @param certificateNo 证件号码，用于实名认证验证
     */
    private void unRealNameCardHandle(List<Card> cardList, String uid, String customerNo, String certificateNo) {
        // 根据uid查询需要实名的卡列表
        List<Card> handleList = cardList.stream().filter(card -> StringUtils.isBlank(card.getCustomerNo())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(handleList)) {
            return;
        }
        // 实名处理-更新卡的客户号
        handleList.forEach(card -> realNameHandle(customerNo, certificateNo, card));
    }


    /**
     * 根据用户ID 等信息获取卡片详情列表
     *
     * @param uid            用户ID，用于查询用户的卡片信息。
     * @param customerNo     客户号，可选参数，用于进一步筛选卡片信息。
     * @param bindChannels   绑定渠道列表，可选参数，用于过滤按照指定渠道绑定的卡片。
     * @param cardTypes      卡片类型列表，可选参数，用于查询指定类型的卡片。
     * @param withPre        是否包含预发卡，可选参数，用于决定查询结果是否包含预发卡。
     * @param isQueryAllCard 是否查询所有卡(包括非本人卡)
     * @return 返回符合条件的卡片详情列表，如果无匹配结果则返回空列表。
     */
    public List<CardWrapperResp> getCardByUid(String uid, String
            customerNo, List<String> bindChannels, List<String> cardTypes, Boolean withPre, Boolean isQueryAllCard) {

        // 查询用户卡片原始信息
        List<Card> cardList = cardRepo.getCardByUid(uid, customerNo, cardTypes, withPre);
        if (CollectionUtils.isEmpty(cardList)) {
            return Collections.emptyList();
        }

        // 过滤绑定渠道不符合条件的卡片
        if (CollectionUtils.isNotEmpty(bindChannels)) {
            cardList = cardList.stream().filter(card -> judgeBindChannel(card, bindChannels)).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(cardList)) {
            return Collections.emptyList();
        }

        // 构建并返回卡片详情响应对象列表
        return getCardWrapperRespList(cardList, isQueryAllCard);
    }

    /**
     * 根据卡ID列表获取卡片详情的列表。
     *
     * @param cardIds 卡ID列表
     * @return 返回一个List<CardWrapperResp>，包含了卡详情响应
     */
    public List<CardWrapperResp> getCardByCardIds(List<String> cardIds) {

        // 检查传入的卡片ID列表是否为空，如果为空则直接返回空列表
        if (CollectionUtils.isEmpty(cardIds)) {
            return Collections.emptyList();
        }
        // 根据卡片ID列表从数据库获取卡片列表
        List<Card> cardList = cardRepo.getCardByCardIds(cardIds);
        // 检查从数据库获取的卡片列表是否为空，如果为空则返回空列表
        if (CollectionUtils.isEmpty(cardList)) {
            return Collections.emptyList();
        }

        // 构建并返回卡片详情响应对象列表
        return getCardWrapperRespList(cardList);
    }

    /**
     * 备份卡信息
     *
     * @param card    需要备份的卡信息
     * @param closeAt 注销卡时间
     */
    public void cardBackUp(Card card, Date closeAt) {
        List<String> bindChannels = new ArrayList<>();
        List<CardChannel> cardChannels = cardChannelRepo.getCardChannels(card.getCardId());
        if (CollectionUtils.isNotEmpty(cardChannels)) {
            cardChannels.forEach(cardChannel -> bindChannels.add(cardChannel.getBindChannel()));
        }
        CardBackup cardCloseBackupInfo = new CardBackup();
        BeanUtils.copyProperties(card, cardCloseBackupInfo, "id");
        cardCloseBackupInfo.setBindChannels(CollectionUtils.isNotEmpty(bindChannels) ? String.join(",", bindChannels) : "");
        cardCloseBackupInfo.setClosedAt(closeAt);
        cardBackupRepo.save(cardCloseBackupInfo);
    }


    /**
     * 同步协议信息
     *
     * @param req 合同同步请求对象，包含需要同步的合同相关信息。
     * @return 返回同步操作的结果，成功时返回带有成功标识的响应数据。
     */
    public ResponseData<String> syncContract(ContractSaveReq req) {

        if (CollectionUtils.isEmpty(req.getContractInfoList())) {
            return ResponseUtil.success(CodeEnum.SUCCESS.name());
        }

        req.getContractInfoList().forEach(contractInfo -> {
            // cardid+contractName查询该卡是否已经生成过协议
            CardSignContractLog cardSignContractLog = cardSignContractLogRepo.findCardSignContractLog(req.getCardId(), contractInfo.getContractName(), contractInfo.getContractVersion());

            if (Objects.isNull(cardSignContractLog)) {
                // 未生成则插入记录
                insertContractLog(req, contractInfo);
            }
        });

        return ResponseUtil.success(CodeEnum.SUCCESS.name());
    }


    /**
     * 查询默认储蓄卡列表。
     *
     * @param req 查询默认卡的请求对象
     * @return DefaultCardQueryResp 默认卡查询响应对象
     */
    public ResponseData<DefaultCardQueryResp> queryDefaultCard(DefaultCardQueryReq req) {

        // 查询有效的绑定渠道信息
        List<CardChannel> cardChannels = cardChannelRepo.getCardChannels(req.getUid(), req.getBindChannel());
        if (CollectionUtils.isEmpty(cardChannels)) {
            return ResponseUtil.success(DefaultCardQueryResp.builder().defaultCardList(Collections.emptyList()).build());
        }

        // 有效的绑定卡ids
        List<String> availableCardIds = cardChannels.stream().map(CardChannel::getCardId).collect(Collectors.toList());
        List<DefaultCardQueryResp.DefaultCard> defaultCardList = Lists.newArrayList();

        // 查询资方默认卡
        List<String> assetBanks = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(req.getAssetBankList())) {
            assetBanks = req.getAssetBankList().stream().map(DefaultCardQueryReq.AssetBank::getAssetBank).collect(Collectors.toList());
        }
        if (CollectionUtils.isNotEmpty(assetBanks)) {
            List<CardBindRelation> cardBindRelations = cardBindRelationRepo.getCardBindRelations(req.getUid(), req.getBindChannel(), req.getAssetBankList(), availableCardIds);
            if (CollectionUtils.isNotEmpty(cardBindRelations)) {
                buildCardAssetDefaultCard(defaultCardList, cardBindRelations);
            }
        }

        // 业务查询条件处理
        if (queryBusinessCard(req.getBusiTypeList(), assetBanks)) {
            queryBusinessCard(req, availableCardIds, defaultCardList);
        }
        return ResponseUtil.success(DefaultCardQueryResp.builder().defaultCardList(defaultCardList).build());
    }

    /**
     * 查询卡绑定关系数据
     *
     * @param req 查询卡绑定关系请求对象
     * @return 卡绑定关系数据
     */
    public ResponseData<List<CardBindRelationBo>> queryCardBindRelation(CardBindRelationQueryReq req) {

        List<CardBindRelationBo> cardBindRelationBos = Lists.newArrayList();
        // 根据uid+channel查询卡绑定关系
        List<CardChannel> cardChannels = cardChannelRepo.getCardChannels(req.getUid(), req.getBindChannel());
        if (CollectionUtils.isEmpty(cardChannels)) {
            return ResponseUtil.success();
        }
        List<String> availableCardIds = cardChannels.stream().map(CardChannel::getCardId).collect(Collectors.toList());

        // 根据资方过滤条件过滤数据信息
        if (StringUtils.isNotBlank(req.getAssetBank()) || StringUtils.isNotBlank(req.getAssetId())) {

            if (BooleanUtils.isTrue(req.getNotFilterByAsset())) {
                // notFilterByAsset=true，则不以资方信息作为条件筛选卡信息
                fillRelationByBusiness(req, cardBindRelationBos, cardChannels, true);
            } else {
                List<CardBindRelation> cardBindRelations = cardBindRelationRepo.getCardBindRelations(req.getUid(), req.getBindChannel(), req.getAssetBank(), req.getAssetId(), availableCardIds);
                if (CollectionUtils.isEmpty(cardBindRelations)) {
                    return ResponseUtil.success();
                }
                // by 资方筛选绑定关系数据
                fillRelationByAsset(req, cardBindRelationBos, cardBindRelations);
            }
        } else {
            // 填充绑定关系 by 业务绑定信息
            fillRelationByBusiness(req, cardBindRelationBos, cardChannels, false);
        }
        return ResponseUtil.success(cardBindRelationBos);
    }

    /**
     * 填充绑定关系 by 业务绑定信息
     *
     * @param req                   请求参数
     * @param cardBindRelationBos   绑定关系返回数据
     * @param cardChannels          卡绑定渠道信息
     * @param queryAssetDefaultCard 是否查询资方默认卡
     */
    private void fillRelationByBusiness(CardBindRelationQueryReq req, List<CardBindRelationBo> cardBindRelationBos, List<CardChannel> cardChannels, Boolean queryAssetDefaultCard) {
        CustomerMainInfo customerMainInfo = customerMainService.findCustomerByUid(req.getUid());
        // 根据当前是否需要查询资方默认卡参数查询资方默认卡信息
        String assetDefaultCardId = getAssetDefaultCardId(req, queryAssetDefaultCard);
        cardChannels.forEach(cardChannel -> {
            // 根据cardId查询卡信息
            Card card = cardRepo.getCardByCardId(cardChannel.getCardId());
            if (Objects.nonNull(card)) {
                // 对于已实名用户但卡不属于自己的情况,不进行构建返回值(除非isQueryAllCard=true或灰度开关关闭)
                if (shouldFilterNonOwnerCard(req.getIsQueryAllCard(), card, customerMainInfo)) {
                    return;
                }
                CardBin cardBin = cardBinRepo.getCardBin(card.getCardBin(), card.getCardNo().length());
                // 查询对应业务绑定关系是否存在
                CardBusiness cardBusiness = cardBusinessRepo.getCardBusiness(req.getUid(), cardChannel.getCardId(), req.getBusiType(), req.getBindChannel());
                cardBindRelationBos.add(CardBindRelationBo.builder()
                        .bankName(Objects.nonNull(cardBin) ? cardBin.getBankName() : "")
                        .bankMobile(card.getMobile())
                        .cardNo(card.getCardNo())
                        .cardId(card.getCardId())
                        .cardType(card.getCardType())
                        .hbDefaultCard(Objects.nonNull(cardBusiness) && BooleanUtils.isTrue(cardBusiness.getDefaultCard()))
                        .bankDefaultCard(StringUtils.isNotBlank(assetDefaultCardId) && card.getCardId().equals(assetDefaultCardId))
                        .cardOwner(BooleanUtils.isTrue(card.getOwner()))
                        .createdAt(card.getCreatedAt())
                        .updatedAt(card.getUpdatedAt())
                        .build());
            }
        });
    }

    /**
     * 根据当前是否需要查询资方默认卡参数查询资方默认卡信息
     *
     * @param req                   查询卡绑定关系参数
     * @param queryAssetDefaultCard 是否查询资方默认卡
     * @return 资方默认卡id
     */
    private String getAssetDefaultCardId(CardBindRelationQueryReq req, Boolean queryAssetDefaultCard) {
        if (BooleanUtils.isNotTrue(queryAssetDefaultCard)) {
            return null;
        }
        CardBindRelation cardBindRelation = cardBindRelationRepo.getAssetDefaultCard(req.getUid(), req.getAssetBank(), req.getAssetId(), req.getBindChannel());
        if (Objects.isNull(cardBindRelation)) {
            return null;
        }
        return cardBindRelation.getCardId();
    }

    /**
     * 判断是否需要过滤非本人卡
     *
     * @param isQueryAllCard   是否查询所有卡(包括非本人卡)
     * @param card             卡片信息
     * @param customerMainInfo 客户信息
     * @return 是否需要过滤
     */
    private boolean shouldFilterNonOwnerCard(Boolean isQueryAllCard, Card card, CustomerMainInfo customerMainInfo) {
        return configs.getCardOwnerFilterSwitch() == 1
                && BooleanUtils.isNotTrue(isQueryAllCard) //是否查询所有卡
                && customerMainInfo != null
                && customerMainInfo.hasRealName() // 已实名
                && BooleanUtils.isNotTrue(card.getOwner()); // 非本人
    }

    /**
     * 判断卡是否是本人卡
     * 卡的身份证号是否与main_info身份证号一致
     *
     * @param uid  用户id
     * @param idNo 身份证号
     * @return 是否本人卡
     */
    private boolean cardOwnerJudge(String uid, String idNo) {
        CustomerMainInfo customerMainInfo = customerMainService.findCustomerByUid(uid);
        if (Objects.isNull(customerMainInfo) || StringUtils.isBlank(customerMainInfo.getCertificateNo())) {
            return true;
        }
        return StringUtils.endsWithIgnoreCase(customerMainInfo.getCertificateNo(), idNo);
    }

    /**
     * by 资方筛选绑定关系数据
     *
     * @param req                 请求参数
     * @param cardBindRelationBos 返回的绑定关系
     * @param cardBindRelations   卡资方绑定关系
     */
    private void fillRelationByAsset(CardBindRelationQueryReq req, List<CardBindRelationBo> cardBindRelationBos, List<CardBindRelation> cardBindRelations) {
        CustomerMainInfo customerMainInfo = customerMainService.findCustomerByUid(req.getUid());
        cardBindRelations.forEach(cardBindRelation -> {
            // 根据cardId查询卡信息
            Card card = cardRepo.getCardByCardId(cardBindRelation.getCardId());
            if (Objects.nonNull(card)) {
                // 对于已实名用户但卡不属于自己的情况,不进行构建返回值(除非isQueryAllCard=true或灰度开关关闭)
                if (shouldFilterNonOwnerCard(req.getIsQueryAllCard(), card, customerMainInfo)) {
                    return;
                }
                CardBin cardBin = cardBinRepo.getCardBin(card.getCardBin(), card.getCardNo().length());
                // 查询绑定业务信息
                CardBusiness cardBusiness = cardBusinessRepo.getCardBusiness(req.getUid(), cardBindRelation.getCardId(), req.getBusiType(), req.getBindChannel());
                cardBindRelationBos.add(CardBindRelationBo.builder()
                        .bankName(Objects.nonNull(cardBin) ? cardBin.getBankName() : "")
                        .bankMobile(card.getMobile())
                        .cardNo(card.getCardNo())
                        .cardId(card.getCardId())
                        .cardType(card.getCardType())
                        .hbDefaultCard(Objects.nonNull(cardBusiness) && BooleanUtils.isTrue(cardBusiness.getDefaultCard()))
                        .bankDefaultCard(BooleanUtils.isTrue(cardBindRelation.getDefaultCard()))
                        .cardOwner(BooleanUtils.isTrue(card.getOwner()))
                        .createdAt(card.getCreatedAt())
                        .updatedAt(card.getUpdatedAt())
                        .build());
            }
        });
    }

    /**
     * 查询业务默认卡
     *
     * @param req              查询参数
     * @param availableCardIds cardIds
     * @param defaultCardList  默认卡列表
     */
    private void queryBusinessCard(DefaultCardQueryReq req, List<String> availableCardIds, List<DefaultCardQueryResp.DefaultCard> defaultCardList) {
        List<CardBusiness> cardBusinesses = cardBusinessRepo.getCardBusinessList(req.getUid(), req.getBindChannel(), availableCardIds, req.getBusiTypeList());
        if (CollectionUtils.isNotEmpty(cardBusinesses)) {
            buildCardBusinessDefaultCard(defaultCardList, cardBusinesses);
        }
    }

    /**
     * 是否查询业务默认卡
     *
     * @param busiTypeList 需要查询业务默认卡的类型
     * @param assetBanks   资方信息
     * @return 是否查询业务默认卡
     */
    private boolean queryBusinessCard(List<String> busiTypeList, List<String> assetBanks) {
        return CollectionUtils.isNotEmpty(busiTypeList) && (assetBanks.contains(ASSET_SELF) || CollectionUtils.isEmpty(assetBanks));

    }

    /**
     * 组装业务默认卡信息
     *
     * @param defaultCardList 默认卡列表
     * @param cardBusinesses  业务默认卡信息
     */
    private void buildCardBusinessDefaultCard(List<DefaultCardQueryResp.DefaultCard> defaultCardList, List<CardBusiness> cardBusinesses) {
        cardBusinesses.forEach(cardBusiness -> {
            try {
                Card card = cardRepo.getCardByCardId(cardBusiness.getCardId());
                if (Objects.nonNull(card)) {
                    CardBin cardBin = cardBinRepo.getCardBin(card.getCardBin(), card.getCardNo().length());
                    defaultCardList.add(DefaultCardQueryResp.DefaultCard.builder()
                            .bindChannel(cardBusiness.getBindChannel())
                            .businessType(cardBusiness.getBusinessType())
                            .cardBankName(Objects.nonNull(cardBin) ? cardBin.getBankName() : "")
                            .cardNo(card.getCardNo())
                            .cardId(card.getCardId())
                            .cardOwner(cardOwnerJudge(card.getUid(), card.getCertificateNo()))
                            .customerNo(card.getCustomerNo())
                            .productDefault(BooleanUtils.isTrue(cardBusiness.getDefaultCard()))
                            .mobile(card.getMobile())
                            .certificateNo(card.getCertificateNo())
                            .createdAt(card.getCreatedAt())
                            .cardType(card.getCardType())
                            .build());
                }
            } catch (Exception e) {
                log.error("buildCardBusinessDefaultCard error:{},", JSON.toJSONString(cardBusiness), e);
            }
        });
    }


    /**
     * 构建卡-资方默认卡查询结果
     *
     * @param cardBindRelations 符合条件的卡-资方默认卡原数据
     * @param defaultCardList   默认卡列表
     */
    private void buildCardAssetDefaultCard(List<DefaultCardQueryResp.DefaultCard> defaultCardList, List<CardBindRelation> cardBindRelations) {
        cardBindRelations.forEach(cardBindRelation -> {
            try {
                Card card = cardRepo.getCardByCardId(cardBindRelation.getCardId());
                if (Objects.nonNull(card)) {
                    CardBin cardBin = cardBinRepo.getCardBin(card.getCardBin(), card.getCardNo().length());
                    defaultCardList.add(DefaultCardQueryResp.DefaultCard.builder()
                            .bindChannel(cardBindRelation.getBindChannel())
                            .assetId(cardBindRelation.getAssetId())
                            .assetBank(cardBindRelation.getAssetBank())
                            .cardBankName(Objects.nonNull(cardBin) ? cardBin.getBankName() : "")
                            .cardNo(card.getCardNo())
                            .cardId(card.getCardId())
                            .cardOwner(cardOwnerJudge(card.getUid(), card.getCertificateNo()))
                            .customerNo(card.getCustomerNo())
                            .assertDefault(BooleanUtils.isTrue(cardBindRelation.getDefaultCard()))
                            .mobile(card.getMobile())
                            .certificateNo(card.getCertificateNo())
                            .createdAt(card.getCreatedAt())
                            .cardType(card.getCardType())
                            .build());
                }
            } catch (Exception e) {
                log.error("buildCardAssetDefaultCard:{}", JSON.toJSONString(cardBindRelation), e);
            }
        });
    }


    /**
     * 插入协议信息。
     *
     * @param req 协议保存请求对象，包含协议生成的相关信息。
     */
    private void insertContractLog(ContractSaveReq req, ContractSaveReq.ContractInfo contractInfo) {
        CardSignContractLog cardSignContractLog = new CardSignContractLog();
        cardSignContractLog.setCardId(req.getCardId());
        cardSignContractLog.setUid(req.getUid());
        cardSignContractLog.setContractSerial(contractInfo.getContractSerial());
        cardSignContractLog.setContractVersion(contractInfo.getContractVersion());
        cardSignContractLog.setContractName(contractInfo.getContractName());
        cardSignContractLog.setValid(true);
        cardSignContractLogRepo.save(cardSignContractLog);
    }

    /**
     * 已经实名卡实名处理
     *
     * @param certificateNo 实名客户的身份证号
     * @param card          需要实名处理的卡信息
     */
    private void haveRealNameCardHandle(String certificateNo, Card card) {
        // 如果卡的证件号与实名证件号不一致（不区分大小写），证明当绑定的卡需要置为非实名
        if (certificateNo.equalsIgnoreCase(card.getCertificateNo())) {
            return;
        } else {
            card.setOwner(false);
            card.setCustomerNo(null);
            card.setUpdatedAt(new Date());
        }
        cardRepo.updateByPrimaryKeyHints(card, new Hints<Card>().ignoreNullValue(false));
    }

    /**
     * 实名处理
     *
     * @param customerNo    实名客户号
     * @param certificateNo 实名客户的身份证号
     * @param card          需要实名处理的卡信息
     */
    private void realNameHandle(String customerNo, String certificateNo, Card card) {
        CardDto cardDto = new CardDto();
        modelMapper.map(card, cardDto);
        // 如果卡的证件号与实名证件号不一致（不区分大小写），证明当前预绑定的卡非当前用户的卡，不进行实名
        if (certificateNo.equalsIgnoreCase(card.getCertificateNo())) {
            cardDto.setCustomerNo(customerNo);
            cardDto.setOwner(true);
            cardDto.setUpdatedAt(new Date());
        } else {
            cardDto.setOwner(false);
            cardDto.setUpdatedAt(new Date());
        }
        cardRepo.updateCard(cardDto);

        // 插入卡实名变更记录
        cardChangeLogService.insertCardRealNameLog(customerNo, card);
    }

    /**
     * 处理初始化绑定
     *
     * @param req     包含卡信息请求参数的对象，如卡号、用户ID等。
     * @param cardBin 卡bin信息
     * @param card    卡信息
     * @return 初始化绑定结果
     */
    private PutCardResultBo dealPutCard(CardPutReq req, CardBin cardBin, Card card) {
        PutCardResultBo putCardResult;
        if (Objects.nonNull(card)) {
            putCardResult = updateCard(card, req);
        } else {
            putCardResult = insertCard(req, cardBin);
        }
        return putCardResult;
    }

    /**
     * 更新银行卡信息。
     *
     * @param card 当前银行卡对象，包含银行卡的原有信息。
     * @param req  包含要更新的银行卡信息请求参数。
     * @return PutCardResultBo 绑卡结果Bo
     */
    private PutCardResultBo updateCard(Card card, CardPutReq req) {

        // 获取用户的实名信息
        CustomerMainInfo customerMainInfo = customerMainService.findCustomerByUid(req.getUid());

        // 当前卡是实名卡，需校验当前客户的身份证号与卡绑定的身份证号是否一致。
        boolean cardOwner = cardOwnerCheck(card, req, customerMainInfo);
        if (cardOwner) {
            return PutCardResultBo.builder().resultCode(CodeEnum.ERR_CARD_2RD_BIND).build();
        }

        // 保存银行卡手机号到号码服务。
        if (StringUtils.isBlank(card.getMobile()) || !card.getMobile().equals(req.getMobile())) {
            saveContactCollection(req, customerMainInfo);
        }

        // 兼容心新客户中心迁移双写过程中如果绑卡传进来的cardId与表中cardId（预绑卡的cardId）不一致的情况
        // 如果传进来的有cardid,且非PRE-，且cardid不等，则更新为传入的卡id
        boolean replaceCardId = StringUtils.isNotBlank(req.getCardId())
//                && StringUtils.isBlank(card.getCustomerNo())
                && !req.getCardId().startsWith("PRE-")
                && !req.getCardId().equals(card.getCardId());
        if (replaceCardId) {
            card.setCardId(req.getCardId());
        }

        // 处理卡信息更新(卡存在的情况下操作类型为ADD_BIND_CHANNEL)
        CodeEnum updateCardResult = atomUpdateCardInfo(card, req);
        if (!CodeEnum.SUCCESS.equals(updateCardResult)) {
            return PutCardResultBo.builder().resultCode(updateCardResult).build();
        }

        // 根据更新操作发送相应的渠道变更消息
        sendBindChannelsChangeMsg(CardChangeTypeEnum.ADD_BIND_CHANNEL, req.getBindChannel(), req.getDataSource(), card);

        return PutCardResultBo.builder().resultCode(CodeEnum.SUCCESS).cardId(card.getCardId()).build();
    }

    /**
     * 卡归属人校验：如果当前卡是实名卡，需校验当前客户的身份证号与卡绑定的身份证号是否一致
     *
     * @param card             卡片信息
     * @param req              卡片操作的请求数据。
     * @param customerMainInfo 客户实名信息
     * @return 校验是否通过
     */
    private boolean cardOwnerCheck(Card card, CardPutReq req, CustomerMainInfo customerMainInfo) {
        //TODO 需要和产品确认，迁移灰度中，暂先取卡中身份证号校验
        return StringUtils.isNotBlank(card.getCustomerNo()) &&
                (!req.getUid().equals(card.getUid()) || (StringUtils.isNotBlank(card.getCertificateNo()) &&
                        !StringUtils.equalsIgnoreCase(card.getCertificateNo(), req.getCertificateNo())));
    }


    /**
     * 绑卡参数校验
     *
     * @param req 包含卡操作信息的请求对象，操作类型和卡信息等。
     * @return 返回操作结果的枚举类型。如果校验通过，返回null；否则返回相应的错误码。
     */
    private CodeEnum putCardParamsCheck(CardPutReq req) {

        // 参数不能为空校验(部分场景没有这些参数，所以参数为空在代码中校验拦截，不放在入参上)
        if (StringUtils.isBlank(req.getCardNo())) {
            return CodeEnum.CARD_NO_NOT_NULL;
        }
        if (Objects.isNull(req.getCardType())) {
            return CodeEnum.CARD_TYPE_NOT_NULL;
        }
        if (StringUtils.isBlank(req.getCertificateNo())) {
            return CodeEnum.CERTIFICATE_NO_NOT_NULL;
        }
        if (Objects.isNull(req.getCertificateType())) {
            return CodeEnum.CERTIFICATE_TYPE_NOT_NULL;
        }
        if (StringUtils.isBlank(req.getName())) {
            return CodeEnum.USER_NAME_NOT_NULL;
        }

        return null;
    }


    /**
     * 发送预绑卡信息
     *
     * @param req  预绑卡信息的请求对象
     * @param card 卡信息
     */
    private void sendBindCardMsg(CardPutReq req, Card card) {
        BindAndPreBindCardMsg msg = new BindAndPreBindCardMsg();
        BeanUtil.copyProperties(req, msg);
        msg.setCreditcardLimit(req.getCreditLimit());
        msg.setCreditcardDueDate(req.getRepaymentDay());
        cardProducer.sendBindAndPreBindMsg(msg);
        // 发送银行卡绑卡消息
        cardProducer.sendCardEvent(CardEventBuilder.cardCreateEvent(req, card));
    }


    /**
     * 卡信息更新 多表更新，开启手动事务
     *
     * @param card 表示需要更新信息的卡片对象。
     * @param req  表示卡片更新的请求信息，包括要更新的额度、还款日、操作类型和绑定渠道等。
     * @return 返回操作结果的状态码，成功为CodeEnum.SUCCESS，更新错误为CodeEnum.PUT_CARD_UPDATE_ERR。
     */
    private CodeEnum atomUpdateCardInfo(Card card, CardPutReq req) {
        boolean handleResult = new TransactionWorker() {
            @Override
            public void execute(Object t) {
                // 处理卡信息更新
                handleCardInfoUpdate(card, req);
            }
        }.transactionWithResult(transactionManager0, null);
        if (!handleResult) {
            return CodeEnum.PUT_CARD_UPDATE_ERR;
        }
        return CodeEnum.SUCCESS;
    }


    /**
     * 卡信息更新处理
     *
     * @param card 表示需要更新信息的卡片对象。
     * @param req  表示卡片更新的请求信息，包括要更新的额度、还款日、操作类型和绑定渠道等。
     */
    private void handleCardInfoUpdate(Card card, CardPutReq req) {

        CardDto cardDto = new CardDto();
        modelMapper.map(card, cardDto);
        // 更新卡基础信息
        cardDto.setCreditCardLimit(req.getCreditLimit());
        cardDto.setCreditCardDueDate(req.getRepaymentDay());
        cardDto.setMobile(req.getMobile());
        cardDto.setName(req.getName());
        cardDto.setUpdatedAt(new Date());
        cardRepo.updateCard(cardDto);

        // 处理卡的绑定关系
        boolean originalChannel = false;
        CardChannel cardChannel = cardChannelRepo.getCardChannel(card.getCardId(), req.getBindChannel());
        boolean saveRelationOperation = CardChangeTypeEnum.ADD_BIND_CHANNEL.equals(req.getOperationType())
                || CardChangeTypeEnum.BIND.equals(req.getOperationType());
        if (Objects.isNull(cardChannel)) {
            if (saveRelationOperation) {
                // 如果不存在绑定关系且操作类型为新增功能，则保存绑定关系
                saveCardBindInfo(card.getCardId(), req, null);
            }
        } else {
            originalChannel = true;
            if (BooleanUtils.isFalse(cardChannel.getValid()) && saveRelationOperation) {
                cardChannel.setValid(true);
                cardChannel.setUpdatedAt(new Date());
                cardChannelRepo.updateByPrimaryKey(cardChannel);
                originalChannel = false;
            } else if (CardChangeTypeEnum.REMOVE_BIND_CHANNEL.equals(req.getOperationType())) {
                cardChannel.setValid(false);
                cardChannel.setUpdatedAt(new Date());
                cardChannelRepo.updateByPrimaryKey(cardChannel);
            }
        }

        // 插入卡片信息变更日志
        cardChangeLogService.insertCardChangeLog(req, card, true, originalChannel);
    }


    /**
     * 发送新增/删除渠道的消息
     *
     * @param operationType 操作类型，新增（ADD_FUNCTION）或删除（REMOVE_FUNCTION）渠道
     * @param bindChannel   需要新增或删除的渠道
     * @param dataSource    数据来源标识
     * @param card          包含卡信息的对象，如卡号、类型等
     */
    private void sendBindChannelsChangeMsg(CardChangeTypeEnum operationType, String bindChannel, String dataSource, Card card) {
        try {
            if (StringUtils.isBlank(bindChannel) || !CardChangeTypeEnum.changeChannelTypes.contains(operationType.name()) || Objects.isNull(card)) {
                return;
            }
            CardBin cardBin = cardBinRepo.getCardBin(card.getCardBin(), card.getCardNo().length());
            if (null == cardBin) {
                log.warn("卡bin信息不存在，发送新增/删除渠道的消息失败, card:{}", card);
                return;
            }
            // 处理渠道变更消息发送
            BindChannelsSendMsgParamsBo bindChannelsSendMsgParamsBo = BindChannelsSendMsgParamsBo.builder()
                    .changeChannel(bindChannel)
                    .dataSource(dataSource)
                    .card(card)
                    .bankName(cardBin.getBankName())
                    .build();
            if (CardChangeTypeEnum.ADD_BIND_CHANNEL.equals(operationType)) {
                channelsAddSendMsg(bindChannelsSendMsgParamsBo);
            } else if (CardChangeTypeEnum.REMOVE_BIND_CHANNEL.equals(operationType)) {
                channelsRemoveSendMsg(bindChannelsSendMsgParamsBo);
            }
        } catch (Exception e) {
            log.warn("发送新增/删除渠道的消息异常", e);
        }
    }

    /**
     * 发送移除绑定渠道消息
     *
     * @param params 绑定渠道变更发送消息参数
     */
    private void channelsRemoveSendMsg(BindChannelsSendMsgParamsBo params) {
        if (StringUtils.isBlank(params.getChangeChannel())) {
            return;
        }
        Card card = params.getCard();
        RemoveCardBindChannelMsg removeCardBindChannelMsg = RemoveCardBindChannelMsg.builder()
                .uid(card.getUid())
                .cardType(CardTypeEnum.valueOf(card.getCardType()))
                .cardNo(card.getCardNo())
                .cardBindChannel(params.getChangeChannel())
                .dataSource(params.getDataSource())
                .bankName(params.getBankName())
                .removeAt(new Date())
                .build();
        cardProducer.sendRemoveFunctionMsg(removeCardBindChannelMsg);
    }

    /**
     * 发送新增绑定渠道消息
     *
     * @param params 绑定渠道变更发送消息参数
     */
    private void channelsAddSendMsg(BindChannelsSendMsgParamsBo params) {
        if (StringUtils.isBlank(params.getChangeChannel())) {
            return;
        }
        Card card = params.getCard();
        AddCardBindChannelMsg addCardBindChannelMsg = AddCardBindChannelMsg.builder()
                .uid(card.getUid())
                .cardType(CardTypeEnum.valueOf(card.getCardType()))
                .cardNo(card.getCardNo())
                .cardBindChannel(params.getChangeChannel())
                .dataSource(params.getDataSource())
                .bankName(params.getBankName())
                .addAt(new Date())
                .build();
        cardProducer.sendAddChannelMsg(addCardBindChannelMsg);
    }


    /**
     * 卡数据校验
     *
     * @param card 表示待更新的卡片对象
     * @param req  表示更新卡片信息的请求参数
     * @return 如果校验通过，返回null，否则返回对应错误码
     */
    private CodeEnum updateCardParamsCheck(Card card, CardPutReq req) {

        if (Objects.isNull(card)) {
            return CodeEnum.ERR_CARD_NOT_BINDED;
        }
        if (!card.getUid().equals(req.getUid())) {
            return CodeEnum.ERR_CARD_2RD_BIND;
        }
        // 操作类型校验
        if (!CardChangeTypeEnum.putCardInfoTypesValid(req.getOperationType().name())) {
            return CodeEnum.CARD_NOT_SUPPORT_OPERATION;
        }
        return null;
    }


    /**
     * 插入银行卡信息
     *
     * @param req     包含银行卡相关信息的请求对象
     * @param cardBin 银行卡BIN信息
     * @return PutCardResultBo 绑卡结果Bo
     */
    private PutCardResultBo insertCard(CardPutReq req, CardBin cardBin) {
        String cardId;
        if (StringUtils.isNotBlank(req.getCardId())) {
            cardId = req.getCardId();
        } else {
            cardId = UUID.randomUUID().toString();
        }

        // 根据用户ID获取用户的实名信息，可能为空（如果为空，代表当前为预绑卡场景）
        CustomerMainInfo customerMainInfo = customerMainService.findCustomerByUid(req.getUid());

        // 保存银行卡手机号到号码服务
        saveContactCollection(req, customerMainInfo);

        // 构建并设置卡信息对象的属性
        Card card = buildCard(req, cardId, cardBin, customerMainInfo);

        // 处理卡信息插入
        CodeEnum handleResult = handleInsertCard(req, cardId, card);
        if (!CodeEnum.SUCCESS.equals(handleResult)) {
            return PutCardResultBo.builder().resultCode(handleResult).build();
        }

        // 根据新增操作发送相应的渠道变更消息
        sendBindChannelsChangeMsg(CardChangeTypeEnum.ADD_BIND_CHANNEL, req.getBindChannel(), req.getDataSource(), card);

        // 发送绑卡信息的通知
        sendBindCardMsg(req, card);

        return PutCardResultBo.builder().resultCode(CodeEnum.SUCCESS).cardId(cardId).build();
    }

    /**
     * 处理插入卡信息的操作，此方法会手动开始一个事务来确保数据的一致性。
     *
     * @param req    包含卡信息请求的对象，用于插入或更新卡的详细数据。
     * @param cardId 卡的唯一标识符，用于数据库中的查询和操作。
     * @param card   包含卡详细信息的对象，需要被保存到数据库中。
     * @return 返回操作的结果状态
     */
    private CodeEnum handleInsertCard(CardPutReq req, String cardId, Card card) {
        boolean handleResult = new TransactionWorker() {
            @Override
            public void execute(Object t) {
                // 保存卡信息到数据库
                cardRepo.save(card);

                // 保存卡与渠道的绑定关系到数据库
                saveCardBindInfo(cardId, req, card);

                // 插入一条记录到卡信息变更日志中
                cardChangeLogService.insertCardChangeLog(req, card, false, false);
            }
        }.transactionWithResult(transactionManager0, null);

        // 根据事务执行的结果返回相应的状态码
        if (!handleResult) {
            return CodeEnum.PUT_CARD_INSERT_ERR;
        }
        return CodeEnum.SUCCESS;
    }


    /**
     * 保存绑定信息
     *
     * @param cardId 卡id
     * @param req    绑定信息
     */
    private void saveCardBindInfo(String cardId, CardPutReq req, Card card) {

        // 保存渠道关系
        CardChannel cardChannel = new CardChannel();
        cardChannel.setCardId(cardId);
        cardChannel.setUid(req.getUid());
        cardChannel.setValid(true);
        cardChannel.setBindChannel(req.getBindChannel());
        if (Objects.nonNull(card) && Objects.nonNull(card.getCreatedAt())) {
            cardChannel.setCreatedAt(card.getCreatedAt());
        }
        cardChannelRepo.save(cardChannel);
    }


    /**
     * 保存卡-业务类型的绑定关系
     *
     * @param req 卡修改/绑定请求参数
     */
    private void saveCardBusinessRelation(DefaultCardSetReq req) {

        // 查询是否存在默认卡，如有，则将以前的默认卡设置为非默认
        List<CardBusiness> cardBusinessList = cardBusinessRepo.getCardBusinessList(req.getUid(), req.getBindChannel(), req.getBusinessType());
        if (noDemandSetBusinessDefaultCard(req.getCardId(), req, cardBusinessList)) {
            return;
        }

        CardBusiness newDefaultCard = new CardBusiness();
        newDefaultCard.setUid(req.getUid());
        newDefaultCard.setBindChannel(req.getBindChannel());
        newDefaultCard.setCardId(req.getCardId());
        newDefaultCard.setBusinessType(req.getBusinessType());
        newDefaultCard.setDefaultCard(BooleanUtils.isTrue(req.getBusinessDefaultCard()));
        cardBusinessRepo.save(newDefaultCard);
    }

    /**
     * 保存卡-资方的绑定关系
     *
     * @param req 默认卡设置/解绑请求参数
     */
    private void saveCardBindAssetRelation(DefaultCardSetReq req) {

        // 查询是否有默认卡，如果有，则将以前的默认卡设置为非默认
        List<CardBindRelation> cardBindRelationList = cardBindRelationRepo.getCardBindRelations(req.getUid(), req.getAssetBank(), req.getAssetId(), req.getBindChannel());
        if (noDemandSetAssetDefaultCard(req.getCardId(), req, cardBindRelationList)) {
            return;
        }

        // 设置新策默认卡
        CardBindRelation cardBindRelation = new CardBindRelation();
        cardBindRelation.setUid(req.getUid());
        cardBindRelation.setBindChannel(req.getBindChannel());
        cardBindRelation.setCardId(req.getCardId());
        cardBindRelation.setAssetBank(req.getAssetBank());
        cardBindRelation.setAssetId(req.getAssetId());
        cardBindRelation.setDefaultCard(BooleanUtils.isTrue(req.getAssetDefaultCard()));
        cardBindRelationRepo.save(cardBindRelation);
    }

    /**
     * 检查是否需要设置新默认卡。
     * 当用户绑定新卡时，此方法用于判断是否需要更新默认卡信息。如果已有默认卡，且即将绑定的卡不是当前默认卡，
     * 则需要更新默认卡为即将绑定的卡。如果即将绑定的卡本身就是默认卡，则无需更新。
     *
     * @param cardId               需要操作默认卡设置的卡ID
     * @param req                  卡片绑定请求对象
     * @param cardBindRelationList 用户已绑定的卡片关系列表。
     * @return 如果需要设置新默认卡，则返回false；否则返回true
     */
    private boolean noDemandSetAssetDefaultCard(String cardId, DefaultCardSetReq req, List<CardBindRelation> cardBindRelationList) {

        if (CollectionUtils.isEmpty(cardBindRelationList)) {
            return false;
        }
        // 获取已绑定的卡关系列表中的默认卡
        CardBindRelation originalDefaultCard = cardBindRelationList.stream().filter(cardBindRelation -> BooleanUtils.isTrue(cardBindRelation.getDefaultCard())).findFirst().orElse(null);
        // 如果默认卡不为空,则判断当前默认卡是否要设置的卡，如果不是，且当前是要设置默认卡，那么需要将以前的默认卡设置为false,如果要修改的卡是当前卡，则更新表中默认卡状态为参数中默认卡状态
        if (Objects.nonNull(originalDefaultCard)) {
            // 当前要绑定的卡不是当前默认卡的cardid卡，且当前是要设置默认卡，那么需要将以前的默认卡设置为false
            if (!originalDefaultCard.getCardId().equals(cardId) && BooleanUtils.isTrue(req.getAssetDefaultCard())) {
                originalDefaultCard.setDefaultCard(false);
                originalDefaultCard.setUpdatedAt(new Date());
                cardBindRelationRepo.updateByPrimaryKey(originalDefaultCard);
            }
            if (originalDefaultCard.getCardId().equals(cardId)) {
                // 当前要绑定的卡是当前默认卡的cardid卡
                if (Objects.nonNull(req.getAssetDefaultCard())) {
                    originalDefaultCard.setDefaultCard(BooleanUtils.isTrue(req.getAssetDefaultCard()));
                    originalDefaultCard.setUpdatedAt(new Date());
                    cardBindRelationRepo.updateByPrimaryKey(originalDefaultCard);
                }
                return true;
            }
        }
        // 找出当前卡是否已有绑定记录
        CardBindRelation cardBindRelation = cardBindRelationList.stream().filter(cardBindRelation1 -> cardBindRelation1.getCardId().equals(cardId)).findFirst().orElse(null);
        if (Objects.nonNull(cardBindRelation)) {
            if (Objects.nonNull(req.getAssetDefaultCard())) {
                cardBindRelation.setDefaultCard(BooleanUtils.isTrue(req.getAssetDefaultCard()));
                cardBindRelation.setUpdatedAt(new Date());
                cardBindRelationRepo.updateByPrimaryKey(cardBindRelation);
            }
            return true;
        }
        return false;
    }


    /**
     * 检查是否需要设置新默认卡。
     * 当用户绑定新卡时，此方法用于判断是否需要更新默认卡信息。如果已有默认卡，且即将绑定的卡不是当前默认卡，
     * 则需要更新默认卡为即将绑定的卡。如果即将绑定的卡本身就是默认卡，则无需更新。
     *
     * @param cardId           需要操作默认卡设置的卡ID
     * @param req              卡片绑定请求对象
     * @param cardBusinessList 用户已绑定的卡片关系列表。
     * @return 如果需要设置新默认卡，则返回false；否则返回true
     */
    private boolean noDemandSetBusinessDefaultCard(String cardId, DefaultCardSetReq req, List<CardBusiness> cardBusinessList) {

        if (CollectionUtils.isEmpty(cardBusinessList)) {
            return false;
        }
        CardBusiness originalDefaultCard = cardBusinessList.stream().filter(cardBusiness -> BooleanUtils.isTrue(cardBusiness.getDefaultCard())).findFirst().orElse(null);
        // 如果默认卡不为空，默认卡不是当前需要修改的卡，那么如果是需要设置默认卡，则需要将原有的默认卡设置为非默认。
        if (Objects.nonNull(originalDefaultCard)) {
            if (!originalDefaultCard.getCardId().equals(cardId) && BooleanUtils.isTrue(req.getBusinessDefaultCard())) {
                originalDefaultCard.setDefaultCard(false);
                originalDefaultCard.setUpdatedAt(new Date());
                cardBusinessRepo.updateByPrimaryKey(originalDefaultCard);
            }
            if (originalDefaultCard.getCardId().equals(cardId)) {
                if (Objects.nonNull(req.getBusinessDefaultCard())) {
                    originalDefaultCard.setDefaultCard(BooleanUtils.isTrue(req.getBusinessDefaultCard()));
                    originalDefaultCard.setUpdatedAt(new Date());
                    cardBusinessRepo.updateByPrimaryKey(originalDefaultCard);
                }
                return true;
            }
        }

        // 找出当前卡是否已有绑定记录，如果该卡已存在绑定记录，那么修改该卡状态即可
        CardBusiness cardBusiness = cardBusinessList.stream().filter(cardBusiness1 -> cardBusiness1.getCardId().equals(cardId)).findFirst().orElse(null);
        if (Objects.nonNull(cardBusiness)) {
            if (Objects.nonNull(req.getBusinessDefaultCard())) {
                cardBusiness.setDefaultCard(BooleanUtils.isTrue(req.getBusinessDefaultCard()));
                cardBusiness.setUpdatedAt(new Date());
                cardBusinessRepo.updateByPrimaryKey(cardBusiness);
            }
            return true;
        }
        return false;
    }

    /**
     * 保存手机号信息到号码服务
     *
     * @param req              包含用户操作信息的请求对象，例如UID、场景、业务序列号和操作原因等。
     * @param customerMainInfo 包含客户基本信息的对象，例如客户号。
     */
    private void saveContactCollection(CardPutReq req, CustomerMainInfo customerMainInfo) {
        try {
            ContactCollectionSaveReq.PhoneInfo phoneInfo = ContactCollectionSaveReq.PhoneInfo.builder()
                    .phoneType(PhoneTypeEnum.PHONE_TYPE_BANK_RESERVED_PHONE)
                    .phone(req.getMobile())
                    .useName(req.getName())
                    .useRelation(ContactRelationEnum.USER_RELATION_SELF)
                    .build();
            ContactCollectionSaveReq contactCollectionBo = ContactCollectionSaveReq.builder()
                    .channel(req.getChannel())
                    .phoneInfoList(Collections.singletonList(phoneInfo))
                    .sourceScene(ContactSourceSceneEnum.SOURCE_SCENE_BOND_CARD)
                    .sourceSystem(ParameterThreadLocal.getRequester())
                    .uid(req.getUid())
                    .customerNo(Objects.isNull(customerMainInfo) ? "" : customerMainInfo.getCustomerNo())
                    .build();
            customerContactCollectionService.addContactCollection(contactCollectionBo);
        } catch (Exception e) {
            log.error("保存手机号信息到号码服务异常", e);
        }
    }

    /**
     * 构建卡信息对象。
     *
     * @param req              包含卡操作请求信息的对象。
     * @param cardId           卡的唯一标识符。
     * @param cardBin          卡BIN信息，用于识别卡的类型等。
     * @param customerMainInfo 客户主信息，包含客户的编号等。
     * @return 返回构建完成的Card对象。
     */
    private Card buildCard(CardPutReq req, String cardId, CardBin cardBin, CustomerMainInfo customerMainInfo) {
        Card card = new Card();
        BeanUtil.copyProperties(req, card, "customerNo");
        boolean realName = Objects.nonNull(customerMainInfo) && StringUtils.isNotBlank(customerMainInfo.getCustomerNo()) && BooleanUtils.isTrue(customerMainInfo.hasRealName());
        if (realName) {
            card.setCustomerNo(customerMainInfo.getCustomerNo());
            Boolean owner = StringUtils.isNotBlank(card.getCertificateNo()) && StringUtils.isNotBlank(customerMainInfo.getCertificateNo()) ? card.getCertificateNo().equals(customerMainInfo.getCertificateNo()) : null;
            card.setOwner(owner);
        }
        card.setCardId(cardId);
        card.setCardBin(cardBin.getCardBin());
        card.setCreditCardLimit(req.getCreditLimit());
        card.setCreditCardDueDate(req.getRepaymentDay());
        if (Objects.nonNull(req.getCreatedAt())) {
            card.setCreatedAt(req.getCreatedAt());
        }
        return card;
    }

    /**
     * 组装返回卡信息
     *
     * @param card    包含卡片详细信息的对象。
     * @param cardBin 包含卡片BIN信息的对象，BIN通常指银行卡的前几位数字，用于识别发卡银行和卡片类型。
     * @return CardWrapperResp 包含组装后的卡片信息和是否预绑定状态的对象。
     */
    private CardWrapperResp buildCardWrapperResp(Card card, CardBin cardBin, List<CardChannel> cardChannels) {

        CardVo cardVo = new CardVo();
        BeanUtil.copyProperties(cardBin, cardVo);
        BeanUtil.copyProperties(card, cardVo);
        List<String> bindChannels = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(cardChannels)) {
            bindChannels = cardChannels.stream().map(CardChannel::getBindChannel).distinct().collect(Collectors.toList());
        }
        cardVo.setBindChannels(bindChannels);

        // 构建并返回CardWrapperResp对象，设置cardVo和是否预绑定（preBind）的状态
        return CardWrapperResp.builder()
                .cardVo(cardVo)
                .preBind(StringUtils.isBlank(card.getCustomerNo()))
                .closeUserCard(false)
                .cardOwner(card.getOwner())
                .build();
    }

    /**
     * 查询未注销卡信息
     *
     * @param params 卡查询参数bo
     * @return 返回卡信息
     */
    private CardWrapperResp queryAvailableInfo(QueryCardParamsBo params) {

        //查询有效的卡信息（未注销）
        Card card = cardRepo.getCard(params.getCardNo(), params.getUid(), params.getCustomerNo(), params.getWithPre());
        if (Objects.isNull(card)) {
            return null;
        }

        // 查询卡对应的cardBin信息
        CardBin cardBin = cardBinRepo.getCardBin(card.getCardBin(), card.getCardNo().length());
        if (Objects.isNull(cardBin) && commonConfigs.getIsCqxdOrZhx() != 1) {
            return null;
        }

        // 查询卡有效的绑定关系信息
        List<CardChannel> cardChannels = cardChannelRepo.getCardChannels(card.getCardId());

        // 构建未注销卡返回信息
        return buildCardWrapperResp(card, cardBin, cardChannels);

    }


    /**
     * 查询注销户卡信息（注销的卡不返回绑定关系）
     *
     * @param params 卡查询参数bo
     * @return 返回卡信息
     */
    private CardWrapperResp queryCloseBackupInfo(QueryCardParamsBo params) {

        // 查询注销的卡信息
        List<CardBackup> cardCloseBackupInfos = cardBackupRepo.getCard(params.getCardNo(), params.getUid(), params.getCustomerNo());
        if (CollectionUtils.isEmpty(cardCloseBackupInfos)) {
            return null;
        }
        /*
          此处预查询注销卡，针对于withpre参数处理需要兼容老的迁移过来的预绑卡数据，老的数据中 预绑卡数据的cardId是以PRE-开头，
          在新的客户中心中预绑卡数据为客户号为空但是由于老的card备份表（实名卡）迁移过来客户号也为空，所以需要用certificateType
          来做区分，如果是迁移过来的实名卡 certificateType为空，如果是客户中心的预绑卡数据 certificateType不为空
         */
        CardBackup cardCloseBackupInfo;
        if (BooleanUtils.isTrue(params.getWithPre())) {
            List<CardBackup> preCardCloseBackupInfos = cardCloseBackupInfos.stream().filter(this::isPreCard).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(preCardCloseBackupInfos)) {
                return null;
            }
            cardCloseBackupInfo = preCardCloseBackupInfos.get(0);
        } else {
            List<CardBackup> realNameCardCloseBackupInfos = cardCloseBackupInfos.stream().filter(this::realNameCard).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(realNameCardCloseBackupInfos)) {
                return null;
            }
            cardCloseBackupInfo = realNameCardCloseBackupInfos.get(0);
        }


        CardBin cardBin = cardBinRepo.getCardBin(cardCloseBackupInfo.getCardBin(), cardCloseBackupInfo.getCardNo().length());
        if (Objects.isNull(cardBin) && commonConfigs.getIsCqxdOrZhx() != 1) {
            return null;
        }
        // 构建并返回注销卡返回信息
        return buildCloseCardWrapperResp(cardCloseBackupInfo, cardBin);
    }

    /**
     * 判断当前注销卡是否是实名卡
     *
     * @param cardBackup 注销卡数据
     * @return 是否实名卡
     */
    private boolean realNameCard(CardBackup cardBackup) {
        return StringUtils.isNotBlank(cardBackup.getCustomerNo()) || (!cardBackup.getCardId().startsWith(CustomerConstant.PRE_SUF) && StringUtils.isBlank(cardBackup.getCertificateType()));
    }

    /**
     * 判断当前注销卡是否是预绑卡
     *
     * @param cardBackup 注销卡数据
     * @return 是否预绑卡
     */
    private boolean isPreCard(CardBackup cardBackup) {
        return cardBackup.getCardId().startsWith(CustomerConstant.PRE_SUF)
                || (StringUtils.isBlank(cardBackup.getCustomerNo()) && StringUtils.isNotBlank(cardBackup.getCertificateType()));
    }

    /**
     * 构建注销卡信息
     *
     * @param cardBackup 注销卡片详细原始信息。
     * @param cardBin    包含卡片BIN信息的对象，用于获取卡片的基本信息。
     * @return 返回一个CardWrapperResp对象，包含了卡片的详细信息以及是否预绑定和是否关闭用户卡片的状态。
     */
    private CardWrapperResp buildCloseCardWrapperResp(CardBackup cardBackup, CardBin cardBin) {

        CardVo cardVo = new CardVo();
        // 初始化cardVo对象
        initCardVo(cardBackup, cardBin, cardVo);

        // 构建并返回，其中包括cardVo对象和卡片是否预绑定、是否关闭的状态
        return CardWrapperResp.builder()
                .cardVo(cardVo)
                .preBind(StringUtils.isBlank(cardBackup.getCustomerNo()))
                .closeUserCard(true)
                .cardOwner(cardBackup.getOwner())
                .build();
    }

    /**
     * 初始化CardVo对象
     *
     * @param cardBackup 包含卡片关闭备份信息的对象，提供卡片的详细信息。
     * @param cardBin    包含卡片BIN信息的对象，提供卡片名称。
     * @param cardVo     用于存储卡片信息的Vo对象，将被初始化与更新。
     */
    private void initCardVo(CardBackup cardBackup, CardBin cardBin, CardVo cardVo) {
        BeanUtil.copyProperties(cardBin, cardVo);
        BeanUtil.copyProperties(cardBackup, cardVo);
        if (StringUtils.isNotBlank(cardBackup.getBindChannels())) {
            cardVo.setBindChannels(Arrays.asList(cardBackup.getBindChannels().split(SPLIT_TAG)));
        }
    }


    /**
     * 判断指定的卡是否已经绑定了指定的渠道。
     *
     * @param card         表示一张卡，含有卡的详细信息，其中需要使用卡ID来查询绑定关系。
     * @param bindChannels 表示需要判断是否已绑定的渠道列表。
     * @return 如果卡已经绑定了所有指定的渠道，则返回true；否则返回false。
     */
    private boolean judgeBindChannel(Card card, List<String> bindChannels) {
        List<CardChannel> cardChannels = cardChannelRepo.getCardChannelsWithChannelList(card.getCardId(), bindChannels);
        return CollectionUtils.isNotEmpty(cardChannels);
    }

    /**
     * 根据提供的卡列表，生成对应的卡响应列表。
     *
     * @param cardList       卡列表
     * @param isQueryAllCard 是否查询所有卡(包括非本人卡)
     * @return 返回卡详细的卡片信息
     */
    private List<CardWrapperResp> getCardWrapperRespList(List<Card> cardList, Boolean isQueryAllCard) {
        List<CardWrapperResp> cardWrapperRespList = Lists.newArrayList();
        CustomerMainInfo customerMainInfo = customerMainService.findCustomerByUid(cardList.get(0).getUid());
        cardList.forEach(card -> {
            // 如果灰度开关开启,且isQueryAllCard不为true,且用户已实名,且卡不属于自己,则跳过该卡
            if (shouldFilterNonOwnerCard(isQueryAllCard, card, customerMainInfo)) {
                return;
            }

            // 查询对应的cardBin信息，如果对应的卡存在卡bin,则该卡为合法的卡
            CardBin cardBin = cardBinRepo.getCardBin(card.getCardBin(), card.getCardNo().length());
            if (Objects.nonNull(cardBin)) {
                // 查询卡有效的绑定关系信息
                List<CardChannel> cardChannels = cardChannelRepo.getCardChannels(card.getCardId());

                CardWrapperResp cardWrapperResp = buildCardWrapperResp(card, cardBin, cardChannels);
                cardWrapperRespList.add(cardWrapperResp);
            }
        });
        return cardWrapperRespList;
    }

    /**
     * 根据提供的卡列表，生成对应的卡响应列表。(不过滤owner,保持向后兼容)
     *
     * @param cardList 卡列表
     * @return 返回卡详细的卡片信息
     */
    private List<CardWrapperResp> getCardWrapperRespList(List<Card> cardList) {
        return getCardWrapperRespList(cardList, true);
    }

    /**
     * 根据卡ID获取卡信息（包含注销卡）
     *
     * @param cardId 卡的唯一标识符
     * @return 返回卡信息的响应对象，如果找不到卡信息则返回空的响应对象
     */
    public CardWrapperResp getCardByCardIdWithClose(String cardId) {

        if (StringUtils.isBlank(cardId)) {
            return null;
        }
        // 根据卡ID查询未注销卡信息
        CardWrapperResp cardWrapperResp = getCardByCardId(cardId);

        //如果未注销卡信息为空，则继续查注销卡信息
        if (Objects.nonNull(cardWrapperResp)) {
            return cardWrapperResp;
        }

        //根据卡ID查询注销卡并返回
        return getCloseCardByCardId(cardId);
    }

    /**
     * 根据卡ID查注销卡信息
     *
     * @param cardId 卡的唯一标识符
     * @return 注销卡信息
     */
    private CardWrapperResp getCloseCardByCardId(String cardId) {
        // 根据卡ID查询注销卡信息
        List<CardBackup> cardCloseBackupInfos = cardBackupRepo.getCardWithCardId(cardId);
        if (CollectionUtils.isEmpty(cardCloseBackupInfos)) {
            return null;
        }
        CardBackup cardCloseBackupInfo = cardCloseBackupInfos.get(0);
        if (Objects.isNull(cardCloseBackupInfo)) {
            return null;
        }
        CardBin cardBin = cardBinRepo.getCardBin(cardCloseBackupInfo.getCardBin(), cardCloseBackupInfo.getCardNo().length());
        if (Objects.isNull(cardBin) && commonConfigs.getIsCqxdOrZhx() != 1) {
            return null;
        }
        // 构建并返回注销卡返回信息
        return buildCloseCardWrapperResp(cardCloseBackupInfo, cardBin);
    }


    /**
     * 更新卡实名信息
     *
     * @param customerCardRealNameDto 客户卡实名信息传输对象，包含用户ID、卡ID、姓名和证件号等信息
     */
    public void updateCardRealName(CustomerCardRealNameDto customerCardRealNameDto) {
        // 根据卡ID获取卡信息
        Card card = cardRepo.getCardByCardId(customerCardRealNameDto.getCardId());
        if (Objects.isNull(card)) {
            return;
        }

        // 更新卡的实名信息
        card.setName(customerCardRealNameDto.getName());
        card.setCertificateNo(customerCardRealNameDto.getCertificateNo());
        card.setOwner(true);
        card.setUpdatedAt(new Date());

        // 构造更新条件，确保更新操作的准确性
        Condition<Card> condition = new Condition<>(Card.class);
        condition.and().andEqual(Card::getUid, customerCardRealNameDto.getUid());
        condition.and().andEqual(Card::getCardId, customerCardRealNameDto.getCardId());
        condition.and().andEqual(Card::getUpdatedAt, card.getUpdatedAt());

        try {
            // 执行更新操作，如果更新成功则记录变更日志
            if (cardRepo.update(card, condition) == 1) {
                // 插入卡实名变更记录
                cardChangeLogService.insertCardRealNameLog(card.getCustomerNo(), card);
            }
        } catch (Exception e) {
            log.error("实名卡更新失败，uid={},cardId={}", customerCardRealNameDto.getUid(), customerCardRealNameDto.getCardId(), e);
        }
    }

    /**
     * 处理用户卡片删除
     *
     * @param msg 包含需要删除卡的用户信息
     */
    public void dealUserCloseCardDelete(UserCloseMsg msg) {
        log.info("开始删除卡信息：{}", msg.getUid());
        // 查询用户卡信息
        List<Card> cardList = cardRepo.getAllCardByUid(msg.getUid());
        // 如果用户没有卡片，则直接返回，不执行删除操作
        if (CollectionUtils.isEmpty(cardList)) {
            return;
        }
        // 遍历用户卡片列表，为每张卡片启动一个事务进行删除操作
        cardList.forEach(card -> new TransactionWorker() {
            @Override
            public void execute(Object t) {
                dealUserCloseCardDelete(card, msg);
            }
        }.transactionThrowException(transactionManager0, null));
    }


    /**
     * 处理注销删除卡信息
     *
     * @param card 需要注销的卡信息
     */
    private void dealUserCloseCardDelete(Card card, UserCloseMsg msg) {
        // 删除卡片
        cardRepo.delete(card.getId());

        // 备份卡信息
        this.cardBackUp(card, msg.getClosedTime());

        // 插入操作记录
        cardChangeLogService.accountCloseCardDeleteChangeLog(card, msg);
    }
}
