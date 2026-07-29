package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.difference.skzx.mapstruct.CreditQueryMapping;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <pre>
 * 授信回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Service
public class SkzxCreditApplyNotifyServiceImpl implements ICreditApplyNotifyService {

    @Resource
    private CommonService commonService;
    @Autowired
    private SkzxQueryCreditService queryCreditService;

    @Override
    public String channel() {
        return SystemChannel.SKZX.getChannel();
    }

    @Override
    public void notify(String result, UserApiAccountOutBo userApiAccount, UserApply userApply, UserApplyLog userApplylog) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(result), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApplylog != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        //通知第三方
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(userApply.getCuid());
        qcr.setApplyNo(userApply.getSerial());
        final SkzxQueryCreditResponse queryCreditResponse = queryCreditService.handle(qcr);
        if (queryCreditResponse != null) {
            HttpReqContextLocal.creation();
            HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "noticeCreditResult");
            commonService.egressPost(SystemChannel.SKZX.getChannel(), "creditResultNotify", CreditQueryMapping.INSTANCE.toAuditNotifyReq(queryCreditResponse), null, null);
        }
    }

}
