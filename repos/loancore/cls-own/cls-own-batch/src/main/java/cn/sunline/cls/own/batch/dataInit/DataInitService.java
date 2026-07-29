package cn.sunline.cls.own.batch.dataInit;

import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.own.batch.dataInit.bo.DataInitExternalData;
import cn.sunline.cls.own.batch.dataInit.impl.DataInitInterface;
import cn.sunline.cls.own.batch.datamigrate.bo.S3FilesBo;
import cn.sunline.cls.own.batch.datamigrate.impl.OssDataSyncService;
import cn.sunline.cls.own.batch.utils.SchedulerUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author zfl
 * @date 2023/5/30 20:21
 */
@Service
public class DataInitService implements InitializingBean {

    @Autowired
    private OssDataSyncService ossDataSyncService;

    @Autowired
    private Map<String, DataInitInterface> dataInitInterfaceMap;

    @Autowired
    private List<DataInitInterface> dataInitInterfaces;

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    private static final int DEFAULT_THREAD = 10;

    private static final int MAX_WAIT_TASK_COUNT = 500;

    private final Logger log = LoggerFactory.getLogger(getClass());

    public void run(DataInitExternalData dataInitExternalData){

        try {
            S3FilesBo s3FilesBo = ossDataSyncService.getOssFileList(dataInitExternalData.getTableName());
            if (Objects.isNull(s3FilesBo)) {
                return;
            }
            String fileds = dataInitExternalData.getFields();
            String[] split = fileds.split(",");
            String delimiter = s3FilesBo.getDelimiter();
            List<String> files = s3FilesBo.getFiles();

            Integer nThread = Objects.nonNull(dataInitExternalData.getnThread()) ? dataInitExternalData.getnThread() : DEFAULT_THREAD;
            SchedulerExt scheduler = this.getSchedulerExt(nThread);
            DataInitInterface dataInitInterface = dataInitInterfaceMap.get(dataInitExternalData.getDealWithImpl());
            try {
                for (String file : files) {
                    if (!isKeepInit()){
                        break;
                    }
                    SchedulerUtils.scheduler(scheduler, file, f -> {
                        List<Map<String, String>> fileData = ossDataSyncService.getS3FileData(delimiter, f, split);
                        for (Map<String, String> fileDatum : fileData) {
                            dataInitInterface.initData(fileDatum);
                        }
                    });
                }
            } finally {
                if (scheduler != null) {
                    scheduler.shutdown();
                    scheduler.awaitTermination();
                }
            }
        }catch (Exception e){
            log.error("data init error", e);
        }
    }

    /**
     * 构建异步调度对象
     *
     * @param nThread 线程数
     * @return SchedulerExt
     */
    private SchedulerExt getSchedulerExt(Integer nThread) {
        SchedulerExt scheduler = null;
        if (nThread > 0) {
            scheduler = new SchedulerExt(nThread, MAX_WAIT_TASK_COUNT);
        }
        return scheduler;
    }

    private boolean isKeepInit(){
        int startHour = loanCoreAppConfig.getDataInitConfig().getStartHour();
        int endHour = loanCoreAppConfig.getDataInitConfig().getEndHour();
        boolean initFlag = loanCoreAppConfig.getDataInitConfig().isInitFlag();
        log.info("isKeepInit startHour:{},endHour:{}", startHour, endHour);
        return KcDateUtils.getDateHour(new Date()) > startHour && KcDateUtils.getDateHour(new Date()) < endHour && initFlag;
    }


    @Override
    public void afterPropertiesSet() {
        for (DataInitInterface dataInitInterface : dataInitInterfaces) {
            dataInitInterfaceMap.put(dataInitInterface.getDealWithImpl(), dataInitInterface);
        }
    }
}
