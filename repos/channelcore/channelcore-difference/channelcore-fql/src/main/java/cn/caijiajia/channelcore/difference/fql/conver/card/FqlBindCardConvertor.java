package cn.caijiajia.channelcore.difference.fql.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.fql.constants.card.FqlBankAbbrEnum;
import cn.caijiajia.channelcore.difference.fql.constants.card.FqlSendStateEnum;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlBindCardRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlBindCardResponse;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.UUID;


/**
 * <pre>
 * 绑卡请求参数转换
 * </pre>
 *
 * @author admin
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "bindCard")
public class FqlBindCardConvertor extends FqlGroovyHttpConvertor {

    /**
     * 验证码发送间隔
     * 单位毫秒
     */
    private static final Integer VCODE_INTERVAL = 60000;

    private static final String BIND_CARD_REQUEST_NO = "bindCardRequestNo";

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;


    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        FqlBindCardRequest fqlBindCardRequest = JSON.parseObject(requestBody, FqlBindCardRequest.class);
        ValidateUtil.validate(fqlBindCardRequest);
        final String openId = fqlBindCardRequest.getOpenId();
        String bankCard = fqlBindCardRequest.getCardNo();
        String bankCode = fqlBindCardRequest.getBankCode();

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, SystemConstant.FQL_ROUTENAME);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamConvertException("credit Illegal"));
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
        //验证码发送间隔校验
        Vcode vcode = vcodeService.getLastSeqNo(fqlBindCardRequest.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if (vcode != null && (System.currentTimeMillis() - vcode.getCreatedAt().getTime()) < VCODE_INTERVAL) {
            throw new ParamConvertException("短信发送太快，" + (VCODE_INTERVAL - (System.currentTimeMillis() - vcode.getCreatedAt().getTime())) / 1000 + "秒后重试哦");
        }
        // 映射银行名称
        FqlBankAbbrEnum fqlBankAbbrEnum = FqlBankAbbrEnum.resolveByAbbr(bankCode);

        String requestNo = UuidUtil.uuid();
        logger.info("生成绑卡流水号 = {}", requestNo);
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(BIND_CARD_REQUEST_NO, requestNo);
        return BindCardRequest.builder()
                .bankCard(bankCard)
                .cardType(CardType.DEBIT.name())
                .idNumber(fqlBindCardRequest.getCreditId())
                .requestNo(requestNo)
                .userId(openId)
                .userMobile(fqlBindCardRequest.getMobile())
                .userName(fqlBindCardRequest.getName())
                .bankNo(bankCode)
                .bankName(Objects.nonNull(fqlBankAbbrEnum) ? fqlBankAbbrEnum.getValue() : null)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof BindCardResponse, () -> new ParamConvertException("BindCardResponse Illegal"));
        BindCardResponse defaultResponseBody = (BindCardResponse) obj;
        FqlBindCardResponse fqlBindCardResponse = new FqlBindCardResponse();
        if (RespChannelCoreCode.isSuccess(defaultResponseBody.getResult())) {
            Object requestNo = HttpReqContextLocal.getArgs().get(BIND_CARD_REQUEST_NO);
            fqlBindCardResponse.setToken(requestNo.toString());
            fqlBindCardResponse.setSendState(FqlSendStateEnum.SUCCESS.getValue());
            return fqlBindCardResponse;
        }
        fqlBindCardResponse.setSendState(FqlSendStateEnum.FAIL.getValue());
        fqlBindCardResponse.setReason(defaultResponseBody.getReasonMsg());
        return fqlBindCardResponse;
    }

}
