package cn.caijiajia.channelcore.difference.vivo.handle;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendAccessRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendAccessResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

@RestFulHandler(name = "lendAccess", describe = "【接口】借款准入接口")
public class VivoLendAccessHandlerService extends AbsRestFulHandlerService<VivoLendAccessRequest, VivoLendAccessResponse> {
    @Resource
    private UserInfoLocalService userInfoLocalService;
    @Resource
    private ICardBasicService cardBasicService;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public void verifyParameter(VivoLendAccessRequest vivoLendAccessRequest) throws BizException {
    }

    @Override
    public VivoLendAccessResponse handle(VivoLendAccessRequest vivoLendAccessRequest) throws ServiceException {
        String cuid = vivoLendAccessRequest.getOpenId();
        String channel = HttpReqContextLocal.getChannel();
        LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(cuid, channel);
        if (lendTrailLog == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_TRIAL_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.LEND_TRIAL_NOT_EXIST.getMsg());
        }
        //查询卡片是否和资方签约
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(cuid, channel, vivoLendAccessRequest.getBankCardNo(), lendTrailLog.getBank());
        boolean isSign = null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus());
        if (isSign) {
            return VivoLendAccessResponse.builder().allowed(true).status("00").build();
        } else {
            return VivoLendAccessResponse.builder().allowed(false).status("02").build();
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