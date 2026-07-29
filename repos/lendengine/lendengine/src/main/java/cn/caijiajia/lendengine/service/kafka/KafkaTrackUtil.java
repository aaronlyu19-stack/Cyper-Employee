package cn.caijiajia.lendengine.service.kafka;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.enums.TrackingStatus;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.bo.CommonReqParams;
import cn.caijiajia.lendengine.bo.CostTimeBo;
import cn.caijiajia.lendengine.bo.LendCostTimingRecord;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendNodeName;
import cn.caijiajia.lendengine.producer.KafkaLendCostProducer;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.sunline.common.StringUtils;
import cn.sunline.common.spring.SpringContextUtil;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;


/**
 * 借款耗时埋点kafka处理类
 *
 * @author 郭永康
 * @date 2024-08-15 11:36
 */
public class KafkaTrackUtil {

    private static final String ACCOUNT_TYPE_LIGHT = "light";
    private static final String ACCOUNT_TYPE_HEAVY = "heavy";
    private static final KafkaLendCostProducer producer = SpringContextUtil.getBean(KafkaLendCostProducer.class);
    private static final Map<String, CostTimeBo> TAIL_MAP = new ConcurrentHashMap<>();
    public static String LEND_STEP_TRY_LEND = "借款前置第一步";
    public static String LEND_STEP_TRIAL_SCHEME = "借款试算第二步";

    /**
     * 清空MAP缓存
     * <p>
     * 该方法用于清空名为TAIL_MAP的映射对象它没有参数，也不返回任何值
     * 主要用于在需要时重置或清理TAIL_MAP中的内容
     */
    public static void clear(String bizId) {
        if (StringUtils.isEmpty(bizId)) {
            return;
        }
        TAIL_MAP.remove(bizId);
    }


    /**
     * 启动一个节点，并记录该节点的开始时间
     * 此方法用于性能监控系统中，记录业务流程中各个节点的执行时间
     * 当业务ID为空或者TAIL_MAP的大小超过200时，会清除TAIL_MAP
     *
     * @param bizId    业务ID，用于唯一标识一个业务流程
     * @param nodeName 节点名称，表示业务流程中的一个步骤
     */
    public static void startNode(String bizId, String nodeName) {
        // 防止TAIL_MAP过大，影响性能，当TAIL_MAP的大小超过200时，清除TAIL_MAP
        try {
            if (TAIL_MAP.size() > 200) {
                TAIL_MAP.clear();
            }
            // 如果业务ID为空，则不进行记录，直接返回
            if (StringUtils.isEmpty(bizId)) {
                return;
            }
            // 创建CostTimeBo对象，记录节点名称和当前时间，并将其放入TAIL_MAP中
            TAIL_MAP.put(bizId, CostTimeBo.builder()
                    .nodeName(nodeName)
                    .nodeTime(System.currentTimeMillis())
                    .build());
        } catch (Exception e) {
            // 异常情况下，清除TAIL_MAP
            TAIL_MAP.clear();
        }
    }


    /**
     * 发送耗时监控节点
     * 该方法用于向监控系统发送业务流程中各个节点的耗时信息，以便进行性能监控和分析
     *
     * @param bizId    业务ID，用于标识和跟踪特定的业务流程
     * @param nodeName 节点名称，表示业务流程中的一个具体步骤
     * @param param    业务参数，用于记录节点相关的业务信息
     */
    public static void sendCostTimeNode(String bizId, String nodeName, Object param) {
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        CompletableFuture.runAsync(() -> {
            commonReqParams.applyToCurrentThread();
            dealCostTimeNode(bizId, nodeName, param);
        });
    }

