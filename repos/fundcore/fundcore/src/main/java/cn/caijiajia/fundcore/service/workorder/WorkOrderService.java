package cn.caijiajia.fundcore.service.workorder;


import cn.caijiajia.customerportal.common.req.workorder.WorkOrderCreateByCapitalReq;
import cn.caijiajia.customerportal.common.req.workorder.WorkOrderUrgeByCapitalReq;
import cn.caijiajia.customerportal.common.resp.CommonResp;
import cn.caijiajia.customerportal.feignclient.WorkOrderCapitalFeignClient;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.workorder.*;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.WorkOrderInfo;
import cn.caijiajia.fundcore.domain.WorkOrderInfoExample;
import cn.caijiajia.fundcore.domain.WorkOrderOperateLog;
import cn.caijiajia.fundcore.domain.WorkOrderOperateLogExample;
import cn.caijiajia.fundcore.enums.SettlementResultEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.WorkOrderOparateEnum;
import cn.caijiajia.fundcore.enums.WorkOrderStatusEnum;
import cn.caijiajia.fundcore.mapper.WorkOrderInfoMapper;
import cn.caijiajia.fundcore.mapper.WorkOrderOperateLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * @Description 客服工单对接service
 * @Author huangzhida
 * @Date 2025-11-26 15:08
 **/

@Slf4j
@Service
public class WorkOrderService {

    @Autowired
    private List<IWorkOrderUploadFileService> uploadFileServices;

    @Autowired
    private List<IWorkOrderDownloadFileService> downloadFileServices;

    @Autowired
    private WorkOrderInfoMapper workOrderInfoMapper;

    @Autowired
    private WorkOrderOperateLogMapper workOrderOperateLogMapper;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private WorkOrderCapitalFeignClient workOrderCapitalFeignClient;

    @Autowired
    private Configs configs;

