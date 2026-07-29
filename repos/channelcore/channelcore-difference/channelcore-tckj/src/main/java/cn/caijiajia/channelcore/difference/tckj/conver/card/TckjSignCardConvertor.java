package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.tckj.constants.card.BindCardBizType;
import cn.caijiajia.channelcore.difference.tckj.constants.card.SignCardStatus;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjSignCardRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjSignCardResponse;
import cn.caijiajia.channelcore.difference.tckj.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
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
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "signingCard")
public class TckjSignCardConvertor extends TckjGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TckjSignCardRequest tckjSignCardRequest = JSON.parseObject(requestBody, TckjSignCardRequest.class);
        ValidateUtil.validate(tckjSignCardRequest);
        final String openId = tckjSignCardRequest.getOpenId();
        final Integer busiType = tckjSignCardRequest.getBusiType();
        Long serial = null;
        if (BindCardBizType.BIND_CARD.getCode().equals(busiType)) {
            serial = tckjSignCardRequest.getBindNo();
        }
        if (BindCardBizType.LEND.getCode().equals(busiType) || BindCardBizType.REPAY.getCode().equals(busiType)) {
            serial = tckjSignCardRequest.getSerialid();
        }
        PreconditionUtil.checkArgument(serial != null, () -> new ParamConvertException("serial Illegal"));

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, SystemConstant.TCKJ_ROUTENAME);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamConvertException("credit Illegal"));
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
        //查询验证码发送记录表获取seqNo
        BindCard bindCard = bindCardWrapMapper.getCardBySerial(SystemConstant.TCKJ_ROUTENAME, openId, String.valueOf(serial));
        PreconditionUtil.checkArgument(bindCard != null, () -> new ParamConvertException("serial Illegal"));
        Vcode vcode = vcodeService.getLastSeqNo(bindCard.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        PreconditionUtil.checkArgument(vcode != null, () -> new ParamConvertException("serial Illegal"));

        SigningCardRequest scr = new SigningCardRequest();
        scr.setUserId(userApply.getCuid());
        scr.setRequestNo(String.valueOf(serial));
        scr.setVerifyCode(tckjSignCardRequest.getVerifyCode());
        scr.setCardNo(bindCard.getBankCardNo());
        scr.setSeqNo(vcode.getSeqNo());
        if (BindCardBizType.LEND.getCode().equals(busiType)) {
            scr.setThirdOrderNo(String.valueOf(tckjSignCardRequest.getOrderId()));
        }
        if (BindCardBizType.REPAY.getCode().equals(busiType)) {
            scr.setRepaySerial(String.valueOf(tckjSignCardRequest.getRepayNo()));
        }
        return scr;
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("DefaultResponseBody Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;

        final String reasonCode = defaultResponseBody.getReasonCode();
        if (ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getCode().equals(reasonCode)) {
            return TckjSignCardResponse.builder()
                    .status(SignCardStatus.BIND_AGAIN.getCode())
                    .desc(ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getMsg())
                    .build();
        }

        if (!RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            return TckjSignCardResponse.builder()
                    .status(SignCardStatus.FAILED.getCode())
                    .desc(defaultResponseBody.getReasonMsg())
                    .build();
        }
        return TckjSignCardResponse.builder()
                .status(SignCardStatus.SUCCESS.getCode())
                .build();

    }

}
