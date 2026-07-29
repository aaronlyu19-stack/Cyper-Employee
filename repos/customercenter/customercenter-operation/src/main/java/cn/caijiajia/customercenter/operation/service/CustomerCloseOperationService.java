package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.customercenter.base.enums.CustomerInfoType;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.msg.UserCloseMsg;
import cn.caijiajia.customercenter.base.req.customer.CustomerQueryReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerStatusReq;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.util.ObjectCheckUtils;
import cn.caijiajia.customercenter.card.consumer.DeleteCardConsumer;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import cn.caijiajia.customercenter.operation.service.closecheck.*;
import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.req.CustomerCloseReq;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableSet;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 功能描述：客户注销管理服务
 *
 * @author 刘豪
 * @date 2024/5/24 10:52
 */

@Service
@Slf4j
public class CustomerCloseOperationService {

    @Resource
    private VipCheckService vipCheckService;
    @Resource
    private PreLoanCheckService preLoanCheckService;
    @Resource
    private CollectionLawSuitCheckService collectionLawSuitCheckService;
    @Resource
    private RefundCheckService refundCheckService;
    @Resource
    private CollectionSoldCheckService collectionSoldCheckService;
    @Resource
    private OrderCheckService orderCheckService;
    @Resource
    private AssetLatteCheckService assetLatteCheckService;
    @Resource
    private OverPaymentCheckService overPaymentCheckService;
    @Resource
    private DeleteCardConsumer deleteCardConsumer;

    @Resource
    private ICustomerService customerService;

    @Resource
    private CustomerCloseOperationService self;

    @Resource(name = "mainThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolExecutor;


    private static final LinkedHashMap<CloseCheckTypeEnum, CheckServiceInterface> checkServiceMap =
            new LinkedHashMap<>();

    @PostConstruct
    public void start() {
        checkServiceMap.put(CloseCheckTypeEnum.VIP, vipCheckService);
        checkServiceMap.put(CloseCheckTypeEnum.PRE_LOAN, preLoanCheckService);
        checkServiceMap.put(CloseCheckTypeEnum.COLLECTION, collectionLawSuitCheckService);
        checkServiceMap.put(CloseCheckTypeEnum.REFUND, refundCheckService);
        checkServiceMap.put(CloseCheckTypeEnum.SOLD, collectionSoldCheckService);
        checkServiceMap.put(CloseCheckTypeEnum.LOAN, orderCheckService);
        checkServiceMap.put(CloseCheckTypeEnum.LATTE, assetLatteCheckService);
        checkServiceMap.put(CloseCheckTypeEnum.OVER_PAYMENT, overPaymentCheckService);

    }


    /**
     * 检查关闭的客户并生成审计报告列表。
     *
     * @param uid 用户标识，用于指定需要检查的客户。
     * @return 返回一个包含所有客户关闭审计报告的列表。
     */
    public List<CustomerCloseAuditReport> checkCloseCustomer(String uid) {
        // check customer exist
        CustomerInfoDto customer = customerService.findCustomer(CustomerQueryReq.builder()
                .customerInfoTypeSet(ImmutableSet.of(CustomerInfoType.MAIN_INFO))
                .uid(uid).build());
        if (customer == null || customer.getCustomerNo() == null) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_NOT_EXIST);
        }

        List<Future<CustomerCloseAuditReport>> reportsFuture = new ArrayList<>(); // 初始化审计报告列表
        List<CustomerCloseAuditReport> reports = new ArrayList<>(); // 初始化审计报告列表
        // 遍历检查服务映射，为每个检查类型执行检查任务，并将结果添加到报告列表中
        for (Map.Entry<CloseCheckTypeEnum, CheckServiceInterface> entry : checkServiceMap.entrySet()) {
            reportsFuture.add(threadPoolExecutor.submit(() -> entry.getValue().checkClose(uid)));
        }
        try {
            for (Future<CustomerCloseAuditReport> customerCloseAuditReportFuture : reportsFuture) {
                reports.add(customerCloseAuditReportFuture.get(10, TimeUnit.SECONDS));
            }
        } catch (Exception e) {
            log.error("check close customer have error", e);
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_CHECK_ERROR);
        }
        return reports;
    }


}
