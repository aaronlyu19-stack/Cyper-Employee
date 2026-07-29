package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.ClosedAccountInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmAvailableQuotaChangeNotify;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRequest;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.credit.ICloseAccountNotifyService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 用户注销让通知
 */
@Service
public class DxmCloseAccountNotifyServiceImpl implements ICloseAccountNotifyService {


    @Resource
    private DxmCallBackService dxmCallBackService;

    @Resource
    private ConfigsUtil configsUtil;

    @Resource
    private ICreditQueryService creditQueryService;

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    /**
     * 重写通知方法，用于处理账户关闭相关的通知流程
     *
     * @param closedAccountInfo       关闭账户的请求对象，包含关闭账户所需的信息
     * @param userApply     用户申请对象，包含用户的申请信息
     *
     * 该方法的主要目的是根据用户申请和配置信息，构建并发送一个通知消息
     * 这个通知消息是关于可用额度变更的，通常在关闭账户时触发
     */
    @Override
    public void notify(ClosedAccountInfo closedAccountInfo, UserApply userApply) {

        // 根据用户申请的渠道，获取相应的通道配置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(userApply.getChannel());
        // 从通道配置中获取可用额度变更通知的配置信息
        String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        // 获取通道的基础配置中的退出别名
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 查询用户的授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userApply.getUid(), userApply.getChannel());

        // 构建可用额度变更通知对象
        DxmAvailableQuotaChangeNotify dxmAvailableQuotaChangeNotify = DxmAvailableQuotaChangeNotify.builder()
                .prcid(queryCreditResponse.getIdentificationNo())
                .customerId(Long.valueOf(queryCreditResponse.getUserId()))
                .transactionId(queryCreditResponse.getApplyNo())
                .scenarioTypeOrg("2")
                .occurTimeOrg(DateUtil.convert2Str(new Date(), DateUtil.STANDARD_DATE_TIME_FORMAT))
                .build();

        // 构建并发送通知消息
        dxmCallBackService.notifyNoConvert(DxmRequest.builder()
                .data(DxmRequest.RequestData.builder()
                        .reqSn(UuidUtil.uuid())
                        .timestamp(String.valueOf(new Date().getTime()))
                        .bizMsg(dxmAvailableQuotaChangeNotify)
                        .build())
                .bizType("institutionReoffer")
                .build(), "availableQuotaChangeNotify", availableQuotaChangeNotify, egressAlias);
    }
}