    /**
     * 创建工单
     * @param req
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderBaseResp createWorkOrder(CreateOrderReq req) {
        log.info("开始创建工单,资方工单号:{}", req.getChannelWorkOrderNo());
        
        WorkOrderInfoExample example = new WorkOrderInfoExample();
        example.createCriteria()
                .andChannelWorkOrderNoEqualTo(req.getChannelWorkOrderNo())
                .andChannelEqualTo(req.getChannel());
        example.setOrderByClause("`updated_at` DESC");
        List<WorkOrderInfo> existingOrders = workOrderInfoMapper.selectByExample(example);

        //第一种情况：不存在该资方工单号的工单记录，这时为新建工单号
        //第二种情况：存在该资方工单号的工单记录但状态是COMPLETED，这时为回退工单，也需要新建一条工单记录
        long keyId;
        if (existingOrders.isEmpty() || WorkOrderStatusEnum.COMPLETED.name().equals(existingOrders.get(0).getHandleStatus())) {
            WorkOrderInfo workOrderInfo = new WorkOrderInfo();
            workOrderInfo.setChannel(req.getChannel());
            workOrderInfo.setChannelWorkOrderNo(req.getChannelWorkOrderNo());
            workOrderInfo.setHandleStatus(WorkOrderStatusEnum.INIT.name());
            workOrderInfo.setComplaintTime(req.getComplaintTime());
            workOrderInfo.setRequestInfo(JSONObject.toJSONString(req));
            workOrderInfo.setCreatedAt(new Date());
            workOrderInfo.setUpdatedAt(new Date());
            workOrderInfoMapper.insertSelective(workOrderInfo);
            keyId = workOrderInfo.getId();
            log.info("新工单号,资方工单号:{}", req.getChannelWorkOrderNo());
        } else {
            log.info("存在重复工单号,资方工单号:{}", req.getChannelWorkOrderNo());
            return WorkOrderBaseResp.error(500, "存在重复工单号");
        }
        //调用客服系统创建接口
        String workOrderNo = callCustomerSystemToCreateOrder(req);
        if (workOrderNo == null) {
            log.warn("调用客服系统创建工单异常,资方工单号:{}", req.getChannelWorkOrderNo());
            return WorkOrderBaseResp.error(500, "系统异常");
        }
        log.info("客服系统返回工单号:{}", workOrderNo);

        JSONObject resultData = new JSONObject();
        resultData.put("channelWorkOrderNo", req.getChannelWorkOrderNo());
        resultData.put("workOrderNo", workOrderNo);

        WorkOrderInfo updateInfo = new WorkOrderInfo();
        updateInfo.setWorkOrderNo(workOrderNo);
        updateInfo.setUpdatedAt(new Date());
        WorkOrderInfoExample updateExample = new WorkOrderInfoExample();
        updateExample.createCriteria()
                .andIdEqualTo(keyId);
        workOrderInfoMapper.updateByExampleSelective(updateInfo, updateExample);

        //插入操作记录表,类型:新建或者回退,状态:已完成
        WorkOrderOperateLog operateLog = new WorkOrderOperateLog();
        operateLog.setChannelWorkOrderNo(req.getChannelWorkOrderNo());
        operateLog.setOperateType(existingOrders.isEmpty() ? WorkOrderOparateEnum.INIT.name() : WorkOrderOparateEnum.ROLLBACK.name());
        operateLog.setOperateStatus(WorkOrderStatusEnum.COMPLETED.name());
        operateLog.setCreatedAt(new Date());
        operateLog.setUpdatedAt(new Date());
        operateLog.setOssInfo("{}");
        operateLog.setOperateInfo(JSON.toJSONString(OperateInfo.builder()
                .workOrderNo(workOrderNo)
                .channelWorkOrderNo(req.getChannelWorkOrderNo())
                .build()));
        workOrderOperateLogMapper.insertSelective(operateLog);

        //如果有资方原始文件信息，插入操作记录表,类型:追加,状态:待执行，后续由job处理
        if (StringUtils.isNotBlank(req.getChannelFileInfo())) {
            WorkOrderOperateLog supplementLog = new WorkOrderOperateLog();
            supplementLog.setChannelWorkOrderNo(req.getChannelWorkOrderNo());
            supplementLog.setOperateType(WorkOrderOparateEnum.SUPPLEMENT.name());
            supplementLog.setOperateInfo(JSON.toJSONString(OperateInfo.builder()
                    .workOrderNo(workOrderNo)
                    .channelWorkOrderNo(req.getChannelWorkOrderNo())
                    .channelFileInfo(req.getChannelFileInfo())
                    .build()));
            supplementLog.setOperateStatus(WorkOrderStatusEnum.INIT.name());
            supplementLog.setOssInfo("{}");
            supplementLog.setCreatedAt(new Date());
            supplementLog.setUpdatedAt(new Date());

            workOrderOperateLogMapper.insertSelective(supplementLog);
            log.info("资方原始文件信息不为空,已插入操作记录表,类型:追加,状态:待执行");
        }
        
        return WorkOrderBaseResp.success(resultData);
    }

    private String callCustomerSystemToCreateOrder(CreateOrderReq req) {
        WorkOrderCreateByCapitalReq  workOrderCreateByCapitalReq = new WorkOrderCreateByCapitalReq();
        BeanUtils.copyProperties(req, workOrderCreateByCapitalReq);

        workOrderCreateByCapitalReq.setChannelCategory(convertChannelCategory(req.getChannel()));
        workOrderCreateByCapitalReq.setCapitalWorkOrderNo(req.getChannelWorkOrderNo());
        workOrderCreateByCapitalReq.setComplaintDate(DateUtil.format(req.getComplaintTime(), "yyyy-MM-dd"));
        workOrderCreateByCapitalReq.setIsCapitalSystemCreated("是");
        CommonResp<String> resp = workOrderCapitalFeignClient.createByCapital(workOrderCreateByCapitalReq);
        if (CommonResp.DEFAULT_SUCCESS_CODE == resp.getCode()) {
            //返回客服系统工单号
            return resp.getData();
        }
        return null;
    }

    /**
     * 客服系统完结状态集合默认值（completed=已完结, closed=已关闭, pendingReview=待复核）。
     * 实际完结判定优先读配置中心，配置缺失/异常时回退此默认集合，见 {@link #resolveCompletedStatusSet()}
     */
    public static final Set<String> COMPLETED_STATUS_SET = new HashSet<>(Arrays.asList("completed", "closed", "pendingReview"));

    /** 配置中心：handleMethod → settlementResult 映射配置的 key */
    private static final String CONFIG_KEY_SETTLEMENT_MAPPING = "handle_method_settlement_mapping";
    /** 映射配置二级固定 key（不再按 channel 区分，所有资方共用同一份映射） */
    private static final String CONFIG_KEY_MAPPING = "mapping";
    /** 配置中心：客服系统完结状态集合配置的一级 key */
    private static final String CONFIG_KEY_COMPLETED_STATUS = "completed_status";
    /** 完结状态集合三级 key，对应 value 为状态码字符串数组 */
    private static final String CONFIG_KEY_STATUS_LIST = "list";

