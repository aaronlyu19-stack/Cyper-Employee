package cn.caijiajia.channelcore.difference.zhongan.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card.ZhonganSigningCardRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card.ZhonganSigningCardResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Optional;

@HttpHandlerConvertor(routeName = ZhonganSystemConstant.RouteName_Code, routeKey = "signingCard")
public class ZhonganSigningCardConvert extends ZhonganGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganSigningCardRequest zhonganSigningCardRequest = JSONObject.parseObject(obj.toString(), ZhonganSigningCardRequest.class);
        ValidateUtil.validate(zhonganSigningCardRequest);
        HttpReqContextLocal.getArgs().put("zhonganSigningCardRequest", zhonganSigningCardRequest);
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(zhonganSigningCardRequest.getThirdUserNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        //查询验证码发送记录表获取seqNo
        Vcode vcode = vcodeService.getLastSeqNo(zhonganSigningCardRequest.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if (vcode == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.VCODE_SEND_NOT_FIND);
        }

        SigningCardRequest scr = new SigningCardRequest();
        scr.setUserId(userApply.getCuid());
        scr.setRequestNo(zhonganSigningCardRequest.getOtpApplyNo());
        scr.setVerifyCode(zhonganSigningCardRequest.getVerifyCode());
        scr.setCardNo(zhonganSigningCardRequest.getCardNo());
        scr.setSeqNo(vcode.getSeqNo());

        return scr;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        ZhonganSigningCardResponse zhonganSigningCardResponse = new ZhonganSigningCardResponse();
        zhonganResponseBody.setResult(zhonganSigningCardResponse);
        ZhonganSigningCardRequest zhonganSigningCardRequest = (ZhonganSigningCardRequest) HttpReqContextLocal.getArgs().get("zhonganSigningCardRequest");
        zhonganSigningCardResponse.setOuterApplyNo(zhonganSigningCardRequest.getOuterApplyNo());
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            zhonganSigningCardResponse.setStatus("2");
            zhonganSigningCardResponse.setResultMsg(defaultResponseBody.getReasonMsg());
            return zhonganResponseBody;
        } else {
            zhonganSigningCardResponse.setStatus("1");
            return zhonganResponseBody;
        }

    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        ZhonganSigningCardResponse zhonganSigningCardResponse = new ZhonganSigningCardResponse();
        zhonganResponseBody.setResult(zhonganSigningCardResponse);
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (StringUtils.equals(ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getCode(),
                    se.getErrorCode())) {
                //轻资产需要两次签约的返回对方成功状态，重新回到借款页面选择卡片
                zhonganSigningCardResponse.setStatus("1");
                return zhonganResponseBody;
            }
        }
        return super.exceptionConvert(throwable);
    }
}
