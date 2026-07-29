package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 还款处理Process
 *
 * @Author wangjingyuan
 * @Date 2019-06-05 15:31
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayHandleV2Process extends RepayAutoNameProcess {
    private static final String REPAY_APPLY_RESULT = "repayApplyResult";

    @Autowired
    private IRepayService repayService;
    @Autowired
    private RedisSerivce redisSerivce;

    private static final List<String> listBanks = Lists.newArrayList(BankEnum.QINNOBANK.toString(),
            BankEnum.CITICCFC.toString(),
            BankEnum.XMGJBANK.toString(),
            BankEnum.JDGOLDBAR.toString());

    /**
     * 执行还款申请处理
     *
     * @param context
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcessInternal(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {
        RepayResult repayResult = null;
        try {
            String pausedKey = redisSerivce.setBizFlowPausedTime(repayTransBo.getRepayPausedRedisKey(), repayTransBo.getBank(), context.getBizSerial(), BizSupportEnum.REPAY.name());
            repayTransBo.setRepayPausedRedisKey(pausedKey);

            repayResult = repayService.repayApply(repayTransBo);
            // 返回失败
            if (listBanks.contains(DbKeyThreadlocalStore.getBankThreadLocal())) {
                // 解决fastJson转换异常问题
                RepayResult tmpResult = RepayResult.builder().status(repayResult.getStatus())
                        .retCode(repayResult.getRetCode())
                        .retMsg(repayResult.getRetMsg())
                        .repayTime(repayResult.getRepayTime())
                        .repayAmount(Optional.ofNullable(repayResult.getRepayAmount()).orElse(null))
                        .fee(Optional.ofNullable(repayResult.getFee()).orElse(null))
                        .build();
                repayTransBo.setRepayResult(tmpResult);
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, repayResult.getStatus());
            } else {
                //还款申请后始终去查询
                repayTransBo.setRepayResult(JSON.parseObject(JSON.toJSONString(repayResult), RepayResult.class));
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
            }

            if (repayTransBo.getDataJson() != null) {
                repayTransBo.getDataJson().put(REPAY_APPLY_RESULT, repayResult);
            }
        } catch (Exception e) {
            log.warn(String.format("还款申请%s还款异常", repayTransBo.getRepayApplyNo()), e);
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
        }

        if (BankEnum.SHTRUST.name().equalsIgnoreCase(DbKeyThreadlocalStore.getBankThreadLocal())) {
            if (repayResult == null || !StatusEnum.SUCCESS.equals(repayResult.getStatus())) {
                return createPausedProcessResult("还款申请异常");
            }
        }

        if (BankEnum.DYCCB.name().equals(repayTransBo.getBank())) {
            if (repayResult == null) {
                return createPausedProcessResult("还款无响应");
            }
        }

        return createSuccessProcessResult();
    }
}