    /**
     * 处理工单结果（支持中间态 PROCESSING + 完结态 COMPLETED）
     * 中原消金扩展：handleStatus 决定是完结还是进行中，handleMethod 映射 settlementResult
     * @param req
     * @return
     */
    public WorkOrderBaseResp handleResult(HandleResultReq req) {
        //把客服系统的渠道转换成fundcore资方
        req.setChannel(convertChannel(req.getChannel()));
        DbKeyThreadlocalStore.setBankThreadLocal(req.getChannel());
        WorkOrderInfoExample example = new WorkOrderInfoExample();
        example.createCriteria()
                .andChannelWorkOrderNoEqualTo(req.getChannelWorkOrderNo())
                .andWorkOrderNoEqualTo(req.getWorkOrderNo());
        example.setOrderByClause("`updated_at` DESC");
        List<WorkOrderInfo> workOrderInfoList = workOrderInfoMapper.selectByExampleWithBLOBs(example);
        if (workOrderInfoList.isEmpty()) {
            return WorkOrderBaseResp.error(500, "工单号不存在");
        }
        // 幂等：以 operate_log 中是否存在 FINISHED+COMPLETED 记录作为「已办结」判定，避免重复回传；
        // 按 workOrderNo 收敛，回退场景同 channelWorkOrderNo 会对应多个工单，旧工单办结日志不能拦截新工单
        if (existsFinishedCompletedLog(req.getChannelWorkOrderNo(), req.getWorkOrderNo())) {
            log.info("工单已办结(operate_log FINISHED 已 COMPLETED),channelWorkOrderNo:{}", req.getChannelWorkOrderNo());
            return WorkOrderBaseResp.success();
        }

        String requestInfo = workOrderInfoList.get(0).getRequestInfo();
        JSONObject jsonObject = JSONObject.parseObject(requestInfo);
        req.setExtendParams(jsonObject.getJSONObject("extendParams"));
        // 判断是否为完结状态（完结状态集合可配置，配置缺失时回退默认集合）
        boolean isCompleted = resolveCompletedStatusSet().contains(req.getHandleStatus());
        // 构建回传 DTO：字段与 HandleResultReq 一致，settlementResult 在 fundcore 侧映射构建
        WorkOrderHandleResult callbackReq = buildCallbackReq(req, isCompleted);

        //需要处理附件。调用资方上传附件接口
        if (!CollectionUtil.isEmpty(req.getFiles())) {
            UploadFileGwResp uploadFileGwResp = uploadFiles(req);
            if (StatusEnum.SUCCESS.equals(uploadFileGwResp.getStatus())) {
                List<HandleResultReq.FileInfo> fileList = uploadFileGwResp.getFileList();
                req.setFiles(fileList);
                callbackReq.setFiles(fileList);
            } else {
                log.warn("调用资方附件上传异常,channelWorkOrderNo:{}", req.getChannelWorkOrderNo());
                return WorkOrderBaseResp.error(500, "调用资方附件上传异常");
            }
        }

        // 构建 operate_info 实体。downloadFiles 仅落附件元信息(bucket/folder/fileName)，不落 url
        // —— filegw 预签名链接有时效，落库会过期，查询时按需重签。
        // workOrderNo —— operate_log 仅有 channelWorkOrderNo 列，回退场景同号会对应多个工单，
        // 幂等/重试匹配需借助 operate_info.workOrderNo 精确到具体工单。
        OperateInfo operateInfo = OperateInfo.builder()
                .workOrderNo(req.getWorkOrderNo())
                .handleStatus(req.getHandleStatus())
                .handleContent(req.getHandleContent())
                .handleMethod(req.getHandleMethod())
                .downloadFiles(buildFileMetaList(req.getFiles()))
                .build();

        //调用资方回复接口（下发 WorkOrderHandleResult，sts/finishTime/resultDesc 等字段映射由 fundgw 脚本层完成，settlementResult 已在 fundcore 映射）
        HandleResultGwResp handleResultResp = fundGatewayAdaptor.sendMsg(req.getChannel(), TransCodeEnum.WORK_ORDER_HANDLE_RESULT, JSONObject.toJSONString(callbackReq), HandleResultGwResp.class);
        boolean notifySuccess = handleResultResp != null && StatusEnum.SUCCESS.equals(handleResultResp.getStatus());
        workOrderUpdate(req, isCompleted, operateInfo, notifySuccess);
        if (notifySuccess) {
            return WorkOrderBaseResp.success();
        }
        log.warn("调用资方回复接口异常,channelWorkOrderNo:{}", req.getChannelWorkOrderNo());
        return WorkOrderBaseResp.error(500, "调用资方回复接口异常");
    }

