package cn.caijiajia.channelcore.difference.skzx.conver.access;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.access.AccessReasonCode;
import cn.caijiajia.channelcore.difference.skzx.constants.access.AccessResult;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.access.SkzxAccessRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.access.SkzxAccessResponse;
import cn.caijiajia.channelcore.difference.skzx.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.Md5TypeEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.consts.StrategyRefused;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Map;

import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_CERTIFICATENO;
import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_MOBILECERTIFICATENO;

/**
 * <pre>
 * 撞库请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "access")
public class SkzxAccessConvertor extends SkzxGroovyHttpConvertor {

    @Autowired
    private ICreditQueryService creditQueryService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        SkzxAccessRequest skzxAccessRequest = JSON.parseObject(requestBody, SkzxAccessRequest.class);
        ValidateUtil.validate(skzxAccessRequest);
        String mode = skzxAccessRequest.getMode();
        PreconditionUtil.checkArgument(SkzxConstants.ACCESS_MD5_MODE.equals(mode) || SkzxConstants.ACCESS_MD5_MODE_NEW.equals(mode),
                () -> new ParamConvertException("mode Illegal"));

        String md5 = skzxAccessRequest.getMd5();
        String userId = skzxAccessRequest.getMd5();
        String idNoMd5 = null;
        String mobileMd5 = null;
        Md5TypeEnum md5TypeEnum = MD5_TYPE_CERTIFICATENO;
        if (SkzxConstants.ACCESS_MD5_MODE.equals(mode)) {
            // 解析用户加密信息
            String[] split = StringUtils.split(skzxAccessRequest.getMd5(), "_");
            PreconditionUtil.checkArgument(split != null && split.length == 2, () -> new ParamConvertException("md5 Illegal"));
            idNoMd5 = split[0];
            mobileMd5 = split[1];
            md5 = idNoMd5;
            userId = idNoMd5;
        }
        if (SkzxConstants.ACCESS_MD5_MODE_NEW.equals(mode)) {
            md5TypeEnum = MD5_TYPE_MOBILECERTIFICATENO;
        }

        // 构建撞库对象
        return AccessExtendRequest.accessV1RequestBuilder()
                .channel(SystemChannel.SKZX.getChannel())
                .idNoMd5(idNoMd5)
                .md5(md5)
                .md5Type(md5TypeEnum)
                .mobileMd5(mobileMd5)
                .userId(userId)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("AccessResponse Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        // 撞库成功
        if (RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            return SkzxAccessResponse.builder()
                    .result(AccessResult.ACCEPT.name())
                    .reasonCode(AccessReasonCode.ICE3101.name())
                    .reasonMsg(AccessReasonCode.ICE3101.getMsg())
                    .build();
        }
        String reasonMsg = defaultResponseBody.getReasonMsg();
        StrategyRefused strategyRefused = StrategyRefused.valueFrom(reasonMsg);
        // 存量用户判断
        if (StrategyRefused.STOCK_CUSTOMERS.equals(strategyRefused)) {
            return getSkzxAccessResponse();
        }
        // 撞库拒绝
        return SkzxAccessResponse.builder()
                .result(AccessResult.REJECT.name())
                .reasonCode(AccessReasonCode.ICE3198.name())
                .reasonMsg(AccessReasonCode.ICE3198.getMsg())
                .build();
    }

    /**
     * 存量用户处理
     *
     * @return
     */
    private SkzxAccessResponse getSkzxAccessResponse() {
        Map<String, Object> args = HttpReqContextLocal.getArgs();
        if (!args.isEmpty() && args.containsKey(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER)) {
            String uid = (String) args.get(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER);
            UserApply ua = userApplyWrapMapper.getUserApply(uid, SystemConstant.SKZX_ROUTENAME);
            if (ua == null) {
                return SkzxAccessResponse.builder()
                        .result(AccessResult.REJECT.name())
                        .reasonCode(AccessReasonCode.ICE3196.name())
                        .reasonMsg(AccessReasonCode.ICE3196.getMsg())
                        .build();
            }
            QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(uid, SystemConstant.SKZX_ROUTENAME);
            AccountsResp accountResp = null;
            Object account = HttpReqContextLocal.getArgs().get("account");
            if (account instanceof AccountsResp) {
                accountResp = (AccountsResp) account;
            }
            if (queryCreditResponse != null && accountResp != null) {
                final Integer limit = ObjectUtils.defaultIfNull(accountResp.getAvailableLimit(), 0);
                final Integer minAmount = ObjectUtils.defaultIfNull(queryCreditResponse.getMinAmount(), 0);
                if (limit >= minAmount) {
                    return SkzxAccessResponse.builder()
                            .result(AccessResult.ACCEPT.name())
                            .reasonCode(AccessReasonCode.ICE3102.name())
                            .reasonMsg(AccessReasonCode.ICE3102.getMsg())
                            .build();
                } else {
                    return SkzxAccessResponse.builder()
                            .result(AccessResult.ACCEPT.name())
                            .reasonCode(AccessReasonCode.ICE3103.name())
                            .reasonMsg(AccessReasonCode.ICE3103.getMsg())
                            .build();
                }
            }
        }
        return SkzxAccessResponse.builder()
                .result(AccessResult.REJECT.name())
                .reasonCode(AccessReasonCode.ICE3196.name())
                .reasonMsg(AccessReasonCode.ICE3196.getMsg())
                .build();
    }
}
