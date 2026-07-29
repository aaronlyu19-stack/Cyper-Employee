package cn.caijiajia.user.utils.doubleWriter;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 空跑比对工具
 */
@Slf4j
public class CheckUtils {

	/**
	 * 字符串列表比对
	 *
	 * @param caller caller
	 * @param l1     l1
	 * @param l2     l2
	 */
	public static void listStringCheck(String caller, List<String> l1, List<String> l2) {
		try {
			boolean l1Empty = (l1 == null || l1.isEmpty());
			boolean l2Empty = (l2 == null || l2.isEmpty());
			if (l1Empty != l2Empty) {
				log.info(caller + "空跑对比失败：{},{}", l1 != null ? JSONObject.toJSONString(l1) : null, l2!= null ? JSONObject.toJSONString(l2) : null);
				return;
			}
			if (l1Empty) {
				// 都为空
				return;
			}
			if (l1.size() != l2.size()) {
				log.info(caller + "空跑对比失败：{},{}", JSONObject.toJSONString(l1), JSONObject.toJSONString(l2));
				return;
			}
			List<String> l11 = new ArrayList<>(l1);
			List<String> l22 = new ArrayList<>(l2);
			l11.sort(String::compareTo);
			l22.sort(String::compareTo);
			if (l11.hashCode() != l22.hashCode()) {
				log.info(caller + "空跑对比失败：{},{}", JSONObject.toJSONString(l11), JSONObject.toJSONString(l22));
				return;
			}
		} catch (Exception e) {
			log.info(caller + "空跑对比失败", e);
		}
	}


	/**
	 * 对象字段空跑比对
	 *
	 * @param caller    caller
	 * @param o1        o1
	 * @param o2        o2
	 * @param fieldList fieldList
	 */
	public static void objectFieldCheck(String caller, Object o1, Object o2, List<String> fieldList) {
		try {
			boolean o1IsNull = (o1 == null);
			boolean o2IsNull = (o2 == null);
			if (o1IsNull != o2IsNull) {
				log.info(caller + "空跑对比失败：{},{}", o1!= null ? JSONObject.toJSONString(o1) : null, o2!= null ? JSONObject.toJSONString(o2) : null);
				return;
			}
			if (o1IsNull) {
				// 都为空
				return;
			}
			JSONObject o1JsonObject = JSONObject.parseObject(JSONObject.toJSONString(o1));
			JSONObject o2JsonObject = JSONObject.parseObject(JSONObject.toJSONString(o2));
			Map<String, Object> o1Map = new HashMap<>();
			Map<String, Object> o2Map = new HashMap<>();
			for (String key : fieldList) {
				o1Map.put(key, o1JsonObject.get(key));
				o2Map.put(key, o2JsonObject.get(key));
			}
			if (o1Map.hashCode() != o2Map.hashCode()) {
				log.info(caller + "空跑对比失败：{},{}", JSONObject.toJSONString(o1Map), JSONObject.toJSONString(o2Map));
				return;
			}
		} catch (Exception e) {
			log.info(caller + "空跑对比失败", e);
		}
	}

	/**
	 * 列表比对。
	 * @param caller caller
	 * @param l1 l1
	 * @param l2 l2
	 * @param orderByField orderByField
	 * @param fieldList fieldList
	 */
	public static void listCheck(String caller, List<?> l1, List<?> l2, String orderByField, List<String> fieldList) {
		try {
			boolean l1Empty = (l1 == null || l1.isEmpty());
			boolean l2Empty = (l2 == null || l2.isEmpty());
			if (l1Empty != l2Empty) {
				log.info(caller + "空跑对比失败：{},{}", l1!= null ? JSONObject.toJSONString(l1) : null, l2!= null ? JSONObject.toJSONString(l2) : null);
				return;
			}
			if (l1Empty) {
				// 都为空
				return;
			}
			if (l1.size() != l2.size()) {
				log.info(caller + "空跑对比失败：{},{}", JSONObject.toJSONString(l1), JSONObject.toJSONString(l2));
				return;
			}

			List<JSONObject> list1Json = l1.stream().map(o -> JSONObject.parseObject(JSONObject.toJSONString(o))).collect(Collectors.toList());
			List<JSONObject> list2Json = l2.stream().map(o -> JSONObject.parseObject(JSONObject.toJSONString(o))).collect(Collectors.toList());
			list1Json.sort(Comparator.comparing(o -> o.getString(orderByField)));
			list2Json.sort(Comparator.comparing(o -> o.getString(orderByField)));

			List<Map<String, Object>> listMap1 = new ArrayList<>();
			List<Map<String, Object>> listMap2 = new ArrayList<>();

			for (int i = 0; i < list1Json.size(); i++) {
				Map<String, Object> map1 = new HashMap<>();
				JSONObject json1 = list1Json.get(i);
				Map<String, Object> map2 = new HashMap<>();
				JSONObject json2 = list2Json.get(i);

				for (String key : fieldList) {
					map1.put(key, json1.get(key));
					map2.put(key, json2.get(key));
				}

				listMap1.add(map1);
				listMap2.add(map2);
			}

			if (listMap1.hashCode() != listMap2.hashCode()) {
				log.info(caller + "空跑对比失败：{},{}", JSONObject.toJSONString(listMap1), JSONObject.toJSONString(listMap2));
				return;
			}
		} catch (Exception e) {
			log.info(caller + "空跑对比失败", e);
		}
	}
}
