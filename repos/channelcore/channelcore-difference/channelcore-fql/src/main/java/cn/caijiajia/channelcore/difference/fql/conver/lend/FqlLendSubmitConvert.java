package cn.caijiajia.channelcore.difference.fql.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendSubmitRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendSubmitResponse;
import cn.caijiajia.channelcore.difference.fql.exception.FqlBizException;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import java.util.Objects;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;

/**
 * @author wuxiaoxing
 * @date 2022/10/27 15:04
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "lendSubmit")
public class FqlLendSubmitConvert extends FqlGroovyHttpConvertor {

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Resource
    private ICardBasicService cardBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        FqlLendSubmitRequest fqlLendSubmitRequest = JSON.parseObject(obj.toString(), FqlLendSubmitRequest.class);
        HttpReqContextLocal.get().getArguments().put("fqlLendSubmitRequest", fqlLendSubmitRequest);
        ValidateUtil.validate(fqlLendSubmitRequest);
        fqlLendSubmitRequest.setExtendInfo(null);
        String channel = HttpReqContextLocal.getChannel();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigV1(channel);
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuid(fqlLendSubmitRequest.getOpenId(), channel);
        if (ua == null) {
            throw new BizException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }

        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndSerial(fqlLendSubmitRequest.getOpenId(), FQL_ROUTENAME,
                fqlLendSubmitRequest.getCardIndex());

        if (Objects.isNull(bindCard)){
            throw new FqlBizException("银行卡未绑卡");
        }

        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(ua.getCuid());
        lendSubmitRequest.setThirdOrderNo(fqlLendSubmitRequest.getFqlOrderId());
        lendSubmitRequest.setProductId(channelConfig.getChannelBaseConfig().getProductId());
        lendSubmitRequest.setAmount(NumberUtil.yuan2Fen(fqlLendSubmitRequest.getAmount()));
        lendSubmitRequest.setStage(fqlLendSubmitRequest.getFqNum());
        lendSubmitRequest.setTermUnit(2);
        lendSubmitRequest.setLoanPurpose(fqlLendSubmitRequest.getUsage());
        lendSubmitRequest.setBankCard(bindCard.getBankCardNo());
        lendSubmitRequest.setBankName(bindCard.getBankName());
        lendSubmitRequest.setBankCode(bindCard.getBankCode());
        lendSubmitRequest.setName(bindCard.getName());
        lendSubmitRequest.setMobile(bindCard.getMobile());
        lendSubmitRequest.setCertificateNo(bindCard.getIdNo());
        lendSubmitRequest.setExtInfo(JSON.toJSONString(fqlLendSubmitRequest));
        return lendSubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        FqlLendSubmitRequest fqlLendSubmitRequest = (FqlLendSubmitRequest) HttpReqContextLocal.getArgs().get("fqlLendSubmitRequest");
        return FqlLendSubmitResponse.builder()
                .createOrderState(1)
                .partnerOrderId("H"+fqlLendSubmitRequest.getFqlOrderId())
                .build();
    }

}
