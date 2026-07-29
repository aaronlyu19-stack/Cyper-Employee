package cn.caijiajia.channelcore.difference.bairong.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.card.BaiRongSigningCardRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.card.BaiRongSigningCardResponse;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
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
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import java.util.Optional;
import javax.annotation.Resource;

@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "signingCard")
public class BaiRongSigningCardConvert extends BairongGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;

    @Override
    public Request convertorToRequest(Object obj) {
        BaiRongSigningCardRequest baiRongSigningCardRequest = JSONObject.parseObject(obj.toString(), BaiRongSigningCardRequest.class);
        ValidateUtil.validate(baiRongSigningCardRequest);
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(baiRongSigningCardRequest.getApplyId(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userApply).map(UserApply::getUid).orElse(""));
        //查询验证码发送记录表获取seqNo
        Vcode vcode = vcodeService.getLastSeqNo(baiRongSigningCardRequest.getPhone(), VcodeTemplateEnum.BIND_DEBIT.name());
        if(vcode==null){
            throw new ServiceException(ChannelBusinessErrorEnum.VCODE_SEND_NOT_FIND);
        }
        SigningCardRequest scr = new SigningCardRequest();
        scr.setUserId(userApply.getCuid());
        scr.setRequestNo(UuidUtil.uuid());
        scr.setVerifyCode(baiRongSigningCardRequest.getCaptcha());
        scr.setCardNo(baiRongSigningCardRequest.getBankCardNum());
        scr.setSeqNo(vcode.getSeqNo());
        return scr;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        BaiRongSigningCardResponse baiRongSigningCardResponse=new BaiRongSigningCardResponse();
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            baiRongSigningCardResponse.setStatus(RespBairongSysCode.BIND_CARD_STATUS_FAILURED.getCode());
            baiRongSigningCardResponse.setRemark(defaultResponseBody.getReasonMsg());
            return BairongOutDTO.success(JSONObject.toJSONString(baiRongSigningCardResponse));
        }

        baiRongSigningCardResponse.setStatus(RespBairongSysCode.BIND_CARD_STATUS_SUCCESS.getCode());
        return BairongOutDTO.success(JSONObject.toJSONString(baiRongSigningCardResponse));

    }

}
