package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.constants.channelfront.BindCardScene;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.consts.CertificateType;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

/**
 * 无uid绑卡接口
 *
 * @author wangtaotao
 * @date 2025/5/21
 */
@RestFulHandler(name = "bindCardWithoutUid", describe = "【接口】无uid绑卡接口")
public class BindCardWithoutUidHandlerService extends AbsRestFulHandlerService<BindCardRequest, BindCardResponse> {

    @Resource
    private IBindCardService bindCardService;
    @Resource
    private BindCardLocalService bindCardLocalService;
    @Autowired
    private DistributedLock distributedLock;

    @Override
    public void verifyParameter(BindCardRequest request) throws BizException {
        // 仅支持绑卡和借款场景的无uid绑卡
        if (BindCardScene.REPAY.name().equals(request.getScene())) {
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "不支持的绑卡场景");
        }
    }


    @Override
    public BindCardResponse handle(BindCardRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
        String key = "CC:UA:bindCardWithoutUid:" + request.getBankCard() + channel;
        try {
            distributedLock.lock(key);
            logger.info("######绑卡:{}", key);
            return this.process(request);
        } catch (Exception e) {
            logger.error("处理发生错误:bindCardWithoutUid:" + key, e);
            throw e;
        } finally {
            distributedLock.unlock(key);
        }
    }

    private BindCardResponse process(BindCardRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        logger.info("绑卡功能->渠道:{}请求参数:{}", channel, JSONObject.toJSON(request));
        // 幂等检查
        BindCard card = bindCardLocalService.getCardBySerial(channel, request.getUserId(), request.getRequestNo());
        if (card != null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REQUEST_NO_REPEAT.getCode(),
                    ChannelBusinessErrorEnum.REQUEST_NO_REPEAT.getMsg());
        }
        // 绑卡参数转换
        BindCardInBo cardInBo = (BindCardInBo) convertToDo(request);

        try {
            // 保存绑卡记录
            bindCardService.bindCardWithoutUid(cardInBo);
            // 绑卡申请
            final String seqNo = bindCardService.sendCardSigningCodeWithoutUid(cardInBo);
            // 返回响应
            BindCardResponse response = new BindCardResponse();
            response.setResult(RespChannelCoreCode.STATUS_S.getCode());
            response.setSignStatus(Indicator.N.name());
            response.setUserId(request.getUserId());
            response.setSeqNo(seqNo);
            return response;
        } catch (Exception e) {
            logger.error("处理发生错误:bindCardWithoutUid", e);
            String code = ChannelBusinessErrorEnum.SERVICE_ERROR.getCode();
            String msg = ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg();
            if (e instanceof ServiceException) {
                ServiceException se = (ServiceException) e;
                code = se.getErrorCode();
                msg = se.getErrorMessage();
            }
            BindCardResponse response = new BindCardResponse();
            response.setResult(RespChannelCoreCode.STATUS_F.getCode());
            response.setReasonCode(code);
            response.setReasonMsg(msg);
            if (ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode().equals(response.getReasonCode())) {
                response.setSignStatus(Indicator.Y.name());
            }
            return response;
        }
    }

    @Override
    public Object convertToDo(Request request) {
        BindCardRequest cardRequest = (BindCardRequest) request;
        String cuid = cardRequest.getUserId();
        String channel = HttpReqContextLocal.getChannel();
        return BindCardInBo.builder()
                .serial(cardRequest.getRequestNo())
                .cuid(cuid)
                .cardNo(cardRequest.getBankCard())
                .name(cardRequest.getUserName())
                .mobile(cardRequest.getUserMobile())
                .channel(channel)
                .cardType(cardRequest.getCardType())
                .creditLimit(cardRequest.getCardLimit())
                .certificateNo(cardRequest.getIdNumber())
                .certificateType(CertificateType.ID_CARD.name())
                .bankCode(cardRequest.getBankNo())
                .bankName(cardRequest.getBankName())
                .bankAddress(cardRequest.getBankAddress())
                .assetBank(cardRequest.getAssetBank())
                .assetId(cardRequest.getAssetId())
                .businessType(cardRequest.getBusinessType())
                .build();
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

}
