package cn.caijiajia.channelcoreapi.service.access;

import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.customer.HashType;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.access.LightAccessBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerHashBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.BankAccessBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.fundcore.IFundCoreDelegator;
import cn.caijiajia.channelcoreapi.util.LoggerUtil;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 调用资金轻资产撞库
 *
 * @author 黄士民
 * @date 2025/1/6 15:53
 */
@Service("apiAccessLightService")
public class AccessLightService {

    @Resource(name = "accessExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutorForMarginal;
    @Autowired
    private DelegatorFactory delegatorFactory;

    /**
     * 轻资产状态
     *
     * @param accessBo
     * @return
     */
    public List<LightAccessBO> accessLight(AccessBO accessBo, AccessConfig accessConfig) {

        // 获取轻资产撞库列表
        CountDownLatch countDownLatch = new CountDownLatch(accessConfig.getAccessLightList().size());
        List<Future<LightAccessBO>> lightResult = new ArrayList<>();
        for (String bank : accessConfig.getAccessLightList()) {
            Future<LightAccessBO> lightAccessBOFuture = ThreadUtil.submit(threadPoolTaskExecutorForMarginal,
                    new LightAccess(bank, countDownLatch, accessBo, delegatorFactory), "轻资产撞库", null);
            lightResult.add(lightAccessBOFuture);
        }
        // 撞库通过的轻资产列表
        List<LightAccessBO> lightAccessBOS = buildResult(lightResult, countDownLatch, accessConfig);

        // 轻资产撞库通过，才校验是否为还呗实名客户
        if (lightAccessBOS.stream().anyMatch(it -> it.getBankAccessBO().getAccessStatus() == AccessStatus.ACCEPTED)
                && checkRealCustomer(accessBo)) {
            LightAccessBO lightAccessBO = new LightAccessBO();
            lightAccessBO.setBankAccessBO(new BankAccessBO().setAccessStatus(AccessStatus.REJECT)
                    .setCode(ResponseEnum.SYS_ERROR.getCode()).setMessage("已实名客户"));
            return Lists.newArrayList(lightAccessBO);
        }

        return lightAccessBOS;
    }


    /**
     * 校验是否为还呗实名客户
     *
     * @param accessBo
     * @return
     */
    private boolean checkRealCustomer(AccessBO accessBo) {
        boolean lightAccessResult = true;
        Pair<HashType, String> hashTypeAndMd5 = getHashTypeAndMd5(accessBo);
        if (hashTypeAndMd5 == null) {
            LoggerUtil.info("警告,轻资产撞库类型无匹配结果", "轻资产校验实名", accessBo.getMobileMd5(), accessBo.getIdNoMd5(), accessBo.getNameIdNoMd5());
            return false;
        }
        String md5 = hashTypeAndMd5.getRight();
        HashType type = hashTypeAndMd5.getLeft();
        try {
            CustomerHashBO customerHashBO = delegatorFactory.getDelegator(ICustomerCenterDelegator.class).getUserHashByMd5(md5, type);
            if (customerHashBO != null) {
                lightAccessResult = false;
                if (StringUtils.isNotBlank(accessBo.getMobileMd5())
                        && !customerHashBO.getMobileHash().equals(accessBo.getMobileMd5())) {
                    LoggerUtil.info("警告,还呗实名信息手机号于渠道传入不一致", "轻资产校验实名", accessBo.getMobileMd5(), customerHashBO.getMobileHash());
                    if (StringUtils.isNotBlank(accessBo.getMobileMd5())
                            && !customerHashBO.getMobileHash().equals(accessBo.getMobileMd5())) {
                        LoggerUtil.info("警告,还呗实名信息手机号于渠道传入不一致", "轻资产校验实名", accessBo.getMobileMd5(), customerHashBO.getMobileHash());
                    }

                    accessBo.setUid(StringUtils.defaultIfBlank(accessBo.getUid(), customerHashBO.getUid()));
                }
            }
        } catch (Exception e) {
            LoggerUtil.warn("轻资产撞库校验实名用户异常", "轻资产校验实名", e);
        }

        return lightAccessResult;
    }

    private Pair<HashType, String> getHashTypeAndMd5(AccessBO accessBo) {
        if (StringUtils.isNotBlank(accessBo.getMobileMd5())) {
            return Pair.of(HashType.MOBILE_MD5, accessBo.getMobileMd5());
        }
        if (StringUtils.isNotBlank(accessBo.getIdNoMd5())) {
            return Pair.of(HashType.CERTIFICATE_NO_MD5, accessBo.getIdNoMd5());
        }
        if (StringUtils.isNotBlank(accessBo.getNameIdNoMd5())) {
            return Pair.of(HashType.NAME_CERTIFICATE_NO_MD5, accessBo.getNameIdNoMd5());
        }
        return null;
    }

    private List<LightAccessBO> buildResult(List<Future<LightAccessBO>> futuresResult,
                                            CountDownLatch countDownLatch,
                                            AccessConfig accessConfig) {
        List<LightAccessBO> accessResult = new ArrayList<>();
        try {
            boolean await = countDownLatch.await(accessConfig.getAccessTimeout(), TimeUnit.MILLISECONDS);
            if (!await) {
                return accessResult;
            }
        } catch (InterruptedException e) {
            LoggerUtil.warn("当前任务未处理完成,已超时忽略.", "获取轻资产撞库结果", e);
            return accessResult;
        }

        for (Future<LightAccessBO> future : futuresResult) {
            try {
                LightAccessBO result = future.get(1, TimeUnit.MILLISECONDS);
                accessResult.add(result);
            } catch (Exception e) {
                LoggerUtil.warn("当前任务未处理完成,已超时忽略.", "获取轻资产撞库结果", e);
            }
        }
        return accessResult;
    }

    static class LightAccess implements Callable<LightAccessBO> {

        /**
         * 任务栓子
         **/
        private final CountDownLatch cdl;
        /**
         * 撞库输入
         **/
        private final AccessBO accessBo;
        /**
         * 轻资产准入渠道
         **/
        private final String bank;

        private final DelegatorFactory delegatorFactory;

        public LightAccess(String bank, CountDownLatch cdl, AccessBO accessBo, DelegatorFactory delegatorFactory) {
            this.cdl = cdl;
            this.accessBo = accessBo;
            this.bank = bank;
            this.delegatorFactory = delegatorFactory;
        }

        @Override
        public LightAccessBO call() {
            long beginTIme = System.currentTimeMillis();
            LightAccessBO output = new LightAccessBO();
            try {
                BankAccessBO bankAccessBO = delegatorFactory.getDelegator(IFundCoreDelegator.class).lightAccess(bank, accessBo);
                output.setBankAccessBO(bankAccessBO);
                output.setLightBank(bank);
            } catch (Exception e) {
                LoggerUtil.error("调用轻资产准入接口异常", "获取轻资产撞库结果", e);
                // 是否撞库异常
                output.setBankAccessBO(new BankAccessBO().setAccessStatus(AccessStatus.REJECT)
                        .setCode(ValidateUtil.exception2Code(e))
                        .setMessage(ValidateUtil.exception2Message(e)));
            } finally {
                output.setCostTime(System.currentTimeMillis() - beginTIme);
                cdl.countDown();
            }
            LoggerUtil.info("轻资撞库", "获取轻资产撞库结果", accessBo.getIdNoMd5(), "costMillis" + output.getCostTime());
            return output;
        }
    }
}
