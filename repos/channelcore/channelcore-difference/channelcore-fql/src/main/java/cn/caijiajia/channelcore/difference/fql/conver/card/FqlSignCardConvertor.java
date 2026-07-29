package cn.caijiajia.channelcore.difference.fql.conver.card;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.fql.constants.card.FqlBindStateEnum;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlSignCardRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlSignCardResponse;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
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

import javax.annotation.Resource;


/**
 * <pre>
 * 绑卡签约请求参数转换
 * </pre>
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "signingCard")
public class FqlSignCardConvertor extends FqlGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        FqlSignCardRequest fqlSignCardRequest = JSON.parseObject(requestBody, FqlSignCardRequest.class);
        ValidateUtil.validate(fqlSignCardRequest);
        String openId = fqlSignCardRequest.getOpenId();
        String serial = fqlSignCardRequest.getToken();

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, SystemConstant.FQL_ROUTENAME);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamConvertException("credit Illegal"));
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
        //查询验证码发送记录表获取seqNo
        BindCard bindCard = bindCardWrapMapper.getCardBySerial(SystemConstant.FQL_ROUTENAME, openId, serial);
        PreconditionUtil.checkArgument(bindCard != null, () -> new ParamConvertException("serial Illegal"));
        Vcode vcode = vcodeService.getLastSeqNo(bindCard.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        PreconditionUtil.checkArgument(vcode != null, () -> new ParamConvertException("serial Illegal"));

        SigningCardRequest scr = new SigningCardRequest();
        scr.setUserId(userApply.getCuid());
        scr.setRequestNo(serial);
        scr.setVerifyCode(fqlSignCardRequest.getValidCode());
        scr.setCardNo(bindCard.getBankCardNo());
        scr.setSeqNo(vcode.getSeqNo());
        return scr;
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("DefaultResponseBody Illegal"));
        DefaultResponseBody result = (DefaultResponseBody) obj;
        FqlSignCardResponse fqlSignCardResponse = new FqlSignCardResponse();

        if (RespChannelCoreCode.SUCCESS.getCode().equals(result.getReasonCode())) {
            fqlSignCardResponse.setBindState(FqlBindStateEnum.SUCCESS.getValue());
            return fqlSignCardResponse;
        }
        fqlSignCardResponse.setBindState(FqlBindStateEnum.FAIL.getValue());
        fqlSignCardResponse.setReason(result.getReasonMsg());
        return fqlSignCardResponse;
    }

}
