package cn.caijiajia.channelcore.difference.tcfq.conver.card;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card.TcfqSignCardRequest;
import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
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
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "signingCard")
public class TcfqSignCardConvertor extends TcfqGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TcfqSignCardRequest tcfqSignCardRequest = JSON.parseObject(requestBody, TcfqSignCardRequest.class);
        ValidateUtil.validate(tcfqSignCardRequest);
        String openId = tcfqSignCardRequest.getUserId();
        String serial = tcfqSignCardRequest.getBindNo();

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, SystemConstant.TCFQ_ROUTENAME);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamConvertException("credit Illegal"));
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
        //查询验证码发送记录表获取seqNo
        BindCard bindCard = bindCardWrapMapper.getCardBySerial(SystemConstant.TCFQ_ROUTENAME, openId, serial);
        PreconditionUtil.checkArgument(bindCard != null, () -> new ParamConvertException("serial Illegal"));
        Vcode vcode = vcodeService.getLastSeqNo(bindCard.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        PreconditionUtil.checkArgument(vcode != null, () -> new ParamConvertException("serial Illegal"));

        SigningCardRequest scr = new SigningCardRequest();
        scr.setUserId(userApply.getCuid());
        scr.setRequestNo(serial);
        scr.setVerifyCode(tcfqSignCardRequest.getVerifyCode());
        scr.setCardNo(bindCard.getBankCardNo());
        scr.setSeqNo(vcode.getSeqNo());
        return scr;
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("DefaultResponseBody Illegal"));
        return (DefaultResponseBody) obj;

    }

}
