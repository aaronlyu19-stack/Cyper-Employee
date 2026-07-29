package cn.sunline.cls.param.service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;
import com.thoughtworks.xstream.mapper.MapperWrapper;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.confplus.starter.beans.AppConfigVersion;
import cn.caijiajia.confplus.starter.global.ConfVersionType;

@Component
public class ParameterConfplusPusher {

	/**
	 * 写死状态
	 */
	final String status_enabled = "ENABLED";
	/**
	 * 写死规则
	 */
	final String rule = "[\"default : 1\"]";
	/**
	 * 写死版本
	 */
	final Integer version = 1;
	
	@Value("${spring.application.name}")
	private String application;
	
	@Autowired
	private ConfClient confClient;//远程操作confplus类
	
	@Autowired
	private ParameterFacility parameterFacility;
	
	/**
     * xstream对象. xstream是线程安全的
     */
    private XStream xstream = new XStream(new DomDriver()) {
        // 目的是为了忽略不存在的字段，这种情况在参数结构变动经常发生
        @Override
        protected MapperWrapper wrapMapper(MapperWrapper next) {
            return new MapperWrapper(next) {
                @Override
                public boolean shouldSerializeMember(@SuppressWarnings("rawtypes") Class definedIn, String fieldName) {
                    return definedIn != Object.class ? super.shouldSerializeMember(definedIn, fieldName) : false;
                }

            };
        }
    };
	
	private String getKeyName(String clazz) {
		return clazz;
	}
	
	public void pushAllConfByCLass(String clazz) {
		List<AppConfigVersion> datas = new ArrayList<AppConfigVersion>();
		AppConfigVersion data = AppConfigVersion.builder().build();
		data.setType(ConfVersionType.MAP);
		data.setValue(parameterFacility.retrieveParameterObject(clazz));
		data.setVersion(version);//版本写死1，更新直接覆盖
		datas.add(data);
		confClient.saveAppConfig(application, getKeyName(clazz), rule, status_enabled, "", datas);
	}
	
	public void mergeProductParam(String key, String clazz, String content) {
		List<AppConfigVersion> datas = new ArrayList<AppConfigVersion>();
		AppConfigVersion data = AppConfigVersion.builder().build();
		data.setType(ConfVersionType.MAP);
        Map<String, Serializable> stringSerializableMap = parameterFacility.retrieveParameterObject(clazz);
        stringSerializableMap.put(key, (Serializable)xstream.fromXML(content));
        data.setValue(stringSerializableMap);
		data.setVersion(version);//版本写死1，更新直接覆盖
		datas.add(data);
		confClient.saveAppConfig(application, getKeyName(clazz), rule, status_enabled, "", datas);
	}
	
	public void delProductParam(String key, String clazz) {
        Map<String, Serializable> vaule = parameterFacility.retrieveParameterObject(clazz);
        vaule.remove(key);
//        if(vaule.keySet().size() == 0) {//最后一条配置,删除confplus该key配置
//            confClient.deleteConfigVersion(getKeyName(clazz), version, null);
//        }else {//非最后一条配置，则覆盖更新confplus
            List<AppConfigVersion> datas = new ArrayList<AppConfigVersion>();
            AppConfigVersion data = AppConfigVersion.builder().build();
            data.setType(ConfVersionType.MAP);
            data.setValue(vaule);
            data.setVersion(version);//版本写死1，更新直接覆盖
            datas.add(data);
            confClient.saveAppConfig(application, getKeyName(clazz), rule, status_enabled, "", datas);
//        }
	}
}
