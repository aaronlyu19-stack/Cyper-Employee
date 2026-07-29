package cn.caijiajia.channelcore.service.difference.lend;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.constants.enums.TrackingStatus;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LoanLifeToken;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.TrackingBo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 借款埋点服务
 *
 * @author wuxiaoxing
 * @date 2024/12/11 16:03
 */
@Slf4j
@Service
public class LendTrackingService {

    @Autowired
    private TrackingProducer trackingProducer;

    @Autowired
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Autowired
    private ConfigsUtil configsUtil;

    public static final String LEND_BIZ_CODE = "LEND";


    /**
     * 初始化埋点bo
     * <p>
     * 该方法用于创建并初始化一个跟踪业务对象（TrackingBo），设置其基本属性，包括用户ID（uid）、渠道（channel）、
     * 借贷业务操作代码（lendBizActionCode）、业务代码（bizCode），并将其状态设置为初始化状态（INIT）
     * 初始化完成后，通过调用tracking方法来处理或记录跟踪信息
     *
     * @param uid               用户ID，用于标识跟踪信息所属的用户
     * @param channel           渠道，表示跟踪信息的来源或渠道
     * @param lendBizActionCode 借贷业务操作代码，用于标识特定的业务操作
     */
    public String trackingInit(String uid, String channel, LendBizActionCode lendBizActionCode) {
        try {
            // 获取起始节点信息，如果为空，则不进行后续操作
            String startNode = configsUtil.getStartNode(LEND_BIZ_CODE, channel);
            if (StringUtils.isBlank(startNode)) {
                return null;
            }

            // 判断当前操作是否是起始节点，并且状态为初始化，如果是，则创建新的LoanLifeToken对象并插入数据库
            if (!lendBizActionCode.getBizActionCode().equals(startNode)) {
                return queryLastLoanLifeToken(uid, channel);
            }

            String lifeToken = UuidUtil.randomUUID();
            LoanLifeToken loanLifeToken = new LoanLifeToken();
            loanLifeToken.setChannel(channel);
            loanLifeToken.setLoanLifeToken(lifeToken);
            loanLifeToken.setBizCode(LEND_BIZ_CODE);
            loanLifeToken.setUid(uid);
            loanLifeToken.setStartNode(startNode);
            // loanLife 落表
            loanLifeTokenWrapMapper.insertSelective(loanLifeToken);

            return lifeToken;
        } catch (Exception e) {
            log.error("埋点异常 trackingInit，uid {} channel {} bizActionCode {}，msg {}", uid, channel, lendBizActionCode.getBizActionCode(), e.getMessage());
        }
        return null;
    }

    /**
     * 跟踪功能执行并处理异常
     * 该方法用于执行带有跟踪信息的功能，并在功能执行失败时捕获异常并记录跟踪信息
     *
     * @param t                 输入参数，类型为泛型T，代表要处理的对象
     * @param function          功能接口，接受类型为T的参数并返回类型为R的结果
     * @param lendBizActionCode 业务操作代码，用于标识特定的业务操作
     * @param uid               用户id
     * @param channel           渠道
     * @return 类型为R的结果，表示功能执行的结果
     */
    public <T, R> R tracking(T t, Function<T, R> function, LendBizActionCode lendBizActionCode, String uid, String channel, String loanLifeToken) {
        long currentTimeMillis = System.currentTimeMillis();
        try {
            R r = function.apply(t);
            tracking(TrackingStatus.SUCCESS, lendBizActionCode.getEventTitle(), lendBizActionCode, uid, channel, currentTimeMillis, loanLifeToken);
            return r;
        } catch (Exception e) {
            tracking(TrackingStatus.FAIL, e.getMessage(), lendBizActionCode, uid, channel, currentTimeMillis, loanLifeToken);
            throw e;
        }
    }

