package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.enums.ActionEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.util.LockUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.enums.ChangeLogProcessResultEnum;
import cn.caijiajia.customercenter.customer.po.*;
import cn.caijiajia.customercenter.customer.repository.CustomerChangeDetailRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerChangeLogRepo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import org.modelmapper.ModelMapper;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.function.Supplier;

/**
 * 客户变更记录快照服务
 *
 * @author 林选伟
 * @date 2024/5/2 14:08
 */
@Service
public class CustomerSnapshotService {

    // 存储当前线程的客户信息变更快照
    private static final ThreadLocal<CustomerSnapshotPo> snapshotLocal = new ThreadLocal<>();

    static final String AFTER_CHANGE_DATA_TYPE = "after_change";
    static final String BEFORE_CHANGE_DATA_TYPE = "before_change";

    @Resource(name = "commonThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor commonThreadPoolTaskExecutor;

    @Resource
    private CustomerChangeLogRepo changeLogRepo;

    @Resource
    private CustomerChangeDetailRepo changeDetailRepoRepo;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private ICustomerMainService mainInfoService;

    /**
     * 异步写入变更日志
     *
     * @param req 请求
     */
    public void asyncChangeLog(BaseReq req, ActionEnum action) {
        String requester = ParameterThreadLocal.getRequester();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        if (snapshot == null) {
            LogUtil.info("当前线程没有快照需要保存", "CustomerSnapshotService.asyncChangeLog", req);
            return;
        }
        commonThreadPoolTaskExecutor.execute(() -> saveChangeLog(req, action, null, null, requester, snapshot));
        clear();
    }

    /**
     * 异步写入变更日志
     *
     * @param req 请求
     */
    public void asyncChangeLog(BaseReq req, ActionEnum action, String operator, Exception e) {
        String requester = ParameterThreadLocal.getRequester();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        commonThreadPoolTaskExecutor.execute(() -> saveChangeLog(req, action, operator, e, requester, snapshot));
        clear();
    }

    /**
     * 执行业务逻辑，并记录变更日志
     *
     * @param supplier 业务逻辑
     * @param req      请求
     * @param action   变更动作
     * @param <T>      返回值类型
     * @return 返回值
     */
    public <T> T executeAndRecordLog(Supplier<T> supplier, BaseReq req, ActionEnum action) {
        try {
            if (supplier == null) {
                throw new IllegalArgumentException("操作不能为空");
            }
            return supplier.get();
        } finally {
            asyncChangeLog(req, action);
        }
    }

    /**
     * 执行业务逻辑，并记录变更日志
     *
     * @param <T>      返回值类型
     * @param supplier 业务逻辑
     * @param req      请求
     * @param action   变更动作
     * @param operator  操作人
     * @return 返回值
     */
    public <T> T executeWithLockAndRecordLog(Supplier<T> supplier, BaseReq req, ActionEnum action, String operator) {
        Exception exception = null;
        try {
            return LockUtil.createCustomerLock(supplier, req.getUid());
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            asyncChangeLog(req, action, operator, exception);
            // 刷新缓存
            mainInfoService.flashCache(req.getUid());
        }
    }

    /**
     * 初始化threadlocal的内容，注意这里CustomerSnapshotPo没有使用IoC管理
     */
    public void init() {
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        if (snapshot == null) {
            snapshot = new CustomerSnapshotPo();
            snapshot.setBefore(new CustomerTotalInfo());
            snapshot.setAfter(new CustomerTotalInfo());
            snapshotLocal.set(snapshot);
        }
    }

    /**
     * 清除当前状态快照。
     */
     public static void clear() {
        snapshotLocal.remove();
    }

    public void setBeforeMainInfo(CustomerMainInfo target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getBefore().setCustomerMainInfo(target);
    }

    public void setAfterMainInfo(CustomerMainInfo target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getAfter().setCustomerMainInfo(target);
    }

    public void setBeforeChannelInfo(CustomerChannelInfo target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getBefore().setCustomerChannelInfo(target);
    }

    public void setAfterChannelInfo(CustomerChannelInfo target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getAfter().setCustomerChannelInfo(target);
    }

    public void setBeforeContactInfo(List<CustomerContactInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getBefore().setContactList(target);
    }

    public void setAfterContactInfo(List<CustomerContactInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getAfter().setContactList(target);
    }

    /**
     * 添加修改后的工作信息
     *
     * @param target 新增的工作信息
     */
    public void addAfterWorkInfo(CustomerWorkInfo target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        List<CustomerWorkInfo> workList = snapshot.getAfter().getWorkList();
        if (workList == null) {
            snapshot.getAfter().setWorkList(new ArrayList<>());
            workList = snapshot.getAfter().getWorkList();
        }
        workList.add(target);
    }

    /**
     * 设置修改前的工作信息
     *
     * @param target 修改前的工作信息
     */
    public void setBeforeWorkInfo(List<CustomerWorkInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getBefore().setWorkList(target);
    }

    /**
     * 添加修改后的学历信息
     *
     * @param target 新增的学历信息
     */
    public void setAfterEducationInfo(CustomerEducationInfo target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getAfter().setCustomerEducationInfo(target);
    }

    /**
     * 设置修改前的学历信息
     *
     * @param target 修改前的学历信息
     */
    public void setBeforeEducationInfo(CustomerEducationInfo target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getBefore().setCustomerEducationInfo(target);
    }

    /**
     * 设置公司信息变更前内容
     *
     * @param target    变更前数据
     */
    public void setBeforeCompanyInfo(List<CustomerCompanyInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getBefore().setComanyList(target);
    }

    /**
     * 设置公司信息变更后内容
     *
     * @param target    变更后数据
     */
    public void setAfterCompanyInfo(List<CustomerCompanyInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getAfter().setComanyList(target);
    }

    /**
     * 设置房产信息变更前内容
     *
     * @param target    变更前数据
     */
    public void setBeforeHouseInfo(List<CustomerHouseInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getBefore().setHouseList(target);
    }

    /**
     * 设置公司信息变更后内容
     *
     * @param target    变更后数据
     */
    public void setAfterHouseInfo(List<CustomerHouseInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getAfter().setHouseList(target);
    }

    /**
     * 设置公积金信息变更前内容
     *
     * @param target    变更前数据
     */
    public void setBeforeHousingFundInfo(List<CustomerHousingFundInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getBefore().setHouseingFoundList(target);
    }

    /**
     * 设置公积金信息变更后内容
     *
     * @param target    变更后数据
     */
    public void setAfterHousingFundInfo(List<CustomerHousingFundInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getAfter().setHouseingFoundList(target);
    }


    /**
     * 设置保险信息变更前内容
     *
     * @param target    变更前数据
     */
    public void setBeforeInsuranceInfo(List<CustomerInsuranceInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getBefore().setInsuranceList(target);
    }

    /**
     * 设置保险信息变更后内容
     *
     * @param target    变更后数据
     */
    public void setAfterInsuranceInfo(List<CustomerInsuranceInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getAfter().setInsuranceList(target);
    }

    /**
     * 设置车辆信息变更前内容
     *
     * @param target    变更前数据
     */
    public void setBeforeVehicleInfo(List<CustomerVehicleInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getBefore().setVehicleList(target);
    }

    /**
     * 设置车辆信息变更后内容
     *
     * @param target    变更后数据
     */
    public void setAfterVehicleInfo(List<CustomerVehicleInfo> target) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.getAfter().setVehicleList(target);
    }

