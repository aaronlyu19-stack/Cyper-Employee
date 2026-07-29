package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * <pre>
 * 小赢卡贷绑卡
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service("xykdTradeSmsVerifyConvertServiceImpl")
public class TradeSmsVerifyConvertServiceImpl extends SignCardConvertServiceImpl implements IConvertService {

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;

    @Override
    public String scene() {
        return RouteKey.TRADE_SMS_VERIFY;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        SigningCardRequest signingCardRequest = (SigningCardRequest) requestBody;
        final String openId = signingCardRequest.getUserId();
        final String channel = ParameterThreadLocal.getRequestChannel();
        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, channel);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamCheckException("用户未授信"));
        // 埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
        // 获取卡号
        final Object bankCardId = JSONPath.read(req.toString(), "$.content.bankCardId");
        PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(bankCardId), () -> new ParamCheckException("bankCardId不能为空"));
        final BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardId(openId, channel, (String) bankCardId);
        PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(bindCard), () -> new ParamCheckException("bankCardId非法"));

        Vcode vcode = vcodeService.getLastSeqNo(bindCard.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        PreconditionUtil.checkArgument(vcode != null, () -> new ParamCheckException("bankCardId非法"));

        //取验证码对应的绑卡记录
        BindCard signCard = bindCardWrapMapper.selectByPrimaryKey(Long.valueOf(vcode.getBindCardId()));
        PreconditionUtil.checkArgument(null != signCard, () -> new ParamCheckException("无绑卡记录"));

        signingCardRequest.setRequestNo(signCard.getSerial());
        signingCardRequest.setUserId(userApply.getCuid());
        signingCardRequest.setCardNo(bindCard.getBankCardNo());
        signingCardRequest.setSeqNo(vcode.getSeqNo());

        return requestBody;
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }
}
