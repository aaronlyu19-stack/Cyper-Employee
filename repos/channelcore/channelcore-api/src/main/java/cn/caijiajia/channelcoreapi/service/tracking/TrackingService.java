package cn.caijiajia.channelcoreapi.service.tracking;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.SystemOrg;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingBizCode;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.domain.tracking.TrackingBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.LoanLifeTokenRepository;
import cn.caijiajia.channelcoreapi.repository.po.LoanLifeToken;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * <pre>
 * 埋点相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/24
 */
@Slf4j
@Service
public class TrackingService {

    public final Map<String, BiFunction<TrackingBO, Object, TrackingBO>> FUNCTION_MAP = new HashMap<>();

    @Autowired
    private LoanLifeTokenRepository loanLifeTokenRepository;
    @Autowired
    private TrackingProducer trackingProducer;
    @Value("${channel.system.org:HB}")
    private String systemOrg;

    /**
     * 根据埋点方法名填充埋点业务对象
     *
     * @param trackingBO 埋点对象
     * @param method     方法名
     * @param arg        参数
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByMethod(TrackingBO trackingBO, String method, Object arg) {
        BiFunction<TrackingBO, Object, TrackingBO> function = FUNCTION_MAP.get(method);
        if (function == null) {
            return trackingBO;
        }
        return function.apply(trackingBO, arg);
    }

    /**
     * 根据异常信息填充埋点业务对象
     *
     * @param trackingBO 埋点对象
     * @param e          异常
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByException(TrackingBO trackingBO, Exception e) {
        try {
            // 数禾才埋点
            if (!SystemOrg.HB.name().equals(systemOrg)) {
                return trackingBO;
            }
            ResponseEnum code = ResponseEnum.SYS_ERROR;
            String msg = StringUtils.defaultIfBlank(e.getMessage(), ResponseEnum.SYS_ERROR.getMsg());
            if (e instanceof ApiBizException) {
                ApiBizException apiBizException = (ApiBizException) e;
                code = ResponseEnum.getErrorResponseEnum(apiBizException.getErrorCode());
                msg = StringUtils.defaultIfBlank(apiBizException.getMessage(), e.getMessage());
            }
            trackingBO.setCode(code);
            trackingBO.setMsg(msg);
        } catch (Exception exception) {
            log.error("埋点异常 fillTrackingByException", exception);
            trackingBO.setCode(ResponseEnum.SYS_ERROR);
            trackingBO.setMsg(ResponseEnum.SYS_ERROR.getMsg());
        }
        return trackingBO;
    }

    /**
     * 初始化LoanLifeToke
     *
     * @param trackingBO 埋点业务对象
     */
    public void initLoanLifeToken(TrackingBO trackingBO) {
        // 数禾才埋点
        if (!SystemOrg.HB.name().equals(systemOrg)) {
            return;
        }
        if (trackingBO == null) {
            log.warn("埋点异常 trackingBO is null");
            return;
        }
        // 必传参数校验
        ValidateUtil.validate(trackingBO);
        final String channel = trackingBO.getChannel();
        final TrackingBizCode bizCode = trackingBO.getBizCode();
        final TrackingNode trackingNode = trackingBO.getTrackingNode();
        if (this.isFirstNode(bizCode, trackingNode)) {
            // 首节点新增
            LoanLifeToken loanLifeToken = new LoanLifeToken();
            loanLifeToken.setChannel(channel);
            loanLifeToken.setUid(trackingBO.getUid());
            // LoanLifeToken 默认为首节点的 bizSerial
            loanLifeToken.setLoanLifeToken(trackingBO.getBizSerial());
            loanLifeToken.setBizSerial(trackingBO.getBizSerial());
            loanLifeToken.setBizCode(trackingBO.getBizCode().name());
            loanLifeToken.setStartNode(trackingNode.getBizActionCode());
            loanLifeToken.setStartTime(ObjectUtils.defaultIfNull(trackingBO.getEventStartTime(), LocalDateTime.now()));
            loanLifeToken.setExtInfo(JSON.toJSONString(trackingBO));
            loanLifeTokenRepository.save(loanLifeToken);
        }
    }