    /**
     * 设置识别信息
     * @param recognitionInfoJson   识别信息json
     */
    public void setRecognitionInfo(String recognitionInfoJson) {
        init();
        CustomerSnapshotPo snapshot = snapshotLocal.get();
        snapshot.setRecognitionInfoJson(recognitionInfoJson);
    }

    /**
     * 写入变更日志
     *
     * @param req      请求
     * @param action   变更动作
     * @param operator 操作人
     * @param e        异常
     */
    private void saveChangeLog(BaseReq req, ActionEnum action, String operator, Exception e, String requester, CustomerSnapshotPo snapshot) {
        CustomerChangeLog changeLog = new CustomerChangeLog();
        BeanUtil.copyProperties(req, changeLog);
        if (snapshot != null) {
            changeLog.setLastInfo(JSON.toJSONString(snapshot.getBefore()));
            changeLog.setCurrInfo(JSON.toJSONString(snapshot.getAfter()));
        }
        changeLog.setAction(action.getDesc());
        changeLog.setModifyBy(requester);
        changeLog.setOperator(operator);
        changeLog.setProcessResult(e == null ? ChangeLogProcessResultEnum.SUCCESS.name() : ChangeLogProcessResultEnum.ERROR.name());
        changeLog.setErrorMsg(e == null || e.getMessage() == null ? null : e.getMessage().length() > 200 ? e.getMessage().substring(0, 200) : e.getMessage());
        if (snapshot == null || snapshot.getBefore() == null || snapshot.getAfter() == null) {
            saveChangeLog(changeLog, null, null);
        } else {
            saveChangeLog(changeLog, snapshot.getBefore().getCustomerMainInfo(), snapshot.getAfter().getCustomerMainInfo());
        }
    }

