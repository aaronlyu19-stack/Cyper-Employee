package cn.caijiajia.channelcore.difference.tckj.conver.access;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.tckj.constants.ResCode;
import cn.caijiajia.channelcore.difference.tckj.constants.access.AccessCreditStatus;
import cn.caijiajia.channelcore.difference.tckj.constants.access.AccessRejectReason;
import cn.caijiajia.channelcore.difference.tckj.constants.access.AccessStatus;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.access.TckjAccessRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.access.TckjAccessResponse;
import cn.caijiajia.channelcore.difference.tckj.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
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
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_CERTIFICATENO;

/**
 * <pre>
 * 撞库请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "access")
public class TckjAccessConvertor extends TckjGroovyHttpConvertor {

    @Autowired
    private ICreditQueryService creditQueryService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private RiskAccountService riskAccountService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TckjAccessRequest tckjAccessRequest = JSON.parseObject(requestBody, TckjAccessRequest.class);
        ValidateUtil.validate(tckjAccessRequest);
        // 解析用户加密信息
        String[] split = StringUtils.split(tckjAccessRequest.getPhoneIdCard(), "_");
        PreconditionUtil.checkArgument(split != null && split.length == 2, () -> new ParamConvertException("phoneIdCard Illegal"));
        String idNoMd5 = split[0];
        String mobileMd5 = split[1];
        // 构建撞库对象
        return AccessExtendRequest.accessV1RequestBuilder()
                .channel(SystemChannel.TCKJ.getChannel())
                .idNoMd5(idNoMd5)
                .md5(idNoMd5)
                .md5Type(MD5_TYPE_CERTIFICATENO)
                .mobileMd5(mobileMd5)
                .name(tckjAccessRequest.getUserName())
                .userId(tckjAccessRequest.getOpenId())
                .productId(tckjAccessRequest.getProductId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("AccessResponse Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        // 撞库成功
        if (RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            return TckjAccessResponse.builder().status(AccessStatus.ALLOW.getCode()).isCredit(AccessCreditStatus.NORMAL.getCode()).build();
        }
        // 存量用户判断
        String reasonMsg = defaultResponseBody.getReasonMsg();
        StrategyRefused strategyRefused = StrategyRefused.valueFrom(reasonMsg);
        if (StrategyRefused.STOCK_CUSTOMERS.equals(strategyRefused)) {
            return getTckjAccessResponse();
        }
        // 流程异常
        String reasonCode = defaultResponseBody.getReasonCode();
        if (ChannelBusinessErrorEnum.ACCESS_ERROR.getCode().equals(reasonCode)) {
            // 系统异常
            return TckjResponseWrapper.builder()
                    .code(ResCode.BIZ_ERROR.getCode())
                    .msg(reasonCode)
                    .build();
        }
        // 撞库拒绝
        AccessRejectReason accessRejectReason = AccessRejectReason.valueFrom(strategyRefused.name());
        return TckjAccessResponse.builder().status(AccessStatus.REJECT.getCode()).reason(accessRejectReason.name()).build();
    }

    /**
     * 处理简化流程
     *
     * @return TckjAccessResponse 响应
     */
    private TckjAccessResponse getTckjAccessResponse() {
        Map<String, Object> args = HttpReqContextLocal.getArgs();
        if (!args.isEmpty() && args.containsKey(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER)) {
            String uid = (String) args.get(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER);
            UserApply ua = userApplyWrapMapper.getUserApply(uid, SystemConstant.TCKJ_ROUTENAME);
            if (ua != null) {
                QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(uid, SystemConstant.TCKJ_ROUTENAME);
                AccountsResp accountResp = null;
                Object account = HttpReqContextLocal.getArgs().get("account");
                if (account instanceof AccountsResp) {
                    accountResp = (AccountsResp) account;
                }
                if (queryCreditResponse != null && accountResp != null) {
                    final Integer limit = ObjectUtils.defaultIfNull(accountResp.getAvailableLimit(), 0);
                    final Integer minAmount = ObjectUtils.defaultIfNull(queryCreditResponse.getMinAmount(), 0);

                    // 判断是否有管制码
                    List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(ua.getUid());
                    if (limit >= minAmount && CollectionUtils.isEmpty(blockCodeBOList)) {
                        return TckjAccessResponse.builder()
                                .status(AccessStatus.ALLOW.getCode())
                                .isCredit(AccessCreditStatus.SIMPLE.getCode())
                                .maxAmount(limit)
                                .minAmount(minAmount)
                                .build();
                    }
                }
            }
        }
        return TckjAccessResponse.builder().status(AccessStatus.REJECT.getCode()).reason("额度不足").build();
    }
}
