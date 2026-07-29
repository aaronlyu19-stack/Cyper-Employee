package cn.caijiajia.lendengine.lendcommonservice.service.input;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

@Service
public class InputKeysMysqlSalveService implements ApplicationContextAware {

	public static final String DATA_SOURCE_NAME = "dataSource1";

	private ApplicationContext applicationContext;



	@Override
	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
		this.applicationContext = applicationContext;
	}


	public <T> List<T> queryInputFormMysqlSave(String sql, Map<String, Object> queryParams, Class<T> clazz) {
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate((DataSource) applicationContext.getBean(DATA_SOURCE_NAME));
		return namedParameterJdbcTemplate.query(sql, queryParams, new BeanPropertyRowMapper<>(clazz));
	}

	/**
	 *
	 * @param sql
	 * @param queryParams
	 * @return
	 */
	public Map<String, Object> queryInputFormMysqlSave(String sql, Map<String, Object> queryParams) {
		NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate((DataSource) applicationContext.getBean(DATA_SOURCE_NAME));
		return namedParameterJdbcTemplate.queryForMap(sql, queryParams);
	}

}