    /**
     * 跟踪功能执行并处理异常
     * 该方法用于执行带有跟踪信息的功能，并在功能执行失败时捕获异常并记录跟踪信息
     *
     * @param t1                 输入参数，类型为泛型T，代表要处理的对象
     * @param t2                 输入参数，类型为泛型T，代表要处理的对象
     * @param consumer          功能接口，接受类型为T的参数并返回类型为R的结果
     * @param lendBizActionCode 业务操作代码，用于标识特定的业务操作
     * @param uid               用户id
     * @param channel           渠道
     */
    public <T1, T2> void tracking(T1 t1, T2 t2, BiConsumer<T1, T2> consumer, LendBizActionCode lendBizActionCode, String uid, String channel, String loanLifeToken) {
        long currentTimeMillis = System.currentTimeMillis();
        try {
            consumer.accept(t1, t2);
            tracking(TrackingStatus.SUCCESS, lendBizActionCode.getEventTitle(), lendBizActionCode, uid, channel, currentTimeMillis, loanLifeToken);
        } catch (Exception e) {
            tracking(TrackingStatus.FAIL, e.getMessage(), lendBizActionCode, uid, channel, currentTimeMillis, loanLifeToken);
            throw new RuntimeException(e);
        }
    }

    /**
     * 根据给定的判断函数处理对象，并在判断不满足时进行跟踪记录
     * 此方法用于在执行某个判断逻辑时，若判断结果为false，则需要记录失败信息
     * 它允许传入一个自定义的判断函数，以提高代码的灵活性和可复用性
     *
     * @param t                 对象，将被应用判断函数的输入
     * @param function          判断函数，用于处理输入对象并返回一个布尔结果
     * @param lendBizActionCode 跟踪信息的一部分，表示借贷业务的特定操作代码
     * @param uid               用户ID，用于跟踪信息
     * @param channel           渠道信息，用于跟踪
     * @return 判断函数的结果如果判断函数返回true，则不进行跟踪记录；
     * 如果返回false，则进行跟踪记录并返回false
     * @throws RuntimeException 如果在执行判断函数时抛出异常，则此异常将被重新抛出
     */
    public <T, R> R tracking(T t, Function<T, R> function, LendBizActionCode lendBizActionCode,
                             String uid, String channel, Function<R, TrackingBo> judgeFunction,
                             String loanLifeToken) {
        long currentTimeMillis = System.currentTimeMillis();
        try {
            R result = function.apply(t);
            //判断结果并返回
            return judgeResult(judgeFunction, result, lendBizActionCode, uid, channel, currentTimeMillis, loanLifeToken);
        } catch (Exception e) {
            tracking(TrackingStatus.FAIL, e.getMessage(), lendBizActionCode, uid, channel, currentTimeMillis, loanLifeToken);
            throw e;
        }
    }

    private <R> R judgeResult(Function<R, TrackingBo> judgeFunction, R result, LendBizActionCode lendBizActionCode,
                              String uid, String channel, long currentTimeMillis,
                              String loanLifeToken) {
        //结果判断并埋点
        try {
            if (Objects.nonNull(judgeFunction)) {
                TrackingBo trackingBo = judgeFunction.apply(result);
                if (Objects.nonNull(trackingBo) && TrackingStatus.FAIL.equals(trackingBo.getStatus())) {
                    tracking(TrackingStatus.FAIL,
                            StringUtils.isNotBlank(trackingBo.getDesc()) ? trackingBo.getDesc() : lendBizActionCode.getEventTitle(),
                            lendBizActionCode, uid, channel,
                            currentTimeMillis, loanLifeToken);
                    return result;
                }
            }
            tracking(TrackingStatus.SUCCESS, lendBizActionCode.getEventTitle(), lendBizActionCode, uid, channel,
                    currentTimeMillis, loanLifeToken);
        } catch (Exception e) {
            log.error("埋点异常 judgeResult，uid {} channel {} bizActionCode {}，msg {}", uid, channel, lendBizActionCode.getBizActionCode(), e.getMessage());
        }
        return result;
    }

