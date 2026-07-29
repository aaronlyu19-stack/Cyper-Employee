package cn.caijiajia.channelcore.openapi.filedhandle.lxj;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.AmountFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.NumberFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo;
import cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo;
import cn.caijiajia.channelcore.config.service.handle.item.NumberFieldHandleVo;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.openapi.constant.lxj.LXJTermStatus;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.limit.common.constant.StagePlanStatus;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 借款字段处理
 *
 * @author wuxiaoxing
 */
@Service
public class LxjLendFieldHandleServiceImpl implements IFieldHandleDifferenceService {


    @Autowired
    private ILendBasicService lendBasicService;

    @Autowired
    private NumberFieldHandleService numberFieldHandleService;


    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.LEND_PLAN.name();
    }

    @Override
    public String channel() {
        return SystemConstant.LXJ_ROUTENAME;
    }

    /**
     * 根据订单号获取cuid
     *
     * @param lendFieldHandleVo lendFieldHandleVo
     * @return String
     */
    public String getUserNo(LendFieldHandleVo lendFieldHandleVo) {
        if (StringUtils.isBlank(lendFieldHandleVo.getOutOrderNo())) {
            return null;
        }
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendFieldHandleVo.getOutOrderNo(), SystemConstant.LXJ_ROUTENAME);
        return Optional.ofNullable(lendOrder).map(LendOrder::getCuid).orElse(null);
    }


   /**
     * 获取还款计划分期号
     * @param repayQueryResponse repayQueryResponse
     * @return String
     */
   public List<Integer> getRepayStageNoList(RepayQueryResponse repayQueryResponse) {
       if (CollectionUtils.isNotEmpty(repayQueryResponse.getRepayDetailList())) {
           return repayQueryResponse.getRepayDetailList().stream().map(RepayQueryResponse.RepayDetail::getStage).collect(Collectors.toList());
       }
       return null;

   }

    /**
     * 期次状态
     *
     * @param lendFieldHandleVo lendFieldHandleVo
     * @return String
     */
    public String loanStatusConvert(LendFieldHandleVo lendFieldHandleVo) {
        if (Indicator.Y.name().equals(lendFieldHandleVo.getPayFlag())) {
            return LXJTermStatus.PAYING.getCode();
        }
        if (Objects.nonNull(lendFieldHandleVo.getOverDueDays()) && lendFieldHandleVo.getOverDueDays() > 0) {
            return LXJTermStatus.OVERDUE.getCode();
        }
        LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(lendFieldHandleVo.getLoanStatus());
        switch (lendOrderStatusEnum) {
            case PAY_OFF:
                return LXJTermStatus.PAYOFF.getCode();
            case LEND_FAIL:
                if(StringUtils.isNotBlank(lendFieldHandleVo.getMessage())
                        && Constants.FAIL_MSG_REMITTANCE.equals(lendFieldHandleVo.getMessage())){
                    //退汇返回04-已退贷
                    return LXJTermStatus.RETURN.getCode();
                }
                return LXJTermStatus.PAYING.getCode();
            default:
                return LXJTermStatus.PAYING.getCode();
        }
    }

    /**
     * 期次状态
     *
     * @param lendFieldHandleVo lendFieldHandleVo
     * @return String
     */
    public String lendStatusConvert(LendFieldHandleVo lendFieldHandleVo) {
        if (StagePlanStatus.PAY_OFF.name().equals(lendFieldHandleVo.getLoanStatus())) {
            return LXJTermStatus.PAYOFF.getCode();
        }
        if (lendFieldHandleVo.getOverDueDays() > 0) {
            return LXJTermStatus.OVERDUE.getCode();
        }

        return LXJTermStatus.PAYING.getCode();
    }
    /**
     * 期次状态
     *
     * @param numberFieldHandleVo lendFieldHandleVo
     * @return 元
     */
    public BigDecimal sumAndFen2Yuan(NumberFieldHandleVo numberFieldHandleVo) {
        BigDecimal sum = numberFieldHandleService.sum(numberFieldHandleVo);
        if (!Objects.isNull(sum)) {
            return new BigDecimal(NumberUtil.fen2Yuan(sum.intValue()));
        }
        return null;
    }

}
