package cn.caijiajia.fundcore.service.standard;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessNode;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.obtaindata.SparklingStrategyTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.infrustracture.mq.info.StageOrderLifeCycleMsgBo;
import cn.caijiajia.fundcore.infrustracture.mq.info.StageOrderLifeCycleNodeConfigBo;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author zengxiaojie
 */
@Slf4j
@Component
public class BizFlowProcessStatusService<T> implements InitializingBean, ApplicationContextAware {

    @Resource
    private BankDockingProducer bankDockingProducer;

    @Resource
    private Configs configs;

    /**
     * 个性化流程
     */
    private final Map<String, StageOrderLifeCycleStatusEnum> PERSONALIZE_FLOW_NAME = new HashMap<>();

    /**
     * 公共流程，资料上传
     */
    private final Map<String, String> COMMON_FLOW_NAME = new HashMap<>();

    private final Map<String, StageOrderLifeCycleStatusEnum> processStatusMap = new ConcurrentHashMap<>();

    private ApplicationContext applicationContext;

    private static final List<String> LEND_BIZ_KEY = Lists.newArrayList("fundcore_standard_lend");
    private static final List<String> CREDIT_BIZ_KEY = Lists.newArrayList("fundcore_standard_credit");

    private static final String UPLOAD_PROCESS_NAME = "资料上传";
    private static final String NODE_TYPE_FLOW = "FLOW";
    private static final String NODE_TYPE_PROCESS = "PROCESS";

    private void initNeedFindParentFlow() {
        // 授信前个性化
        PERSONALIZE_FLOW_NAME.put("fundcore_standard_before_credit_xwbank", StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION);
        PERSONALIZE_FLOW_NAME.put("fundcore_standard_before_credit_spdbank", StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION);

        // 放款前个性化
        PERSONALIZE_FLOW_NAME.put("fundcore_standard_before_lend_snbank", StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION);
        PERSONALIZE_FLOW_NAME.put("fundcore_standard_before_lend_ajtrust", StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION);
        PERSONALIZE_FLOW_NAME.put("fundcore_standard_before_lend_spdbank", StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION);

        // 通用流程
        COMMON_FLOW_NAME.put("fundcore_standard_info_upload", UPLOAD_PROCESS_NAME);

        // 共用Bean
        COMMON_FLOW_NAME.put("FundStandardCreditStrategyHandlerProcess", "策略取值");
        COMMON_FLOW_NAME.put("FundStandardSpdBuildResultProcess", "浦发校验结果封装");
        COMMON_FLOW_NAME.put("LendAndCreditLimitRateProcess", "授信限流");
        COMMON_FLOW_NAME.put("FundDarkPeriodProcess", "黑暗期");
        COMMON_FLOW_NAME.put("FundStandardSyncUploadProcess", "文件异步上传");

    }

    @Override
    public void afterPropertiesSet() {
        initNeedFindParentFlow();
        Map<String, Object> beansWithAnnotation = applicationContext.getBeansWithAnnotation(SupportBizFlowStatus.class);
        beansWithAnnotation.forEach((beanName, process) -> {
            if (process instanceof BaseBizFlowProcess) {
                SupportBizFlowStatus annotation = process.getClass().getAnnotation(SupportBizFlowStatus.class);
                processStatusMap.put(beanName, annotation.value());
                processStatusMap.put(beanName.toLowerCase(), annotation.value());
            }
        });
    }

    /**
     * 发送订单生命周期状态消息
     * @author bazhandao
     * @date 2023-04-27
     * @param msg
     */
    public void sendMsg(StageOrderLifeCycleMsgBo msg) {
        bankDockingProducer.sendBizFlowStatusMsg(msg);
    }

