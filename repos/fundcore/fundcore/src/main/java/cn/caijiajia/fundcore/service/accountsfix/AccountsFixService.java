package cn.caijiajia.fundcore.service.accountsfix;

import cn.caijiajia.bankgateway.common.req.accountsfix.biz.AdjustAccountsReq;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.ReIncomeAccountsReq;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.WriteOffAccountsReq;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.WriteOffRepayReconReq;
import cn.caijiajia.bankgateway.common.resp.accountsfix.BaseAccountsFixResp;
import cn.caijiajia.fundcore.constant.ClearingConstant;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @desc ：账务修复执行器
 * @auth ：majc
 * @date ：2024/3/4
 **/
@Slf4j
@Component
public class AccountsFixService {

    @Autowired
    private AdjustAccountsProcessor adjustAccountsProcessor;
    @Autowired
    private ReIncomeAccountsProcessor reIncomeAccountsProcessor;
    @Autowired
    private WriteOffAccountsProcessor writeOffAccountsProcessor;
    @Autowired
    private WriteOffRepayReconProcessor writeOffRepayReconProcessor;

    @Autowired
    private DistributedLock distributedLock;

    public static final String ADJUST_ACCOUNTS_LOCK_PREFIX = "ADJUST_ACCOUNTS:%s:%s";

    public BaseAccountsFixResp adjustAccounts(AdjustAccountsReq adjustAccountsReq) {
        String lockKey = ClearingCommonHelper.lockKey(adjustAccountsReq.getBank(), adjustAccountsReq.getStageOrderNo());
        try {
            distributedLock.lock(lockKey);
            return adjustAccountsProcessor.process(adjustAccountsReq);
        } catch (Exception e) {
            log.warn("调账异常:{}", JSONObject.toJSONString(adjustAccountsReq), e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    public BaseAccountsFixResp writeOffAccounts(WriteOffAccountsReq req) {
        String lockKey = ClearingCommonHelper.lockKey(req.getBank(), req.getStageOrderNo());
        try {
            distributedLock.lock(lockKey);
            return writeOffAccountsProcessor.process(req);
        } catch (Exception e) {
            log.warn("退汇异常:{}", JSONObject.toJSONString(req), e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    public BaseAccountsFixResp reIncomeAccounts(ReIncomeAccountsReq req) {
        String lockKey = lockKey(req.getBank(), req.getStageOrderNo());
        try {
            distributedLock.lock(lockKey);
            return reIncomeAccountsProcessor.process(req);
        } catch (Exception e) {
            log.warn("重入账异常:{}", JSONObject.toJSONString(req), e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    public static String lockKey(String bank, String stageOrderNo) {
        return String.format(ADJUST_ACCOUNTS_LOCK_PREFIX, bank, stageOrderNo);
    }

    public BaseAccountsFixResp writeOffRepayRecon(WriteOffRepayReconReq writeOffRepayReconReq) {
        String lockKey = ClearingCommonHelper.lockKey(writeOffRepayReconReq.getBank(), writeOffRepayReconReq.getStageOrderNo());
        try {
            distributedLock.lock(lockKey);
            return writeOffRepayReconProcessor.process(writeOffRepayReconReq);
        } catch (Exception e) {
            log.warn("调账异常:{}", JSONObject.toJSONString(writeOffRepayReconReq), e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }
}
