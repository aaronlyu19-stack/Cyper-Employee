package cn.caijiajia.channelcore.difference.aqy.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.aqy.entity.notify.AqyQueryCreditNotify;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyFeeRateInfo;
import cn.caijiajia.channelcore.difference.aqy.mapstruct.AqyExtendInfoReqMapping;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.FeeRateOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 授信回调服务
 */
@Service("aqyCreditApplyNotifyServiceImpl")
@Slf4j
public class AqyApplyNotifyServiceImpl implements ICreditApplyNotifyService {

    @Autowired
    private ICreditQueryService creditQueryService;
    @Resource
    private CommonService commonService;

    @Override
    public String channel() {
        return SystemChannel.AQY.getChannel();
    }

    @Override
    public void notify(String result, UserApiAccountOutBo userApiAccount, UserApply userApply, UserApplyLog userApplylog) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(result), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApplylog != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        // 查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userApply.getUid(), userApply.getChannel());
        log.info("uid = {},result = {}, 查询授信信息 = {}", result, userApply.getUid(), JSON.toJSONString(queryCreditResponse));
        //通知第三方
        AqyQueryCreditNotify auditNotifyReq = new AqyQueryCreditNotify();
        auditNotifyReq.setUserId(queryCreditResponse.getUserId());
        auditNotifyReq.setApplyNo(queryCreditResponse.getApplyNo());
        auditNotifyReq.setResult(queryCreditResponse.getResult());
        auditNotifyReq.setReasonMsg(queryCreditResponse.getReasonMsg());

        if (CreditStatusEnum.ACCEPTED.name().equals(result)) {
            auditNotifyReq.setLimitAmount(queryCreditResponse.getLimit());
            auditNotifyReq.setAvailableAmount(queryCreditResponse.getMaxAmount());
            auditNotifyReq.setMinAmount(queryCreditResponse.getMinAmount());
            auditNotifyReq.setRangeAmount(queryCreditResponse.getRangeAmount());
            auditNotifyReq.setLoanTerm(queryCreditResponse.getLoanTerm());
            auditNotifyReq.setApprovalTime(queryCreditResponse.getApprovalTime());

            // 费率信息列表
            boolean exists = HttpReqContextLocal.getArgs().containsKey("userApiAccountOutBo");
            if (exists) {
                UserApiAccountOutBo userApiAccountOutBo = (UserApiAccountOutBo) HttpReqContextLocal.getArgs().get("userApiAccountOutBo");
                final List<FeeRateOutBo> aclFeeRates = userApiAccountOutBo.getAclFeeRates();
                if (CollectionUtils.isNotEmpty(aclFeeRates)) {
                    // 过滤期数
                    List<AqyFeeRateInfo> aqyFeeRateInfos = aclFeeRates.stream()
                            .filter(v -> CollectionUtils.isNotEmpty(queryCreditResponse.getLoanTerm())
                                    && queryCreditResponse.getLoanTerm().contains(v.getStage()))
                            .map(AqyExtendInfoReqMapping.INSTANCE::convertAqyFeeRateInfo)
                            .collect(Collectors.toList());
                    auditNotifyReq.setFeeRateInfoList(aqyFeeRateInfos);
                }
            }
        }
        commonService.egressPost(SystemConstant.AQY_ROUTENAME, "creditResultNotify", auditNotifyReq, null, null);
    }

}
