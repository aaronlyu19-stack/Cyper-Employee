package cn.caijiajia.customercenter.customer.datafix;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.base.util.MapUtil;
import cn.caijiajia.customercenter.common.bizflow.BizFlowRunner;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.configuration.CustomerDataCheckConfig;
import cn.caijiajia.customercenter.customer.datafix.check.CustomerDataCheckContext;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.slaverepository.CustomerMainInfoSlaveRepo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 数据校验服务
 *
 * @author 付晓飞
 * @date 2025/3/31 11:26
 */
@Service
public class CustomerDataCheckService {

    @Resource
    private CustomerConfigs customerConfigs;

    @Resource
    private CustomerMainInfoSlaveRepo customerMainInfoSlaveRepo;

    @Resource
    private BizFlowRunner bizFlowRunner;

    @Resource(name = "mainThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolExecutor;

    // 流水号模板
    private final String bizSerialFormat = "cdc_%s_%d_%d";
    /**
     * 执行数据校验（同步返回）
     *
     * @param minId         最小id
     * @param maxId         最大id
     * @param dataCheckType 数据校验类型
     */
    public void executeCheck(long minId, long maxId, String dataCheckType) {
        List<CustomerMainInfo> mainInfos = customerMainInfoSlaveRepo.findByIdRange(minId, maxId);
        if (mainInfos == null || mainInfos.isEmpty()) {
            return;
        }
        // 1. bizSerial 生成
        String bizSerial = String.format(bizSerialFormat, UUID.randomUUID(), minId, maxId);

        // 2. 构建上下文
        CustomerDataCheckContext context = CustomerDataCheckContext.builder()
                .minId(minId)
                .maxId(maxId)
                .scene(SceneEnum.SYSTEM_DATA_FIX)
                .reason(SceneEnum.SYSTEM_DATA_FIX.getDesc())
                .checkType(dataCheckType)
                .bizSerial(bizSerial)
                .build();
        BizflowResp<CustomerDataCheckContext> bizflowResp = executeDataCheck(dataCheckType, mainInfos.get(0).getUid(), context);
        // 4. 如果执行异常，打印日志
        if (bizflowResp.getResult() == BizFlowStatus.ERROR) {
            // 数据校验失败
            LogUtil.warn("客户数据打标bizflow执行失败", "cdc_execute_check", bizflowResp.getRequestParam().getException());
        }
    }

    /**
     * 提交数据校验(异步执行)
     *
     * @param baseReq       基础请求
     * @param dataCheckType 数据校验类型
     */
    public void submitCheck(BaseReq baseReq, String dataCheckType) {
        // 1. 判断是否有灰度
        if (customerConfigs.getCustomerDataCheckConfig().getIncrementalDataGray() == 0) {
            return;
        }
        // 2. 查询客户主信息
        CustomerMainInfo customerMainInfo = customerMainInfoSlaveRepo.findByUid(baseReq.getUid());
        if (customerMainInfo == null || StringUtils.equals(customerMainInfo.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            // 注销的数据不做校验
            return;
        }
        if (!customerMainInfo.hasRealName()) {
            // 待实名的数据不做校验
            return;
        }
        // 3. 校验、修数任务提交
        threadPoolExecutor.submit(() -> {
            long minId = customerMainInfo.getId();
            // [min, maxId] 区间执行
            String bizSerial = baseReq.getBizSerial() == null ? UUID.randomUUID().toString() : baseReq.getBizSerial();
            CustomerDataCheckContext context = CustomerDataCheckContext.builder()
                    .minId(minId)
                    .maxId(minId)
                    .scene(baseReq.getScene())
                    .reason(baseReq.getReason())
                    .checkType(dataCheckType)
                    .bizSerial(bizSerial)
                    .build();
            BizflowResp<CustomerDataCheckContext> bizflowResp = executeDataCheck(dataCheckType, customerMainInfo.getUid(), context);
            // 4. 如果执行异常，打印日志
            if (bizflowResp.getResult() == BizFlowStatus.ERROR) {
                // 数据校验失败
                LogUtil.warn("客户数据打标bizflow执行失败", "cdc_execute_check", bizflowResp.getRequestParam().getException());
            }
        });
    }

    /**
     * 执行数据校验
     *
     * @param dataCheckType 数据校验类型
     * @param uid           uid
     * @param context       上下文
     * @return      bizflow执行结果
     */
    private BizflowResp<CustomerDataCheckContext> executeDataCheck(String dataCheckType, String uid, CustomerDataCheckContext context) {
        // 1. 构建bizflow请求入参
        CustomerDataCheckConfig customerDataCheckConfig = customerConfigs.getCustomerDataCheckConfig();
        Map<String, Object> facts = MapUtil.of("dataCheckTypes", dataCheckType, "uid", uid);
        BizFlowReq<CustomerDataCheckContext> bizFlowReq = BizFlowReq.<CustomerDataCheckContext>builder()
                .bizKey(customerDataCheckConfig.getBizKey())
                .bizSerial(context.getBizSerial())
                .requestParam(context)
                .facts(facts)
                .build();
        // 2. 执行打标bizflow
        return bizFlowRunner.runStatelessBizFlow(bizFlowReq);
    }

}