    /**
     * 埋点上报
     *
     * @param trackingBO 埋点业务对象
     */
    public void tracking(TrackingBO trackingBO) {
        try {
            // 数禾才埋点
            if (!SystemOrg.HB.name().equals(systemOrg)) {
                return;
            }
            if (trackingBO == null) {
                log.warn("埋点异常 trackingBO is null");
                return;
            }
            trackingBO.setEventEndTime(LocalDateTime.now());
            // 必传参数校验
            ValidateUtil.validate(trackingBO);
            ValidateUtil.checkArgument(trackingBO.getEventStartTime() != null, "埋点异常 eventStartTime is null");
            final String channel = trackingBO.getChannel();
            final TrackingBizCode bizCode = trackingBO.getBizCode();
            final String bizSerial = trackingBO.getBizSerial();
            final String uid = trackingBO.getUid();
            final TrackingNode trackingNode = trackingBO.getTrackingNode();
            LoanLifeToken loanLifeToken = this.queryLoanLifeToken(trackingBO);
            // 都查不到则不埋点
            if (loanLifeToken == null) {
                log.warn("埋点异常 loanLifeToken is null, channel {} bizCode {} bizSerial {} uid {}", channel, bizCode.name(), bizSerial, uid);
                return;
            }
            // 埋点
            TrackingMessage trackingMessage = TrackingMessage.builder()
                    .eventHierarchy(TrackingHierarchy.SERVER)
                    .eventCode(trackingNode.getEventCode())
                    .eventTime(DateUtil.toEpochMilli(trackingBO.getEventStartTime()))
                    .bizActionCode(trackingNode.getBizActionCode())
                    .bizBehaviorId(loanLifeToken.getLoanLifeToken())
                    .duration(DateUtil.getDifferenceInMillis(trackingBO.getEventStartTime(), trackingBO.getEventEndTime()))
                    .uid(uid)
                    .ext1(uid)
                    .ext2(channel)
                    .ext3(trackingBO.getStatus())
                    .ext4(trackingNode.getDesc())
                    .ext5(trackingBO.getType())
                    .ext6(trackingBO.getMobileMd5())
                    .ext7(trackingBO.getIdNoMd5())
                    .ext10(String.valueOf(DateUtil.getDifferenceInMillis(loanLifeToken.getStartTime(), trackingBO.getEventEndTime())))
                    .errCode(String.valueOf(trackingBO.getCode()))
                    .errMsg(trackingBO.getMsg())
                    .build();
            trackingProducer.sendAsync(trackingMessage);
            log.info("埋点上报成功，eventCode: {}, bizActionCode: {}", trackingMessage.getEventCode(), trackingMessage.getBizActionCode());
        } catch (Exception e) {
            log.warn("埋点异常", e);
        }
    }

    /**
     * 查询LoanLifeToken
     *
     * @param trackingBO 埋点对象
     * @return LoanLifeToken
     */
    private LoanLifeToken queryLoanLifeToken(TrackingBO trackingBO) {
        LoanLifeToken loanLifeToken = null;
        final String bizSerial = trackingBO.getBizSerial();
        final String uid = trackingBO.getUid();
        if (StringUtils.isAllBlank(bizSerial, uid)) {
            return null;
        }
        final TrackingBizCode bizCode = trackingBO.getBizCode();
        final String channel = trackingBO.getChannel();
        // 按业务流水号查询
        if (StringUtils.isNotBlank(bizSerial)) {
            loanLifeToken = loanLifeTokenRepository.findTodayLastByChannelAndBizCodeAndBizSerial(channel, bizCode.name(), bizSerial);
        }
        // 按场景查询用户当天最近一个节点
        if (loanLifeToken == null && StringUtils.isNotBlank(uid)) {
            loanLifeToken = loanLifeTokenRepository.findTodayLastByChannelAndBizCodeAndUid(channel, bizCode.name(), uid);
        }
        return loanLifeToken;
    }

    /**
     * 判断是否首节点
     *
     * @param bizCode      业务场景
     * @return boolean
     */
    private boolean isFirstNode(TrackingBizCode bizCode, TrackingNode trackingNode) {
        switch (bizCode) {
            case ACCESS:
                return TrackingNode.API_APPLY_ACCESS.equals(trackingNode);
            case CREDIT_APPLY:
                return TrackingNode.API_APPLY_APPLY.equals(trackingNode);
            case LEND_CHECK:
                return TrackingNode.API_LEND_FRONT_CHECK.equals(trackingNode);
            case LEND_TRIAL:
                return TrackingNode.API_LEND_TRIAL.equals(trackingNode);
            case BIND_CARD:
                return TrackingNode.API_LEND_CARD.equals(trackingNode);
            case LEND:
                return TrackingNode.API_LEND_LEND_APPLY.equals(trackingNode);
            case REPAY_TRIAL:
                return TrackingNode.API_REPAY_TRIAL_API.equals(trackingNode);
            case REPAY:
                return TrackingNode.API_REPAY_SUBMIT_API.equals(trackingNode);
            default:
                return false;
        }
    }
}
