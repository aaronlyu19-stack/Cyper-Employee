package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.config.service.handle.item.QueryCreditFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmRejectCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryCreditNotify;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRequest;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmQueryCreditFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <pre>
 * 授信回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Service
public class DxmCreditApplyNotifyServiceImpl implements ICreditApplyNotifyService {

    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private DxmCallBackService dxmCallBackService;
    @Autowired
    private DxmQueryCreditFieldHandleServiceImpl dxmQueryCreditFieldHandleService;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    @Override
    public void notify(String result, UserApiAccountOutBo userApiAccount, UserApply userApply, UserApplyLog userApplylog) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(result), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApplylog != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        String channel = userApply.getChannel();
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        final String creditResultNotify = channelConfig.getCreditConfig().getCreditResultNotify();
        final String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        // 查询授信结果
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userApply.getUid(), channel);

        dxmCallBackService.notifyNoConvert(DxmRequest.builder()
                .data(DxmRequest.RequestData.builder()
                        .reqSn(UuidUtil.uuid())
                        .timestamp(String.valueOf(System.currentTimeMillis()))
                        .bizMsg(buildDxmQueryCreditNotify(queryCreditResponse))
                        .build())
                .bizType("creditResultNotify")
                .build(), "creditResultNotify", creditResultNotify, egressAlias);
    }

    public DxmQueryCreditNotify buildDxmQueryCreditNotify(QueryCreditResponse queryCreditResponse) {

        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogByLawIdLatest(queryCreditResponse.getLawId(), SystemConstant.DXM_ROUTENAME);
        final UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(queryCreditResponse.getApplyNo(), SystemConstant.DXM_ROUTENAME);

        DxmRejectCode rejectCode = null;
        if (userApplyLog != null && SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())) {
            rejectCode = DxmRejectCode.R0017;
        }
        if (userApply != null && CreditStatusEnum.DENIED.name().equals(userApply.getStatus())) {
            rejectCode = DxmRejectCode.R0008;
        }

        //支持的期数
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.DXM_ROUTENAME);
        final List<Integer> stageList = channelConfig.getLendConfig().getStageList();

        List<DxmQueryCreditNotify.PriceInfo> priceInfoList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(queryCreditResponse.getFeeRateInfoList())) {
            queryCreditResponse.getFeeRateInfoList().stream()
                    .filter(e -> stageList.contains(e.getStage()))
                    .forEach(feeRateInfo -> {
                        DxmQueryCreditNotify.PriceInfo priceInfo = DxmQueryCreditNotify.PriceInfo.builder()
                                .supportPeriods(feeRateInfo.getStage().toString())
                                .interestRate(feeRateInfo.getDayFeeRate() > 0 ? NumberUtil.divide(NumberUtil.multiply(feeRateInfo.getAnnualFeeRate(), 10000),360,2).toString() : "0.00")
                                .annualRate(feeRateInfo.getAnnualFeeRate() > 0 ? NumberUtil.multiply(feeRateInfo.getAnnualFeeRate(), 100).toString() : "0.00")
                                .build();
                        priceInfoList.add(priceInfo);
                    });
        }

        QueryCreditFieldHandleVo handleVo = new QueryCreditFieldHandleVo();
        handleVo.setResult(queryCreditResponse.getResult());
        handleVo.setReasonCode(queryCreditResponse.getReasonCode());
        handleVo.setReasonMsg(queryCreditResponse.getReasonMsg());
        handleVo.setApplyNo(queryCreditResponse.getApplyNo());

        return DxmQueryCreditNotify.builder()
                .transactionId(queryCreditResponse.getApplyNo())
                .sessionId((String) JSONPath.read(userApplyLog.getApplyInfo(), "$.extendData.originRequest.data.bizMsg.sessionId"))
                .customerId(Long.valueOf(queryCreditResponse.getUserId()))
                .creditStatus(dxmQueryCreditFieldHandleService.statusConvert(handleVo))
                .reasonCode(rejectCode != null ? rejectCode.getCode() : null)
                .reasonMsg(rejectCode != null ? rejectCode.getMsg() : null)
                .creditLimit(queryCreditResponse.getLimit())
                .creditValidDays(Objects.nonNull(queryCreditResponse.getExpiryTime()) ? DateUtil.getDiffDays(new Date(), queryCreditResponse.getExpiryTime()) : null)
                .creditExpireTime(Objects.nonNull(queryCreditResponse.getExpiryTime()) ? DateUtil.format(queryCreditResponse.getExpiryTime(), DateUtil.STANDARD_DATE_TIME_FORMAT) : null)
                .priceInfo(CollectionUtils.isNotEmpty(priceInfoList) ? priceInfoList : null)
                .build();
    }

}
