package cn.caijiajia.channelcore.difference.fql.handle.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendTrialHandlerService;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendTrialResponse;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.LendTrialResp;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskBizCoreDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "fqlLendTrial", describe = "【接口】分期乐借款试算")
public class FqlLendTrialHandler extends AbsRestFulHandlerService<LendTrialRequest, FqlLendTrialResponse> {
    @Autowired
    private LendTrialHandlerService lendTrialHandlerService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private RiskBizCoreDelegator riskBizCoreDelegator;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public void verifyParameter(LendTrialRequest request) throws BizException {
        lendTrialHandlerService.verifyParameter(request);
    }

    @Override
    public FqlLendTrialResponse handle(LendTrialRequest request) throws ServiceException {
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuidNoStatus(request.getUserId(), FQL_ROUTENAME);
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(FQL_ROUTENAME);
        List<Integer> stageList = channelConfig.getLendConfig().getStageList();
        if (configsUtil.filterRiskPeriodChannels(FQL_ROUTENAME)) {
            // 过滤风险期数
            final List<Integer> riskAvailablePeriod = riskBizCoreDelegator.riskAvailablePeriod(ua.getUid(), ua.getLawid(), FQL_ROUTENAME);
            stageList = stageList.stream().filter(stage -> CollectionUtils.isEmpty(riskAvailablePeriod) || riskAvailablePeriod.contains(stage)).collect(Collectors.toList());
        }

        if (CollectionUtils.isEmpty(stageList)) {
            throw new ServiceException(ChannelBusinessErrorEnum.NOT_SUPPORT_STAGE.getCode(), "无支持的期数");
        }

        List<LendTrialResp> lendTrialRespList = Lists.newArrayList();
        stageList.forEach(e -> {
            request.setStage(e);
            request.setRequestNo(UuidUtil.uuid());
            LendTrialResponse lendTrialResponse = lendTrialHandlerService.handle(request);
            LendTrialResp lendTrialResp = LendTrialResp.builder().fqNum(e).build();
            BigDecimal customerIrr = Objects.isNull(lendTrialResponse.getCustomerIRR()) ? new BigDecimal(0) : lendTrialResponse.getCustomerIRR();
            LendTrialResp.FeeDetail feeDetail = LendTrialResp.FeeDetail.builder().ratioYear(customerIrr.multiply(new BigDecimal(100)).intValue()).repayDay(DateUtil.getDayOfMonth(lendTrialResponse.getRepayPlans().get(0).getDueTime())).build();
            int dueAmount = 0;
            int realFeeAmount = 0;
            int feeAmount = 0;
            int serviceFee = 0;
            int guaranteeFee = 0;
            for (LendTrialPlanResponse planResp : lendTrialResponse.getRepayPlans()) {
                dueAmount += planResp.getAmount();
                realFeeAmount += planResp.getFee() + planResp.getWarrantyFee();
                feeAmount += planResp.getFee() + planResp.getWarrantyFee();
                serviceFee += planResp.getFee();
                guaranteeFee += planResp.getWarrantyFee();
            }
            feeDetail.setDueAmount(NumberUtil.fen2YuanDouble(dueAmount));
            feeDetail.setRealFeeAmount(NumberUtil.fen2YuanDouble(realFeeAmount));
            feeDetail.setFeeAmount(NumberUtil.fen2YuanDouble(feeAmount));
            feeDetail.setServiceFee(NumberUtil.fen2YuanDouble(serviceFee));
            feeDetail.setGuaranteeFee(NumberUtil.fen2YuanDouble(guaranteeFee));
            feeDetail.setMonPay(NumberUtil.fen2YuanDouble(lendTrialResponse.getRepayPlans().get(0).getAmount()));
            feeDetail.setPreMonPay(NumberUtil.fen2YuanDouble(lendTrialResponse.getRepayPlans().get(0).getAmount()));
            feeDetail.setFeeDiscount(NumberUtil.fen2YuanDouble(0));
            lendTrialResp.setFeeDetail(feeDetail);
            lendTrialResp.setQuerySeqNo(request.getRequestNo());

            lendTrialRespList.add(lendTrialResp);

        });
        return FqlLendTrialResponse.builder().fqList(lendTrialRespList.stream().sorted(Comparator.comparing(LendTrialResp::getFqNum).reversed()).collect(Collectors.toList())).build();

    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
