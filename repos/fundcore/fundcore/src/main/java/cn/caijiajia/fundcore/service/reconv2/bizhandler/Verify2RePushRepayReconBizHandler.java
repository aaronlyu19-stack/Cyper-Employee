package cn.caijiajia.fundcore.service.reconv2.bizhandler;

import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.service.reconv2.RepayReconBizHandler;
import cn.caijiajia.fundcore.service.reconv2.repushrepaynotify.RePushRepayNotifyFactory;
import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.FundReconDifLog;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconLineContext;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;

/**
 * @author MJC
 * @create 2022/7/27
 * @desc 还款对账处理器
 **/
@Slf4j
@Service
public class Verify2RePushRepayReconBizHandler extends RepayReconBizHandler {

    @Autowired
    private RePushRepayNotifyFactory rePushRepayNotifyFactory;

    /**
     * finally块中调用，目前用于解除分布式锁
     *
     * @param pair
     */
    @Override
    public void after(Pair<FileReconContext, FundCoreRepayReconContext> pair, FundReconDifLog difLog, RepayReconLineContext lineContext) {
        super.after(pair, difLog, lineContext);
        if (difLog != null && ReconDifType.HB_SINGLE_OUT.equals(difLog.getType())) {
            FundCoreRepayReconContext right = pair.getRight();
            imitateRepayNotify(right, lineContext);

        }
    }

    public void imitateRepayNotify(FundCoreRepayReconContext right, RepayReconLineContext lineContext) {
        try {
            RepayReconBo reconBo = lineContext.getReconBo();
            rePushRepayNotifyFactory.findHandler(right).hand(right, reconBo);
        } catch (Exception e) {
            log.warn("标准还款对账,Verify2RePush模拟还款通知异常,{}", JSONObject.toJSONString(lineContext), e);
        }

    }

    @Override
    public boolean support(FileReconContext context) {
        return Arrays.asList(ReconFileType.REPAY).contains(context.getReconType()) && reconChecker.reconVerify2RePush();
    }

    @Override
    public int orderBy() {
        return Level.LOW_LEVEL.getLevel();
    }
}
