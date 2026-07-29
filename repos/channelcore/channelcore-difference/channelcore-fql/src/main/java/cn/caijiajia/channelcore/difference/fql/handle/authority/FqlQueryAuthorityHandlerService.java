package cn.caijiajia.channelcore.difference.fql.handle.authority;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayTrailLog;
import cn.caijiajia.channelcore.difference.fql.constants.authority.AuthTypeEnum;
import cn.caijiajia.channelcore.difference.fql.constants.authority.RepayTypeEnum;
import cn.caijiajia.channelcore.difference.fql.constants.authority.SceneEnum;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.authority.FqlQueryAuthorityRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.authority.FqlQueryAuthorityResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendTrialStatusEnum;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * @description: 查询鉴权
 * @author: xiajiyun
 * @createDate: 2023-04-06 10:25 上午
 */
@Slf4j
@RestFulHandler(name = "queryAuthority", describe = "【接口】查询鉴权")
public class FqlQueryAuthorityHandlerService extends AbsRestFulHandlerService<FqlQueryAuthorityRequest, FqlQueryAuthorityResponse> {

    @Autowired
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;


    @Override
    public void verifyParameter(FqlQueryAuthorityRequest fqlQueryAuthorityRequest) throws BizException {
    }

    @Override
    public FqlQueryAuthorityResponse handle(FqlQueryAuthorityRequest fqlQueryAuthorityRequest) throws ServiceException {
        SceneEnum sceneEnum = SceneEnum.resolve(fqlQueryAuthorityRequest.getScene());
        // 借款是否需要鉴权
        if (SceneEnum.LOAN_AUTHENTICATION.equals(sceneEnum)) {
            return handleLend(fqlQueryAuthorityRequest);
        }

        // 还款是否需要鉴权
        if (SceneEnum.REPAY_AUTHENTICATION.equals(sceneEnum)) {
            return handRepay(fqlQueryAuthorityRequest);
        }
        return null;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object o) {
        return null;
    }

    /**
     * 处理借款场景
     *
     * @param fqlQueryAuthorityRequest
     */
    private FqlQueryAuthorityResponse handleLend(FqlQueryAuthorityRequest fqlQueryAuthorityRequest) {
        FqlQueryAuthorityResponse queryAuthorityResponse = new FqlQueryAuthorityResponse();
        queryAuthorityResponse.setAuthType(AuthTypeEnum.SMS_AUTHORITY.getValue());

        String openId = fqlQueryAuthorityRequest.getOpenId();
        FqlQueryAuthorityRequest.ExtTrade extTrade = fqlQueryAuthorityRequest.getExTradeObj();
        String channel = HttpReqContextLocal.getChannel();
        Integer fqNum = extTrade.getFqNum();
        // 查询借款试算记录
        LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelStageLatest(openId,
                channel, fqNum);
        if (Objects.isNull(lendTrailLog)) {
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_TRIAL_NOT_EXIST);
        }

