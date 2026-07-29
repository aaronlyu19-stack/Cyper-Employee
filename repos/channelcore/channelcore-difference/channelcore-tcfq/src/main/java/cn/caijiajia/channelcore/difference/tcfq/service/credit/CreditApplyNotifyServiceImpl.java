package cn.caijiajia.channelcore.difference.tcfq.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.tcfq.constants.ActiveCode;
import cn.caijiajia.channelcore.difference.tcfq.constants.ResultCode;
import cn.caijiajia.channelcore.difference.tcfq.entity.notify.TcfqQueryCreditNotify;
import cn.caijiajia.channelcore.difference.tcfq.service.web.TcfqNotifyService;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskBizCoreDelegator;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 授信回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Service("tcfqCreditApplyNotifyServiceImpl")
public class CreditApplyNotifyServiceImpl implements ICreditApplyNotifyService {

    @Autowired
    private TcfqNotifyService tcfqNotifyService;

    @Override
    public String channel() {
        return SystemChannel.TCFQ.getChannel();
    }

    @Override
    public void notify(String result, UserApiAccountOutBo userApiAccount, UserApply userApply, UserApplyLog userApplylog) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(result), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApplylog != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        //通知第三方
        TcfqQueryCreditNotify auditNotifyReq = new TcfqQueryCreditNotify();
        auditNotifyReq.setSuccess(CreditStatusEnum.ACCEPTED.name().equals(result) ? ResultCode.SUCCESS.getCode() : ResultCode.FAILED.getCode());
        auditNotifyReq.setCreditReqNo(userApply.getSerial());
        if (CreditStatusEnum.ACCEPTED.name().equals(result)) {
            PreconditionUtil.checkArgument(userApiAccount != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            auditNotifyReq.setCreditExpireDate(DateUtil.defaultValidTimeStr());
            auditNotifyReq.setCreditEffectiveDate(DateUtil.currentDate());
            auditNotifyReq.setCreditAmount(String.valueOf(userApiAccount.getAclLimit()));
        } else {
            auditNotifyReq.setCreditResult(ChannelBusinessErrorEnum.CREDIT_FAILED.getCode());
            auditNotifyReq.setCreditResultDesc(StringUtils.defaultString(userApply.getMessage(), ChannelBusinessErrorEnum.CREDIT_FAILED.getMsg()));
        }
        tcfqNotifyService.notify("creditResultNotify", auditNotifyReq, null, ActiveCode.CREDIT_NOTIFY.getCode());
    }

}
