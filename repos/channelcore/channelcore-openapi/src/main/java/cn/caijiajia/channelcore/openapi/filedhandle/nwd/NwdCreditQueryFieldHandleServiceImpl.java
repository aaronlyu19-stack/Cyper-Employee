package cn.caijiajia.channelcore.openapi.filedhandle.nwd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.QueryCreditFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdCreditStatus;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 你我贷授信结果查询字段映射
 * </pre>
 */
@Service("nwdCreditQueryFieldHandleServiceImpl")
public class NwdCreditQueryFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.QUERY_CREDIT.name();
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    /**
     * 授信审核结果映射
     *
     * @param handleVo handleVo
     * @return 授信审核结果
     */
    public Integer bizCodeConvert(QueryCreditFieldHandleVo handleVo) {
        final String result = handleVo.getResult();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) {
            return NwdCreditStatus.PASS.getCode();
        }
        if (RespChannelCoreCode.STATUS_P.getCode().equals(result)) {
            return NwdCreditStatus.AUDITING.getCode();
        }
        return NwdCreditStatus.REFUSE.getCode();
    }

    /**
     * 拒绝原因映射
     *
     * @param handleVo handleVo
     * @return String
     */
    public String descConvert(QueryCreditFieldHandleVo handleVo) {
        final String result = handleVo.getResult();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) {
            return NwdCreditStatus.PASS.getMsg();
        }
        if (RespChannelCoreCode.STATUS_P.getCode().equals(result)) {
            return NwdCreditStatus.AUDITING.getMsg();
        }
        String refuseReason = handleVo.getReasonMsg();
        final String applyNo = handleVo.getApplyNo();
        final String requestChannel = ParameterThreadLocal.getRequestChannel();
        if (StringUtils.isNoneBlank(applyNo, requestChannel)) {
            UserApply ua = userApplyWrapMapper.getUserApplyBySerial(applyNo, requestChannel);
            refuseReason = Optional.ofNullable(ua).map(UserApply::getMessage).orElse(handleVo.getReasonMsg());
        }
        return StringUtils.defaultIfBlank(refuseReason, NwdCreditStatus.REFUSE.getMsg());
    }

    /**
     * periods映射
     *
     * @param handleVo handleVo
     * @return periods
     */
    public Integer periodsConvert(QueryCreditFieldHandleVo handleVo) {
        final List<Integer> loanTerm = handleVo.getLoanTerm();
        if (CollectionUtils.isNotEmpty(loanTerm)) {
            return loanTerm.stream().max(Comparator.comparing(it -> it)).orElse(null);
        }
        return null;
    }


    /**
     * optPeriod映射
     *
     * @param handleVo handleVo
     * @return optPeriod
     */
    public String optPeriodsConvert(QueryCreditFieldHandleVo handleVo) {
        final List<Integer> loanTerm = handleVo.getLoanTerm();
        if (CollectionUtils.isNotEmpty(loanTerm)) {
            return Joiner.on(",").join(loanTerm);
        }
        return null;
    }

    /**
     * fundRate映射
     *
     * @param handleVo handleVo
     * @return fundRate
     */
    public String fundRateConvert(QueryCreditFieldHandleVo handleVo) {
        final String requestChannel = ParameterThreadLocal.getRequestChannel();
        final JSONObject channelParam = Optional.ofNullable(configsUtil.getChannelParam(requestChannel)).orElse(new JSONObject());
        return channelParam.getString("fundRate");
    }

    /**
     * lendingInstitutions映射
     *
     * @param handleVo handleVo
     * @return 放款机构
     */
    public String lendingInstitutionsConvert(QueryCreditFieldHandleVo handleVo) {
        final String requestChannel = ParameterThreadLocal.getRequestChannel();
        final JSONObject channelParam = Optional.ofNullable(configsUtil.getChannelParam(requestChannel)).orElse(new JSONObject());
        return channelParam.getString("lendingInstitutions");
    }

    /**
     * repaymentMethod映射
     *
     * @param handleVo handleVo
     * @return 还款方式
     */
    public String repaymentMethodConvert(QueryCreditFieldHandleVo handleVo) {
        final String requestChannel = ParameterThreadLocal.getRequestChannel();
        final JSONObject channelParam = Optional.ofNullable(configsUtil.getChannelParam(requestChannel)).orElse(new JSONObject());
        return channelParam.getString("repaymentMethod");
    }
}