    /**
     * 执行消费操作并跟踪处理结果
     * 该方法用于执行给定的消费操作，并根据执行结果更新跟踪信息如果执行过程中发生异常，
     * 将更新跟踪信息并重新抛出异常
     *
     * @param t                 消费操作的目标对象
     * @param consumer          消费操作的执行者，一个消费型函数式接口实例
     * @param lendBizActionCode 业务操作代码，用于标识特定的业务操作
     * @param uid               用户id
     * @param channel           渠道
     * @param <T>               消费操作目标对象的类型
     * @throws Exception 如果消费操作执行过程中发生异常，将重新抛出
     */
    public <T> void tracking(T t, Consumer<T> consumer, LendBizActionCode lendBizActionCode, String uid, String channel,
                             String loanLifeToken) {
        long currentTimeMillis = System.currentTimeMillis();
        try {
            consumer.accept(t);
            tracking(TrackingStatus.SUCCESS, lendBizActionCode.getEventTitle(), lendBizActionCode, uid, channel,
                    currentTimeMillis, loanLifeToken);
        } catch (Exception e) {
            tracking(TrackingStatus.FAIL, e.getMessage(), lendBizActionCode, uid, channel,
                    currentTimeMillis, loanLifeToken);
            throw e;
        }
    }


    /**
     * 更新追踪信息并调用追踪方法
     * 此方法用于更新追踪对象的状态、描述和借贷业务操作代码，并执行追踪操作
     * 主要用于在系统中记录和追踪借贷业务流程的状态变化和操作
     *
     * @param trackingStatus    执行结果
     * @param desc              追踪描述，说明当前状态或操作的详情
     * @param lendBizActionCode 借贷业务操作代码，标识具体的业务操作
     * @param uid               用户id
     * @param channel           渠道
     */
    private void tracking(TrackingStatus trackingStatus, String desc, LendBizActionCode lendBizActionCode,
                          String uid, String channel, Long startTime, String loanLifeToken) {
        try {
            TrackingBo trackingBo = new TrackingBo()
                    .setUid(uid)
                    .setChannel(channel)
                    .setLendBizActionCode(lendBizActionCode)
                    .setStatus(trackingStatus)
                    .setDesc(StringUtils.substring(desc, 0, 1000))
                    .setBizCode(LEND_BIZ_CODE)
                    .setStartTime(startTime)
                    .setLoanLifeToken(loanLifeToken);
            sendTracking(trackingBo);
        } catch (Exception e) {
            log.error("埋点异常 tracking，uid {} channel {} bizActionCode {}，msg {}", uid, channel, lendBizActionCode.getBizActionCode(), e.getMessage());
        }
    }


    /**
     * 更新业务流水号
     *
     * @param uid       用户ID，用于标识用户
     * @param channel   渠道ID，用于区分不同的业务渠道
     * @param bizSerial 业务流水号，需要更新的值
     */
    private void updateBizSerial(String uid, String channel, String bizSerial) {
        try {
            LoanLifeToken loanLifeToken = loanLifeTokenWrapMapper.queryLastByUidChannelBizCode(uid, channel, LEND_BIZ_CODE);
            if (Objects.nonNull(loanLifeToken)) {
                loanLifeToken.setBizSerial(bizSerial);
                loanLifeTokenWrapMapper.updateByPrimaryKey(loanLifeToken);
            }
        } catch (Exception e) {
            log.error("埋点异常 updateBizSerial ，uid {} channel {} bizSerial {}，msg {}", uid, channel, bizSerial, e.getMessage());
        }
    }