    /**
     * 处理特定业务节点的耗时信息
     *
     * @param bizId    业务标识，用于标识特定的业务流程
     * @param nodeName 节点名称，表示当前业务流程中的特定节点
     * @param param    附加参数，提供给消息生产者发送消息时使用
     */
    public static void dealCostTimeNode(String bizId, String nodeName, Object param) {
        try {
            if (StringUtils.isEmpty(bizId)) {
                return;
            }
            // 从尾部映射中获取特定业务ID对应的耗时信息对象
            CostTimeBo costTimeBo = TAIL_MAP.get(bizId);

            // 如果耗时信息对象不存在，则直接返回，不进行后续操作
            if (null == costTimeBo) {
                return;
            }
            // 如果传入的节点名称与耗时信息对象中的节点名称不一致，则直接返回，不进行后续操作
            if (!nodeName.equals(costTimeBo.getNodeName())) {
                return;
            }
            // 初始化记录对象，计算当前节点的耗时
            LendCostTimingRecord record = initRecord(String.valueOf(System.currentTimeMillis() - costTimeBo.getNodeTime()));

            // 根据不同的节点名称执行相应的操作
            switch (nodeName) {
                case LendNodeName.QUERY_LIMIT_NODE:
                    // 发送同步消息，记录节点信息
                    producer.send(commonLendMatchTrack(param, record, TrackingEventCode.TRADE_SERVER_FIRSTLIMIT,
                            LendNodeName.QUERY_LIMIT_NODE), bizId);
                    break;
                case LendNodeName.DO_RISK_BLOCK_NODE:
                    producer.send(commonLendMatchTrack(param, record, TrackingEventCode.TRADE_SERVER_FIRSTBLOCK,
                            LendNodeName.DO_RISK_BLOCK_NODE), bizId);
                    break;
                case LendNodeName.DO_PRODUCT_SCHEME_NODE:
                    producer.send(commonLendMatchTrack(param, record, TrackingEventCode.TRADE_SERVER_FIRSTPLAN,
                            LendNodeName.DO_PRODUCT_SCHEME_NODE), bizId);
                    break;
                case LendNodeName.DO_WHITE_LIST_NODE:
                    producer.send(heavyLendRouteTrack(param, record, TrackingEventCode.TRADE_SERVER_TRIALWHITELIST,
                            LendNodeName.DO_WHITE_LIST_NODE), bizId);
                    break;
                case LendNodeName.QUERY_FUND_POSITION_NODE:
                    producer.send(heavyLendRouteTrack(param, record, TrackingEventCode.TRADE_SERVER_TRIALFUNDPOSITIONT,
                            LendNodeName.QUERY_FUND_POSITION_NODE), bizId);
                    break;
                case LendNodeName.DO_ACCESS_NODE:
                    producer.send(heavyLendRouteTrack(param, record, TrackingEventCode.TRADE_SERVER_TRIALPERMISSION,
                            LendNodeName.DO_ACCESS_NODE), bizId);
                    break;
                case LendNodeName.DO_MARKING_NODE:
                    producer.send(heavyLendRouteTrack(param, record, TrackingEventCode.TRADE_SERVER_TRIALFUNDSIGN,
                            LendNodeName.DO_MARKING_NODE), bizId);
                    break;
                case LendNodeName.DO_SORT_NODE:
                    producer.send(heavyLendRouteTrack(param, record, TrackingEventCode.TRADE_SERVER_TRIALFUNDBANK,
                            LendNodeName.DO_SORT_NODE), bizId);
                    break;
                default:
                    // 未匹配到任何特定节点操作时，不执行任何操作
                    break;
            }
        } catch (Exception e) {
            // 异常情况下，清除尾部映射，避免错误的耗时信息累积
            clear(bizId);
        }
    }


    /**
     * 借款撮合通用跟踪记录
     * 该函数用于生成或更新借贷匹配过程中的跟踪记录对象
     * 当参数对象param为null时，直接序列化并返回输入的跟踪记录对象
     * 否则，将根据输入的参数更新跟踪记录对象的相关字段
     *
     * @param param         可能为空的参数对象，用于判断是否需要更新跟踪记录
     * @param record        借贷匹配的跟踪记录对象，用于记录匹配过程中的各种信息
     * @param eventCode     节点名称，标识当前跟踪记录所属的处理节点
     * @param bizActionCode 业务行为代码，标识当前跟踪记录所对应的业务行为
     * @return 序列化后的跟踪记录对象字符串，用于后续处理或记录
     */
    private static TrackingMessage commonLendMatchTrack(Object param, LendCostTimingRecord record,
                                                        TrackingEventCode eventCode, String bizActionCode) {
        if (null == param) {
            return null;
        }
        // 将参数对象转换为具体的输入对象，并获取扩展信息
        LendMatchV2Input input = (LendMatchV2Input) param;
        Map<String, Object> extendInfo = input.getExtendInfo();

        return buildTrackingForTime(Long.parseLong(record.getInterval()),
                convertAccountType(input.getAssetType().name()),
                input.getBizType().name(), input.getLendType().name(),
                LEND_STEP_TRY_LEND, null, "3", record.getUid(),
                input.getBizSerial(), eventCode, bizActionCode,
                String.valueOf(extendInfo.get("costTimeBizId")));
    }


