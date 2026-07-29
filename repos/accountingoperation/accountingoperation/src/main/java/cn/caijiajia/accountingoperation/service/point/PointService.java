package cn.caijiajia.accountingoperation.service.point;

import cn.caijiajia.accountingoperation.bo.point.*;
import cn.caijiajia.accountingoperation.common.bo.DynamicColumnConfig;
import cn.caijiajia.accountingoperation.common.constants.AccountAdjustTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.common.resp.point.AccountQueryDetailResp;
import cn.caijiajia.accountingoperation.common.resp.point.AccountQueryResp;
import cn.caijiajia.accountingoperation.common.resp.point.AdjustQueryResultBo;
import cn.caijiajia.accountingoperation.common.resp.point.TradeQueryResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.point.PointAdjustDetailStatus;
import cn.caijiajia.accountingoperation.domain.PointAdjustWork;
import cn.caijiajia.accountingoperation.domain.PointAdjustWorkDetail;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.proxy.PointCoreProxy;
import cn.caijiajia.accountingoperation.proxy.UserProxy;
import cn.caijiajia.accountingoperation.repository.point.PointAdjustWorkDetailRepository;
import cn.caijiajia.accountingoperation.repository.point.PointAdjustWorkRepository;
import cn.caijiajia.accountingoperation.service.FlowplusRpcService;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.pointcore.constans.BusinessType;
import cn.caijiajia.pointcore.constans.PointType;
import cn.caijiajia.pointcore.constans.TradeStatusEnum;
import cn.caijiajia.pointcore.resp.PageInfoResp;
import cn.caijiajia.pointcore.resp.PointAccountResp;
import cn.caijiajia.pointcore.resp.PointExpiredResp;
import cn.caijiajia.pointcore.resp.PointTradeResp;
import cn.caijiajia.reconciliation.common.resp.JSONResponse;
import cn.caijiajia.reconciliation.common.util.ExcelUtils;
import cn.caijiajia.reconciliation.common.util.FileUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.resp.UserVo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 积分工单相关
 * @author: xiajiyun
 * @createDate: 2022-10-09 6:01 下午
 */
@Service
@Slf4j
public class PointService {

    @Autowired
    private PointAdjustWorkRepository pointAdjustWorkRepository;
    @Autowired
    private PointAdjustWorkDetailRepository pointAdjustWorkDetailRepository;
    @Autowired
    private PointCoreProxy pointCoreProxy;
    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;
    @Autowired
    private UserProxy userProxy;
    @Autowired
    private PointExcelUtil pointExcelUtil;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private FlowplusRpcService flowplusRpcService;
    @Autowired
    private WorkOrderCommonService workOrderCommonService;
    @Autowired
    private AsyncUpdateNameService asyncUpdateNameService;
    @Autowired
    private Configs configs;

    /**
     * 积分账户查询
     *
     * @param accountQueryBo
     */
    public AccountQueryResp accountQuery(AccountQueryBo accountQueryBo) {
        String uid = accountQueryBo.getUid();
        String customerNo = accountQueryBo.getCustomerNo();
        Checker.checkAndThrowException(StringUtils.isAllBlank(uid, customerNo), "uid和客户号必填一项");

        // 获取客户信息
        UserVo userInfo = null;
        CustomerInfoRes customerInfoRes = personasFeignClientProxy.getCustomerInfoRes(uid, customerNo);
        if (Objects.isNull(customerInfoRes)) {
            Checker.checkAndThrowException(StringUtils.isBlank(uid), "未查询到客户信息，请输入uid");
            userInfo = userProxy.getUserInfo(uid);
            Checker.checkAndThrowException(Objects.isNull(userInfo), "未找到客户信息");
        }else {
            uid = customerInfoRes.getUid();
        }

        // 查询积分账户信息
        PointAccountResp pointAccount = pointCoreProxy.getPointAccount(uid, BusinessType.CAMPAIGN);
        return buildAccountQueryResp(customerInfoRes, userInfo, pointAccount);
    }


