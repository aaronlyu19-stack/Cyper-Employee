package cn.caijiajia.channelcore.difference.fql.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.fql.constants.FqlConstants;
import cn.caijiajia.channelcore.difference.fql.entity.notify.FqlQueryCreditNotify;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditResponse;
import cn.caijiajia.channelcore.difference.fql.mapstruct.FqlExtendInfoReqMapping;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * 授信回调服务
 */
@Service
@Slf4j
public class FqlApplyNotifyServiceImpl implements ICreditApplyNotifyService {

    @Resource
    private CommonService commonService;
    @Resource
    private FqlQueryCreditService fqlQueryCreditService;

    @Override
    public String channel() {
        return SystemChannel.FQL.getChannel();
    }

    @Override
    public void notify(String result, UserApiAccountOutBo userApiAccount, UserApply userApply, UserApplyLog userApplylog) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(result), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApplylog != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        FqlQueryCreditRequest queryCreditRequest = new FqlQueryCreditRequest();
        queryCreditRequest.setOpenId(userApply.getCuid());
        queryCreditRequest.setCreditFlowId(userApply.getLawid());

        // 查询授信信息
        FqlQueryCreditResponse fqlQueryCreditResponse = fqlQueryCreditService.handle(queryCreditRequest);
        log.info("queryCreditRequest = {}, 查询授信信息 = {}", JSON.toJSONString(queryCreditRequest),
                JSON.toJSONString(fqlQueryCreditResponse));
        FqlQueryCreditNotify fqlQueryCreditNotify = FqlExtendInfoReqMapping.INSTANCE.toFqlQueryCreditNotify(fqlQueryCreditResponse);
        fqlQueryCreditNotify.setOpenId(userApply.getCuid());
        // 默认1-合作方新户（已与渠道确认）
        fqlQueryCreditNotify.setPartnerUserType(1);
        HttpReqContextLocal.getArgs().put(FqlConstants.BIZ_REQUEST_METHOD, "callback.notify.creditResultChange");
        commonService.egressPost(SystemConstant.FQL_ROUTENAME, "creditResultNotify", fqlQueryCreditNotify, null, null);
    }

}