    /**
     * 写入工单状态与操作日志：
     * - 主表 handle_status 不论资方通知成功失败均按业务态更新；
     * - operate_log 以「同 channelWorkOrderNo + 同 workOrderNo + 同 operate_type 最新一条 INIT」为锚：
     *   命中则资方成功时升级为 COMPLETED 并刷新 operateInfo/ossInfo，失败保持原 INIT 不动；
     *   未命中则按本次结果新增（成功 COMPLETED / 失败 INIT），避免重复落库。
     */
    private void workOrderUpdate(HandleResultReq req, boolean isCompleted, OperateInfo operateInfo, boolean notifySuccess) {
        WorkOrderStatusEnum targetStatus = isCompleted ? WorkOrderStatusEnum.COMPLETED : WorkOrderStatusEnum.PROCESSING;
        WorkOrderInfo updateInfo = new WorkOrderInfo();
        updateInfo.setHandleStatus(targetStatus.name());
        if (isCompleted) {
            updateInfo.setFinishTime(req.getHandleTime());
        }
        updateInfo.setUpdatedAt(new Date());
        WorkOrderInfoExample updateExample = new WorkOrderInfoExample();
        updateExample.createCriteria()
                .andChannelWorkOrderNoEqualTo(req.getChannelWorkOrderNo())
                .andWorkOrderNoEqualTo(req.getWorkOrderNo())
                .andChannelEqualTo(req.getChannel());
        workOrderInfoMapper.updateByExampleSelective(updateInfo, updateExample);

        String operateType = isCompleted ? WorkOrderOparateEnum.FINISHED.name() : WorkOrderOparateEnum.CALLBACK.name();
        // oss_info 仅留附件元信息，url 不入库（预签名时效有限，落库即过期）
        String ossInfo = req.getFiles() != null ? JSON.toJSONString(buildFileMetaList(req.getFiles())) : "{}";
        Date now = new Date();
        WorkOrderOperateLog existingInit = findLatestInitLog(req.getChannelWorkOrderNo(), operateType, req.getWorkOrderNo());
        if (existingInit != null) {
            // 已有 INIT 记录：仅在本次资方成功时升级为 COMPLETED；失败则保留原 INIT 等待下次重试
            if (notifySuccess) {
                WorkOrderOperateLog update = new WorkOrderOperateLog();
                update.setId(existingInit.getId());
                update.setOperateStatus(WorkOrderStatusEnum.COMPLETED.name());
                update.setOperateInfo(JSON.toJSONString(operateInfo));
                update.setOssInfo(ossInfo);
                update.setUpdatedAt(now);
                workOrderOperateLogMapper.updateByPrimaryKeySelective(update);
            }
            return;
        }
        WorkOrderOperateLog operateLog = new WorkOrderOperateLog();
        operateLog.setChannelWorkOrderNo(req.getChannelWorkOrderNo());
        operateLog.setOperateType(operateType);
        operateLog.setOperateStatus(notifySuccess ? WorkOrderStatusEnum.COMPLETED.name() : WorkOrderStatusEnum.INIT.name());
        operateLog.setOperateInfo(JSON.toJSONString(operateInfo));
        operateLog.setOssInfo(ossInfo);
        operateLog.setCreatedAt(now);
        operateLog.setUpdatedAt(now);
        workOrderOperateLogMapper.insertSelective(operateLog);
    }

    /**
     * 「已办结」幂等判定：operate_log 中存在 FINISHED+COMPLETED 且 workOrderNo 一致的记录。
     * FINISHED+COMPLETED 代表已成功通知资方；按 workOrderNo 收敛，避免回退场景旧工单办结日志误拦截新工单。
     */
    private boolean existsFinishedCompletedLog(String channelWorkOrderNo, String workOrderNo) {
        WorkOrderOperateLogExample example = new WorkOrderOperateLogExample();
        example.createCriteria()
                .andChannelWorkOrderNoEqualTo(channelWorkOrderNo)
                .andOperateTypeEqualTo(WorkOrderOparateEnum.FINISHED.name())
                .andOperateStatusEqualTo(WorkOrderStatusEnum.COMPLETED.name());
        return workOrderOperateLogMapper.selectByExample(example).stream()
                .anyMatch(operateLog -> matchesWorkOrderNo(operateLog, workOrderNo));
    }

    private WorkOrderOperateLog findLatestInitLog(String channelWorkOrderNo, String operateType, String workOrderNo) {
        WorkOrderOperateLogExample example = new WorkOrderOperateLogExample();
        example.createCriteria()
                .andChannelWorkOrderNoEqualTo(channelWorkOrderNo)
                .andOperateTypeEqualTo(operateType)
                .andOperateStatusEqualTo(WorkOrderStatusEnum.INIT.name());
        example.setOrderByClause("`updated_at` DESC");
        return workOrderOperateLogMapper.selectByExample(example).stream()
                .filter(operateLog -> matchesWorkOrderNo(operateLog, workOrderNo))
                .findFirst()
                .orElse(null);
    }

    /**
     * operate_log 工单维度匹配：仅当 operate_info.workOrderNo 与目标一致才视为同一工单。
     * operate_log 表只有 channelWorkOrderNo 列，回退场景同号会对应多条不同 workOrderNo 的日志，
     * 故幂等/重试判定必须借助 operate_info.workOrderNo 精确到具体工单。
     * workOrderNo 为空时不做收敛（兼容历史未落 workOrderNo 的日志）。
     */
    private boolean matchesWorkOrderNo(WorkOrderOperateLog operateLog, String workOrderNo) {
        if (StringUtils.isBlank(workOrderNo)) {
            return true;
        }
        String operateInfo = operateLog.getOperateInfo();
        if (StringUtils.isBlank(operateInfo)) {
            return false;
        }
        try {
            return workOrderNo.equals(JSON.parseObject(operateInfo, OperateInfo.class).getWorkOrderNo());
        } catch (Exception e) {
            log.warn("operate_info解析异常,operateLogId:{},operateInfo:{}", operateLog.getId(), operateInfo, e);
            return false;
        }
    }

