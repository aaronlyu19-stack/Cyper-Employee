package cn.sunline.cls.own.service.api.tfc;

import java.math.BigDecimal;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 减免接口
 * @author liruilin
 *
 */
public interface WaiveAble {
	Map<String, BigDecimal> getWaivedMap();
}
