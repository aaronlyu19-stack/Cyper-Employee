package cn.caijiajia.payment.service.repository.servicefeesynclog;

import cn.caijiajia.payment.repository.dto.TServiceFeeSyncLog;
import cn.caijiajia.payment.repository.master.TServiceFeeSyncLogMapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2019-08-08 17:08
 */
@Service
public class ServiceFeeSyncLogRepositoryImpl implements IServiceFeeSyncLogRepository {

    @Autowired
    private TServiceFeeSyncLogMapper serviceFeeSyncLogMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public ServiceFeeSyncLog getTodayLastLog() {
        TServiceFeeSyncLog serviceFeeSyncLog = serviceFeeSyncLogMapper.getTodayLastLog();
        if(Objects.isNull(serviceFeeSyncLog)){
            return null;
        }
        return modelMapper.map(serviceFeeSyncLog,ServiceFeeSyncLog.class);
    }

    @Override
    public void insertServiceFeeSyncLog(ServiceFeeSyncLog serviceFeeSyncLog) {
        TServiceFeeSyncLog tServiceFeeSyncLog = modelMapper.map(serviceFeeSyncLog,TServiceFeeSyncLog.class);
        serviceFeeSyncLogMapper.insertSelective(tServiceFeeSyncLog);
    }
}