    /**
     * 构建工单回传 DTO：字段与 HandleResultReq 保持一致；settlementResult 依赖配置中心映射，
     * 沿用原逻辑在 fundcore 构建后透传给 fundgw 脚本层（仅完结时回传）
     */
    private WorkOrderHandleResult buildCallbackReq(HandleResultReq req, boolean isCompleted) {
        WorkOrderHandleResult callbackReq = WorkOrderHandleResult.builder()
                .channel(req.getChannel())
                .workOrderNo(req.getWorkOrderNo())
                .channelWorkOrderNo(req.getChannelWorkOrderNo())
                .handleStatus(req.getHandleStatus())
                .handleContent(req.getHandleContent())
                .handleTime(req.getHandleTime())
                .files(req.getFiles())
                .handleMethod(req.getHandleMethod())
                .extendParams(req.getExtendParams())
                .build();
        // settlementResult 依赖配置中心 handle_method_settlement_mapping，仅完结时映射回传；
        // 此处输出枚举名(SETTLEMENT/NO_SETTLEMENT/UNKNOWN/LOST_CONTACT)，资方码值(1/2/3/4)由 fundgw 脚本层转换
        if (isCompleted) {
            callbackReq.setSettlementResult(mapSettlementResult(req.getChannel(), req.getHandleMethod()).name());
        }
        return callbackReq;
    }

    /**
     * 根据 handleMethod 映射 settlementResult 枚举
     * 读取配置中心 handle_method_settlement_mapping，未命中时返回 UNKNOWN
     */
    public SettlementResultEnum mapSettlementResult(String channel, String handleMethod) {
        if (StringUtils.isBlank(handleMethod)) {
            log.info("handleMethod为空,默认映射为UNKNOWN-未明,channel:{}", channel);
            return SettlementResultEnum.UNKNOWN;
        }
        try {
            Map<String, Map<String, Map<String, Object>>> workOrderConfig = configs.getWorkOrderConfig();
            Map<String, Map<String, Object>> mappingConfig = workOrderConfig.get(CONFIG_KEY_SETTLEMENT_MAPPING);
            Map<String, Object> methodMapping = mappingConfig == null ? null : mappingConfig.get(CONFIG_KEY_MAPPING);
            if (methodMapping != null && methodMapping.containsKey(handleMethod)) {
                return SettlementResultEnum.valueOf(methodMapping.get(handleMethod).toString());
            }
            log.warn("handleMethod映射缺失,channel:{},handleMethod:{},默认UNKNOWN-未明", channel, handleMethod);
            return SettlementResultEnum.UNKNOWN;
        } catch (Exception e) {
            log.error("映射settlementResult异常,channel:{},handleMethod:{}", channel, handleMethod, e);
            return SettlementResultEnum.UNKNOWN;
        }
    }

    /**
     * 获取客服系统完结状态集合。
     * 优先读取配置中心 fundcore_work_order_config 下的 completed_status.mapping.list（状态码字符串数组），
     * 配置缺失或解析异常时回退默认集合 {@link #COMPLETED_STATUS_SET}，避免配置问题导致完结判定失效。
     */
    private Set<String> resolveCompletedStatusSet() {
        try {
            Map<String, Map<String, Map<String, Object>>> workOrderConfig = configs.getWorkOrderConfig();
            Map<String, Map<String, Object>> completedStatusConfig =
                    workOrderConfig == null ? null : workOrderConfig.get(CONFIG_KEY_COMPLETED_STATUS);
            Map<String, Object> statusMapping =
                    completedStatusConfig == null ? null : completedStatusConfig.get(CONFIG_KEY_MAPPING);
            Object statusList = statusMapping == null ? null : statusMapping.get(CONFIG_KEY_STATUS_LIST);
            if (statusList instanceof Collection) {
                Set<String> result = new HashSet<>();
                for (Object status : (Collection<?>) statusList) {
                    if (status != null) {
                        result.add(status.toString());
                    }
                }
                if (!result.isEmpty()) {
                    return result;
                }
            }
            log.warn("完结状态集合配置缺失或为空,回退默认集合:{}", COMPLETED_STATUS_SET);
        } catch (Exception e) {
            log.error("读取完结状态集合配置异常,回退默认集合", e);
        }
        return COMPLETED_STATUS_SET;
    }

    /**
     * 催办
     * @param req
     * @return
     */
    public WorkOrderBaseResp<Void> urge(UrgeReq req) {
        //调用客服系统催单接口
        WorkOrderUrgeByCapitalReq workOrderUrgeByCapitalReq = new WorkOrderUrgeByCapitalReq(req.getChannelWorkOrderNo(), convertChannelCategory(req.getChannel()));
        CommonResp<Void> resp = workOrderCapitalFeignClient.urgeByCapital(workOrderUrgeByCapitalReq);
        if(CommonResp.DEFAULT_SUCCESS_CODE == resp.getCode()) {
            return WorkOrderBaseResp.success();
        } else {
            return WorkOrderBaseResp.error(500, "系统异常");
        }
    }

