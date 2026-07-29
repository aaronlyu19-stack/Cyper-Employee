package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendAuditStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/10/26 16:04
 */
@Slf4j
@Component("lendAuditResultHandleProcess007")
public class LendAuditResultHandleProcess007 extends BaseChannelProcess {

    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Resource
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private LendFeignClient lendFeignClient;
    @Autowired
    private List<ILendResultService> lendResultServiceList;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        String processHandleSource = FactsUtils.getFactsString(processContext.getFacts(), BizFact.PROCESS_HANDLE_SOURCE.getCode());
        if(StringUtils.isBlank(processHandleSource)){
            return createCallbackProcessResult("流程请求来源非设定来源，callback");
        }
        LendParams lendParams = bizContext.getLendParams();
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByInnerSerial(lendParams.getInnerSerial());
        if (!LendOrderExtStatusEnum.PROCESSING.name().equals(lendOrderExt.getStatus())) {
            return createSuccessProcessResult();
        }

        try {
            Map<String, String> req = new HashMap<>();
            //此处用le的bizSerial获取状态
            req.put("bizSerial", lendParams.getBizSerial());
            req.put("submitBizSerial", lendParams.getBizSerial());
            GetLendResultV2Resp getLendResultResp = lendFeignClient.getLendResultV2(req);
            if (null == getLendResultResp) {
                log.warn("没有借款提交记录, {} ,innerSerial: {}", lendParams.getInnerSerial());
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
            }

            /**
             *
             * 真实放款状态
             * init("初始"),
             * confirmed("已确认"),
             * canceled("已取消"),
             * audited("审核通过"),
             * rejected("审核拒绝"),
             * signing("签约中"),
             * auditing("审核中"),
             * lent("已放款"),
             * lending("放款中"),
             * lendFailed("放款失败"),
             * pushHold("推单hold帐"),
             * lendHold("借款hold帐"),
             * payoff("结清"),
             */
            String realLendStatus = getLendResultResp.getRealLendStatus();
            String equityOrderNo = getLendResultResp.getEquityOrderNo();

            switch (realLendStatus) {
                case "audited":
                case "lent":
                case "lending":
                case "pushHold":
                case "lendHold":
                case "lendFailed":
                    lendOrderWrapMapper.updateAuditStatusByOrderNo(lendOrderExt.getOrderNo(), LendAuditStatusEnum.AUDITED.getCode());
                    // 更新 bus_lend_order_ext
                    if (!StringUtils.equals(realLendStatus, "lendFailed") && StringUtils.isNotBlank(lendOrderExt.getProductCode())) {
                        if (StringUtils.isNotBlank(equityOrderNo)) {
                            lendOrderExtWrapMapper.updateEquityOrderNoAndBankAndAssetIdByInnerSerial(lendParams.getInnerSerial(),equityOrderNo);
                        } else {
                            return callbackProcessAndRemoveSource(processContext,"权益订单未生成,稍后重试");
                        }
                    }

                    auditResultNotify(lendOrderExt);
                    return createSuccessProcessResult();
                case "canceled":
                case "rejected":
                    lendOrderWrapMapper.updateAuditStatusByOrderNo(lendOrderExt.getOrderNo(), LendAuditStatusEnum.REJECTED.getCode());
                    auditResultNotify(lendOrderExt);
                    return createSuccessProcessResult();
                default:
                    // 等待最终结果
                    return callbackProcessAndRemoveSource(processContext,"同步借款审核结果,稍后重试");
            }
        } catch (Exception e) {
            log.error(String.format("同步借款审核结果失败,innerSerial: %s", lendParams.getInnerSerial()), e);
            return callbackProcessAndRemoveSource(processContext,"同步借款审核结果失败,稍后重试");
        }
    }

    private void auditResultNotify(LendOrderExt lendOrderExt) {
        ILendResultService iLendResultService = getILendResultService(lendOrderExt.getChannel());
        if (Objects.isNull(iLendResultService)) {
            return;
        }
        iLendResultService.lendAuditResultNotify(lendOrderExt.getSerial(), lendOrderExt.getChannel());
    }

    private ILendResultService getILendResultService(String channel) {
        for (int i = 0; (lendResultServiceList != null
                && i < lendResultServiceList.size()); i++) {
            if (channel.equals(lendResultServiceList.get(i).getCreditChannel())) {
                return lendResultServiceList.get(i);
            }
        }
        return null;
    }

    @Override
    public String getName() {
        return "借款审核结果处理";
    }

}
