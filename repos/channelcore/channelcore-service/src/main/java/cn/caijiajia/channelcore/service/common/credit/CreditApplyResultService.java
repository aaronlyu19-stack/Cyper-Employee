package cn.caijiajia.channelcore.service.common.credit;

import cn.caijiajia.applycenter.common.constant.AccountStatusEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.consts.RaiseCreditAuditEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.*;

/**
 * 授信结果处理
 *
 * @author wuxiaoxing
 * @date 2024/8/14 18:18
 */
@Slf4j
@Service
public class CreditApplyResultService {

    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private ChannelcoreProductImpl channelcoreProductImpl;

    /**
     * 处理授信结果并通知资方
     *
     * @param request 授信结果消息请求对象，包含授信申请结果等信息
     */
    public void dealResultAndNotify(CreditAssetResultRabbitMqRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        log.info("{}接收授信资方审核结果消息:{}", channel, JSON.toJSON(request));
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        if (null == channelParam) {
            log.warn("授信结果通知->非api渠道:{}..", channel);
            return;
        }

        // true 切换到 ac的消息
        boolean creditApplyResultSwitch = configsUtil.commonInGray(CommonGraySwitch.CREDIT_APPLY_RESULT_SWITCH, channel, request.getUid());
        if (BooleanUtils.isNotTrue(creditApplyResultSwitch)) {
            log.info("{} 授信结果消息切换到AC {}", channel, creditApplyResultSwitch);
            return;
        }

        if (!CreditStatusEnum.ACCEPTED.name().equals(request.getResult()) && !CreditStatusEnum.DENIED.name().equals(request.getResult())) {
            log.warn("接收授信资方审核结果->非终态:{}..", channel);
            return;
        }

        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogByLawId(request.getLawId());
        if (Objects.isNull(userApplyLog)) {
            log.warn("ualog数据不存在 uid:{} lawId:{}", request.getUid(), request.getLawId());
            return;
        }

        CreditResultRabbitMqRequest creditResultRabbitMqRequest = new CreditResultRabbitMqRequest();
        creditResultRabbitMqRequest.setChannel(channel);
        creditResultRabbitMqRequest.setUid(request.getUid());
        creditResultRabbitMqRequest.setLawId(userApplyLog.getLawId());
        creditResultRabbitMqRequest.setSerial(userApplyLog.getSerial());
        creditResultRabbitMqRequest.setFromApp(MSG_FROM_APP_API);
        creditResultRabbitMqRequest.setSendSource(CHANNELCORE);

        if (CreditStatusEnum.ACCEPTED.name().equals(request.getResult())) {
            List<CreditAssetResultRabbitMqRequest.AuditResultDetail> lights = request.getAuditResultDetail().stream()
                    .filter(auditResultDetail -> AccountStatusEnum.LIGHT_ASSET.name().equals(auditResultDetail.getAssetType()))
                    .collect(Collectors.toList());
            List<CreditAssetResultRabbitMqRequest.AuditResultDetail> heavys = request.getAuditResultDetail().stream()
                    .filter(auditResultDetail -> AccountStatusEnum.HEAVY_ASSET.name().equals(auditResultDetail.getAssetType()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(lights) && CollectionUtils.isNotEmpty(heavys)) {
                creditResultRabbitMqRequest.setResult(RaiseCreditAuditEnum.AA.name());
            } else if (CollectionUtils.isNotEmpty(heavys)) {
                creditResultRabbitMqRequest.setResult(RaiseCreditAuditEnum.AD.name());
            } else if (CollectionUtils.isNotEmpty(lights)) {
                creditResultRabbitMqRequest.setResult(RaiseCreditAuditEnum.DA.name());
            }
        } else {
            creditResultRabbitMqRequest.setResult(RaiseCreditAuditEnum.DD.name());
        }
        channelcoreProductImpl.sendRouterEventExceedMsg(channel, "channelcore.queue.auditResultMsg", creditResultRabbitMqRequest);
    }
}