    /**
     * 补件
     * @param req
     * @return
     */
    public WorkOrderBaseResp<Void> supplement(SupplementReq req) {
        if (StringUtils.isBlank(req.getChannelFileInfo())) {
            return WorkOrderBaseResp.error(400, "附件不能为空");
        }
        // channelFileInfo 为 JSON 数组 [{fileName,fileUrl}]，空数组/非法格式会让异步补件任务下载不到任何附件，需在落库前拦截
        List<Object> channelFiles;
        try {
            channelFiles = JSON.parseArray(req.getChannelFileInfo());
        } catch (Exception e) {
            log.warn("补件文件信息解析失败,channelWorkOrderNo:{},channelFileInfo:{}",
                    req.getChannelWorkOrderNo(), req.getChannelFileInfo(), e);
            return WorkOrderBaseResp.error(400, "附件信息格式错误");
        }
        if (CollectionUtil.isEmpty(channelFiles)) {
            return WorkOrderBaseResp.error(400, "附件不能为空");
        }

        // channelWorkOrderNo 和 workOrderNo 二选一，优先使用 channelWorkOrderNo
        String channelWorkOrderNo = req.getChannelWorkOrderNo();
        if (StringUtils.isBlank(channelWorkOrderNo) && StringUtils.isNotBlank(req.getWorkOrderNo())) {
            // 通过我方工单号反查资方工单号
            WorkOrderInfoExample example = new WorkOrderInfoExample();
            example.createCriteria().andWorkOrderNoEqualTo(req.getWorkOrderNo());
            List<WorkOrderInfo> workOrderInfoList = workOrderInfoMapper.selectByExample(example);
            if (workOrderInfoList.isEmpty()) {
                return WorkOrderBaseResp.error(404, "工单不存在");
            }
            channelWorkOrderNo = workOrderInfoList.get(0).getChannelWorkOrderNo();
        } else if (StringUtils.isBlank(channelWorkOrderNo)) {
            return WorkOrderBaseResp.error(400, "channelWorkOrderNo和workOrderNo至少传一个");
        }

        //工单操作记录表新增一条记录，类型为追加
        WorkOrderOperateLog supplementLog = new WorkOrderOperateLog();
        supplementLog.setChannelWorkOrderNo(channelWorkOrderNo);
        supplementLog.setOperateType(WorkOrderOparateEnum.SUPPLEMENT.name());
        // 用解析后的 channelWorkOrderNo（而非可能为空的 req.channelWorkOrderNo）落库，
        // 追加任务从 operate_info 读取 channelWorkOrderNo 下载附件，避免二选一传 workOrderNo 时取到空值
        supplementLog.setOperateInfo(JSON.toJSONString(OperateInfo.builder()
                .workOrderNo(req.getWorkOrderNo())
                .channelWorkOrderNo(channelWorkOrderNo)
                .channelFileInfo(req.getChannelFileInfo())
                .content(req.getContent())
                .build()));
        supplementLog.setOperateStatus(WorkOrderStatusEnum.INIT.name());
        supplementLog.setOssInfo("{}");
        supplementLog.setCreatedAt(new Date());
        supplementLog.setUpdatedAt(new Date());
        workOrderOperateLogMapper.insertSelective(supplementLog);
        return WorkOrderBaseResp.success();
    }

    public DownloadFileGwResp downloadFiles(String channel, String channelWorkOrderNo, String channelFileInfo) {
        IWorkOrderDownloadFileService service = getDownloadService(channel);
        return service.downloadFile(channel, channelWorkOrderNo, channelFileInfo);
    }

    public UploadFileGwResp uploadFiles(HandleResultReq req) {
        IWorkOrderUploadFileService service = getUploadService(req.getChannel());
        return service.uploadFile(req.getChannel(), req.getChannelWorkOrderNo(), req.getFiles());
    }

    private IWorkOrderUploadFileService getUploadService(String bank) {
        Optional<IWorkOrderUploadFileService> first = uploadFileServices.stream().filter(service -> {
            Class<?> clazz = service.getClass();
            return clazz.isAnnotationPresent(SupportBank.class)
                    && clazz.getAnnotation(SupportBank.class).value() == BankEnum.valueOf(bank);
        }).findFirst();
        return first.orElseGet(() -> uploadFileServices.stream().filter(service -> {
            Class<?> clazz = service.getClass();
            return !clazz.isAnnotationPresent(SupportBank.class);
        }).findFirst().orElse(null));
    }

