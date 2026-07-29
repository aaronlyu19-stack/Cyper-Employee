package cn.caijiajia.channelcore.components.common.datamigrate;

import cn.caijiajia.channelcore.components.common.datamigrate.bo.ClsDataMigrateExternalData;
import cn.caijiajia.channelcore.components.common.datamigrate.exception.DataMigrateException;
import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/1/6.
 */
@Service
public class DataMigrateService implements InitializingBean {

    private final Map<String, BaseDataMigrateService> dataMigrateServiceHashMap = Maps.newHashMap();

    @Autowired
    private List<BaseDataMigrateService> dataMigrateServices;

    @Override
    public void afterPropertiesSet() {
        for (BaseDataMigrateService dataMigrateService : dataMigrateServices) {
            dataMigrateServiceHashMap.put(dataMigrateService.getDataSource(), dataMigrateService);
        }
    }

    /**
     * 数据迁移
     *
     * @param clsDataMigrateExternalData clsDataMigrateExternalData
     */
    public void dataMigrate(ClsDataMigrateExternalData clsDataMigrateExternalData) {
        String datasource = clsDataMigrateExternalData.getDataSource();
        BaseDataMigrateService dataMigrateService = this.getDataMigrateService(datasource);
        dataMigrateService.syncDataToDb(clsDataMigrateExternalData);
    }

    /**
     * 匹配syncDataServices
     *
     * @param datasource
     * @return
     */
    private BaseDataMigrateService getDataMigrateService(String datasource) {
        BaseDataMigrateService dataMigrateService = dataMigrateServiceHashMap.get(datasource);
        if (dataMigrateService == null) {
            throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s datasource cant match dataMigrateService", datasource));
        }
        return dataMigrateService;
    }
}
