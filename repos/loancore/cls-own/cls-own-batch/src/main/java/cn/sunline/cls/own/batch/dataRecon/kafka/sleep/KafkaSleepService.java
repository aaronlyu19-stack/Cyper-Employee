package cn.sunline.cls.own.batch.dataRecon.kafka.sleep;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Service
public class KafkaSleepService implements IRandomSleep {
    private static final long MIN_WAIT_MILLI_SECS = 5L;

    @Autowired
    private LoanCoreAppConfig configs;

    @Override
    public void waitForRandomMilliSecs() throws InterruptedException {
        if (null != configs.getKafkaFundWallCfg().getKafkaFundWallSleepMillisecs() && configs.getKafkaFundWallCfg().getKafkaFundWallSleepMillisecs() > MIN_WAIT_MILLI_SECS) {
            TimeUnit.MILLISECONDS.sleep(ThreadLocalRandom.current().nextLong(MIN_WAIT_MILLI_SECS, configs.getKafkaFundWallCfg().getKafkaFundWallSleepMillisecs())); // sleep随机5-100ms确保均匀分片
        }
    }

}
