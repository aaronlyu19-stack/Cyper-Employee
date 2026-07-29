package cn.caijiajia.channelcore.service.utils;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CryptServiceUtilsFactoryImpl {
	//数禾标准文档 默认组
	public static final String DEFAULT_SYSTEM_GROUPLING = "default_Groupling";
	@Autowired
	private List<CryptServiceUtils> cryptServiceUtilss;
	@Value("#{${system.groupling}}")
	private Map<String,String> systemGroup ;
	/**
	 * <strong>路由对应的加解密处理器</strong>
	 * @param routeName {@link cn.caijiajia.channelcore.facade.Request.CryptServiceUtils#setGrouplingValue}
	 * @return
	 */
	public CryptServiceUtils findCryptService (String routeName) {
		CryptServiceUtils cryptService = null ;
		String routeKey = null ;
		String group = StringUtils.defaultIfBlank(systemGroup.get(routeName),
				systemGroup.get("default"));
		if (DEFAULT_SYSTEM_GROUPLING.equals(group)) {
			routeKey = DEFAULT_SYSTEM_GROUPLING ;
		} else {
			routeKey = routeName;
		} ;
		for (CryptServiceUtils cryptServiceUtils : cryptServiceUtilss) {
			if (routeKey.equals(cryptServiceUtils.setGrouplingValue())) {
				cryptService = cryptServiceUtils ;
				break ;
			} ;
		} ;
		return cryptService ;
	} ;
}