    private IWorkOrderDownloadFileService getDownloadService(String bank) {
        Optional<IWorkOrderDownloadFileService> first = downloadFileServices.stream().filter(service -> {
            Class<?> clazz = service.getClass();
            return clazz.isAnnotationPresent(SupportBank.class)
                    && clazz.getAnnotation(SupportBank.class).value() == BankEnum.valueOf(bank);
        }).findFirst();
        return first.orElseGet(() -> downloadFileServices.stream().filter(service -> {
            Class<?> clazz = service.getClass();
            return !clazz.isAnnotationPresent(SupportBank.class);
        }).findFirst().orElse(null));
    }

    private String convertChannelCategory(String channel) {
        Map<String, Map<String, Map<String, Object>>> workOrderConfig = configs.getWorkOrderConfig();
        Map<String, Map<String, Object>> customerToFundcore = workOrderConfig.get("fundcore_to_customer");
        Map<String, Object> channelConfig = customerToFundcore.get(channel);
        return channelConfig.get("channel").toString();
    }

    private String convertChannel(String channel) {
        Map<String, Map<String, Map<String, Object>>> workOrderConfig = configs.getWorkOrderConfig();
        Map<String, Map<String, Object>> customerToFundcore = workOrderConfig.get("customer_to_fundcore");
        Map<String, Object> channelConfig = customerToFundcore.get(channel);
        return channelConfig.get("channel").toString();
    }

    /**
     * 查询工单处理进度（供资方轮询，中原消金接口 4.3）
     * @param req
     * @return
     */
    public WorkOrderBaseResp<WorkOrderHandleResult> queryProgress(QueryProgressReq req) {
        // 查询工单信息
        WorkOrderInfoExample example = new WorkOrderInfoExample();
        WorkOrderInfoExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(req.getChannelWorkOrderNo())) {
            criteria.andChannelWorkOrderNoEqualTo(req.getChannelWorkOrderNo());
        } else if (StringUtils.isNotBlank(req.getWorkOrderNo())) {
            criteria.andWorkOrderNoEqualTo(req.getWorkOrderNo());
        } else {
            return WorkOrderBaseResp.error(400, "channelWorkOrderNo和workOrderNo至少传一个");
        }
        example.setOrderByClause("`updated_at` DESC");
        List<WorkOrderInfo> workOrderInfoList = workOrderInfoMapper.selectByExample(example);

        if (workOrderInfoList.isEmpty()) {
            return WorkOrderBaseResp.error(404, "工单不存在");
        }

        WorkOrderInfo workOrderInfo = workOrderInfoList.get(0);
        // 内部状态(INIT/PROCESSING/COMPLETED)→资方 sts 的映射由 fundgw 脚本层完成，此处仅判断是否完结
        boolean isCompleted = WorkOrderStatusEnum.COMPLETED.name().equals(workOrderInfo.getHandleStatus());

        // 查询跟进记录（仅取 operate_log 中 FINISHED 类型记录，按创建时间倒序取最新一条作为跟进详情）
        WorkOrderOperateLogExample logExample = new WorkOrderOperateLogExample();
        logExample.createCriteria()
                .andChannelWorkOrderNoEqualTo(workOrderInfo.getChannelWorkOrderNo())
                .andOperateTypeIn(List.of(
                        WorkOrderOparateEnum.FINISHED.name()));
        logExample.setOrderByClause("`created_at` DESC");
        List<WorkOrderOperateLog> operateLogs = workOrderOperateLogMapper.selectByExample(logExample);

        Optional<WorkOrderHandleResult.FollowRecord> followRecords = operateLogs.stream()
                .filter(opLog -> StringUtils.isNotBlank(opLog.getOperateInfo()))
                .map(opLog -> {
                    OperateInfo info = JSON.parseObject(opLog.getOperateInfo(), OperateInfo.class);
                    return WorkOrderHandleResult.FollowRecord.builder()
                            .followTime(DateUtil.format(opLog.getCreatedAt(), "yyyy-MM-dd HH:mm:ss"))
                            .followDetail(info.getHandleContent() != null ? info.getHandleContent() : "")
                            .build();
                }).findFirst();

        // 完结时从最新一条 FINISHED 记录取处理信息、和解结果（枚举名，码值由 fundgw 脚本层转换）及回传附件
        String handleContent = null;
        String settlementResult = null;
        String handleStatus = workOrderInfo.getHandleStatus();
        List<HandleResultReq.FileInfo> files = Collections.emptyList();
        if (isCompleted) {
            if (CollectionUtils.isNotEmpty(operateLogs)) {
                WorkOrderOperateLog opLog = operateLogs.get(0);
                if (StringUtils.isNotBlank(opLog.getOperateInfo())) {
                    OperateInfo info = JSON.parseObject(opLog.getOperateInfo(), OperateInfo.class);
                    handleContent = info.getHandleContent();
                    String handleMethod = info.getHandleMethod();
                    // 优先使用客服工单处理状态
                    handleStatus = info.getHandleStatus();
                    if (StringUtils.isNotBlank(handleMethod)) {
                        settlementResult = mapSettlementResult(workOrderInfo.getChannel(), handleMethod).name();
                    }
                    // 回传附件下载链接：每次按 operate_info.downloadFiles 元信息向资方上传服务重签 url，避免落库 url 过期
                    files = buildFilesWithUrl(info.getDownloadFiles(), workOrderInfo.getChannel());
                }
            }
            if (settlementResult == null) {
                settlementResult = SettlementResultEnum.UNKNOWN.name(); // 默认 UNKNOWN-未明，资方码值由 fundgw 脚本层转换
            }
            // 资方轮询查询即视为完结结果已送达：将本工单 FINISHED+INIT（此前推送资方失败）升级为 COMPLETED，
            // 按已成功通知处理，避免 handleResult 侧后续重复回传/重试。
            markFinishedNotified(operateLogs, workOrderInfo.getWorkOrderNo());
        }

