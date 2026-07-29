package cn.caijiajia.fundcore.service.pipeline.customer.update;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.fundcore.bo.common.CustomerInfoUpdateBo;
import cn.caijiajia.fundcore.bo.customer.CustomerInfoUpdateResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.fundcore.constant.CommonConstant.KEY_JOIN;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;

/**
 * 客户信息变更通知处理类
 * <p>
 * 该类实现了客户信息变更通知的处理逻辑，包括获取 Token、生成流水号、发送通知并更新交易日志。
 *
 * @author huchen
 */
@Service
@Slf4j
public class CustomerInfoChangeNotifyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private TransLogService transLogService;
    @Resource
    private SequenceUtil sequenceUtil;
    @Autowired
    private Configs configs;
    @Autowired
    private CommonService commonService;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    /**
     * 申请编号
     */
    private static final String APPLY_NO = "applyNo";
    private static final String CUSTOMERINFO = "customerInfo";

    /**
     * 成功状态列表
     */
    private static final List<StatusEnum> DONE_STATUS = Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL);

    /**
     * 执行客户信息变更通知处理
     *
     * @param processContext 处理上下文
     * @param lendTransBo    贷款交易对象
     * @return 处理结果
     */

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();
        try {
            TransLog notifyLog = transLogService.findTransLogByBizSerial(lendTransBo.getBizSerial());

            // 已重试多次，按照失败处理, 防止业务流无限重试
            if (retryLimit(processContext, lendTransBo.getBizSupport().name(), bank)) {
                updateTransLog(StatusEnum.FAILED, notifyLog, lendTransBo.getDataJson().getString(APPLY_NO), "已重试多次，按照失败处理");
                return createSuccessProcessResult();
            }

            CustomerInfoUpdateBo customerInfoUpdateBo =
                    JSON.parseObject(JSON.toJSONString(lendTransBo.getDataJson().get(CUSTOMERINFO)), CustomerInfoUpdateBo.class);
            String key = customerInfoUpdateBo.getUid() + KEY_JOIN + customerInfoUpdateBo.getEventType() + KEY_JOIN + bank;
            // 多次变更 保持时序
            if (redisSerivce.hasKey(key) && !Objects.equals(lendTransBo.getBizSerial(), redisSerivce.get(key))) {
                return createPausedProcessResult("redis key is already exist");
            }
            // 缓存key
            redisSerivce.setIfAbsent(key, lendTransBo.getBizSerial(), 20, TimeUnit.MINUTES);
            // 获取token
            if (configs.getGetBankTokenInfo().containsKey(bank)) {
                String accessToken = commonService.getAccessToken(bank);
                if (StringUtils.isNotBlank(accessToken)) {
                    lendTransBo.getDataJson().put(TOKEN, accessToken);
                } else {
                    return createPausedProcessResult("Token not obtained");
                }
            }

            // 同步一次失败后需重新生成流水号
            String applyNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.CREDIT);
            lendTransBo.getDataJson().put(APPLY_NO, applyNo);

            JSONObject dataJson = lendTransBo.getDataJson();

            UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendTransBo.getUid());
            // 新增判断
            if (userInfo == null || StringUtils.isAnyBlank(userInfo.getName(), userInfo.getMobile(), userInfo.getIdentificationNo())) {
                log.warn("{} 客户信息变更信息不完善，按照失败处理", lendTransBo.getUid());
                updateTransLog(StatusEnum.FAILED, notifyLog, applyNo, "客户信息变更信息不完善");
                return createSuccessProcessResult();
            }

            // 重新查询最新的用户信息
            dataJson.put("userInfo", userInfo);
            CustomerInfoUpdateResult customerInfoUpdateResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(),
                    getTradeCode(notifyLog), JSON.toJSONString(dataJson),
                    CustomerInfoUpdateResult.class);
            if (customerInfoUpdateResult != null) {
                if (DONE_STATUS.contains(customerInfoUpdateResult.getStatus())) {
                    updateTransLog(customerInfoUpdateResult.getStatus(), notifyLog, applyNo, customerInfoUpdateResult.getRetMsg());
                    // 同步完成以后删除缓存
                    redisSerivce.delete(new String[]{key});
                    return createSuccessProcessResult();
                }
                notifyLog.setMessage(customerInfoUpdateResult.getRetMsg());
                transLogService.updateTransLogByBizSerial(notifyLog, notifyLog.getBizSerial());
            }
        } catch (CjjException e) {
            log.warn("客户信息同步失败！错误信息：{}", e.getMessage());
        }
        return createPausedProcessResult("客户信息同步失败，重试中！");

    }

    /**
     * 更新用户信息变更记录状态
     *
     * @param result   状态
     * @param notifyLog 通知日志
     * @param applyNo   申请编号
     * @param message   描述
     */
    private void updateTransLog(StatusEnum result, TransLog notifyLog, String applyNo, String message) {
        TransLog updateLog = new TransLog();
        updateLog.setResult(result.name());
        updateLog.setTransSerial(notifyLog.getTransSerial());
        updateLog.setSerialNo(applyNo);
        updateLog.setMessage(message);
        transLogService.updateByPrimaryKeySelective(updateLog);
    }

    private TransCodeEnum getTradeCode(TransLog notifyLog) {
        TransCodeEnum transCodeEnum = TransCodeEnum.CUSTOMER_INFO_UPDATE_NOTIFY;
        switch (notifyLog.getTransType()) {
            case "CLOSE":
                transCodeEnum = TransCodeEnum.CANCEL_USER;
                break;
            case "CHANGE_MOBILE":
                transCodeEnum = TransCodeEnum.MOBILE_CHANGE;
                break;
            case "CHANGE_INFO":
                transCodeEnum = TransCodeEnum.CHANGE_INFO;
                break;
            default:
                break;
        }

        if (!fundGatewayAdaptor.containsFundGwConfigByKey(notifyLog.getBank(), transCodeEnum)) {
            transCodeEnum = TransCodeEnum.CUSTOMER_INFO_UPDATE_NOTIFY;
        }

        return transCodeEnum;
    }


    /**
     * 获取处理类名称
     *
     * @return 类名称
     */
    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
