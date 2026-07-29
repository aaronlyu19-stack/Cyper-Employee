package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogReq;
import cn.caijiajia.fundcore.domain.OperationLog;
import cn.caijiajia.fundcore.domain.OperationLogExample;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import cn.caijiajia.fundcore.mapper.OperationLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * @author MJC
 * @create 2021/8/12
 * @desc 统一日志 服务
 **/
@Service
public class OperationLogService extends BaseDbService {

    @Resource
    private OperationLogMapper operationLogMapper;

    /**
     * 保存日志记录
     * @param dto
     */
    public int saveLog(OperationLogDto dto) {
        OperationLog log = new OperationLog();
        log.setUid(dto.getUid());
        log.setActionType(dto.getBizType().name());
        log.setBeforeValue(dto.getBeforeValue());
        log.setAfterValue(dto.getValue());
        log.setOperationDate(new Date());
        log.setFund(dto.getFund());

        if(dto.getBizSerial()!=null){
            log.setBizSerial(dto.getBizSerial());
        }
        if(dto.getPropertyName()!=null){
            log.setRsv1(dto.getPropertyName());
        }
        if(dto.getDealType()!=null){
            log.setRsv2(dto.getDealType());
        }
        if (dto.getAssetId() != null) {
            log.setAssetId(dto.getAssetId());
        }
        if (dto.getRequestInfo() != null) {
            log.setRequestInfo(dto.getRequestInfo());
        }
        if(dto.getRsv1()!=null){
            log.setRsv1(dto.getRsv1());
        }
        if(dto.getRsv2()!=null){
            log.setRsv2(dto.getRsv2());
        }
        if(dto.getRsv3()!=null){
            log.setRsv3(dto.getRsv3());
        }
        return operationLogMapper.insertSelective(log);
    }

    public void updateOperationLogByBizSerial(OperationLogDto dto){
        OperationLogExample example = new OperationLogExample();
        initOperationLogExampleCriteria().apply(example).andBizSerialEqualTo(dto.getBizSerial()).andActionTypeEqualTo(dto.getBizType().name());
        example.setOrderByClause("id desc limit 1");
        OperationLog log = new OperationLog();
        log.setActionType(dto.getBizType().name());
        log.setBizSerial(dto.getBizSerial());
        log.setRsv2(dto.getDealType());
        operationLogMapper.updateByExampleSelective(log,example);
    }

    /**
     * 根据业务流水号获取操作日志
     * @param bizSerial 流水号
     * @param bizType 业务类型
     * @return 操作对象
     */
    public OperationLogDto getOperationLogByBizSerial(String bizSerial,String bizType) {
        OperationLogExample example = new OperationLogExample();
        initOperationLogExampleCriteria().apply(example).andBizSerialEqualTo(bizSerial).andActionTypeEqualTo(bizType);
        example.setOrderByClause("id desc limit 1");
        List<OperationLog> OperationLogs = operationLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(OperationLogs)) {
            return null;
        }
        return toDto(OperationLogs.get(0));
    }

    /**
     * 根据用户id获取操作日志
     * @param uid     uid
     * @param bizType 业务类型
     * @return
     */
    public OperationLogDto getOperationLog(String uid,String bizType) {
        OperationLogExample example = new OperationLogExample();
        initOperationLogExampleCriteria().apply(example).andUidEqualTo(uid).andActionTypeEqualTo(bizType);
        example.setOrderByClause("id desc limit 1");
        List<OperationLog> OperationLogs = operationLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(OperationLogs)) {
            return null;
        }

        return toDto(OperationLogs.get(0));
    }

    /**
     * 根据请求获取操作日志
     * @param operationLogReq 构建日志查询
     * @return OperationLogDto
     */
    public OperationLogDto getOperationLog(OperationLogReq operationLogReq) {
        if (operationLogReq.getUid() == null || operationLogReq.getBizType() == null) {
            return null;
        }

        OperationLogExample example = new OperationLogExample();
        OperationLogExample.Criteria criteria = initOperationLogExampleCriteria().apply(example)
                .andUidEqualTo(operationLogReq.getUid())
                .andActionTypeEqualTo(operationLogReq.getBizType());

        if (CollectionUtils.isEmpty(operationLogReq.getAfterValues())) {
            criteria.andAfterValueIn(operationLogReq.getAfterValues());
        }
        if (operationLogReq.getBizSerial() != null) {
            criteria.andBizSerialEqualTo(operationLogReq.getBizSerial());
        }
        if (operationLogReq.getGreaterThanOperationDate() != null) {
            criteria.andOperationDateGreaterThan(operationLogReq.getGreaterThanOperationDate());
        }
        if (operationLogReq.getLessThanOperationDate() != null) {
            criteria.andOperationDateLessThan(operationLogReq.getLessThanOperationDate());
        }

        example.setOrderByClause("id desc limit 1");
        List<OperationLog> OperationLogs = operationLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(OperationLogs)) {
            return null;
        }

        return toDto(OperationLogs.get(0));
    }

    public OperationLogDto getOperationLog(String uid,String bizType,Date operationDate) {
        OperationLogExample example = new OperationLogExample();
        initOperationLogExampleCriteria().apply(example).andUidEqualTo(uid).andActionTypeEqualTo(bizType).andOperationDateLessThanOrEqualTo(operationDate);
        example.setOrderByClause("id desc limit 1");
        List<OperationLog> OperationLogs = operationLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(OperationLogs)) {
            return null;
        }

        return toDto(OperationLogs.get(0));
    }

    private OperationLogDto toDto(OperationLog log) {
        return OperationLogDto.builder()
                .id(log.getId())
                .uid(log.getUid())
                .fund(log.getFund())
                .bizSerial(log.getBizSerial())
                .bizType(OperationLogBizTypeEnum.getEnum(log.getActionType()))
                .value(log.getAfterValue())
                .beforeValue(log.getBeforeValue())
                .dealType(log.getRsv2())
                .operationDate(log.getOperationDate())
                .build();
    }

}