        // 返回内部字段，资方字段映射(serno/bizNo/sts/finishTime/settlementResult 码值、files->下载URL)由 fundgw 脚本层完成
        WorkOrderHandleResult data = WorkOrderHandleResult.builder()
                .channel(workOrderInfo.getChannel())
                .workOrderNo(workOrderInfo.getWorkOrderNo())
                .channelWorkOrderNo(workOrderInfo.getChannelWorkOrderNo())
                .handleStatus(handleStatus)
                .handleContent(handleContent)
                .handleTime(isCompleted ? workOrderInfo.getFinishTime() : null)
                .settlementResult(settlementResult)
                .followRecords(followRecords.stream().toList())
                .files(files)
                .build();

        return WorkOrderBaseResp.success(data);
    }

    /**
     * 资方查询进度即视为完结结果已送达：把本工单 FINISHED+INIT（推送资方失败）的日志升级为 COMPLETED，
     * 按已成功通知处理，避免后续重复回传。按 workOrderNo 收敛，仅处理当前工单的完结日志。
     */
    private void markFinishedNotified(List<WorkOrderOperateLog> finishedLogs, String workOrderNo) {
        Date now = new Date();
        for (WorkOrderOperateLog operateLog : finishedLogs) {
            if (!WorkOrderStatusEnum.INIT.name().equals(operateLog.getOperateStatus())
                    || !matchesWorkOrderNo(operateLog, workOrderNo)) {
                continue;
            }
            WorkOrderOperateLog update = new WorkOrderOperateLog();
            update.setId(operateLog.getId());
            update.setOperateStatus(WorkOrderStatusEnum.COMPLETED.name());
            update.setUpdatedAt(now);
            workOrderOperateLogMapper.updateByPrimaryKeySelective(update);
            log.info("资方查询进度,完结日志由INIT升级为COMPLETED(视为已通知),operateLogId:{},workOrderNo:{}",
                    operateLog.getId(), workOrderNo);
        }
    }

    /**
     * 由 operate_info.downloadFiles 构建对资方回传的附件列表：
     * 仅含 fileName/originalFileName 与下载 url，不回传 bucket/folder。
     * url 不落库，按 channel 路由到资方上传服务即时重签，避免预签名过期。
     */
    private List<HandleResultReq.FileInfo> buildFilesWithUrl(List<HandleResultReq.FileInfo> downloadFiles, String channel) {
        if (CollectionUtils.isEmpty(downloadFiles)) {
            return Collections.emptyList();
        }
        IWorkOrderUploadFileService uploadService = getUploadService(channel);
        List<HandleResultReq.FileInfo> list = new ArrayList<>(downloadFiles.size());
        for (HandleResultReq.FileInfo meta : downloadFiles) {
            String url = uploadService == null ? null : uploadService.generateDownloadUrl(meta);
            HandleResultReq.FileInfo respFile = new HandleResultReq.FileInfo();
            respFile.setFileName(meta.getFileName());
            respFile.setOriginalFileName(meta.getOriginalFileName());
            Map<String, Object> extMap = new HashMap<>();
            extMap.put("url", url);
            respFile.setExtMap(extMap);
            list.add(respFile);
        }
        return list;
    }

    /**
     * 提取附件元信息（剔除 url 等时效字段），用于落 operate_info.downloadFiles 与 oss_info。
     */
    private List<HandleResultReq.FileInfo> buildFileMetaList(List<HandleResultReq.FileInfo> files) {
        if (CollectionUtils.isEmpty(files)) {
            return Collections.emptyList();
        }
        List<HandleResultReq.FileInfo> metaList = new ArrayList<>(files.size());
        for (HandleResultReq.FileInfo file : files) {
            HandleResultReq.FileInfo meta = new HandleResultReq.FileInfo();
            meta.setBucketName(file.getBucketName());
            meta.setFolderName(file.getFolderName());
            meta.setFileName(file.getFileName());
            meta.setOriginalFileName(file.getOriginalFileName());
            metaList.add(meta);
        }
        return metaList;
    }
}
