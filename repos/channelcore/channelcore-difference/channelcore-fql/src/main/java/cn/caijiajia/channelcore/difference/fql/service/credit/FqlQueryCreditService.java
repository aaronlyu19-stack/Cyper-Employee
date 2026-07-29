package cn.caijiajia.channelcore.difference.fql.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.fql.constants.credit.FqlCreditLimitState;
import cn.caijiajia.channelcore.difference.fql.constants.credit.FqlCreditStateEnum;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditResponse;
import cn.caijiajia.channelcore.difference.fql.util.NumberUtil;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 查询授信结果
 *
 * @author admin
 */
@Slf4j
@Service
public class FqlQueryCreditService {
    @Autowired
    private ICreditQueryService creditQueryService;
//    @Autowired
//    private UserApplyLocalService userApplyLocalService;

    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;


    public FqlQueryCreditResponse handle(FqlQueryCreditRequest queryCreditRequest) throws ServiceException {
        String cuid = queryCreditRequest.getOpenId();
        String lawId = queryCreditRequest.getCreditFlowId();
        String channel = StringUtils.defaultString(HttpReqContextLocal.getChannel(), SystemConstant.FQL_ROUTENAME);
        FqlQueryCreditResponse fqlQueryCreditResponse = new FqlQueryCreditResponse();
        fqlQueryCreditResponse.setCreditState(FqlCreditStateEnum.UNDER_CREDIT.getValue());

        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogByLawIdLatest(lawId, channel);
        UserApply ua = userApplyWrapMapper.getUserApplyByCuidAndLawId(cuid, lawId, channel);
        if (ua == null) {
            if (userApplyLog != null) {
                final String userApplyLogStatus = userApplyLog.getStatus();
                // 失败
                if (SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLogStatus)) {
                    fqlQueryCreditResponse.setCreditState(FqlCreditStateEnum.FAIL.getValue());
                    fqlQueryCreditResponse.setCreditMessage(userApplyLog.getMessage());
                    return fqlQueryCreditResponse;
                }
                // 处理中
                fqlQueryCreditResponse.setCreditState(FqlCreditStateEnum.UNDER_CREDIT.getValue());
                return fqlQueryCreditResponse;
            }
            log.warn("授信查询uid:{} lawId:{} 不存在..", cuid, lawId);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, ua.getUid());
        // 授信提交成功
        if (CreditStatusEnum.isAccepted(ua.getStatus())) {

            // 授信查询
            QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(ua.getUid(), channel);
            Date expiryTime = queryCreditResponse.getExpiryTime();
            List<Float> loanRate = queryCreditResponse.getLoanRate();
            String rateStr = "";
            if (CollectionUtils.isNotEmpty(loanRate)) {
                Float aFloat = loanRate.get(loanRate.size() - 1);
                rateStr = aFloat.toString();
                BigDecimal multiply = new BigDecimal(rateStr).multiply(new BigDecimal(10000));
                fqlQueryCreditResponse.setInterestRate(multiply.intValue());
            }
            String approvalTimeStr = "";
            if (Objects.nonNull(queryCreditResponse.getApprovalTime())) {
                Date date = new Date(queryCreditResponse.getApprovalTime());
                approvalTimeStr = DateUtil.convert2Str(date, DateUtil.STANDARD_DATE_TIME_FORMAT);
            }

            fqlQueryCreditResponse.setCreditState(FqlCreditStateEnum.SUCCESS.getValue());
            fqlQueryCreditResponse.setCreditQuota(NumberUtil.numberToStr(queryCreditResponse.getLimit()));
            fqlQueryCreditResponse.setCreditSuccessTime(approvalTimeStr);
            fqlQueryCreditResponse.setAvailCreditQuota(NumberUtil.numberToStr(queryCreditResponse.getMaxAmount()));
            fqlQueryCreditResponse.setCreditQuotaBranch(queryCreditResponse.getLimit());
            fqlQueryCreditResponse.setAvailCreditQuotaBranch(queryCreditResponse.getMaxAmount());
            fqlQueryCreditResponse.setCreditQuotaState(FqlCreditLimitState.AVAILABLE.getValue());
            // 授信过期
            if (expiryTime != null && expiryTime.before(new Date())) {
                fqlQueryCreditResponse.setCreditQuotaState(FqlCreditLimitState.FROZEN.getValue());
            }
            // 账户被管制
            List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(ua.getUid());
            if (CollectionUtils.isNotEmpty(blockCodeBOList)) {
                fqlQueryCreditResponse.setCreditQuotaState(FqlCreditLimitState.FROZEN.getValue());
            }
            fqlQueryCreditResponse.setOpenId(cuid);
            return fqlQueryCreditResponse;
        }
        // 授信拒绝
        if (CreditStatusEnum.isDenied(ua.getStatus())) {
            log.info("lawId = {}, 授信拒绝", lawId);
            fqlQueryCreditResponse.setCreditState(FqlCreditStateEnum.FAIL.getValue());
            return fqlQueryCreditResponse;
        }
        // 授信审核中
        return fqlQueryCreditResponse;
    }

//    public static void main(String[] args) {
////        String str = "0.3599";
//        Float f = new Float(0.3588);
//        BigDecimal bigDecimal = new BigDecimal(str).multiply(new BigDecimal(10000));
//        System.out.println();
//
//    }

}
