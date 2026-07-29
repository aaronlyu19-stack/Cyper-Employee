package cn.caijiajia.channelcore.difference.vivo.handle;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayAccessRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayAccessResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

@RestFulHandler(name = "repayAccess", describe = "【接口】借款准入接口")
public class VivoRepayAccessHandlerService extends AbsRestFulHandlerService<VivoRepayAccessRequest, VivoRepayAccessResponse> {
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Override
    public void verifyParameter(VivoRepayAccessRequest vivoRepayAccessRequest) throws BizException {
    }

    @Override
    public VivoRepayAccessResponse handle(VivoRepayAccessRequest vivoRepayAccessRequest) throws ServiceException {
        String cuid = vivoRepayAccessRequest.getOpenId();
        String channel = HttpReqContextLocal.getChannel();
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtBySerialAndChannel(vivoRepayAccessRequest.getTransRefNoList().get(0), channel);
        if (lendOrderExt == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        //查询卡片是否和资方签约
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(cuid, channel, vivoRepayAccessRequest.getBankCardNo(), lendOrderExt.getBank());
        boolean isSign = null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus());
        if (isSign) {
            return VivoRepayAccessResponse.builder().allowed(true).status("00").build();
        } else {
            return VivoRepayAccessResponse.builder().allowed(false).status("02").build();
        }

    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}