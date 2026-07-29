package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendQueryHandlerService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2022/11/2 15:05
 */
@Slf4j
@Service
public class DxmdLendResultServiceImpl implements ILendResultService {

    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private LendFeignClient lendFeignClient;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private DxmCallBackService dxmCallBackService;
    @Autowired
    private LendQueryHandlerService lendQueryHandlerService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    @Override
    public void dealLendResult(LendResultRabbitMqRequest request) {
        String logJsonStr = JSON.toJSONString(request);
        log.info("接收借款结果消息 : {}", logJsonStr);

        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            log.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return;
        }

        Map<String, String> req = new HashMap<>();
        //此处用le的bizSerial获取状态
        req.put("bizSerial", request.getBizSerial());
        req.put("submitBizSerial", request.getBizSerial());
        GetLendResultV2Resp getLendResultResp = lendFeignClient.getLendResultV2(req);
        if (null == getLendResultResp) {
            log.warn("没有借款提交记录,innerSerial: {}", request.getInnerSerial());
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
        }

        notify(lendOrder);

    }

    /**
     * 放款成功回调
     *
     * @param lendOrder
     */
    public void notify(LendOrder lendOrder) {
        if (!LendOrderStatusEnum.CREATED.name().equals(lendOrder.getLoanStatus()) &&
                !LendOrderStatusEnum.PROCESSING.name().equals(lendOrder.getLoanStatus())) {
            HttpReqContextLocal.creation();
            HttpReqContextLocal.get().refreshArgument("serviceDataOrder", lendOrder);
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendOrder.getChannel());
            LendQueryResponse lendQueryResponse = lendQueryHandlerService.handle(LendQueryRequest.builder()
                    .thirdOrderNo(lendOrder.getSerial())
                    .userId(lendOrder.getCuid()).build());
            dxmCallBackService.notify(lendQueryResponse, "lendResultNotify",
                    channelConfig.getLendConfig().getLendResultNotify(), channelConfig.getChannelBaseConfig().getEgressAlias());
        }
    }

    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {
        if (CollectionUtils.isNotEmpty(params.getOrderNos())) {
            List<LendOrderExt> lendOrderExtList = lendBasicService.queryLendOrderExtsByOrderNos(params.getOrderNos());
            if (CollectionUtils.isNotEmpty(lendOrderExtList)) {
                for (LendOrderExt lendOrderExt : lendOrderExtList) {
                    dealResult(lendOrderExt);
                }
            }
        } else {
            queryAndDeal(params, 0L, params.getStartTime(), params.getEndTime());
        }
    }

    private void dealResult(LendOrderExt lendOrderExt) {
        bizFlowExeService.dealLendByBizFlow(lendOrderExt);
    }

    private void queryAndDeal(ResultHandleJobParams params, Long startId, Date startTime, Date endTime) {
        List<LendOrderExt> lendOrderExtList = lendBasicService.queryLendOrderExts(params.getChannel(),
                LendOrderExtStatusEnum.valueOf(params.getStatus()).name(), startTime, endTime, startId, params.getLimits());
        if (CollectionUtils.isNotEmpty(lendOrderExtList)) {
            for (LendOrderExt lendOrderExt : lendOrderExtList) {
                dealResult(lendOrderExt);
            }
            queryAndDeal(params, lendOrderExtList.get(lendOrderExtList.size() - 1).getId(), startTime, endTime);
        }
    }

    @Override
    public void lendAuditResultNotify(String serial, String channel) {
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(serial, channel);
        if (!LendOrderStatusEnum.CREATED.name().equals(lendOrder.getLoanStatus()) &&
                !LendOrderStatusEnum.PROCESSING.name().equals(lendOrder.getLoanStatus())) {
            notify(lendOrder);
        }
    }

}
