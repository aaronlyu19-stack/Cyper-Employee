package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.repayfront.domain.bo.RefusedRepayPlanBo;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.IClearRepayService;
import cn.caijiajia.repayfront.service.predicates.MultiClearRepayValidate;
import cn.caijiajia.repayfront.util.DateUtil;
import cn.caijiajia.repayfront.util.Logger;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.repayfront.common.constant.Constants.STRING_MULTI_CLEAR_REPAY_BEAN_NAME;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 多期结清
 */
@Slf4j
@Service(STRING_MULTI_CLEAR_REPAY_BEAN_NAME)
public class MultiClearRepayService implements IClearRepayService {

    @Autowired
    private MultiClearRepayValidate multiClearRepayValidate;

    @Autowired
    private RepayCommonService repayCommonService;

    private static final Logger logger = Logger.of(log);

    @Override
    public void handler(RepayOrderBo repayOrderBo) {

        List<RefusedRepayPlanBo> refusedRepayPlanBos = Lists.newArrayList();

        repayOrderBo.getRepayPlanBoList().forEach(stagePlanBo -> {
            stagePlanBo.setExceedCnt(repayOrderBo.getExceedCnt());
            stagePlanBo.setInputStagePlanTotal(repayOrderBo.getRepayPlanBoList().size());
            stagePlanBo.setFundPayOff(BooleanUtils.isTrue(repayOrderBo.getExistFundPayOffStagePlan()));
            // 应还款日 与 当前日期相差天数
            if (stagePlanBo.getRepaymentDate() != null) {
                int days = DateUtil.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), stagePlanBo.getRepaymentDate());
                stagePlanBo.setDays(days);
            }
            // 设置灰度配置参数
            stagePlanBo.setRepayRule(repayOrderBo.getRepayRule());

            try {
                multiClearRepayValidate.validate(stagePlanBo);
            } catch (RepayFrontBizException e) {
                Optional.ofNullable(repayCommonService.buildStackTraceBo(e)).ifPresent(stackTraceBo -> {
                    String formatLog = String.format("orderNo: %s planNo: %s hits this rule %s.", repayOrderBo.getOrderNo(), stagePlanBo.getStagePlanNo(), stackTraceBo);
                    logger.info(formatLog);
                });

                RefusedRepayPlanBo refusedRepayPlanBo = RefusedRepayPlanBo.builder()
                        .planNo(stagePlanBo.getStagePlanNo())
                        .code(e.getCode())
                        .msg(e.getMsg())
                        .build();

                refusedRepayPlanBos.add(refusedRepayPlanBo);
            }

        });

        repayOrderBo.setRefusedRepayPlanList(refusedRepayPlanBos);
    }


}