    /**
     * 埋点执行
     *
     * @param trackingBo 埋点对象 包括业务代码、渠道、状态等
     */
    private void sendTracking(TrackingBo trackingBo) {
        if (Objects.isNull(trackingBo.getLendBizActionCode())) {
            return;
        }

        String loanLifeToken;
        if (StringUtils.isNotBlank(trackingBo.getLoanLifeToken())) {
            loanLifeToken = trackingBo.getLoanLifeToken();
        } else {
            loanLifeToken = queryLastLoanLifeToken(trackingBo.getUid(), trackingBo.getChannel());
        }

        //埋点
        sendAsync(loanLifeToken, trackingBo);
    }

    private void sendAsync(String loanLifeToken, TrackingBo trackingBo) {
        try {
            if (StringUtils.isBlank(loanLifeToken)) {
                return;
            }
            long eventTime = System.currentTimeMillis();
            // 计算耗时
            long duration = 0;
            if (Objects.nonNull(trackingBo.getStartTime())) {
                duration = eventTime - trackingBo.getStartTime();
            }
            // 上报
            TrackingMessage trackingMessage = TrackingMessage.builder()
                    .eventHierarchy(TrackingHierarchy.SERVER)
                    .eventCode(trackingBo.getLendBizActionCode().getTrackingEventCode())
                    .eventTime(eventTime)
                    .bizActionCode(trackingBo.getLendBizActionCode().getBizActionCode())
                    .bizBehaviorId(loanLifeToken)
                    .duration(duration)
                    .uid(trackingBo.getUid())
                    .ext1(trackingBo.getUid())
                    .ext2(trackingBo.getChannel())
                    .ext3(trackingBo.getStatus().name())
                    .ext4(trackingBo.getDesc())
                    .build();

            trackingProducer.sendAsync(trackingMessage);
        } catch (Exception e) {
            log.error("埋点异常 sendAsync {}，msg{}", JSON.toJSONString(trackingBo), e.getMessage());
        }
    }

    /**
     * 跟踪函数执行并更新业务序列号
     * <p>
     * 该方法用于执行一个给定的函数，并在函数执行成功后更新业务序列号
     * 如果函数执行失败，将捕获异常并记录跟踪信息，然后重新抛出异常
     *
     * @param t                 函数的输入参数，类型为泛型T
     * @param function          要执行的函数，将t作为参数
     * @param lendBizActionCode 业务操作代码，用于标识特定的业务操作
     * @param uid               用户ID，用于跟踪和更新业务序列号
     * @param channel           渠道ID，表示业务操作的渠道
     * @param bizSerial         业务序列号，用于记录业务操作的序列
     * @return 函数执行的结果，类型为泛型R
     * @throws Exception 如果函数执行失败，将捕获并重新抛出异常
     */
    public <T, R> R trackingFunctionUpdateBizSerial(T t, Function<T, R> function, LendBizActionCode lendBizActionCode,
                                                    String uid, String channel, String bizSerial, String loanLifeToken) {
        long currentTimeMillis = System.currentTimeMillis();
        try {
            R r = function.apply(t);
            // 更新业务流水号
            updateBizSerial(uid, channel, bizSerial);
            //埋点
            tracking(TrackingStatus.SUCCESS, lendBizActionCode.getEventTitle(), lendBizActionCode, uid, channel,
                    currentTimeMillis, loanLifeToken);
            return r;
        } catch (Exception e) {
            tracking(TrackingStatus.FAIL, e.getMessage(), lendBizActionCode, uid, channel, currentTimeMillis, loanLifeToken);
            throw e;
        }
    }

    public String queryLastLoanLifeToken(String uid, String channel) {
        try {
            LoanLifeToken loanLifeTokeBo = loanLifeTokenWrapMapper.queryLastByUidChannelBizCode(uid, channel, LEND_BIZ_CODE);
            // 如果查询结果为空，则不进行后续操作
            if (Objects.nonNull(loanLifeTokeBo)) {
                return loanLifeTokeBo.getLoanLifeToken();
            }
        } catch (Exception e) {
            log.error("埋点异常 queryLastLoanLifeToken ，uid {} channel {} LEND，msg {}", uid, channel, e.getMessage());
        }
        return null;
    }
}
