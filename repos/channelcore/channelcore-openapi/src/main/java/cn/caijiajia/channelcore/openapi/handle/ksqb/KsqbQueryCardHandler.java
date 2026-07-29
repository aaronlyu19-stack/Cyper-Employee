package cn.caijiajia.channelcore.openapi.handle.ksqb;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbQueryCardRequest;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbQueryCardResponse;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * 查询还款银行卡
 * @author wuxiaoxing
 * @date 2024/5/14 13:49
 */
@RestFulHandler(name = "ksqbQueryCard", describe = "【接口】查询还款银行卡")
public class KsqbQueryCardHandler extends AbsRestFulHandlerService<KsqbQueryCardRequest, KsqbQueryCardResponse> {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ICardBasicService cardBasicService;//卡service
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;

    /**
     * 校验
     * @param ksqbQueryCardRequest 请求
     * @throws BizException 异常
     */
    @Override
    public void verifyParameter(KsqbQueryCardRequest ksqbQueryCardRequest) throws BizException {

    }

    @Override
    public KsqbQueryCardResponse handle(KsqbQueryCardRequest ksqbQueryCardRequest) throws ServiceException {
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(ksqbQueryCardRequest.getApplyNo(), ksqbQueryCardRequest.getChannel());
        if(Objects.isNull(userApply)){
            // 不存在授信
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }
        UserInfo userInfo = userInfoWrapMapper.queryByCuidAndChannel(userApply.getCuid(), userApply.getChannel());
        if (userInfo == null) {
            // 用户不存在
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(userApply.getCuid(), userApply.getChannel(), userInfo.getDefaultRepayCard());
        if(Objects.isNull(bindCard)){
            // 没有绑定卡片
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(),ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }

        KsqbQueryCardResponse response = new KsqbQueryCardResponse();
        response.setBankCardNo(bindCard.getBankCardNo());
        response.setBankCardId(bindCard.getCardId());
        response.setIdCardNo(bindCard.getIdNo());
        response.setBankName(bindCard.getBankName());
        response.setMobile(bindCard.getMobile());
        response.setBankCode(bindCard.getBankCode());
        response.setName(bindCard.getName());
        return response;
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