    /**
     * 构建追踪消息对象
     * 该方法用于创建一个TrackingMessage对象，该对象用于跟踪和记录特定业务操作的性能和状态
     *
     * @param BizDuration   业务操作持续时间，用于跟踪业务操作的性能
     * @param accountType   账户类型，描述了操作所涉及的账户类别
     * @param bizType       业务类型，描述了操作的业务类别
     * @param lendType      借款类型
     * @param lendStep      借款步骤，表示借款过程中的具体步骤
     * @param lendScene     借款场景，描述了借款操作发生的场景
     * @param level         级别，表示操作或消息的级别
     * @param uid           用户ID，唯一标识用户
     * @param bizBehaviorId 业务行为ID，唯一标识业务行为
     * @param eventCode     事件代码，表示跟踪事件的类型
     * @param bizActionCode 业务操作代码，描述了业务操作的类型
     * @return 返回构建的TrackingMessage对象
     */
    public static TrackingMessage buildTrackingForTime(long BizDuration, String accountType, String bizType,
                                                       String lendType, String lendStep, String lendScene, String level,
                                                       String uid, String bizBehaviorId, TrackingEventCode eventCode,
                                                       String bizActionCode, String parentBizId) {
        return TrackingMessage.builder()
                .uid(uid)  // 设置用户ID
                .eventCode(eventCode)  // 设置事件代码
                .bizActionCode(bizActionCode)  // 设置业务操作代码
                .eventVersion(1)  // 设置事件版本号
                .eventTime(new Date().getTime())  // 设置事件发生时间
                .eventHierarchy(TrackingHierarchy.SERVER)  // 设置事件层次
                .cjjId(ParameterThreadLocal.getCjjId())  // 设置CJJ ID，从线程局部变量中获取
                .bizBehaviorId(bizBehaviorId)
                .status(TrackingStatus.SUCCESS)
                .duration(BizDuration)
                .ext1(accountType)
                .ext2(bizType)
                .ext3(lendType)
                .ext4(lendStep)
                .ext5(lendScene)
                .ext6(level)
                .ext7(parentBizId)
                .build();
    }


    /**
     * 初始化耗时记录对象
     *
     * @param costTime 耗时
     * @return 返回初始化的记录耗时对象
     */
    private static LendCostTimingRecord initRecord(String costTime) {
        LendCostTimingRecord record = new LendCostTimingRecord();
        record.setInterval(costTime);
        record.setUid(ParameterThreadLocal.getUid());
        record.setCjjId(ParameterThreadLocal.getCjjId());
        record.setOsType(ParameterThreadLocal.getOs());
        record.setChannel(ParameterThreadLocal.getRequestChannel());
        record.setBorrowVersion(String.valueOf(ParameterThreadLocal.getBorrowVersion()));
        record.setInnerVersion(String.valueOf(ParameterThreadLocal.getIv()));
        return record;
    }

    /**
     * 将资产类型转换为账户类型
     *
     * @param assetType 资产类型，与AssetTypeEnum中的枚举值对应
     * @return 如果assetType为空或不匹配任何已定义的资产类型，则返回null；
     * 如果assetType匹配HEAVY或LIGHT，则返回对应的账户类型
     */
    private static String convertAccountType(String assetType) {
        // 检查输入的资产类型是否为空
        if (StringUtils.isEmpty(assetType)) {
            return null;
        }
        // 根据资产类型转换并返回相应的账户类型
        if (assetType.equals(AssetTypeEnum.HEAVY.name())) {
            return ACCOUNT_TYPE_HEAVY;
        } else if (assetType.equals(AssetTypeEnum.LIGHT.name())) {
            return ACCOUNT_TYPE_LIGHT;
        }
        return null;
    }

    /**
     * 借款撮合通用跟踪记录
     * 该函数用于生成或更新借贷匹配过程中的跟踪记录对象
     * 当参数对象param为null时，直接序列化并返回输入的跟踪记录对象
     * 否则，将根据输入的参数更新跟踪记录对象的相关字段
     *
     * @param param         可能为空的参数对象，用于判断是否需要更新跟踪记录
     * @param record        借贷匹配的跟踪记录对象，用于记录匹配过程中的各种信息
     * @param eventCode     节点名称，标识当前跟踪记录所属的处理节点
     * @param bizActionCode 业务行为代码，用于标识当前跟踪记录所代表的业务行为
     * @return 序列化后的跟踪记录对象字符串，用于后续处理或记录
     */
    private static TrackingMessage heavyLendRouteTrack(Object param, LendCostTimingRecord record,
                                                       TrackingEventCode eventCode, String bizActionCode) {
        // 如果参数对象为null，则直接序列化并返回跟踪记录对象
        if (null == param) {
            return null;
        }
        // 将参数对象转换为具体的输入对象，并获取扩展信息
        LendRouteV3Bo input = (LendRouteV3Bo) param;

        return buildTrackingForTime(Long.parseLong(record.getInterval()),
                convertAccountType(input.getAssetType()), input.getBizType(),
                input.getLendType(), LEND_STEP_TRIAL_SCHEME, null, "3", record.getUid(),
                input.getBizSerial(), eventCode, bizActionCode, input.getCostTrackBizId());
    }
}
