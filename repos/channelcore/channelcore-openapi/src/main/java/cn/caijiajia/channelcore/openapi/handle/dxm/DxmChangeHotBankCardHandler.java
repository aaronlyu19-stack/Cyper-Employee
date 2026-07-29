package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmChangeHotBankCardRequest;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;


/**
 * 交易发送短信
 * (借还款)二次绑卡
 */
@RestFulHandler(name = "changeHotBankCard", describe = "【接口】更新最近使用卡")
public class DxmChangeHotBankCardHandler extends AbsRestFulHandlerService<DxmChangeHotBankCardRequest, DefaultResponseBody> {

    @Autowired
    public ICardBasicService cardBasicService;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;

    @Override
    public void verifyParameter(DxmChangeHotBankCardRequest request) throws BizException {
        // 预借款场景不校验用户信息
        if (!Indicator.Y.equals(request.getChangeHotCardWithoutUid())) {
            UserInfo userInfo = userInfoWrapMapper.queryByCuidAndChannel(request.getUserId(), SystemConstant.DXM_ROUTENAME);
            if (userInfo == null) {
                throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                        ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
            }
        }

        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), SystemConstant.DXM_ROUTENAME, request.getBankCard(), CommonConsts.PAYMENT_BIND_CARD);
        if(Objects.isNull(bindCard) || !"Y".equals(bindCard.getSignStatus())){
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), "银行卡未绑定");
        }
        if(StringUtils.isNotBlank(request.getIdNumber()) && !StringUtils.equals(request.getIdNumber(),bindCard.getIdNo())){
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), "身份信息不匹配");
        }

    }

    @Override
    public DefaultResponseBody handle(DxmChangeHotBankCardRequest request) throws ServiceException {
        // 预借款场景不做任何变更
        if (Indicator.Y.equals(request.getChangeHotCardWithoutUid())) {
            return DefaultResponseBody.success();
        }
        userInfoWrapMapper.updateDefaultCard(request.getUserId(), SystemConstant.DXM_ROUTENAME, request.getBankCard());
        return DefaultResponseBody.success();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

}