        // 查询绑卡记录
        BindCard bindCard = getCardBySerialStatus(channel, openId, extTrade.getCardIndex());
        // 插入记录
        buildLendTrailLogAndSave(fqlQueryAuthorityRequest, lendTrailLog, channel,
                bindCard.getBankCardNo());
        return queryAuthorityResponse;
    }

    /**
     * 还款场景处理
     *
     * @param fqlQueryAuthorityRequest
     */
    private FqlQueryAuthorityResponse handRepay(FqlQueryAuthorityRequest fqlQueryAuthorityRequest) {
        FqlQueryAuthorityResponse queryAuthorityResponse = new FqlQueryAuthorityResponse();
        queryAuthorityResponse.setAuthType(AuthTypeEnum.SMS_AUTHORITY.getValue());

        String openId = fqlQueryAuthorityRequest.getOpenId();
        FqlQueryAuthorityRequest.ExtRepay extRepay = fqlQueryAuthorityRequest.getExRepayObj();
        String channel = HttpReqContextLocal.getChannel();

        // 查询绑卡记录
        BindCard bindCard = getCardBySerialStatus(channel, openId, extRepay.getCardIndex());

        // 查询放款记录
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtBySerialAndChannel(extRepay.getFqlOrderId(), channel);
        if (Objects.isNull(lendOrderExt)) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST);
        }
        if (!LendTrialStatusEnum.SUCCESS.name().equals(lendOrderExt.getStatus())) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST);
        }
        String bank = lendOrderExt.getBank();
        // 插入记录
        buildBusRepayTrailLogAndSave(fqlQueryAuthorityRequest, lendOrderExt, channel, bank, bindCard.getBankCardNo());
        return queryAuthorityResponse;
    }


    private void buildLendTrailLogAndSave(FqlQueryAuthorityRequest fqlQueryAuthorityRequest, LendTrailLog lendTrailLog,
                                          String channel, String cardNo) {
        String uuid = UUID.randomUUID().toString();
        log.info("buildLendTrailLogAndSave 生成uuid = {}", uuid);
        FqlQueryAuthorityRequest.ExtTrade extTrade = fqlQueryAuthorityRequest.getExTradeObj();
        String amount = extTrade.getAmount();
        // 存起来，发送短信需要
        extTrade.setCardNo(cardNo);
        LendTrailLog record = new LendTrailLog();
        record.setSerial(uuid);
        record.setChannel(channel);
        record.setCuid(fqlQueryAuthorityRequest.getOpenId());
        record.setUid(lendTrailLog.getUid());
        record.setStage(extTrade.getFqNum());
        record.setPurpose(extTrade.getUsage());
        record.setExtInfo(JSON.toJSONString(extTrade));
        record.setStatus(LendTrialStatusEnum.SUCCESS.name());
        record.setBank(lendTrailLog.getBank());
        record.setAssetId(lendTrailLog.getAssetId());
        // 元转换分
        record.setAmount(StringUtils.isNotBlank(amount) ? new BigDecimal(amount).multiply(new BigDecimal(100)).longValue() : null);
        lendTrailLogWrapMapper.insertSelective(record);
    }

    private void buildBusRepayTrailLogAndSave(FqlQueryAuthorityRequest fqlQueryAuthorityRequest, LendOrderExt lendOrderExt,
                                              String channel, String bank, String cardNo) {
        FqlQueryAuthorityRequest.ExtRepay extRepay = fqlQueryAuthorityRequest.getExRepayObj();
        RepayModeEnum repayModeEnum = RepayTypeEnum.PAYOFF.getValue().equals(extRepay.getRepayType()) ? RepayModeEnum.PAYOFF : RepayModeEnum.SINGLE;
        String uuid = UUID.randomUUID().toString();
        log.info("buildBusRepayTrailLog 生成uuid = {}", uuid);
        RepayTrailLog record = new RepayTrailLog();
        record.setSerial(uuid);
        record.setChannel(channel);
        record.setCuid(fqlQueryAuthorityRequest.getOpenId());
        record.setUid(lendOrderExt.getUid());
        record.setOrderNo(lendOrderExt.getOrderNo());
        record.setStages(extRepay.getFqIndex());
        record.setRepayType(repayModeEnum.name());
        record.setBankCardNo(cardNo);
        record.setBank(bank);
        record.setAssetId(lendOrderExt.getAssetId());
        record.setStatus(LendTrialStatusEnum.SUCCESS.name());
        repayTrailLogWrapMapper.insertSelective(record);
    }


    /**
     * 查询绑卡记录
     *
     * @param channel
     * @param openId
     * @param cardIndex
     */
    private BindCard getCardBySerialStatus(String channel, String openId, String cardIndex) {
        // 查询绑卡记录
        BindCard bindCard = bindCardWrapMapper.getCardBySerialStatus(channel, openId, cardIndex, CardSignStatusEnum.Y.name());
        if (Objects.isNull(bindCard)) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_SIGN);
        }
        return bindCard;
    }

    /**
     * 用户是否已绑定资方卡
     */
//    private boolean isBankBindCard(String openId, String channel, String bankCardNo, String assetBank) {
//        // 绑卡资方
//        BindCard bindCardBank = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(openId, channel, bankCardNo, assetBank);
//        if (Objects.nonNull(bindCardBank) && CardSignStatusEnum.Y.name().equals(bindCardBank.getSignStatus())) {
//            return true;
//        }
//        return false;
//    }


}
