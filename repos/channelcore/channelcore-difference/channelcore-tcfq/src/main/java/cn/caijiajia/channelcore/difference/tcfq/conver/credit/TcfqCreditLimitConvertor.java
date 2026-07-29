package cn.caijiajia.channelcore.difference.tcfq.conver.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqQueryLimitRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqQueryLimitResponse;
import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.SneakyThrows;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


/**
 * <pre>
 * 查询授信额度请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "creditLimit")
public class TcfqCreditLimitConvertor extends TcfqGroovyHttpConvertor {

    @Autowired
    private ICreditQueryService creditQueryService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TcfqQueryLimitRequest tcfqQueryLimitRequest = JSON.parseObject(requestBody, TcfqQueryLimitRequest.class);
        ValidateUtil.validate(tcfqQueryLimitRequest);
        String userId = tcfqQueryLimitRequest.getUserId();
        String applyNo = null;
        List<UserApply> userApplyList = creditQueryService.queryUserApplyByCuid(SystemConstant.TCFQ_ROUTENAME, userId);
        if (CollectionUtils.isNotEmpty(userApplyList)) {
            applyNo = userApplyList.stream()
                    .filter(userApply -> CreditStatusEnum.ACCEPTED.name().equals(userApply.getStatus()))
                    .findFirst()
                    .map(UserApply::getSerial)
                    .orElse(null);
        }
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(applyNo), () -> new ParamConvertException("userId Illegal"));
        return CreditLimitRequest.builder()
                .applyNo(applyNo)
                .userId(userId)
                .build();
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        CreditLimitResponse creditLimitResponse = (CreditLimitResponse) obj;
        TcfqQueryLimitResponse tcfqQueryLimitResponse = new TcfqQueryLimitResponse();
        tcfqQueryLimitResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        tcfqQueryLimitResponse.setReasonCode(creditLimitResponse.getReasonCode());
        tcfqQueryLimitResponse.setReasonMsg(creditLimitResponse.getReasonMsg());
        tcfqQueryLimitResponse.setUserId(creditLimitResponse.getUserId());
        if (creditLimitResponse.getAvailableAmount() != null) {
            int creditAmount = creditLimitResponse.getAvailableAmount().intValue();
            tcfqQueryLimitResponse.setAvailableAmount(creditAmount * 100);
        }
        tcfqQueryLimitResponse.setAccountStatus(creditLimitResponse.getAccountStatus());
        tcfqQueryLimitResponse.setLoanTerm(creditLimitResponse.getSupportPeriods());
        return tcfqQueryLimitResponse;
    }

}
