package cn.caijiajia.fundcore.service.fundcore;

import cn.caijiajia.fundcore.bo.common.CreditAccountResult;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ExecutorServiceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class SrcbankFixService {

    @Autowired
    private RedisSerivce redisSerivce;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    private static final String SRCBANK_CREDIT_DATA_FIX_KEY = "srcbank:credit:data:fix:key";

    public void executeFix() {

        String minId = this.redisSerivce.get(SRCBANK_CREDIT_DATA_FIX_KEY);
        if (StringUtils.isBlank(minId)) {
            minId = "0";
        }
        List<CreditInfo> creditInfos = this.creditInfoService.batchQueryCreditInfo(Long.valueOf(minId), 200);
        log.info("srcbank额度查询本次拉取到数据：{}条", creditInfos.size());
        if (CollectionUtils.isEmpty(creditInfos)) {
            return;
        }
        Integer maxId = creditInfos.stream().max(Comparator.comparing(CreditInfo::getId)).get().getId();
        this.redisSerivce.set(SRCBANK_CREDIT_DATA_FIX_KEY, String.valueOf(maxId), 1L, TimeUnit.HOURS);
        AtomicInteger count = new AtomicInteger();
        List<ListenableFuture<Object>> result = new ArrayList<>();
        creditInfos.forEach(creditInfo -> {
            ListenableFuture<Object> submitResult = ExecutorServiceUtil.submit(() -> {
                try {
                    DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SRCBANK.name());
                    UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(creditInfo.getUid());
                    CreditAccountResult creditAccountResult = fundGatewayAdaptor.sendMsg(creditInfo.getChannel(), TransCodeEnum.CREDIT_LIMIT_QUERY, JSONObject.toJSONString(userInfo), CreditAccountResult.class);
                    if (null == creditAccountResult || !(StatusEnum.SUCCESS.equals(creditAccountResult.getStatus()) || StatusEnum.FAIL.equals(creditAccountResult.getStatus()))) {
                        log.warn("srcbank额度查询未收到网关返回明确结果：uid:{}", creditInfo.getUid());
                        return 0;
                    }
                    updateCreditInfo(creditInfo, creditAccountResult);
                    return 1;
                } catch (Exception e) {
                    log.warn("srcbank额度查询异常，", e);
                    return 0;
                }
            });
            Futures.addCallback(submitResult, new FutureCallback<Object>() {
                @Override
                public void onSuccess(@Nullable Object result) {
                    count.getAndAdd(Integer.valueOf(result.toString()));
                }

                @Override
                public void onFailure(Throwable t) {
                    log.warn("srcbank额度查询异常,", t);
                }
            }, ExecutorServiceUtil.getExecutor());

            result.add(submitResult);
        });
        ListenableFuture<List<Object>> listListenableFuture = Futures.allAsList(result);
        try {
            listListenableFuture.get();
        } catch (Exception e) {
            log.warn("srcbank额度查询异常",e);
        }

        log.info("srcbank额度查询本次实际处理数据：{}条", count.get());
    }

    private void updateCreditInfo(CreditInfo creditInfo, CreditAccountResult creditAccountResult) {
        CreditInfoWithBLOBs req = new CreditInfoWithBLOBs();
        req.setId(creditInfo.getId());
        if (StatusEnum.SUCCESS.equals(creditAccountResult.getStatus())) {
            req.setCreditStatus(CreditStatusEnum.SUCCESS.name());
            req.setCreditLimit(creditAccountResult.getCreditLimitAmount());
            req.setRsv2(DateUtils.dateToString(creditAccountResult.getCreditEndDt(), DateStyle.YYYY_MM_DD));
        } else if (StatusEnum.FAIL.equals(creditAccountResult.getStatus())) {
//            req.setCreditStatus(CreditStatusEnum.DENIED.name());
        }
        req.setBankAccountNo("1");
        this.creditInfoService.updateCreditInfoById(req);
    }

}
