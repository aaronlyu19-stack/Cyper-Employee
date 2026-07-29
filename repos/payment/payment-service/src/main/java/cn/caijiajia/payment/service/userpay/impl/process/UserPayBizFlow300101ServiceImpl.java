package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.TransResultBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayContext;
import cn.caijiajia.payment.domain.bo.userpay.UserPayQueryBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayQueryResultBo;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * 当前渠道代收 trans_log
 * 1.查询交易是否存在
 * 1.1.不存在，流程参数：channelTransResult=FAILED，return
 * <p>
 * 2.trans_log 终态
 * 2.1.trans_log.FAILED
 * 2.2.trans_log.SUCCESS
 * 流程参数：channelTransResult，return
 * <p>
 * 3.trans_log unknown
 * 3.1.查询支付结果
 * 3.2.解析查询结果
 * 3.2.1.not_found 及 unknown 超时统一处理
 * 3.3.更新 trans_log 中记录
 * 3.4.构建渠道代收结果
 * 3.5.设置流程参数：channelTransResult，return
 *
 * @date 2021-08-31 11:18
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_300101)
public class UserPayBizFlow300101ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private IUserPayService userPayServiceImpl;
    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {

        try {
            TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
            // 扣款渠道列表
            ThirdPartyChannel currentRealChannel = userPayApplyContext.getCurrentRealChannelFullParam();

            // 1.幂等处理
            TransLogInfo transLogInfoDB = mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), currentRealChannel, TransType.USER_PAY);
            if (Objects.isNull(transLogInfoDB)) {
                // 直接走下个process
                TransResultBo transResultBo = new TransResultBo();
                transResultBo.setTransResultStatus(TransResultStatus.FAILED);
                transResultBo.setMessage("未查询到交易记录，bizSerial=" + transInfoBo.getBizSerial());
                userPayApplyContext.setResultFullParam(transResultBo);
                return createSuccessProcessResult();
            }

            // 2.根据交易结果进行处理
            TransResultBo transResultBo;
            switch (transLogInfoDB.getResult()) {
                case FAILED:
                case SUCCESS:
                    transResultBo = UserPayApplyContext.buildTransLogInfo2TransResult(transLogInfoDB);
                    break;
                case UNKNOWN:
                    // 2.代收申请处理
                    transResultBo = transResultUnknown(userPayApplyContext);
                    break;
                default:
                    transResultBo = UserPayApplyContext.buildUnknownTransResult(transLogInfoDB);
            }

            // 3.构建代收交易结果
            userPayApplyContext.setResultFullParam(transResultBo);

            if (!PayUtils.isFinalStatus(transResultBo.getTransResultStatus())) {
                return createPausedProcessResult("状态待查询");
            }
        } catch (Exception e) {
            log.warn("UserPayBizFlow300101ServiceImpl execute error", e);
            return createPausedProcessResult("执行异常");
        }

        return createSuccessProcessResult();
    }

    @Override
    public void refreshFacts(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {

        Map<String, Object> facts = processContext.getFacts();

        // 流程参数，代收结果
        addFact(userPayApplyContext, facts);
    }

    /**
     * 渠道代收状态
     *
     * @param userPayApplyContext
     * @param facts
     */
    private void addFact(UserPayApplyContext userPayApplyContext, Map<String, Object> facts) {
        // 渠道交易结果
        facts.put(BizFlowFactConstants.CHANNEL_TRANS_RESULT, userPayApplyContext.getResultFullParam().getTransResultStatus().name());
    }

    /**
     * 处理 unknown 状态交易
     *
     * @param userPayApplyContext
     * @return
     */
    private TransResultBo transResultUnknown(UserPayApplyContext userPayApplyContext) {
        // 1.构建查询请求参数
        UserPayQueryBo userPayQueryBo = new UserPayQueryBo();
        userPayQueryBo.setThirdPartyChannel(userPayApplyContext.getThirdPartyChannelFullParam());
        userPayQueryBo.setRealChannel(userPayApplyContext.getCurrentRealChannelFullParam());
        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        userPayQueryBo.setBizSerial(transInfoBo.getBizSerial());
        // 将上下文中的 交易信息带入 查询对象中 王亦非
        userPayQueryBo.setTransInfoBo(transInfoBo);

        // 2.查询
        UserPayQueryResultBo userPayQueryResultBo = userPayServiceImpl.resultQueryV2(userPayQueryBo);

        // 3.组装 UserPayApplyContext.Result 结果响应
        TransResultBo transResultBo = assembleTransResultBo(userPayQueryResultBo);

        return transResultBo;
    }

    /**
     * UserPayQueryResultBo to TransResultBo
     *
     * @param userPayQueryResultBo
     * @return
     */
    private TransResultBo assembleTransResultBo(UserPayQueryResultBo userPayQueryResultBo) {

        TransResultBo transResultBo = new TransResultBo();

        transResultBo.setTransResultStatus(userPayQueryResultBo.getTransResultStatusEnum());
        transResultBo.setThirdPartySerial(userPayQueryResultBo.getThirdPartySerial());
        transResultBo.setMerchSerial(userPayQueryResultBo.getMerchSerial());
        transResultBo.setMessage(userPayQueryResultBo.getThirdPartyMessage());
        transResultBo.setHbCode(userPayQueryResultBo.getHbCode());
        try {

            if (!StringUtils.isBlank(userPayQueryResultBo.getThirdPartyCode())) {
                transResultBo.setCode(Integer.valueOf(userPayQueryResultBo.getThirdPartyCode()));
            }
        } catch (Exception e) {
        }

        transResultBo.setLastRealChannel(userPayQueryResultBo.getRealChannel());
        transResultBo.setLastThirdPartyChannel(userPayQueryResultBo.getThirdPartyChannel());
        transResultBo.setMerchDate(userPayQueryResultBo.getMerchDate());
        transResultBo.setMerchId(userPayQueryResultBo.getMerchId());

        JSONObject queryResultExtend = userPayQueryResultBo.getExtend();
        if (!Objects.isNull(queryResultExtend)) {
            transResultBo.setExtend(queryResultExtend);
        }

        return transResultBo;
    }

}