    /**
     * 保存变更日志
     * @param changeLog         变更日志
     * @param mainInfoBefore    原客户主数据
     * @param mainInfoAfter     变更后客户主数据
     */
    public void saveChangeLog(CustomerChangeLog changeLog, CustomerMainInfo mainInfoBefore, CustomerMainInfo mainInfoAfter) {
        changeLogRepo.save(changeLog);
        CustomerChangeDetail customerChangeDetail = buildCustomerChangeDetail(mainInfoBefore, changeLog.getBizSerial(), BEFORE_CHANGE_DATA_TYPE);
        CustomerChangeDetail customerChangeDetailNew = buildCustomerChangeDetail(mainInfoAfter, changeLog.getBizSerial(), AFTER_CHANGE_DATA_TYPE);
        if (customerChangeDetailNew != null && !customerChangeDetailNew.equals(customerChangeDetail)) {
            customerChangeDetailNew.setId(null);
            changeDetailRepoRepo.save(customerChangeDetailNew);
        }
        if (customerChangeDetail != null && !customerChangeDetail.equals(customerChangeDetailNew)) {
            customerChangeDetail.setId(null);
            changeDetailRepoRepo.save(customerChangeDetail);
        }
    }

    /**
     * 根据客户基本信息、业务序列号和数据类型构建客户变更详情对象。
     * 此方法用于将客户基本信息的对象属性映射到客户变更详情对象中，并设置业务序列号和数据类型。
     *
     * @param mainInfo 客户基本信息对象，包含客户的基本属性。
     * @param bizSerial 业务序列号，用于标识具体的业务操作序列。
     * @param dataType 数据类型标识，用于区分不同的数据类型，如新增、修改等。
     * @return 返回构建好的客户变更详情对象，如果客户基本信息对象为空，则返回null。
     */
    private CustomerChangeDetail buildCustomerChangeDetail(CustomerMainInfo mainInfo, String bizSerial, String dataType) {
        if (mainInfo == null) {
            return null;
        }
        CustomerChangeDetail customerChangeDetail = new CustomerChangeDetail();
        modelMapper.map(mainInfo, customerChangeDetail);
        customerChangeDetail.setBizSerial(bizSerial);
        customerChangeDetail.setDataType(dataType);
        return customerChangeDetail;

    }


    /**
     * 根据用户ID获取快照
     * 本方法通过查询变更日志仓库，获取指定用户ID的所有变更记录。
     * 快照是用户状态在某个时间点的静态视图，通过查看这些变更记录，
     * 可以了解用户状态的演化过程。
     *
     * @param uid 用户唯一标识符。这是查询用户快照的关键标识，必须是有效的字符串。
     * @param from 查询变更记录的起始时间。
     * @param to 查询变更记录的结束时间。
     * @return 返回一个包含所有用户变更记录的列表。如果该用户没有变更记录，则列表为空。
     */
    public List<CustomerChangeLog> getCustomerChangeLogByUid(String uid, Date from, Date to) {
        return changeLogRepo.findAllSuccess(uid, from, to);
    }
}