    /**
     * 积分明细查询
     *
     * @param tradeQueryBo
     * @return
     */
    public TradeQueryResp tradeQuery(TradeQueryBo tradeQueryBo) {
        String uid = tradeQueryBo.getUid();
        String customerNo = tradeQueryBo.getCustomerNo();

        // 参数校验
        tradeQueryChecker(tradeQueryBo);

        // 获取客户信息
        if (StringUtils.isBlank(uid)) {
            CustomerInfoRes customerInfoRes = personasFeignClientProxy.getCustomerInfoRes(uid, customerNo);
            Checker.checkAndThrowException(Objects.isNull(customerInfoRes) && StringUtils.isBlank(uid),
                    "未查到客户信息，请输入正确的客户号或uid");
            uid = customerInfoRes.getUid();
        }
        // 处理日期
        tradeQueryBo.setTradeDateStart(DateUtil.getStartTimeOfDay(tradeQueryBo.getTradeDateStart()).toDate());
        tradeQueryBo.setTradeDateEnd(DateUtil.getEndTimeOfDay(tradeQueryBo.getTradeDateEnd()).toDate());

        PageInfoResp<PointTradeResp> pointTrades = pointCoreProxy.getPointTrades(tradeQueryBo, uid);
        List<PointTradeResp> tradeList = pointTrades.getList();
        TradeQueryResp tradeQueryResp = new TradeQueryResp();
        tradeQueryResp.setTotal(pointTrades.getTotal());
        if (CollectionUtils.isNotEmpty(tradeList)) {
            List<TradeQueryResp.TradeQueryDetail> list = Lists.newArrayList();
            for (PointTradeResp pointTradeResp : tradeList) {
                TradeQueryResp.TradeQueryDetail tradeQueryDetail = new TradeQueryResp.TradeQueryDetail();
                BeanUtils.copyProperties(pointTradeResp, tradeQueryDetail);
                // 状态转换
                if (StringUtils.isNotBlank(tradeQueryDetail.getType())) {
                    tradeQueryDetail.setTypeName(PointType.valueOf(tradeQueryDetail.getType()).getName());
                }
                // 兼容老数据
                if(Objects.isNull(tradeQueryDetail.getPointTradeTime())){
                    tradeQueryDetail.setPointTradeTime(tradeQueryDetail.getEventTime());
                }
                // 交易状态-兼容老数据，状态转换
                if(StringUtils.isBlank(pointTradeResp.getTradeStatus())
                        && StringUtils.isBlank(pointTradeResp.getChargeAsyncStatus())){
                    tradeQueryDetail.setTradeStatus(Constants.SUCCESS);
                }
                // 交易状态文字转化
                if(StringUtils.isNotBlank(tradeQueryDetail.getTradeStatus())
                        && Objects.nonNull(TradeStatusEnum.resolve(tradeQueryDetail.getTradeStatus()))){
                    tradeQueryDetail.setTradeStatus(TradeStatusEnum.valueOf(tradeQueryDetail.getTradeStatus()).getDesc());
                }

                list.add(tradeQueryDetail);
            }
            tradeQueryResp.setList(list);
        }
        return tradeQueryResp;
    }


    /**
     * 下载附件模板
     */
    public void downloadTemplate(String type, HttpServletResponse response) {
        List<DynamicColumnConfig> dynamicColumnConfigs = configs.getDynamicColumnConfigs();
        DynamicColumnConfig dynamicColumnConfig = dynamicColumnConfigs.stream()
                .filter(config -> type.equals(config.getType()))
                .findAny().orElse(null);
        if (Objects.isNull(dynamicColumnConfig)) {
            JSONResponse json = JSONResponse.no("未配置对应类型的模板");
            FileUtil.responseResult(response, json.toJSONString());
            return;
        }
        String[] columnNames = dynamicColumnConfig.getColumnNames().split("&");
        Workbook wb = ExcelUtils.exportData(Collections.emptyList(), columnNames);
        try (ServletOutputStream outputStream = response.getOutputStream()) {
            wb.write(outputStream);
            outputStream.flush();
            wb.close();
        } catch (IOException e) {
            log.warn("io异常", e);
        }
        FileUtil.exportFile(dynamicColumnConfig.getTemplateFileName(), response);
    }

    /**
     * 上传附件-调整用户
     *
     * @return
     */
    public String uploadAndSaveFile(MultipartFile multipartFile, String adjustDirection) {
        Checker.checkAndThrowException(StringUtils.isBlank(adjustDirection), "请选择调整方向");
        String batchNo = "";
        // 读取文件，并校验积分是否可调减
        List<PointAdjustWorkDetail> pointAdjustWorkDetails = pointExcelUtil.dealWithAndValidExcel(multipartFile, adjustDirection);
        // 保存到数据库
        if (CollectionUtils.isNotEmpty(pointAdjustWorkDetails)) {
            batchNo = pointAdjustWorkDetails.get(0).getWorkOrderNo();
            int count = pointAdjustWorkDetailRepository.countPointAdjustWork(batchNo);
            Checker.checkAndThrowException(count > 0, "生成的工单号已存在");
            pointAdjustWorkDetailRepository.save(pointAdjustWorkDetails);
            // 异步更新用户姓名
            asyncUpdateNameService.updateName(batchNo);
        }
        return batchNo;
    }


