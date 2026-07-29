package cn.caijiajia.channelcoreapi.service.repay;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckResultBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.repayfront.IRepayFrontDelegator;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.repay.predicates.*;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款检查
 *
 * @author: wuqingwu
 * @create: 2025/02/11 13:51
 */
@Slf4j
@Service("apiRepayCheckService")
public class RepayCheckService {


    @Autowired
    protected ChannelConfigService channelConfigService;
    @Autowired
    private DelegatorFactory delegatorFactory;

    @Autowired
    private RepayOrderValidate repayOrderValidate;
    @Autowired
    private SingleRepayValidate singleRepayValidate;
    @Autowired
    private SingleClearRepayValidate singleClearRepayValidate;
    @Autowired
    private MultiRepayValidate multiRepayValidate;
    @Autowired
    private MultiClearRepayValidate multiClearRepayValidate;

    /**
     * 渠道维度还款检查
     *
     * @param stageOrderBo 订单信息
     * @param stages       还款期次
     * @param repayConfig  还款配置
     * @return 检查结果
     */
    public RepayCheckResultBO repayChanelCheck(StageOrderBO stageOrderBo, List<Integer> stages, RepayConfig repayConfig) {
        //配置为空则认为通过
        if (repayConfig == null || stageOrderBo == null) {
            return RepayCheckResultBO.pass();
        }
        //开关未打开，默认通过
        if (!Indicator.isTrue(repayConfig.getChannelCheckMainSwitch())) {
            return RepayCheckResultBO.pass();
        }
        try {
            //根据订单转换为校验订单bo
            RepayCheckOrderBO repayCheckOrderBo = this.refreshRepayCheckOrder(stageOrderBo, stages);
            repayCheckOrderBo.setRepayConfig(repayConfig);
            //订单层通用校验
            repayOrderValidate.validate(repayCheckOrderBo);
            //分期层按场景校验
            repayCheckPlan(repayCheckOrderBo);
            return RepayCheckResultBO.pass();
        } catch (Exception e) {
            log.warn("repayChanelCheck error", e);
            //被拦截处理
            return RepayCheckResultBO.notPass(ResponseEnum.REPAY_CHECK_NOT_PASS, e.getMessage());
        }
    }

    /**
     * 分期维度按照场景校验
     *
     * @param repayCheckOrderBo 还款订单信息
     */
    private void repayCheckPlan(RepayCheckOrderBO repayCheckOrderBo) {
        BaseRepayValidate repayValidate = calRepayCheckScene(repayCheckOrderBo);
        List<RepayCheckPlanBO> checkPlanBos = repayCheckOrderBo.getRepayPlanBos();
        for (RepayCheckPlanBO repayCheckPlanBO : checkPlanBos) {
            ValidateUtil.checkArgument(repayCheckPlanBO.getUnpaidAmount() > 0, ResponseEnum.REPAY_CHECK_NOT_PASS, "还款计划已结清");
            repayCheckPlanBO.setRepayAmount(repayCheckPlanBO.getUnpaidAmount());
            repayCheckPlanBO.setOverdueCnt(repayCheckOrderBo.getOverdueCnt());
            repayCheckPlanBO.setInputTotalStage(repayCheckOrderBo.getRepayPlanBos().size());
            repayCheckPlanBO.setRepayConfig(repayCheckOrderBo.getRepayConfig());
            repayCheckPlanBO.setEarlyClearRepay(repayCheckOrderBo.getEarlyClearRepay());
            repayValidate.validate(repayCheckPlanBO);
        }
    }

    /**
     * 获取还款检查的场景
     *
     * @param repayCheckOrderBO 待检查订单明细
     * @return 还款场景
     */
    private BaseRepayValidate calRepayCheckScene(RepayCheckOrderBO repayCheckOrderBO) {
        //结清
        if (BooleanUtils.isTrue(repayCheckOrderBO.getClearRepay())) {
            if (BooleanUtils.isTrue(repayCheckOrderBO.getSingleRepay())) {
                //单期结清
                return singleClearRepayValidate;
            }
            //多期结清
            return multiClearRepayValidate;
        } else if (BooleanUtils.isTrue(repayCheckOrderBO.getSingleRepay())) {
            //单期还款
            return singleRepayValidate;
        } else {
            //多期还款
            return multiRepayValidate;
        }
    }


