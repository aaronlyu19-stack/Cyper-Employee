package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.common.constants.ReserveErrorCodeEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.sunline.cls.param.enums.ReserveStatus;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OfflineRepayReserveStoreService {
    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;

    public boolean reSuccess(String reserveNo) {
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andReserveNoEqualTo(reserveNo);
        OfflineRepayReserveProcess process = offlineRepayReserveProcessMapper.selectByExample(example).get(0);
        return process.getReserveStatus().equalsIgnoreCase(ReserveStatusEnum.RE_SUCCESS.name());
    }

    @Deprecated
    public boolean dockingSuccess(String offlineWorkNo) {
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andOfflineRepayWorkNoEqualTo(offlineWorkNo);
        List<OfflineRepayReserveProcess> processes = offlineRepayReserveProcessMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(processes)) {
            return false;
        }
        OfflineRepayReserveProcess process = processes.get(0);
        boolean result = process.getReserveStatus().equalsIgnoreCase(ReserveStatusEnum.DOCKING_SUCCESS.name())
                || process.getReserveStatus().equalsIgnoreCase(ReserveStatusEnum.RE_SUCCESS.name());
        if (process.getReserveStatus().equalsIgnoreCase(ReserveStatusEnum.DOCKING_SUCCESS.name())) {
            //更新通知状态
            updateStatus(process, ReserveStatusEnum.RE_SUCCESS, null, null);
        }
        return result;
    }

    /**
     * 禁止使用，2023-06-07
     * @param repayReserveProcess
     * @param statusEnum
     * @param errorCodeEnum
     * @param message
     * @param adjustWorkOrderNo
     */
    @Deprecated
    public void updateAdjust(OfflineRepayReserveProcess repayReserveProcess,
                             ReserveStatusEnum statusEnum,
                             ReserveErrorCodeEnum errorCodeEnum,
                             String message,
                             String adjustWorkOrderNo) {
        OfflineRepayReserveProcess process = updateField(repayReserveProcess, statusEnum, errorCodeEnum, message, adjustWorkOrderNo, null);
        offlineRepayReserveProcessMapper.updateByPrimaryKey(process);
    }

    /**
     * 禁止使用，2023-06-07
     * @param repayReserveProcess
     * @param statusEnum
     * @param errorCodeEnum
     * @param message
     * @param offlineWorkNo
     */
    @Deprecated
    public void updateOffline(OfflineRepayReserveProcess repayReserveProcess,
                              ReserveStatusEnum statusEnum,
                              ReserveErrorCodeEnum errorCodeEnum,
                              String message,
                              String offlineWorkNo) {
        OfflineRepayReserveProcess process = updateField(repayReserveProcess, statusEnum, errorCodeEnum, message, null, offlineWorkNo);
        offlineRepayReserveProcessMapper.updateByPrimaryKey(process);
    }

    /**
     * 禁止使用，2023-06-07
     * @param repayReserveProcess
     * @param statusEnum
     * @param errorCodeEnum
     * @param message
     * @return
     */
    @Deprecated
    public int updateStatus(OfflineRepayReserveProcess repayReserveProcess,
                            ReserveStatusEnum statusEnum,
                            ReserveErrorCodeEnum errorCodeEnum,
                            String message) {
        OfflineRepayReserveProcess process = updateField(repayReserveProcess, statusEnum, errorCodeEnum, message, null, null);
        return offlineRepayReserveProcessMapper.updateByPrimaryKey(process);
    }

    public void updateProcessById(OfflineRepayReserveProcess repayReserveProcess) {
        offlineRepayReserveProcessMapper.updateByPrimaryKeySelective(repayReserveProcess);
    }

    @Deprecated
    private OfflineRepayReserveProcess updateField(OfflineRepayReserveProcess repayReserveProcess,
                                                   ReserveStatusEnum statusEnum,
                                                   ReserveErrorCodeEnum errorCodeEnum,
                                                   String message,
                                                   String adjustWorkOrderNo,
                                                   String offlineWorkNo) {
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andReserveNoEqualTo(repayReserveProcess.getReserveNo());
        OfflineRepayReserveProcess process = offlineRepayReserveProcessMapper.selectByExampleWithBLOBs(example).get(0);
        if (statusEnum != null) {
            process.setReserveStatus(statusEnum.name());
            repayReserveProcess.setReserveStatus(statusEnum.name());
        }
        if (errorCodeEnum != null) {
            process.setErrorCode(errorCodeEnum.name());
            repayReserveProcess.setErrorCode(errorCodeEnum.name());
        }
        if (StringUtils.isNotBlank(message)) {
            process.setErrorMsg(message);
            repayReserveProcess.setErrorMsg(message);
        }
        if (StringUtils.isNotBlank(adjustWorkOrderNo)) {
            process.setAccountAdjustWorkNo(adjustWorkOrderNo);
            repayReserveProcess.setAccountAdjustWorkNo(adjustWorkOrderNo);
        }
        if (StringUtils.isNotBlank(offlineWorkNo)) {
            process.setOfflineRepayWorkNo(offlineWorkNo);
            repayReserveProcess.setOfflineRepayWorkNo(offlineWorkNo);
        }
        return process;
    }


    /**
     * 拉取uid状态='SYNC'的预约单
     *
     * @return
     */
    public List<OfflineRepayReserveProcess> selectOfflineRepayReserveProcessByUid(OfflineRepayReserveProcess bo) {
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria()
                .andUidEqualTo(bo.getUid())
                .andReserveStatusEqualTo(ReserveStatus.SYNC.name());
        return offlineRepayReserveProcessMapper.selectByExampleWithBLOBs(example);
    }

  /**
   * 查询预约单号信息
   * @param reserveNo
   * @return
   */
    public OfflineRepayReserveProcess getOfflineRepayReserveProcess(String reserveNo) {
      OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
      example.createCriteria().andReserveNoEqualTo(reserveNo);
      List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = offlineRepayReserveProcessMapper.selectByExample(example);
      return offlineRepayReserveProcesses.get(0);
    }

    /**
     * 查询预约单号信息
     * @param uid
     * @param workOrderNoList
     * @param status
     * @return
     */
    public List<OfflineRepayReserveProcess> queryOfflineRepayProcess(String uid, List<String> workOrderNoList, String status) {
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andUidEqualTo(uid).andOfflineRepayWorkNoIn(workOrderNoList).andReserveStatusEqualTo(status);
        return offlineRepayReserveProcessMapper.selectByExampleWithBLOBs(example);
    }

}
