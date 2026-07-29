package cn.caijiajia.fundcore.service.customerinfo.impl;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.common.CustomerInfoUpdateBo;
import cn.caijiajia.fundcore.bo.config.CustomerInfoConfig;
import cn.caijiajia.fundcore.configuration.CustomerInfoConfigs;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.customerinfo.CustomerInfoAssembleService;
import cn.caijiajia.fundcore.service.customerinfo.CustomerInfoHandleService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.fundcore.enums.TransCodeEnum.CUSTOMER_INFO_UPDATE_NOTIFY;

/**
 * 客户信息处理实现类
 *
 * @author liuchenglong
 * @date 2021/08/02/10:17 上午
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerInfoHandleServiceImpl implements CustomerInfoHandleService {

    private final Map<String, CustomerInfoAssembleService> customerInfoAssembleServiceMap;
    private final ObtainUserInfoService obtainUserInfoService;
    private final CustomerInfoConfigs customerInfoConfigs;
    private final FundGatewayAdaptor fundGatewayAdaptor;


    @Override
    public void customerInfoUpdateNotify(CustomerInfoUpdateBo customerInfo) {
        // 所有客户信息更新所要通知的资方
        List<String> needNotifyBanks = customerInfoConfigs.getCustomerInfoUpdateSupportBanks();
        if (CollectionUtils.isEmpty(needNotifyBanks)) {
            return;
        }
        String uid = customerInfo.getUid();
        // 用户取数信息获取
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(uid);
        customerInfo.setUserObtainInfo(userApplyInfoResp);
        // 客户信息变对应资方组装 service 映射
        Map<String, CustomerInfoConfig> serviceMapping = customerInfoConfigs.getCustomerInfoAssembleServiceMapping();
        if (MapUtils.isEmpty(serviceMapping)) {
            log.info("CustomerInfoHandleServiceImpl customerInfoUpdateNotify customerInfoAssembleServiceMapping missing");
            return;
        }
        // 遍历资方，调用对应的组装,及网关调用逻辑
        needNotifyBanks.forEach(bank -> {
            String serviceName = serviceMapping.get(bank).getAssembleServiceName();
            if (StringUtils.isBlank(serviceName)) {
                log.info("CustomerInfoHandleServiceImpl customerInfoUpdateNotify serviceName is empty, " +
                        "bank:{}, serviceMapping:{}", bank, serviceMapping);
                return;
            }
            // 设置当前资方缓存
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            try {
                CustomerInfoAssembleService service = customerInfoAssembleServiceMap.get(serviceName);
                if (Objects.isNull(service)) {
                    log.info("CustomerInfoHandleServiceImpl customerInfoUpdateNotify service is null, " +
                            "bank:{}, serviceName:{}", bank, serviceName);
                    return;
                }
                // 校验不需要通知时，不通知资方
                if (!service.needNotify(customerInfo)) {
                    return;
                }
                String reqString = service.assembleParam(customerInfo);
                CommonResult result = fundGatewayAdaptor.sendMsg(bank, CUSTOMER_INFO_UPDATE_NOTIFY, reqString, CommonResult.class);
            } catch (CjjClientException e) {
                log.warn("CustomerInfoHandleServiceImpl 资方客户信息更新处理异常", e);
            } finally {
                // 清除当前资方缓存
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }
        });
    }

}
