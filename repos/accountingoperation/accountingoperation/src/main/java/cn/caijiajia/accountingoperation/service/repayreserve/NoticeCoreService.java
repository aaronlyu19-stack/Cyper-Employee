package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.sunline.cls.param.enums.ReserveStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * @description: 通知核心
 * @author: xiajiyun
 * @createDate: 2021-07-06 4:13 下午
 */
@Service
@Slf4j
public class NoticeCoreService {

    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;

    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;

    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;


    public void process(ProcessContext<OfflineRepayReserveContext> processContext,
                        OfflineRepayReserveContext context) {
        OfflineRepayReserveProcess offlineRepayReserveProcess = offlineReserveQueryService.selectByPrimaryKey(context.getRepayReserveProcess().getId());
        noticeCore(offlineRepayReserveProcess, Constants.INNER_INVOKE);
    }

    /**
     * 通知核心
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void noticeCore(OfflineRepayReserveProcess reserveProcess, String invokeFlag){
        ReserveStatusEnum reserveStatusEnum = ReserveStatusEnum.valueOf(reserveProcess.getReserveStatus());
        Checker.checkBizFlow(reserveStatusEnum != null && reserveStatusEnum.isFinalStatus(),"通知核心状态错误");

        ReserveStatus reserveStatus = ReserveStatusConverter.convertLoanCoreStatus(reserveStatusEnum);
        OfflineReserveRepayReq offlineReserveRepayReq = new OfflineReserveRepayReq();
        offlineReserveRepayReq.setUid(reserveProcess.getUid());
        offlineReserveRepayReq.setReserveNo(reserveProcess.getReserveNo());
        offlineReserveRepayReq.setReserveStatus(reserveStatus.name());
        // 更新本地
        updateStatus(reserveProcess.getId(), reserveStatusEnum);
        // 通知核心
        offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(offlineReserveRepayReq, invokeFlag);
    }


    /**
     * 更新本地通知核心的状态
     *
     * @param id
     */
    private void updateStatus(Long id, ReserveStatusEnum reserveStatusEnum) {
        OfflineRepayReserveProcess record = new OfflineRepayReserveProcess();
        record.setNoticeStatus(Constants.SUCCESS);
        // 状态成功，清空错误信息字段
        if(ReserveStatusEnum.SUCCESS.name().equals(reserveStatusEnum.name())){
            record.setErrorCode("");
            record.setErrorMsg("");
            // 更新入账时间
            record.setEntryTime(new Date());
        }
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andIdEqualTo(id);
        offlineRepayReserveProcessMapper.updateByExampleSelective(record, example);
    }

}
