package cn.caijiajia.payment.service.dao;

import cn.caijiajia.payment.repository.dto.TransShareLog;
import cn.caijiajia.payment.repository.dto.TransShareLogExample;
import cn.caijiajia.payment.repository.master.TransShareLogMapper;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooUserPayShareResultResp;
import cn.caijiajia.payment.util.DateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by huchaofeng on 2017/8/2.
 */
@Slf4j
@Service
public class TransShareLogService {

    @Autowired
    private TransShareLogMapper transShareLogMapper;

    public List<TransShareLog> getTransShareLogByPageSize(String channel, String dateStr, String status, int size, int offSet) {
        Date date = DateUtil.stringToDate(dateStr, "yyyy-MM-dd");
        return transShareLogMapper.selectTransShareLogByPageSize(channel, date, status, size, offSet);
    }


    public void updateTransShareLog(String transSerialNo, String status, BaoFooUserPayShareResultResp resp) {
        TransShareLogExample example = new TransShareLogExample();
        example.createCriteria().andTransSerialEqualTo(transSerialNo);
        List<TransShareLog> transShareLogList = transShareLogMapper.selectByExample(example);
        for (TransShareLog shareLog : transShareLogList){
            TransShareLog updateShareLog = new TransShareLog();
            updateShareLog.setId(shareLog.getId());
            updateShareLog.setShareStatus(status);
            if (resp != null) {
                updateShareLog.setThirdPartyResult(JSON.toJSONString(resp));
            }
            transShareLogMapper.updateByPrimaryKeySelective(updateShareLog);
        }
    }
}
