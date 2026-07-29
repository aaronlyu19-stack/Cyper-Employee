package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.msg.UserCloseMsg;
import cn.caijiajia.customercenter.base.req.customer.CustomerStatusReq;
import cn.caijiajia.customercenter.base.service.SwitchConfigService;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.card.consumer.DeleteCardConsumer;
import cn.caijiajia.customercenter.card.service.CardService;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customercenter.operation.service.close.*;
import cn.caijiajia.customeroperation.common.enums.CheckTypeEnum;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseCheckResult;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseResp;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * 功能描述：客户注销管理服务
 *
 * @author 刘豪
 * @date 2024/5/24 10:52
 */

@Service
@Slf4j
public class CustomerCloseService {


    @Resource
    private AOTaskCheckService aoTaskCheckService;

    @Resource
    private AuditStatusCheckService auditStatusCheckService;

    @Resource
    private FlashPayRefundCheckService flashPayRefundCheckService;

    @Resource
    private LightLoanCheckService lightLoanCheckService;

    @Resource
    private LoanCheckService loanCheckService;

    @Resource
    private OverPayCheckService overPayCheckService;

    @Resource
    private UnrecordedLendCheckService unrecordedLendCheckService;

    @Resource
    private VipBenefitCheckService vipBenefitCheckService;

    @Resource
    private DeleteCardConsumer deleteCardConsumer;

    @Resource
    private ICustomerService customerService;

    @Resource
    private CustomerCloseService self;