    /**
     * 发起积分调整工单
     *
     * @param startWorkOrderBo
     */
    public void startWorkOrder(StartWorkOrderBo startWorkOrderBo) {
        Checker.checkAndThrowException(StringUtils.isBlank(startWorkOrderBo.getActivityCode()), "活动code不能为空");
        Checker.checkAndThrowException(StringUtils.isBlank(startWorkOrderBo.getAdjustDirection()), "调整方向不能为空");
        Checker.checkAndThrowException(StringUtils.isBlank(startWorkOrderBo.getWorkOrderNo()), "上传用户文件的批次号不能为空");

        String workOrderNo = startWorkOrderBo.getWorkOrderNo();
        List<PointAdjustWorkDetail> pointAdjustWorkDetails = null;
        PointAdjustWork pointAdjustWork = null;
        AccountAdjustTypeEnum accountAdjustTypeEnum = AccountAdjustTypeEnum.valueOf(startWorkOrderBo.getAdjustDirection());
        try {
            distributedLock.lock(workOrderNo);
            // 校验工单号
            pointAdjustWorkDetails = checkWorkOrderNo(workOrderNo);
            // 入库数据
            pointAdjustWork = pointAdjustWorkRepository.buildPointAdjustWork(startWorkOrderBo, pointAdjustWorkDetails);
            pointAdjustWorkRepository.save(pointAdjustWork);
        } finally {
            distributedLock.unlock(workOrderNo);
        }
        log.info("发起积分调整工单 , workOrderNo = {}", workOrderNo);
        // 发起工单
        ProcessInstanceResp processInstanceResp;
        try {
            // 查询账户积分值
            processInstanceResp = flowplusRpcService.startPointAdjustProcess(startWorkOrderBo, pointAdjustWorkDetails, accountAdjustTypeEnum);
            Checker.checkAndThrowException(processInstanceResp == null || StringUtils.isEmpty(processInstanceResp.getOrderNo()),
                    "bpm审批流返回值异常！");
        } catch (Exception e) {
            pointAdjustWorkRepository.updateRecord(null, pointAdjustWork, WorkOrderStatusEnum.EXCEPTION);
            log.error("调用BPM审批流异常!", e);
            throw new CjjClientException(12001, "调用BPM审批流异常！", e);
        }
        pointAdjustWorkRepository.updateRecord(processInstanceResp.getOrderNo(), pointAdjustWork, WorkOrderStatusEnum.APPROVING);
        log.info("积分工单发单成功！workOrderNo:{},taskNo:{}", pointAdjustWork.getWorkOrderNo(), processInstanceResp.getOrderNo());
    }


    /**
     * 积分发放记录-查询
     */
    public AdjustQueryResultBo adjustQuery(AdjustQueryBo adjustQueryBo) {
        Checker.checkAndThrowException(Objects.isNull(adjustQueryBo.getOperatorDateStart()), "经办开始日期，不能为空");
        Checker.checkAndThrowException(Objects.isNull(adjustQueryBo.getOperatorDateEnd()), "经办结束日期，不能为空");
        // 日期处理
        adjustQueryBo.setOperatorDateStart(DateUtil.getStartTimeOfDay(adjustQueryBo.getOperatorDateStart()).toDate());
        adjustQueryBo.setOperatorDateEnd(DateUtil.getEndTimeOfDay(adjustQueryBo.getOperatorDateEnd()).toDate());
        return pointAdjustWorkRepository.getAdjustQuery(adjustQueryBo);
    }

