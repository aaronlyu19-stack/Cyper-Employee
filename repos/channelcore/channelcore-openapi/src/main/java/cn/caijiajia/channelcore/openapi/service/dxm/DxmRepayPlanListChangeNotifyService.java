package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmChangeType;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRepayPlanNotify;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRequest;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.repayengine.common.req.QueryRepayApplyReq;
import cn.caijiajia.repayengine.common.resp.QueryRepayApplyResp;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/8/25 17:58
 */
@Service
public class DxmRepayPlanListChangeNotifyService {
    @Autowired
    private DxmCallBackService dxmCallBackService;

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private RepayFeignClient repayFeignClient;

    //页码
    private static final Integer PAGE_NUM = 1;
    //每页的记录数
    private static final Integer PAGE_SIZE = 1000;

    public void repayPlanListChangeNotify(LendOrder lendOrder, DxmChangeType changeType) {
        if (Objects.isNull(lendOrder)) {
            return;
        }

        //判断是否无资金流通知
        if (BooleanUtils.isTrue(judgeNotNotify(lendOrder))) {
            return;
        }

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendOrder.getChannel());
        String repayPlanNotify = channelConfig.getRepayConfig().getRepayPlanNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        dxmCallBackService.notifyNoConvert(DxmRequest.builder()
                .data(DxmRequest.RequestData.builder()
                        .reqSn(UuidUtil.uuid())
                        .timestamp(String.valueOf(new Date().getTime()))
                        .bizMsg(buildDxmRepayPlanNotify(lendOrder, changeType))
                        .build())
                .bizType("repaymentPlanListChangeNotify")
                .build(), "repayPlanNotify", repayPlanNotify, egressAlias);

    }

    private DxmRepayPlanNotify buildDxmRepayPlanNotify(LendOrder lendOrder, DxmChangeType changeType) {
        return DxmRepayPlanNotify.builder()
                .instLoanId(lendOrder.getSerial())
                .customerId(Long.valueOf(lendOrder.getCuid()))
                .changeSerialNo(UuidUtil.randomUUID())
                .changeType(changeType.getCode())
                .build();
    }

    /**
     * 判断是否无资金流通知
     * 当天有还款记录则不通知
     *
     * @param lendOrder
     * @return
     */
    private Boolean judgeNotNotify(LendOrder lendOrder) {
        //查询当天是否有还款，有还款则不通知
        QueryRepayApplyReq queryRepayApplyReq = new QueryRepayApplyReq();
        queryRepayApplyReq.setUid(lendOrder.getUid());
        queryRepayApplyReq.setTimeStart(new DateTime(new Date()).withTimeAtStartOfDay().toDate());
        queryRepayApplyReq.setTimeEnd(new DateTime(new Date()).withTimeAtStartOfDay().plusDays(1).toDate());
        queryRepayApplyReq.setPageNum(PAGE_NUM);
        queryRepayApplyReq.setPageSize(PAGE_SIZE);
        QueryRepayApplyResp queryRepayApplyResp = repayFeignClient.queryRepayApplyForDataManage(queryRepayApplyReq);
        return Objects.nonNull(queryRepayApplyResp) && CollectionUtils.isNotEmpty(queryRepayApplyResp.getRepayApplyVoList());
    }

}