    /**
     * 校验订单对象处理
     *
     * @param stageOrderBo 原始订单明细
     * @return 校验订单对象
     */
    public RepayCheckOrderBO refreshRepayCheckOrder(StageOrderBO stageOrderBo, List<Integer> stages) {
        RepayCheckOrderBO repayCheckOrderBO = RepayMapping.INSTANCE.convertRepayCheckOrderBO(stageOrderBo);

        List<RepayCheckPlanBO> checkPlanBos = stageOrderBo.getStagePlanBos().stream()
                .map(stagePlanBo -> {
                    RepayCheckPlanBO repayCheckPlanBo = RepayMapping.INSTANCE.convertRepayCheckPlanBO(stagePlanBo);
                    repayCheckPlanBo.setTotalStage(repayCheckOrderBO.getTotalStage());
                    repayCheckPlanBo.setLastStage(repayCheckPlanBo.getStageNo().equals(repayCheckOrderBO.getTotalStage()));
                    if (stages.contains(repayCheckPlanBo.getStageNo()) && repayCheckPlanBo.isLastStage()) {
                        repayCheckOrderBO.setClearRepay(true);
                        if (stagePlanBo.getRepaymentDate().compareTo(LocalDate.now()) > 0) {
                            repayCheckOrderBO.setEarlyClearRepay(true);
                        }
                    }
                    return repayCheckPlanBo;
                }).sorted(Comparator.comparingInt(RepayCheckPlanBO::getStageNo))
                .collect(Collectors.toList());
        List<RepayCheckPlanBO> repayPlanBOList = checkPlanBos.stream().filter(item -> stages.contains(item.getStageNo())).collect(Collectors.toList());
        ValidateUtil.checkArgument(repayPlanBOList.size() > 0, ResponseEnum.REPAY_CHECK_NOT_PASS, "还款期次不存在");
        repayCheckOrderBO.setRepayPlanBos(repayPlanBOList);
        repayCheckOrderBO.setAllPlanBos(checkPlanBos);
        repayCheckOrderBO.setMultiRepay(repayPlanBOList.size() > 1);
        repayCheckOrderBO.setSingleRepay(repayPlanBOList.size() == 1);
        repayCheckOrderBO.setOverdueCnt((int) repayPlanBOList.stream()
                .filter(item -> item.getRepaymentDate().compareTo(LocalDate.now()) < 0).count());

        return repayCheckOrderBO;
    }


    /**
     * 账务维度还款检查，调用repayfront进行检查
     *
     * @param bizSerial    流水号
     * @param stageOrderBO 订单信息
     * @param stages       期数
     * @return 检查结果
     */
    public RepayCheckResultBO repayLoanCheck(String bizSerial, StageOrderBO stageOrderBO, RepayConfig repayConfig, List<Integer> stages) {
        //配置为空则认为通过
        if (repayConfig == null) {
            return new RepayCheckResultBO().setCheckResult(Boolean.TRUE);
        }
        //开关未打开，默认通过
        if (!Indicator.isTrue(repayConfig.getLoanCheckMainSwitch())) {
            return new RepayCheckResultBO().setCheckResult(Boolean.TRUE);
        }
        try {
            IRepayFrontDelegator repayFrontDelegator = delegatorFactory.getRepayFrontDelegator();
            return repayFrontDelegator.repayCheck(bizSerial, stageOrderBO, stages);
        } catch (Exception e) {
            log.warn("repayLoanCheck error", e);
            return RepayCheckResultBO.notPass(ResponseEnum.REPAY_CHECK_NOT_PASS, e.getMessage());
        }
    }

}
