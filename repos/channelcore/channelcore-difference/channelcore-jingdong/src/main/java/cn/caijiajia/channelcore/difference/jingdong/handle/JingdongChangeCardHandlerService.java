package cn.caijiajia.channelcore.difference.jingdong.handle;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongBankCardInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.card.JingdongChangeCardRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.card.JingdongChangeCardResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.consts.CertificateType;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

@RestFulHandler(name = "jingdongChangeCard", describe = "【接口】京东银行卡变动")
public class JingdongChangeCardHandlerService extends AbsRestFulHandlerService<JingdongChangeCardRequest, JingdongChangeCardResponse> {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private IBindCardService bindCardServiceImpl;

    @Override
    public void verifyParameter(JingdongChangeCardRequest request) throws BizException {

    }

    @Override
    public JingdongChangeCardResponse handle(JingdongChangeCardRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
        JingdongChangeCardResponse response = JingdongChangeCardResponse.builder().build();
        JingdongBankCardInfo bankCardInfo = request.getBankCardInfo();
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(request.getApplyNo(), channel);
        LendOrderExt lendOrderExt = lendBasicService
                .queryExtBySerialAndChannel(request.getPaymentNo(), channel);
        //贷中绑卡并且保存批扣协议号
        BindCardInBo bindCard = BindCardInBo.builder().cardType(CardType.DEBIT.name())
                .uid(userApply.getUid()).name(bankCardInfo.getUsername()).cardNo(bankCardInfo.getCardNo())
                .cuid(userApply.getCuid()).serial(request.getChangeNo())
                .certificateNo(bankCardInfo.getCertificateNo()).mobile(bankCardInfo.getUserTel())
                .certificateType(CertificateType.ID_CARD.name()).channel(channel)
                .assetBank(lendOrderExt != null ? lendOrderExt.getBank() : null).agreementNo(bankCardInfo.getAgreementNo()).thirdPartyChannel(ThirdPartyChannel.WYZXPAY)
                .build();
        bindCardServiceImpl.idempCompelBindCard(bindCard);
        return response;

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