    /**
     * 创建基本的StageOrderLifeCycleMsg
     * @author bazhandao
     * @date 2023-04-27
     * @param context
     * @return
     */
    public StageOrderLifeCycleMsgBo buildStageOrderLifeCycleMsg(Class<?> processClass, ProcessContext<T> context) {
        try {
            String status = getBizFlowProcessStatus(processClass, context);
            if (StringUtils.isBlank(status)) {
                return null;
            }
            Map<String, Object> extInfo = new HashMap<>();
            // todo 业务流迁移后，需要修改
            extInfo.put("_processBizKey", context.getBizKey());
            extInfo.put("_processBeanName", processClass.getSimpleName());
            if (context.getRequestParam() instanceof LendTransBo) {
                // 授信、放款
                LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
                // 这边针对FBP小贷订单，需要过滤掉，包含这个字段的就认为是，字段包含了贷前、贷中、调额
                if (lendTransBo.getDataJson() != null && lendTransBo.getDataJson().containsKey("creditScene")) {
                    return null;
                }
                return StageOrderLifeCycleMsgBo.builder()
                        .loanReceiptNo(lendTransBo.getLendProcess().getLoanNo())
                        .msgId(UuidUtils.getUuid())
                        .stageOrderNo(lendTransBo.getStageOrderNo())
                        .uid(lendTransBo.getUid())
                        .bizSerial(lendTransBo.getBizSerial())
                        .bank(lendTransBo.getLendForm().getBank())
                        .assetId(lendTransBo.getLendForm().getAssetId())
                        .status(status)
                        .extInfo(extInfo)
                        .build();
            } else if (context.getRequestParam() instanceof RepayTransBo) {
                // 还款
                RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
                extInfo.put("repayTransType", repayTransBo.getTransType());
                extInfo.put("isMargin", repayTransBo.getIsMargin());
                extInfo.put("totalStage", repayTransBo.getTotalStage());
                extInfo.put("isSettle", repayTransBo.getSettle());
                extInfo.put("isOverDue", repayTransBo.isOverDue());
                extInfo.put("stageNoList", repayTransBo.getStageNoList());
                return StageOrderLifeCycleMsgBo.builder()
                        .msgId(UuidUtils.getUuid())
                        .stageOrderNo(repayTransBo.getOrderNo())
                        .uid(repayTransBo.getUid())
                        .bizSerial(repayTransBo.getBizSerial())
                        .bank(repayTransBo.getBank())
                        .assetId(repayTransBo.getAssetId())
                        .status(status)
                        .extInfo(extInfo)
                        .build();
            } else if (context.getRequestParam() instanceof FileTransferBo) {
                // 文件传输
                FileTransferBo fileTransferBo = (FileTransferBo) context.getRequestParam();
                return StageOrderLifeCycleMsgBo.builder()
                        .msgId(UuidUtils.getUuid())
                        .bizSerial(fileTransferBo.getBizSerial())
                        .bank(fileTransferBo.getBank())
                        .assetId(fileTransferBo.getAssetId())
                        .status(status)
                        .extInfo(extInfo)
                        .build();
            } else if (context.getRequestParam() instanceof SparklingStrategyTransBo) {
                //　TODO 实现策略判断消息发送

            } else if (context.getRequestParam() instanceof NotifyResultBo) {
                //　TODO 实现通知消息发送

            }
        } catch (Exception e) {
            log.error("创建StageOrderLifeCycleMsg出错!", e);
        }
        return null;
    }

    /**
     * 根据传入的process判断节点状态
     * 1、根据传入的beanName从状态Map中找，如果有，直接返回
     * 2、如果没有，分2种场景
     * (1):子流程共用（上传流程，需要区分授信 还是 放款，以及是上传前还是后，这些节点不通过@SupportBizFlowStatus注解维护，所以再Map中找不到）
     * 这种：通过当前节点的上一层不断往上追溯，再往上找一层，来确定是授信还是放款
     * (2): 个性化流程
     *
     * @param context
     * @return
     */
    private String getBizFlowProcessStatus(Class<?> processClass, ProcessContext<T> context) {
        String beanName = processClass.getSimpleName();
        // 注解bean
        if (processStatusMap.containsKey(beanName.toLowerCase())) {
            return processStatusMap.get(beanName.toLowerCase()).name();
        }

        // 通用bean
        if (COMMON_FLOW_NAME.containsKey(beanName)) {
            return buildStatusByCommonBean(context, beanName);
        }

        // 个性化工作流
        String bizFlowKey = context.getBizKey();
        if (PERSONALIZE_FLOW_NAME.containsKey(bizFlowKey)) {
            return PERSONALIZE_FLOW_NAME.get(beanName).name();
        }

        // 通过遍历，获取当前节点所在的流程key 和 上一级流程key
        if (context.getProcessInfo() != null) {
            Pair<String, String> parentBizKeyAndCurrentBizKey = getLastProcess(null, context.getProcessInfo().getProcessNode());
            if (parentBizKeyAndCurrentBizKey != null && COMMON_FLOW_NAME.containsKey(parentBizKeyAndCurrentBizKey.getRight())) {
                if (LEND_BIZ_KEY.contains(parentBizKeyAndCurrentBizKey.getLeft())) {
                    return StageOrderLifeCycleStatusEnum.LEND_BEFORE_INFO_UPLOAD.name();
                } else if (CREDIT_BIZ_KEY.contains(parentBizKeyAndCurrentBizKey.getLeft())) {
                    return StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_INFO_UPLOAD.name();
                }
            }
        } else {
            // TODO BizFlow 1.5 需要另外实现查找上级流程功能

        }

        // 如果还没有找到对应，就打印出日志，再分析是那种场景
        log.warn("node_status_is_null, this node is {}", processClass.getSimpleName());
        return null;
    }

