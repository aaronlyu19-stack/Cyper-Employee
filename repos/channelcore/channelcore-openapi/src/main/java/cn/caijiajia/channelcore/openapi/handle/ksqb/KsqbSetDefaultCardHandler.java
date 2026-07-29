package cn.caijiajia.channelcore.openapi.handle.ksqb;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbSetDefaultCardRequest;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 更换代扣卡
 * @author wuxiaoxing
 * @date 2024/5/14 13:49
 */
@RestFulHandler(name = "ksqbSetDefaultCard", describe = "【接口】更换代扣卡")
public class KsqbSetDefaultCardHandler extends AbsRestFulHandlerService<KsqbSetDefaultCardRequest, DefaultResponseBody> {
    @Resource
    private IBindCardService bindCardService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ICardBasicService cardBasicService;
    /**
     * 校验
     * @param ksqbSetDefaultCardRequest 请求
     * @throws BizException 异常
     */
    @Override
    public void verifyParameter(KsqbSetDefaultCardRequest ksqbSetDefaultCardRequest) throws BizException {

    }

    @Override
    public DefaultResponseBody handle(KsqbSetDefaultCardRequest ksqbSetDefaultCardRequest) throws ServiceException {

        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(ksqbSetDefaultCardRequest.getApplyNo(), ksqbSetDefaultCardRequest.getChannel());
        if(Objects.isNull(userApply)){
            //不存在授信
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }

        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(userApply.getCuid(), userApply.getChannel(),
                ksqbSetDefaultCardRequest.getBankCardNo(),CommonConsts.PAYMENT_BIND_CARD);
        if(Objects.isNull(bindCard) || !"Y".equals(bindCard.getSignStatus())){
            //没有绑定卡片
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }

        bindCardService.setDefaultCard(bindCard.getCuid(),bindCard.getChannel(),bindCard.getBankCardNo());
        return DefaultResponseBody.success();
    }

    /**
     * 请求转换
     * @param request 请求
     * @return 装换后对象
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 响应转换
     * @param o 响应
     * @return 装换后对象
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}
