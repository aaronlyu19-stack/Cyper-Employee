package cn.caijiajia.channelcore.difference.tcfq.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.tcfq.constants.card.BindCardBizType;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card.TcfqBindCardRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card.TcfqBindCardResponse;
import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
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
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;


/**
 * <pre>
 * 绑卡请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "bindCard")
public class TcfqBindCardConvertor extends TcfqGroovyHttpConvertor {

    /**
     * 验证码发送间隔
     * 单位毫秒
     */
    private static final Integer VCODE_INTERVAL = 60000;

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IVcodeService vcodeService;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;


    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TcfqBindCardRequest tcfqBindCardRequest = JSON.parseObject(requestBody, TcfqBindCardRequest.class);
        ValidateUtil.validate(tcfqBindCardRequest);
        final String openId = tcfqBindCardRequest.getUserId();
        String busiType = tcfqBindCardRequest.getSceneType();
        String bankCard = tcfqBindCardRequest.getCardNo();

        // 校验授信信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(openId, SystemConstant.TCFQ_ROUTENAME);
        PreconditionUtil.checkArgument(userApply != null, () -> new ParamConvertException("credit Illegal"));
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
        //验证码发送间隔校验
        Vcode vcode = vcodeService.getLastSeqNo(tcfqBindCardRequest.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        if (vcode != null && (System.currentTimeMillis() - vcode.getCreatedAt().getTime()) < VCODE_INTERVAL) {
            throw new ParamConvertException("短信发送太快，" + (VCODE_INTERVAL - (System.currentTimeMillis() - vcode.getCreatedAt().getTime())) / 1000 + "秒后重试哦");
        }

        final String lastTrialSerial = tcfqBindCardRequest.getLastTrialSerial();
        String assetBank = null;
        String assetId = null;
        // 借款二次绑卡
        if (BindCardBizType.LEND.name().equals(busiType)) {
            LendTrailLog lendTrailLog;
            if (StringUtils.isNotBlank(lastTrialSerial)) {
                lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogBySerialAndChannelLatest(lastTrialSerial, SystemConstant.TCFQ_ROUTENAME);
            } else {
                lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(openId, SystemConstant.TCFQ_ROUTENAME);
            }
            PreconditionUtil.checkArgument(lendTrailLog != null && lendTrailLog.getCuid().equals(openId), () -> new ParamConvertException("lendTrailLog Illegal"));
            assetBank = lendTrailLog.getBank();
            assetId = lendTrailLog.getAssetId();
        }
        // 还款二次绑卡
        if (BindCardBizType.REPAY.name().equals(busiType)) {
            RepayTrailLog repayTrailLog;
            if (StringUtils.isNotBlank(lastTrialSerial)) {
                repayTrailLog = repayTrailLogWrapMapper.getRepayTrailLogBySerialAndChannelLatest(lastTrialSerial, SystemConstant.TCFQ_ROUTENAME);
            } else {
                repayTrailLog = repayTrailLogWrapMapper.getRepayTrailLogByCuidAndChannelLatest(openId, SystemConstant.TCFQ_ROUTENAME);
            }
            PreconditionUtil.checkArgument(repayTrailLog != null && repayTrailLog.getCuid().equals(openId), () -> new ParamConvertException("repayTrailLog Illegal"));
            assetBank = repayTrailLog.getBank();
            assetId = repayTrailLog.getAssetId();
        }

        return BindCardRequest.builder()
                .bankCard(bankCard)
                .bankNo(tcfqBindCardRequest.getBankNo())
                .cardType(StringUtils.defaultString(tcfqBindCardRequest.getCardType(), CardType.DEBIT.name()))
                .idNumber(tcfqBindCardRequest.getIdNo())
                .requestNo(tcfqBindCardRequest.getBindNo())
                .userId(openId)
                .userMobile(tcfqBindCardRequest.getMobile())
                .userName(tcfqBindCardRequest.getUserName())
                .assetBank(assetBank)
                .assetId(assetId)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof BindCardResponse, () -> new ParamConvertException("BindCardResponse Illegal"));
        BindCardResponse defaultResponseBody = (BindCardResponse) obj;
        if (RespChannelCoreCode.isSuccess(defaultResponseBody.getResult())) {
            return TcfqBindCardResponse.tcfqBindCardResponseBuilder()
                    .result(defaultResponseBody.getResult())
                    .codeLength(6)
                    .build();
        }
        return TcfqBindCardResponse.tcfqBindCardResponseBuilder()
                .result(defaultResponseBody.getResult())
                .reasonCode(defaultResponseBody.getReasonCode())
                .reasonMsg(defaultResponseBody.getReasonMsg())
                .build();
    }

}
