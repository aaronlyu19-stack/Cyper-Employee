package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LendExtendInfo;
import cn.caijiajia.channelcoreapi.domain.lend.LendRouteBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendRouteInfoBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.service.lend.LendRouteService;
import cn.caijiajia.channelcoreapi.service.user.UserLabelService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 借款路由
 *
 * @author liuchenglong
 * @date 2025-02-20 10:48
 */
@Service
public class LendRouteProcess extends BaseLendSubmitProcess {

    @Autowired
    private LendRouteService lendRouteService;
    @Autowired
    private UserLabelService userLabelService;

    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        LendConfig lendConfig = lendSubmitContext.getLendConfig();
        // 获取缓存的借款路由信息，如果存在则直接返回
        LendRouteProcess proxy = (LendRouteProcess) AopContext.currentProxy();
        LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        LendRouteInfoBO lendRouteInfo = proxy.lendSubmitRoute(lendSubmitBO, lendConfig);
        // 更新借款记录-借款路由
        lendSubmitBO.setBank(lendRouteInfo.getAssetBank())
                .setAssetId(lendRouteInfo.getAssetProductId())
                .setBusinessType(lendRouteInfo.getLendAccountType());
        // 将路由流水号添到借款提交对象中
        putRouteBizSerialToLendSubmitBO(lendRouteInfo.getRouteBizSerial(), lendSubmitBO);
        super.updateLendRecord(lendSubmitContext.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
        return createSuccessProcessResult();
    }

    private void putRouteBizSerialToLendSubmitBO(String routeBizSerial, LendSubmitBO lendSubmitBO) {
        if (StringUtils.isBlank(routeBizSerial)) {
            return;
        }
        lendSubmitBO.setRouteBizSerial(routeBizSerial);
        LendExtendInfo lendExtendInfo = Optional.ofNullable(lendSubmitBO.getExtendInfo()).orElse(new LendExtendInfo());
        lendExtendInfo.setRouteBizSerial(routeBizSerial);
        lendSubmitBO.setExtendInfo(lendExtendInfo);
    }

    /**
     * 借款路由-借款场景
     *
     * @param lendSubmitBO 提款提交请求
     * @param lendConfig   借款配置
     * @return 借款路由结果
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_ROUTE)
    public LendRouteInfoBO lendSubmitRoute(@TrackingParam(method = "fillTrackingByLendSubmitBO") LendSubmitBO lendSubmitBO, LendConfig lendConfig) {
        final String channel = lendSubmitBO.getChannel();
        final String uid = lendSubmitBO.getUid();
        // 获取缓存的借款路由信息(新增缓存参数)
        LendRouteInfoBO lendRouteInfo = lendRouteService.getCachedLendRouteInfo(channel, uid, lendConfig, lendSubmitBO.getChooseEquity());
        if (lendRouteInfo != null) {
            return lendRouteInfo;
        }
        // 获取借款路由信息
        LendRouteBO lendRouteBO = LendMapping.INSTANCE.convertToLendRouteBO(lendSubmitBO);
        ApiBusinessTypeEnum businessType = userLabelService.getUserLabel(uid, channel);
        lendRouteBO.setBusinessType(businessType).setProductCode(lendSubmitBO.getProductCode());
        // 调用 LE 借款路由
        return lendRouteService.lendRoute(lendRouteBO);
    }


    @Override
    public String getName() {
        return "借款路由";
    }
}