    /**
     * 积分发放明细
     *
     * @param workOrderNo
     */
    public List<QueryDetailBo> adjustQueryDetail(String workOrderNo) {
        Checker.checkAndThrowException(StringUtils.isBlank(workOrderNo), "工单号不能为空");

        List<PointAdjustWork> pointAdjustWorkList = pointAdjustWorkRepository.getPointAdjustWorkList(workOrderNo);
        Checker.checkAndThrowException(CollectionUtils.isEmpty(pointAdjustWorkList), "工单信息不存在");
        String adjustDirection = pointAdjustWorkList.get(0).getAdjustDirection();

        List<PointAdjustWorkDetail> pointAdjustWorkDetails = pointAdjustWorkDetailRepository.adjustQueryDetail(workOrderNo);
        Checker.checkAndThrowException(CollectionUtils.isEmpty(pointAdjustWorkDetails), "未找到明细记录，请确认工单号是否正确");

        return pointAdjustWorkDetails.stream().map(pointAdjustWorkDetail -> {
            QueryDetailBo queryDetailBo = new QueryDetailBo();
            BeanUtils.copyProperties(pointAdjustWorkDetail, queryDetailBo);
            // 转换状态
            PointAdjustDetailStatus resolve = PointAdjustDetailStatus.resolve(queryDetailBo.getStatus());
            queryDetailBo.setStatus(resolve.getDesc());
            if(StringUtils.isNotBlank(adjustDirection)){
                queryDetailBo.setAdjustDirection(AccountAdjustOrderDirectionEnum.valueOf(adjustDirection).getDesc());
            }
            return queryDetailBo;
        }).collect(Collectors.toList());
    }

    /**
     * 工单任务状态下拉框
     *
     * @return
     */
    public Map<String, String> statusOption() {
        return WorkOrderStatusEnum.POINT_STATUS_OPTION;
    }

    /**
     * 接收BPM积分工单处理
     */
    public void onReceiveFlowPlusMessage(FlowplusWorkOrderMsg message) {
        // 转换参数
        CallbackFlowplusReq req = new CallbackFlowplusReq();
        BeanUtils.copyProperties(message, req);
        req.setTaskNo(message.getOrderNo());
        // 积分工单处理逻辑
        callback(req);
    }

    /**
     * 校验工单号
     */
    private List<PointAdjustWorkDetail> checkWorkOrderNo(String workOrderNo) {
        int countWork = pointAdjustWorkRepository.countPointAdjustWork(workOrderNo);
        Checker.checkAndThrowException(countWork > 0, "工单号重复存在");
        List<PointAdjustWorkDetail> pointAdjustWorkList = pointAdjustWorkDetailRepository.getPointAdjustWorkList(workOrderNo);
        Checker.checkAndThrowException(CollectionUtils.isEmpty(pointAdjustWorkList), "该批次号未关联到上传明细记录");
        return pointAdjustWorkList;
    }


    /**
     * 组装返回结果
     *
     * @param customerByCustomerNo
     * @param userInfo
     * @param pointAccount
     * @return
     */
    private AccountQueryResp buildAccountQueryResp(CustomerInfoRes customerByCustomerNo, UserVo userInfo,
                                                   PointAccountResp pointAccount) {
        String uid = "", customerNo = "", name = "";
        if (Objects.nonNull(customerByCustomerNo)) {
            uid = customerByCustomerNo.getUid();
            customerNo = customerByCustomerNo.getCustomerNo();
            name = customerByCustomerNo.getName();
        } else if (Objects.nonNull(userInfo)) {
            uid = userInfo.getUid();
            name = userInfo.getNickname();
        } else {
            uid = pointAccount.getUid();
        }
        AccountQueryResp accountQueryResp = new AccountQueryResp();
        accountQueryResp.setAccountPoint(pointAccount.getPointValue());
        accountQueryResp.setAccountCurrentPoint(pointAccount.getPoint());
        accountQueryResp.setAccountLockedPoint(pointAccount.getLockedPoint());

        List<PointExpiredResp> expiredList = pointAccount.getExpiredList();
        if (CollectionUtils.isNotEmpty(expiredList)) {
            List<AccountQueryDetailResp> list = Lists.newArrayList();
            // 账户锁定积分
            int lockedPoint = pointAccount.getLockedPoint();
            for (PointExpiredResp pointExpiredResp : expiredList) {
                // 积分池积分
                Integer point = pointExpiredResp.getPoint();
                // 积分池当前可用积分
                int currentPoint = 0;
                // 积分池当前锁定积分
                int currentLockedPoint = 0;
                // 积分池当前可用积分
                if ((point - lockedPoint) > 0) {
                    currentPoint = point - lockedPoint;
                    currentLockedPoint = lockedPoint;
                    lockedPoint = 0;
                } else {
                    currentLockedPoint = point;
                    lockedPoint -= point;
                }

                AccountQueryDetailResp accountQueryDetailResp = new AccountQueryDetailResp();
                accountQueryDetailResp.setPointPoolName(pointExpiredResp.getPointPoolName());
                accountQueryDetailResp.setName(name);
                accountQueryDetailResp.setUid(uid);
                accountQueryDetailResp.setCustomerNo(customerNo);
                accountQueryDetailResp.setPoint(point);
                accountQueryDetailResp.setCurrentPoint(currentPoint);
                accountQueryDetailResp.setLockedPoint(currentLockedPoint);
                accountQueryDetailResp.setExpiredTime(pointExpiredResp.getExpiredTime());
                list.add(accountQueryDetailResp);
            }
            accountQueryResp.setList(list);
        }
        return accountQueryResp;
    }

