package cn.caijiajia.channelcoreapi.service.repay;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.convertor.RepayRecordMapper;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.ChannelRepayGuaranteePlansBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanNoticeBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanNoticeSendBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansGwResponse;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansGwResponse.StagePlan;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 还款计划相关
 *
 * @author liuchenglong
 * @date 2025-03-03 15:42
 */
@Slf4j
@Service("apiRepayPlanService")
public class RepayPlanService {

    @Autowired
    private RepayPlanQueryService repayPlanQueryService;
    @Autowired
    private ChannelGwService channelGwService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private ChannelConfigService channelConfigService;

    /**
     * 还款计划通知
     *
     * @param interfaceId       接口id
     * @param repayPlanNoticeBO 还款计划通知对象
     */
    public BaseChannelGwResult repayPlanNotice(String interfaceId, RepayPlanNoticeBO repayPlanNoticeBO) {
        // 查询订单
        StageOrderBO stageOrderBO = repayPlanQueryService.stageOrderQuery(repayPlanNoticeBO.getUid(), repayPlanNoticeBO.getOrderNo(),null);
        if (stageOrderBO == null) {
            log.warn("还款计划通知：订单查询不存在:{}", JSON.toJSONString(repayPlanNoticeBO));
            throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(), "还款计划通知：订单查询不存在");
        }
        RepayPlanNoticeSendBO repayPlanNoticeSendBO = RepayMapping.INSTANCE.convertToRepayPlanNoticeSendBO(stageOrderBO);
        repayPlanNoticeSendBO.setCuid(repayPlanNoticeBO.getCuid());
        repayPlanNoticeSendBO.setLendSerial(repayPlanNoticeBO.getLendSerial());
        // 推送
        return channelGwService.sendMsg(repayPlanNoticeBO.getChannel(), interfaceId, repayPlanNoticeSendBO, BaseChannelGwResult.class);
    }
    
    
    /**
     * 查询渠道分期计划
     * 
     * @param guaranteePlansBO 融担分期计划
     * @return ChannelRepayGuaranteePlansBO
     */
    public ChannelRepayGuaranteePlansBO getChannelRepayGuaranteePlans (ChannelRepayGuaranteePlansBO guaranteePlansBO) {
        guaranteePlansBO.setCode(ResponseEnum.SUCCESS);
        try {
            this.checkCrgpRequiredParam(guaranteePlansBO);
        } catch (ApiBizException e) {
            guaranteePlansBO.setCode(ResponseEnum.PARAM_ERROR)
                  .setMsg(e.getErrorMsg());
            return guaranteePlansBO;
        }
        final String channel = guaranteePlansBO.getChannel();
        List<LendRecord> lendRecord = lendRecordService
                .queryByUidAndChannelAndOrders(guaranteePlansBO.getUid(), channel,guaranteePlansBO.getOrderNo());
        if (CollectionUtils.isEmpty(lendRecord)) {
            guaranteePlansBO.setCode(ResponseEnum.LEND_RECORD_NOT_EXIST)
            .setMsg("未正确关联到借款记录,可能是非成功的借款订单");
            return guaranteePlansBO;
        }
        List<RepayQuerGuaranteePlansBO.Loan> listLoan = lendRecord.stream().map(le-> {
            LendSubmitBO lendSubmitBO = null;
            try {
                lendSubmitBO = JSON.parseObject(le.getLendInfo(), LendSubmitBO.class);
            } catch (Exception e) {
            }
            return new RepayQuerGuaranteePlansBO.Loan().setLendInfo(BeanUtil.beanToMap(lendSubmitBO.getExtendInfo(), false,false))
                    .setChannelLendSerial(le.getChannelLendSerial())
                    .setChannelLoanId(le.getChannelLoanId());
        }).collect(Collectors.toList());
        LendConfig lendConfig = channelConfigService.getLendConfig(channel);
        //调用外部渠道查询分期信息
        final RepayQuerGuaranteePlansGwResponse baseChannelGwResult = channelGwService.sendMsg(channel
                  , lendConfig.getRepayQuerGuaranteePlansQueryUrl(), new RepayQuerGuaranteePlansBO()
                  .setLoanList(listLoan), RepayQuerGuaranteePlansGwResponse.class); 
        if ( null == baseChannelGwResult || !ChannelGwStatus.SUCCESS.equals(baseChannelGwResult.getStatus()) 
                || CollectionUtils.isEmpty(baseChannelGwResult.getLoanList())) {
            guaranteePlansBO.setCode(ResponseEnum.CALL_EXTERNAL_ERROR)
            .setMsg("调用渠道还款计划接口异常");
            return guaranteePlansBO;
        }
        List<ChannelRepayGuaranteePlansBO.LoanPlanInfo> loanPlanInfo = 
             RepayRecordMapper.INSTANCE.convertGuaranteePlanBO(baseChannelGwResult.getLoanList());
        if (CollectionUtils.isNotEmpty(loanPlanInfo)) {
            loanPlanInfo.forEach(loanplan -> {
                final String channelLoanSerial = loanplan.getChannelLoanId();
                final LendRecord lend = lendRecord.stream().filter(lenre -> lenre.getChannelLoanId()
                        .equals(channelLoanSerial)).findFirst().orElse(new LendRecord());
                loanplan
                .setOrderNo(lend.getOrderNo())
                .setUid(lend.getUid())
                .setChannelLoanId(lend.getChannelLoanId())
                .setChannelLendSerial(lend.getChannelLendSerial());
            });
        }
        guaranteePlansBO.setLoanPlans(loanPlanInfo);
        return guaranteePlansBO;
    }
    /**
     * 交易必要参数
     * @param guaranteePlansBO ChannelRepayGuaranteePlansBO
     */
    private void checkCrgpRequiredParam (ChannelRepayGuaranteePlansBO guaranteePlansBO) {
        ValidateUtil.checkArgument(StrUtil.isNotBlank(guaranteePlansBO.getUid()) , ResponseEnum.PARAM_ERROR, "中禾信UID不能为空");
        ValidateUtil.checkArgument(StrUtil.isNotBlank(guaranteePlansBO.getChannel()) , ResponseEnum.PARAM_ERROR, "渠道不能为空");
    }
}