    @Resource(name = "mainThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolExecutor;

    @Resource
    private CustomerCenterOperationConfigs configs;

    @Resource
    private CommonConfigs commonConfigs;

    @Resource
    private SwitchConfigService switchConfigService;

    @Resource
    private CardService cardService;

    //数禾主体
    public static final int SHU_HE = 0;

    // 小贷和中禾信主体
    public static final int XD_OR_ZHX = 1;

    //注销校验服务映射
    private static final LinkedHashMap<InternalCheckSystemEnum, CloseCheckServiceInterface> checkServiceMap = new LinkedHashMap<>();

    //强校验注销类型
    private static final List<InternalCheckSystemEnum> forceCheckSystemTypes = Arrays.asList(
            InternalCheckSystemEnum.LIGHT_LOAN,
            InternalCheckSystemEnum.LOAN,
            InternalCheckSystemEnum.UNRECORDED_LEND,
            InternalCheckSystemEnum.VIP_BENEFIT,
            InternalCheckSystemEnum.AO_TASK,
            InternalCheckSystemEnum.FLASH_PAY_REFUND
    );

    /**
     * 初始化注销服务映射
     */
    @PostConstruct
    public void start() {
        checkServiceMap.put(InternalCheckSystemEnum.LOAN, loanCheckService);
        checkServiceMap.put(InternalCheckSystemEnum.AO_TASK, aoTaskCheckService);
        checkServiceMap.put(InternalCheckSystemEnum.LIGHT_LOAN, lightLoanCheckService);
        checkServiceMap.put(InternalCheckSystemEnum.FLASH_PAY_REFUND, flashPayRefundCheckService);
        checkServiceMap.put(InternalCheckSystemEnum.UNRECORDED_LEND, unrecordedLendCheckService);
        checkServiceMap.put(InternalCheckSystemEnum.OVERPAY, overPayCheckService);
        checkServiceMap.put(InternalCheckSystemEnum.VIP_BENEFIT, vipBenefitCheckService);
        checkServiceMap.put(InternalCheckSystemEnum.AUDIT_STATUS, auditStatusCheckService);
    }


    /**
     * 检查关闭的客户并生成审计报告列表。
     *
     * @param uid 用户标识，用于指定需要检查的客户。
     * @return 返回一个包含所有客户关闭审计报告的列表。
     */
    public CustomerCloseCheckResult checkCloseCustomer(String uid) {
        // 并发执行当前主体系统注销校验
        List<Future<SystemCheckResult>> reportsFuture = executeSystemCloseCheckParallel(uid);
        CustomerCloseCheckResult closeCheckResult = new CustomerCloseCheckResult();
        try {
            //处理并发注销校验结果，生成注销校验报告
            closeCheckResult = handleSystemCheckResult(uid, reportsFuture);
        } catch (Exception e) {
            LogUtil.warn("客户注销异常", "checkCloseCustomer", e, uid);
            //打印注销失败日志
            logCloseFailInfo(uid);
            closeCheckResult.setCloseCheckPassed(false);
        }
        return closeCheckResult;
    }


    /**
     * 并发执行当前主体系统注销校验
     *
     * @param uid 客户uid
     * @return 并发执行列表
     */
    private List<Future<SystemCheckResult>> executeSystemCloseCheckParallel(String uid) {
        List<Future<SystemCheckResult>> reportsFuture = new ArrayList<>();
        List<String> closeCheckSystemList = configs.getCloseCheckSystemList();
        // 遍历当前主体各系统注销校验
        for (Map.Entry<InternalCheckSystemEnum, CloseCheckServiceInterface> entry : checkServiceMap.entrySet()) {
            if (closeCheckSystemList.contains(entry.getKey().name())) {
                reportsFuture.add(threadPoolExecutor.submit(() -> entry.getValue().checkClose(uid)));
            }
        }
        return reportsFuture;
    }

    /**
     * 处理并发注销校验结果，生成注销校验报告
     *
     * @param uid           客户uid
     * @param reportsFuture 并发执行列表
     * @return 并发执行列表
     */
    private CustomerCloseCheckResult handleSystemCheckResult(String uid, List<Future<SystemCheckResult>> reportsFuture) throws InterruptedException, ExecutionException {
        //获取并行注销校验结果
        List<SystemCheckResult> checkResultList = new ArrayList<>();
        for (Future<SystemCheckResult> customerCloseAuditReportFuture : reportsFuture) {
            checkResultList.add(customerCloseAuditReportFuture.get());
        }
        //检查强注销校验执行是否成功
        boolean allCheckSuccess = checkIfAllCheckSuccess(checkResultList);
        if (!allCheckSuccess) {
            // 如果有强校验失败，构造一个表示失败的检查结果
            CustomerCloseCheckResult failResult = new CustomerCloseCheckResult();
            failResult.setCloseCheckPassed(false);
            return failResult;
        }
        //合并校验结果详情
        return mergeSystemCheckResults(uid, checkResultList);
    }

    /**
     * 校验是否注销强校验都执行无异常
     *
     * @param checkResultList 注销校验结果列表
     * @return 是否所有强校验都成功
     */
    private boolean checkIfAllCheckSuccess(List<SystemCheckResult> checkResultList) {
        for (SystemCheckResult checkResult : checkResultList) {
            if (forceCheckSystemTypes.contains(checkResult.getSystemType()) && Objects.nonNull(checkResult.getError())) {
                return false;
            }
        }
        return true;
    }

    /**
     * 汇总各系统注销校验结果
     * 将并发执行的各系统校验结果进行整合，生成最终的客户注销校验报告
     *
     * @param uid             客户uid
     * @param checkResultList 注销校验结果列表
     * @return 返回处理后的综合注销校验结果
     */
    private CustomerCloseCheckResult mergeSystemCheckResults(String uid, List<SystemCheckResult> checkResultList) {
        // 创建最终的校验结果对象
        CustomerCloseCheckResult result = new CustomerCloseCheckResult();

        // 初始化校验项列表，用于存储各系统的校验结果
        List<CustomerCloseCheckResult.CloseCheckItem> closeCheckItems = new ArrayList<>();
        // 构建最终校验详情对象
        CloseCheckDetail closeCheckDetail = CloseCheckDetail.builder().build();
        // 获取当前主体需要进行的注销校验类型列表
        List<CheckTypeEnum> checkTypeList = getCheckTypeList();

        // 按系统类型分组，每个系统类型只保留一个结果，避免重复处理
        Map<InternalCheckSystemEnum, SystemCheckResult> groupedResults = checkResultList.stream()
                .filter(Objects::nonNull) // 过滤掉空结果
                .collect(Collectors.toMap(
                        SystemCheckResult::getSystemType, // 以系统类型作为key
                        systemResult -> systemResult,     // 以结果对象作为value
                        (existing, replacement) -> existing // 如果有重复，保留第一个
                ));

        // 遍历所有需要校验的类型来构造校验项和详情数据
        for (CheckTypeEnum checkType : checkTypeList) {
            // 创建校验项
            CustomerCloseCheckResult.CloseCheckItem closeCheckItem = new CustomerCloseCheckResult.CloseCheckItem();
            closeCheckItem.setCloseCheckType(checkType); // 设置校验类型

            // 根据不同的校验类型，调用对应的处理方法处理校验详情
            switch (checkType) {
                //在贷校验 - 检查客户是否有未结清的贷款
                case LOAN_CHECK:
                    handleLoanOrderDetails(groupedResults, closeCheckItem, closeCheckDetail);
                    break;
                //未入账订单校验 - 检查是否有未入账的订单
                case UNRECORDED_LEND_CHECK:
                    handleUnrecordedOrderDetails(groupedResults, closeCheckItem, closeCheckDetail);
                    break;
                //退货校验 - 检查是否有待处理的退款
                case REFUND_CHECK:
                    handleRefundDetails(groupedResults, closeCheckItem, closeCheckDetail);
                    break;
                //账务工单校验 - 检查是否有未完成的运营工单
                case AO_TASK_CHECK:
                    handleAOTaskDetails(groupedResults, closeCheckItem, closeCheckDetail);
                    break;
                //会员权益校验 - 检查是否有未使用的会员权益
                case VIP_BENEFIT_CHECK:
                    handleVipBenefitDetails(groupedResults, closeCheckItem, closeCheckDetail);
                    break;
                //溢缴款校验 - 检查是否有溢缴款
                case OVERPAY_CHECK:
                    handleOverPayDetails(groupedResults, closeCheckItem, closeCheckDetail);
                    break;
                //风险审核状态校验 - 检查是否有未完成的风险审核
                case AUDIT_STATUS_CHECK:
                    handleAuditDetails(groupedResults, closeCheckItem, closeCheckDetail);
                    break;
            }
            // 将处理后的校验项添加到列表中
            closeCheckItems.add(closeCheckItem);
        }

        // 判断校验是否通过：所有强制校验项都必须通过
        boolean closeCheckPassed = closeCheckItems.stream()
                .filter(CustomerCloseCheckResult.CloseCheckItem::getForceCheck) // 只考虑强制校验项
                .allMatch(CustomerCloseCheckResult.CloseCheckItem::getPassed);   // 所有强制项都必须通过

        // 如果校验未通过，记录失败日志
        if (!closeCheckPassed) {
            logCloseFailInfo(uid);
        }

        // 设置最终结果
        result.setCloseCheckDetail(closeCheckDetail);     // 设置校验详情
        result.setCloseCheckItems(closeCheckItems);       // 设置各校验项
        result.setCloseCheckPassed(closeCheckPassed);     // 设置校验是否通过

        return result;
    }


    /**
     * 获取校验枚举列表
     * 根据当前系统主体类型，返回需要进行的校验类型列表
     *
     * @return 校验枚举列表
     */
    private List<CheckTypeEnum> getCheckTypeList() {
        // 如果是小贷或中禾信主体，只进行在贷校验和退款校验
        if (commonConfigs.getIsCqxdOrZhx() == XD_OR_ZHX) {
            return Arrays.asList(CheckTypeEnum.LOAN_CHECK, CheckTypeEnum.REFUND_CHECK);
        }
        // 如果是数禾主体，进行所有类型的校验
        return Arrays.asList(CheckTypeEnum.values());
    }

    /**
     * 处理风险审核校验信息
     * 处理风险审核状态校验的结果，检查是否有未完成的审核任务
     *
     * @param groupedResults   按系统类型分组的结果
     * @param closeCheckItem   校验项
     * @param closeCheckDetail 校验详情
     */
    private void handleAuditDetails(Map<InternalCheckSystemEnum, SystemCheckResult> groupedResults,
                                    CustomerCloseCheckResult.CloseCheckItem closeCheckItem,
                                    CloseCheckDetail closeCheckDetail) {
        // 初始化未完成审核数量为0
        int unfinishedAuditNum = 0;

        // 获取风险审核系统的校验结果
        SystemCheckResult result = groupedResults.get(InternalCheckSystemEnum.AUDIT_STATUS);
        // 如果结果存在且详情不为空，获取未完成审核数量
        if (result != null && result.getDetail() != null) {
            unfinishedAuditNum = result.getDetail().getUnfinishedAuditNum() != null ?
                    result.getDetail().getUnfinishedAuditNum() : 0;
        }

        // 设置校验项是否通过：没有未完成审核时通过
        closeCheckItem.setPassed(unfinishedAuditNum <= 0);
        // 设置为非强制校验
        closeCheckItem.setForceCheck(false);
        // 设置详情中的未完成审核数量
        closeCheckDetail.setUnfinishedAuditNum(unfinishedAuditNum);
    }

    /**
     * 处理溢缴款校验信息
     * 处理溢缴款校验结果，检查客户是否有溢缴款
     *
     * @param groupedResults   按系统类型分组的结果
     * @param closeCheckItem   校验项
     * @param closeCheckDetail 校验详情
     */
    private void handleOverPayDetails(Map<InternalCheckSystemEnum, SystemCheckResult> groupedResults,
                                      CustomerCloseCheckResult.CloseCheckItem closeCheckItem,
                                      CloseCheckDetail closeCheckDetail) {
        // 初始化溢缴款金额为0
        long overpayAmount = 0L;

        // 获取溢缴款系统的校验结果
        SystemCheckResult result = groupedResults.get(InternalCheckSystemEnum.OVERPAY);
        // 如果结果存在且详情不为空，获取溢缴款金额
        if (result != null && result.getDetail() != null) {
            overpayAmount = result.getDetail().getOverpayAmount() != null ?
                    result.getDetail().getOverpayAmount() : 0L;
        }

        // 设置详情中的溢缴款金额
        closeCheckDetail.setOverpayAmount(overpayAmount);
        // 设置校验项是否通过：没有溢缴款时通过
        closeCheckItem.setPassed(overpayAmount <= 0);
        // 设置为非强制校验
        closeCheckItem.setForceCheck(false);
    }

    /**
     * 处理会员权益校验信息
     * 处理会员权益校验结果，检查客户是否有未使用的会员账户或权益订单
     *
     * @param groupedResults   按系统类型分组的结果
     * @param closeCheckItem   校验项
     * @param closeCheckDetail 校验详情
     */
    private void handleVipBenefitDetails(Map<InternalCheckSystemEnum, SystemCheckResult> groupedResults,
                                         CustomerCloseCheckResult.CloseCheckItem closeCheckItem,
                                         CloseCheckDetail closeCheckDetail) {
        // 初始化会员订单列表
        List<CloseCheckDetail.VipOrder> vipOrders = new ArrayList<>();

        // 获取会员权益系统的校验结果
        SystemCheckResult result = groupedResults.get(InternalCheckSystemEnum.VIP_BENEFIT);
        // 如果结果存在且详情不为空，获取会员账户和权益订单信息
        if (result != null && result.getDetail() != null && result.getDetail().getVipOrders() != null) {
            vipOrders.addAll(result.getDetail().getVipOrders());
        }

        // 设置详情中的会员账户号和权益订单号
        closeCheckDetail.setVipOrders(vipOrders);
        // 设置校验项是否通过：没有非终态会员订单时通过
        closeCheckItem.setPassed(CollectionUtils.isEmpty(vipOrders));
        // 设置为强制校验
        closeCheckItem.setForceCheck(true);
    }

    /**
     * 处理运营工单校验信息
     * 处理运营工单校验结果，检查客户是否有未完成的运营工单
     *
     * @param groupedResults   按系统类型分组的结果
     * @param closeCheckItem   校验项
     * @param closeCheckDetail 校验详情
     */
    private void handleAOTaskDetails(Map<InternalCheckSystemEnum, SystemCheckResult> groupedResults,
                                     CustomerCloseCheckResult.CloseCheckItem closeCheckItem,
                                     CloseCheckDetail closeCheckDetail) {
        // 初始化工单ID列表
        List<CloseCheckDetail.WorkOrder> workOrders = new ArrayList<>();

        // 获取运营工单系统的校验结果
        SystemCheckResult result = groupedResults.get(InternalCheckSystemEnum.AO_TASK);
        // 如果结果存在且详情不为空，获取工单ID列表
        if (result != null && result.getDetail() != null && result.getDetail().getWorkerOrders() != null) {
            workOrders.addAll(result.getDetail().getWorkerOrders());
        }

        // 设置详情中的工单ID列表
        closeCheckDetail.setWorkerOrders(workOrders);
        // 设置校验项是否通过：没有未完成工单时通过
        closeCheckItem.setPassed(CollectionUtils.isEmpty(workOrders));
        // 设置为强制校验
        closeCheckItem.setForceCheck(true);
    }

    /**
     * 处理退款校验信息
     * 处理退款校验结果，检查客户是否有待处理的退款
     *
     * @param groupedResults   按系统类型分组的结果
     * @param closeCheckItem   校验项
     * @param closeCheckDetail 校验详情
     */
    private void handleRefundDetails(Map<InternalCheckSystemEnum, SystemCheckResult> groupedResults,
                                     CustomerCloseCheckResult.CloseCheckItem closeCheckItem,
                                     CloseCheckDetail closeCheckDetail) {
        // 初始化退款信息列表
        List<CloseCheckDetail.ReFundInfo> refundInfos = new ArrayList<>();

        // 处理账务系统返现数据
        SystemCheckResult loanResult = groupedResults.get(InternalCheckSystemEnum.LOAN);
        if (loanResult != null && loanResult.getDetail() != null && loanResult.getDetail().getRefundInfo() != null) {
            refundInfos.add(loanResult.getDetail().getRefundInfo());
        }

        // 处理还享花退款系统数据
        SystemCheckResult flashPayResult = groupedResults.get(InternalCheckSystemEnum.FLASH_PAY_REFUND);
        if (flashPayResult != null && flashPayResult.getDetail() != null && flashPayResult.getDetail().getRefundInfo() != null) {
            refundInfos.add(flashPayResult.getDetail().getRefundInfo());
        }

        // 合并所有退款订单号
        List<String> refundOrderNos = refundInfos.stream()
                .map(CloseCheckDetail.ReFundInfo::getOrderNos)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .collect(Collectors.toList());

        // 计算总退款金额
        long totalRefundAmount = refundInfos.stream()
                .map(CloseCheckDetail.ReFundInfo::getTotalRefundAmount)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .sum();

        // 构建退款信息对象
        CloseCheckDetail.ReFundInfo refundInfo = CloseCheckDetail.ReFundInfo.builder()
                .totalRefundAmount(totalRefundAmount)
                .orderNos(refundOrderNos)
                .build();

        // 设置详情中的退款信息
        closeCheckDetail.setRefundInfo(refundInfo);
        // 设置校验项是否通过：没有退款时通过
        closeCheckItem.setPassed(totalRefundAmount <= 0);
        // 设置为强制校验
        closeCheckItem.setForceCheck(true);
    }

    /**
     * 处理未入账校验信息
     * 处理未入账订单校验结果，检查客户是否有未入账的订单
     *
     * @param groupedResults   按系统类型分组的结果
     * @param closeCheckItem   校验项
     * @param closeCheckDetail 校验详情
     */
    private void handleUnrecordedOrderDetails(Map<InternalCheckSystemEnum, SystemCheckResult> groupedResults,
                                              CustomerCloseCheckResult.CloseCheckItem closeCheckItem,
                                              CloseCheckDetail closeCheckDetail) {
        // 初始化未入账订单详情列表
        List<CloseCheckDetail.UnrecordedOrderDetail> unrecordedOrders = new ArrayList<>();

        // 获取未入账订单系统的校验结果
        SystemCheckResult result = groupedResults.get(InternalCheckSystemEnum.UNRECORDED_LEND);
        // 如果结果存在且详情不为空，获取未入账订单列表
        if (result != null && result.getDetail() != null && result.getDetail().getUnrecordedOrders() != null) {
            unrecordedOrders.addAll(result.getDetail().getUnrecordedOrders());
        }

        // 设置详情中的未入账订单列表
        closeCheckDetail.setUnrecordedOrders(unrecordedOrders);
        // 设置校验项是否通过：没有未入账订单时通过
        closeCheckItem.setPassed(CollectionUtils.isEmpty(unrecordedOrders));
        // 设置为强制校验
        closeCheckItem.setForceCheck(true);
    }

    /**
     * 处理在贷校验信息
     * 处理在贷订单校验结果，检查客户是否有未结清的贷款
     *
     * @param groupedResults   按系统类型分组的结果
     * @param closeCheckItem   校验项
     * @param closeCheckDetail 校验详情
     */
    private void handleLoanOrderDetails(Map<InternalCheckSystemEnum, SystemCheckResult> groupedResults,
                                        CustomerCloseCheckResult.CloseCheckItem closeCheckItem,
                                        CloseCheckDetail closeCheckDetail) {
        // 初始化在贷订单详情列表
        List<CloseCheckDetail.LoanOrderDetail> loanOrders = new ArrayList<>();

        // 处理核心账务数据
        SystemCheckResult loanResult = groupedResults.get(InternalCheckSystemEnum.LOAN);
        if (loanResult != null && loanResult.getDetail() != null && loanResult.getDetail().getLoanOrders() != null) {
            loanOrders.addAll(loanResult.getDetail().getLoanOrders());
        }

        // 处理轻资产数据
        SystemCheckResult lightLoanResult = groupedResults.get(InternalCheckSystemEnum.LIGHT_LOAN);
        if (lightLoanResult != null && lightLoanResult.getDetail() != null && lightLoanResult.getDetail().getLoanOrders() != null) {
            loanOrders.addAll(lightLoanResult.getDetail().getLoanOrders());
        }

        // 设置详情中的在贷订单列表
        closeCheckDetail.setLoanOrders(loanOrders);
        // 设置校验项是否通过：没有在贷订单时通过
        closeCheckItem.setPassed(CollectionUtils.isEmpty(loanOrders));
        // 设置为强制校验
        closeCheckItem.setForceCheck(true);
    }


    /**
     * 注销执行，再校验后执行注销
     * 客户注销的主入口方法，先进行校验，校验通过后再执行实际的注销操作
     *
     * @param uid 客户的唯一标识符
     * @return CustomerCloseResp 对象，包含关闭操作的结果信息。
     */
    public CustomerCloseResp closeCustomer(String uid) {
        // 检查客户是否在灰度用户范围内，不在范围内直接返回
        if (!switchConfigService.customerCloseSwitch(uid)) {
            return CustomerCloseResp.fail(CodeEnum.CUSTOMER_CLOSE_NOT_IN_GRAY);
        }

        // 校验是否可以注销
        CustomerCloseCheckResult closeCheckResult = checkCloseCustomer(uid);
        // 如果校验结果为空或校验未通过，记录日志并返回失败信息
        if (Objects.isNull(closeCheckResult) || !closeCheckResult.getCloseCheckPassed()) {
            LogUtil.warn("客户注销校验未通过", "closeCustomer", closeCheckResult);
            return CustomerCloseResp.fail(CodeEnum.CUSTOMER_CLOSE_CHECK_NOT_PASSED);
        }

        try {
            // 执行注销操作
            return self.closeCustomerAction(uid);
        } catch (Exception e) {
            // 如果注销过程中出现异常,记录日志并返回失败信息
            LogUtil.warn("客户注销异常", "closeCustomer", e, uid);
            logCloseFailInfo(uid);
            return CustomerCloseResp.fail(e.getMessage(), CodeEnum.CUSTOMER_CLOSE_ERROR.getCode());
        }
    }


    /**
     * 关闭客户操作。
     * 执行注销客户操作和注销卡操作的实际逻辑
     *
     * @param uid 用户唯一标识符。
     * @return 客户关闭响应
     */
    @Transactional(transactionManager = "transactionManager0")
    public CustomerCloseResp closeCustomerAction(String uid) {

        // 构造客户状态请求对象，设置用户ID和业务场景
        CustomerStatusReq customerStatusReq = new CustomerStatusReq();
        customerStatusReq.setUid(uid);
        customerStatusReq.setScene(SceneEnum.CUSTOMER_OPERATE);
        // 调用客户服务接口，执行客户关闭操作
        customerService.close(customerStatusReq);

        // 执行注销卡操作
        UserCloseMsg userCloseMsg = UserCloseMsg.builder()
                .uid(uid)
                .scene(SceneEnum.CUSTOMER_OPERATE.name())
                .closedTime(new Date()).build();
        // 通知卡服务进行卡注销
        cardService.dealUserCloseCardDelete(userCloseMsg);

        // 返回成功结果
        return CustomerCloseResp.success();
    }

    /**
     * 打印多主体注销失败日志
     * 当客户注销失败时，记录日志到监控系统
     *
     * @param uid 客户uid
     */
    public void logCloseFailInfo(String uid) {
        // 获取当前系统主体类型
        Integer systemType = commonConfigs.getIsCqxdOrZhx();
        // 如果是数禾主体，不记录日志
        if (systemType == SHU_HE) {
            return;
        }

        // 构造日志信息
        Map<String, Object> jsonMap = Maps.newHashMap();
        jsonMap.put("uid", uid);
        jsonMap.put("closeTime", new Date());
        jsonMap.put("times", 1);
        // 打印到logmonitor监控系统
        MetricsLogger.logJson("customercenter_close_fail", jsonMap);
    }
}