    /**
     * 积分工单处理
     *
     * @param callbackFlowplusReq
     */
    public void callback(CallbackFlowplusReq callbackFlowplusReq) {
        // 工单状态转换
        WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(callbackFlowplusReq.getStatus());
        String workOrderNo = callbackFlowplusReq.getWorkOrderNo();
        String redisKey = Constants.POINT_ADJUST_LOCK_PRE + workOrderNo;
        try {
            distributedLock.lock(redisKey);
            PointAdjustWork pointAdjustWork = pointAdjustWorkRepository.queryWorkOrderByWorkOrderNo(workOrderNo);
            if (Objects.isNull(pointAdjustWork)) {
                log.warn("积分工单不存在记录，workOrderNo:{}", workOrderNo);
                return;
            }
            if (!cn.caijiajia.accountingoperation.constant.Constants.NOT_FINISHED_WORK_ORDER_STATUS.contains(pointAdjustWork.getStatus())) {
                log.info("积分工单已被处理，请核对");
                return;
            }
            switch (workOrderStatusEnum) {
                case EXPIRED:
                    log.info("积分工单过期结案，工单号:{}", callbackFlowplusReq.getWorkOrderNo());
                    pointAdjustWorkRepository.updateRecordByBpm(pointAdjustWork, callbackFlowplusReq.getOperator(), null, workOrderStatusEnum);
                    break;
                case REJECTED:
                    log.info("积分工单踢退结案，工单号:{}", callbackFlowplusReq.getWorkOrderNo());
                    pointAdjustWorkRepository.updateRecordByBpm(pointAdjustWork, callbackFlowplusReq.getOperator(), callbackFlowplusReq.getRejectReason(),
                            workOrderStatusEnum);
                    break;
                case SUCCESS:
                    log.info("积分工单审批通过，工单号:{}", callbackFlowplusReq.getWorkOrderNo());
                    pointAdjustWorkRepository.updateRecordByBpm(pointAdjustWork, callbackFlowplusReq.getOperator(), null,
                            workOrderStatusEnum);
                    // 明细表状态变更, 等待后续job调度积分调账
                    updateDetailStatus(pointAdjustWork);
                    break;
                default:
                    break;
            }
        } finally {
            distributedLock.unlock(redisKey);
        }
    }


    /**
     * 审批通过后，更新明细表状态
     *
     * @param pointAdjustWork
     */
    private void updateDetailStatus(PointAdjustWork pointAdjustWork) {
        try {
            String workOrderNo = pointAdjustWork.getWorkOrderNo();
            List<PointAdjustWorkDetail> pointAdjustWorkList = pointAdjustWorkDetailRepository.getPointAdjustWorkList(workOrderNo);
            Checker.checkAndThrowException(CollectionUtils.isEmpty(pointAdjustWorkList), String.format("workOrderNo = %S, 调整明细记录不存在", workOrderNo));
            pointAdjustWorkDetailRepository.updateStatus(workOrderNo, PointAdjustDetailStatus.INIT, PointAdjustDetailStatus.PROCESS);
        } catch (Exception e) {
            log.error("审批通过后，更新明细表状态异常, 工单号 = {}", pointAdjustWork, e);
        }
    }

    private void tradeQueryChecker(TradeQueryBo tradeQueryBo) {
        Checker.checkAndThrowException(StringUtils.isAllBlank(tradeQueryBo.getUid(), tradeQueryBo.getCustomerNo()),
                "uid和客户号必填一项");
        Checker.checkAndThrowException(Objects.isNull(tradeQueryBo.getTradeDateStart()), "交易开始日期不能为空");
        Checker.checkAndThrowException(Objects.isNull(tradeQueryBo.getTradeDateEnd()), "交易结束日期不能为空");
    }


}
