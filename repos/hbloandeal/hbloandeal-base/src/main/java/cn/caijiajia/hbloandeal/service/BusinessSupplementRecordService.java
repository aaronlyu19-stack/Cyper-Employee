package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BusinessSupplementRecord;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 *
 * @author: gyk
 * @date: 2021/01/27
 * @describle:借款3.0业务补件记录处理
 **/
@Slf4j
@Service
public class BusinessSupplementRecordService {

    @Autowired
    private LendV2CacheService cacheService;

    /** 初始化*/
    public BusinessSupplementRecord initRecord(PreLendV2Req req){
        try{
            BusinessSupplementRecord record = new BusinessSupplementRecord();
            record.setLoanLifeToken(req.getLoanLifeToken());
            record.setReqId(ParameterThreadLocal.getRequestId());
            //获取轻重标识
            record.setAccountType(cacheService.getAccountType(req.getLoanLifeToken()));
            return record;
        }catch (Exception e){
            log.info(String.format("uid{%s},reqId{%s},借款3.0业务补件记录处理-初始化异常",req.getUid(),ParameterThreadLocal.getRequestId()));
        }
        return new BusinessSupplementRecord();
    }

    /** 获取流程记录*/
    public BusinessSupplementRecord queryRecord(){
        try{
            return cacheService.queryCacheBusinessSupplementRecord(ParameterThreadLocal.getRequestId());
        }catch (Exception e){
            log.info(String.format("reqId{%s},借款3.0业务补件记录处理-获取流程记录异常",ParameterThreadLocal.getRequestId()));
        }
        return new BusinessSupplementRecord();
    }

    /** 存储流程记录*/
    public void storageRecord(BusinessSupplementRecord record){
        try {
            cacheService.cacheBusinessSupplementRecord(ParameterThreadLocal.getRequestId(),record);
        }catch (Exception e){
            log.info(String.format("reqId{%s},借款3.0业务补件记录处理-存储流程记录异常",ParameterThreadLocal.getRequestId()));
        }
    }

    /** 记录金额上下限、分期范围、还款方式范围*/


    /** 发送*/
    public void sendMetricsLogger(BusinessSupplementRecord record){
        try{
            record.setCreatedAt(DateUtil.convert2Str(new Date(),DateUtil.NYRSFM));
            record.setUpdatedAt(DateUtil.convert2Str(new Date(),DateUtil.NYRSFM));
            MetricsLogger.logJson("business_supplement_record",record);
        }catch (Exception e){
            log.info(String.format("uid{%s},reqId{%s},借款3.0业务补件记录处理发送异常",record.getUid(),ParameterThreadLocal.getRequestId()));
        }
    }


}
