package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 *
 * @author: gyk
 * @date: 2021/05/18
 * @describle:借款记录处理-告警用途
 **/
@Slf4j
@Service
public class LendAlarmRecordService {



    /** 借款第四步-借款提交-是否人脸识别*/
    public void sendConfirmFaceMetricsLogger(String uid,String bank,Integer version){
        try{
            Map<String,Object> result = Maps.newHashMap();
            result.put("uid",uid);
            result.put("bank",bank);
            result.put("version",version);
            MetricsLogger.logJson("lend_confirm_face_record",result);
        }catch (Exception e){
            log.info(String.format("uid{%s},bizKey:lend_confirm_face_record,借款第四步-借款提交-是否人脸识别发送异常",uid));
        }
    }


}
