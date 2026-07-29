package cn.caijiajia.fundcore.service.pipeline.sequence;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.OrderStatusExEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CHECK_IS_SUPPLEMENT;

/**
 * 这里用于处理流水号提前生成的场景
 */
@Slf4j
public class GenerateSequenceProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private Configs configs;

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private StageService stageService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        String seqNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), lendTransBo.getBizSupport());
        if (lendTransBo.getLendProcess() == null) {
            lendTransBo.setLendProcess(new LendProcessParam());
        }
        if (configs.getSupportPreCrtCreditApplyNoBank().contains(lendTransBo.getBank()) ||
                configs.getSupportPreLendApplyGenerateApplyNoBank().contains(lendTransBo.getBank())) {
            switch (lendTransBo.getBizSupport()) {
                case CREDIT:
                    lendTransBo.getLendProcess().setCreditApplyNo(seqNo);
                    break;
                case LEND:
                    lendTransBo.getLendProcess().setApplyNo(seqNo);
                    break;
                default:
                    break;
            }
        }

        // 兼容360借条是否需要推送人脸信息的逻辑
        if (lendTransBo.getBank().equals(BankEnum.QHJT.toString())) {
            if (!lendTransBo.getBizSupport().equals(BizSupportEnum.CREDIT)) {
                log.info("360借条查询人脸验证结果");
                LendForm lendForm = lendTransBo.getLendForm();
                ValidationLog validationLog = null;
                try {
                    validationLog = validationLogService.queryValidationLog(lendTransBo.getUid(), lendForm.getCreditCardNo() == null ? lendForm.getDebitCardNo() : lendForm.getCreditCardNo());
                } catch (Exception e) {
                    log.warn("360借条查询人脸验证结果异常", e);
                }
                log.info("360借条查询人脸验证结果--{}", JSONObject.toJSONString(validationLog));

                // 走二次设备推送process
                processContext.addFact(FACT_CHECK_IS_SUPPLEMENT, YesNoEnum.NO);

                // 根据资方返回的结果决定是否进行二次活体信息的推送
                if (null != validationLog) {
                    String result = validationLog.getThirdPartyResult();
                    if (StringUtils.isNotEmpty(result) && "TRUE".equals(result)) {
                        // 走二次活体推送process
                        processContext.addFact(FACT_CHECK_IS_SUPPLEMENT, YesNoEnum.YES);
                    }
                }
                //当前资方是否有处理中订单，有就hold住
                if (configs.getHoldLendUnknownOrderFund() != null && configs.getHoldLendUnknownOrderFund().contains(lendTransBo.getBank())) {
                    List<StageOrder> stageOrders = stageService.queryStageOrderByUid(lendTransBo.getUid(), Lists.newArrayList(OrderStatusExEnum.UNKNOWN.name()));
                    if (CollectionUtil.isNotEmpty(stageOrders)) {
                        //按订单id排序，第一个订单不用hold
                        stageOrders.sort(Comparator.comparing(StageOrder::getId));
                        if (!StringUtils.equals(lendTransBo.getStageOrderNo(), stageOrders.get(0).getStageOrderNo())) {
                            return createPausedProcessResult(String.format("资方%s，用户%s,存在未返回终态订单，先hold住", lendTransBo.getBank(), lendTransBo.getUid()));
                        }
                    }
                }
            }
        }

        return next();
    }
}
