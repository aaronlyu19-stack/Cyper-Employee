package cn.caijiajia.channelcore.difference.aqy.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.card.AqyBindCardRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.card.AqyBindCardResponse;
import cn.caijiajia.channelcore.difference.aqy.exception.ParamConvertException;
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
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;


/**
 * <pre>
 * 绑卡请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "bindCard")
public class AqyBindCardConvertor extends AqyGroovyHttpConvertor {

    /**
     * 验证码发送间隔
     * 单位毫秒
     */
    private static final Integer VCODE_INTERVAL = 60000;

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;


    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        AqyBindCardRequest aqyBindCardRequest = JSON.parseObject(requestBody, AqyBindCardRequest.class);
        ValidateUtil.validate(aqyBindCardRequest);
        final String openId = aqyBindCardRequest.getUserId();
        String bankCard = aqyBindCardRequest.getCardNo();

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, SystemConstant.AQY_ROUTENAME);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamConvertException("credit Illegal"));
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
        //验证码发送间隔校验
        Vcode vcode = vcodeService.getLastSeqNo(aqyBindCardRequest.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if (vcode != null && (System.currentTimeMillis() - vcode.getCreatedAt().getTime()) < VCODE_INTERVAL) {
            throw new ParamConvertException("短信发送太快，" + (VCODE_INTERVAL - (System.currentTimeMillis() - vcode.getCreatedAt().getTime())) / 1000 + "秒后重试哦");
        }
        return BindCardRequest.builder()
                .bankCard(bankCard)
                .bankNo(aqyBindCardRequest.getBankNo())
                .cardType(StringUtils.defaultString(aqyBindCardRequest.getCardType(), CardType.DEBIT.name()))
                .idNumber(aqyBindCardRequest.getIdNo())
                .requestNo(aqyBindCardRequest.getBindNo())
                .userId(openId)
                .userMobile(aqyBindCardRequest.getMobile())
                .userName(aqyBindCardRequest.getUserName())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof BindCardResponse, () -> new ParamConvertException("BindCardResponse Illegal"));
        BindCardResponse defaultResponseBody = (BindCardResponse) obj;
        if (RespChannelCoreCode.isSuccess(defaultResponseBody.getResult())) {
            return AqyBindCardResponse.aqyBindCardResponseBuilder()
                    .result(defaultResponseBody.getResult())
                    .codeLength(6)
                    .build();
        }
        return AqyBindCardResponse.aqyBindCardResponseBuilder()
                .result(defaultResponseBody.getResult())
                .reasonCode(defaultResponseBody.getReasonCode())
                .reasonMsg(defaultResponseBody.getReasonMsg())
                .build();
    }

}