    /**
     * 通用bean+流程key转订单状态
     *         COMMON_FLOW_NAME.put("FundStandardCreditStrategyHandlerProcess", "策略取值");
     *         COMMON_FLOW_NAME.put("FundStandardSpdBuildResultProcess", "浦发校验结果封装");
     *         COMMON_FLOW_NAME.put("LendAndCreditLimitRateProcess", "授信限流");
     *         COMMON_FLOW_NAME.put("FundDarkPeriodProcess", "黑暗期");
     *         COMMON_FLOW_NAME.put("FundStandardSyncUploadProcess", "文件异步上传");
     * @author bazhandao
     * @date 2023-05-05
     * @param context
     * @param beanName
     * @return
     */
    private String buildStatusByCommonBean(ProcessContext<T> context, String beanName) {
        String flowKey = context.getBizKey();
        if (LEND_BIZ_KEY.contains(flowKey)) {
            if ("FundStandardCreditStrategyHandlerProcess".equalsIgnoreCase(beanName)) {
                return StageOrderLifeCycleStatusEnum.CREDIT_PREPARE.name();
            } else if ("FundStandardSpdBuildResultProcess".equalsIgnoreCase(beanName)) {
                return StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION.name();
            } else if ("LendAndCreditLimitRateProcess".equalsIgnoreCase(beanName)) {
                return StageOrderLifeCycleStatusEnum.CREDIT_LIMITING.name();
            } else if ("FundDarkPeriodProcess".equalsIgnoreCase(beanName)) {
                return StageOrderLifeCycleStatusEnum.CREDIT_LIMITING.name();
            } else if ("FundStandardSyncUploadProcess".equalsIgnoreCase(beanName)) {
                return StageOrderLifeCycleStatusEnum.CREDIT_AFTER_INFO_UPLOAD.name();
            }
        } else if (CREDIT_BIZ_KEY.contains(flowKey)) {
            if ("FundStandardCreditStrategyHandlerProcess".equalsIgnoreCase(beanName)) {
                return StageOrderLifeCycleStatusEnum.LEND_PREPARE.name();
            } else if ("FundStandardSpdBuildResultProcess".equalsIgnoreCase(beanName)) {
                return StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION.name();
            } else if ("LendAndCreditLimitRateProcess".equalsIgnoreCase(beanName)) {
                return StageOrderLifeCycleStatusEnum.LEND_LIMITING.name();
            } else if ("FundDarkPeriodProcess".equalsIgnoreCase(beanName)) {
                return StageOrderLifeCycleStatusEnum.LEND_LIMITING.name();
            } else if ("FundStandardSyncUploadProcess".equalsIgnoreCase(beanName)) {
                return StageOrderLifeCycleStatusEnum.LEND_AFTER_INFO_UPLOAD.name();
            }
        }
        return null;
    }

    /**
     * 获取最近节点的上一次业务流，也就是nodeType是flow，判断这些flow来判断是那个阶段
     * 有些flow还需要再往上判断一层，比如上传流程，还要在往上一层
     * 从最外层一层一层读取，如果读到了公共流程，再去获取他的父流程，依此判断是授信还是放款
     *
     * @return
     */
    private Pair<String, String> getLastProcess(String parentFlowKey, ProcessNode currentNode) {
        // 如果没有子流程，当前节点类型就是process
        if ((!Strings.isNullOrEmpty(parentFlowKey) || currentNode.getChildProcessNode() == null) && COMMON_FLOW_NAME.containsKey(currentNode.getFlowKey())) {
            return Pair.of(parentFlowKey, currentNode.getFlowKey());
        }

        if (currentNode.getChildProcessNode() != null) {
            return getLastProcess(currentNode.getFlowKey(), currentNode.getChildProcessNode());
        }
        return null;
    }

    public void setApplicationContext(@NotNull ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    /**
     * 构建订单生命周期Bo
     * @author bazhandao
     * @date 2023-08-05
     * @return
     */
    public StageOrderLifeCycleNodeConfigBo buildConfigBo(String factsStr) {
        try {
            if ( StringUtils.isBlank(factsStr)) {
                return null;
            }
            String beanName = getLastProcessNodeName(factsStr);
            if ( StringUtils.isBlank(beanName)) {
                return null;
            }
            Map<String, Object> value = (Map<String, Object>) configs.getStageOrderLifeCycleNodeConf().get(beanName);
            if (value == null) {
                return null;
            }
            JSONObject facts = JSONObject.parseObject(factsStr);
            Date createAt = facts.getDate(beanName);
            return StageOrderLifeCycleNodeConfigBo.builder()
                    .beanName(beanName)
                    .nodeKey(beanName)
                    .nodeName(String.valueOf(value.get("nodeName")))
                    .innerOut(String.valueOf(value.get("innerOut")))
                    .lifeCycleStatus((String) value.get("lifeCycleStatus"))
                    .createdAt(createAt)
                    .build();
        } catch (Exception e) {
            log.info("warning,构建订单生命周期Bo出错!", e);
        }
        return null;
    }

    /**
     * 获取最后一个流程节点名
     * @author bazhandao
     * @date 2023-10-09
     * @param factsStr
     * @return
     */
    public String getLastProcessNodeName(String factsStr) {
        if ( StringUtils.isBlank(factsStr)) {
            return null;
        }
        JSONObject facts = JSONObject.parseObject(factsStr);
        JSONArray jsonArray = facts.getJSONArray("processNameList");
        if (jsonArray != null && !jsonArray.isEmpty()) {
            JSONObject obj = jsonArray.getJSONObject(jsonArray.size() - 1);
            for (String str : obj.keySet()) {
                return str;
            }
        }
        return null;
    }

}
