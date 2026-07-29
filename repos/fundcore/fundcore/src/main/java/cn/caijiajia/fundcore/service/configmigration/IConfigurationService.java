package cn.caijiajia.fundcore.service.configmigration;

import org.apache.poi.ss.formula.functions.T;

public interface IConfigurationService {

    T getConfiguration(String key);


}
