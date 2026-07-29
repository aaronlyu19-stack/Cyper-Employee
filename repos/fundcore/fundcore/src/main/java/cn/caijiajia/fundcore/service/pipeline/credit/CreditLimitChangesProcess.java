package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditCommonReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.consumer.credit.CreditLimitChangesService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 调额调价申请
 */
@Slf4j
@Component
public class CreditLimitChangesProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private CreditLimitChangesService creditLimitChangesService;
    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("调额调价申请Process处理中：{}", JSONObject.toJSONString(lendTransBo));
        String applyNo;
        if (StringUtils.isNotBlank(lendTransBo.getApplyNo())) {
            applyNo = lendTransBo.getApplyNo();
        } else {
            applyNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.PROMOTE_LIMIT);
        }

        CreditCommonReq creditCommonReq = CreditCommonReq.builder().uid(lendTransBo.getLendForm().getUid())
                .bank(lendTransBo.getBank())
                .adjustCreditLimit(lendTransBo.getLendForm().getLimit())
                .applyNo(applyNo)
                .dataJson(lendTransBo.getDataJson())
                .cutLineMode(String.valueOf(processContext.getFacts().getOrDefault("cutLineMode", "")))
                .build();
        try {
            StatusEnum statusEnum = creditLimitChangesService.adjustCreditLimit(creditCommonReq, lendTransBo);
            if (StatusEnum.SUCCESS.equals(statusEnum)) {
                log.info("调额调价申请成功,等待资方回调");
                lendTransBo.getLendProcess().setApplyNo(applyNo);
                processContext.addFact("adjustStatus", StatusEnum.SUCCESS.name());
                return createSuccessProcessResult();
            }
            if (StatusEnum.FAIL.equals(statusEnum)) {
                processContext.addFact("adjustStatus", StatusEnum.FAIL.name());
                return createSuccessProcessResult();
            }

        } catch (Exception e) {
            log.info("调额调价申请异常,等待重新推送申请e,{}", e.getMessage());
        }
        log.info("调额调价申请异常,等待重新推送申请,{}");
        return createPausedProcessResult("调额调价申请重新发起申请", true);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
