package cn.caijiajia.channelcore.difference.yzf.conver.credit;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit.YzfQueryLimitRequest;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit.YzfQueryLimitResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.SneakyThrows;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * <pre>
 * 查询授信额度请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "creditLimit")
public class YzfCreditLimitConvertor extends YzfGroovyHttpConvertor {

    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;
    @Autowired
    private ICreditQueryService creditQueryService;

    @Override
    public Request convertorToRequest(Object obj) {
        String channel= HttpReqContextLocal.getChannel();
        String requestBody = obj.toString();
        YzfQueryLimitRequest yzfQueryLimitRequest = JSON.parseObject(requestBody, YzfQueryLimitRequest.class);
        ValidateUtil.validate(yzfQueryLimitRequest);
        String userId = yzfQueryLimitRequest.getUserId();
        String applyNo = null;
        List<UserApply> userApplyList = creditQueryService.queryUserApplyByCuid(channel, userId);
        if (CollectionUtils.isNotEmpty(userApplyList)) {
            applyNo = userApplyList.stream()
                    .filter(userApply -> CreditStatusEnum.ACCEPTED.name().equals(userApply.getStatus()))
                    .findFirst()
                    .map(UserApply::getSerial)
                    .orElse(null);
        }
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(applyNo), () -> new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST));
        return CreditLimitRequest.builder()
                .applyNo(applyNo)
                .userId(userId)
                .build();
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        CreditLimitResponse creditLimitResponse = (CreditLimitResponse) obj;
        YzfQueryLimitResponse yzfQueryLimitResponse = new YzfQueryLimitResponse();
        yzfQueryLimitResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        yzfQueryLimitResponse.setReasonCode(creditLimitResponse.getReasonCode());
        yzfQueryLimitResponse.setReasonMsg(creditLimitResponse.getReasonMsg());
        yzfQueryLimitResponse.setUserId(creditLimitResponse.getUserId());
        yzfQueryLimitResponse.setAvailableAmount(NumberUtil.yuan2Fen(creditLimitResponse.getAvailableAmount()));
        yzfQueryLimitResponse.setCreditAmount(NumberUtil.yuan2Fen(creditLimitResponse.getCreditAmount()));
        yzfQueryLimitResponse.setStartLoanAmount(NumberUtil.yuan2Fen(creditLimitResponse.getStartLoanAmount()));
        yzfQueryLimitResponse.setAccountStatus(creditLimitResponse.getAccountStatus());
        yzfQueryLimitResponse.setSupportPeriods(creditLimitResponse.getSupportPeriods());

        //校验管制
        List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(creditLimitResponse.getUid(), null, null);
        if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {
            yzfQueryLimitResponse.setAccountStatus(AccountStatusEnum.FROZEN.name());
        }
        // 额度失效
        if (Objects.nonNull(creditLimitResponse.getAccoExpireDate()) && creditLimitResponse.getAccoExpireDate().before(new Date())) {
            yzfQueryLimitResponse.setAccountStatus(AccountStatusEnum.INACTIVE.name());
        }
        return yzfQueryLimitResponse;
    }

}
