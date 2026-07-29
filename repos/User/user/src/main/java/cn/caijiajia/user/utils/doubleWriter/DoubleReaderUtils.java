package cn.caijiajia.user.utils.doubleWriter;

import cn.caijiajia.user.utils.doubleWriter.Supplier.*;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;

/**
 * DoubleReaderUtils
 */
@Slf4j
public class DoubleReaderUtils {
	/**
	 * 双读空跑（返回list对象）
	 *
	 * @param caller         调用放
	 * @param checkSwitch    开关
	 * @param oldQuery       老查询
	 * @param newQuery       新查询
	 * @param orderFiled     排序字段
	 * @param checkFiledList 比对字段
	 * @param <E>            e
	 * @return 响应
	 */
	public static <E> List<E> doubleReaderReturnListObject(String caller
			, Integer checkSwitch
			, DoubleReaderReturnListObjectSupplier<E> oldQuery
			, DoubleReaderReturnListObjectSupplier<E> newQuery
			, String orderFiled
			, List<String> checkFiledList) {

		if (Objects.equals(checkSwitch, 0)) {
			log.info("[空跑控制]" + caller + ":走老逻辑");
			return oldQuery.supplier();
		} else if (Objects.equals(checkSwitch, 2)) {
			log.info("[空跑控制]" + caller + ":走空跑逻辑");
			List<E> oldResult = oldQuery.supplier();
			List<E> newResult = null;
			try {
				newResult = newQuery.supplier();
			} catch (Exception e) {
				log.info("[空跑控制]" + caller + ":新逻辑执行失败", e);
			}
			CheckUtils.listCheck(caller, oldResult, newResult, orderFiled, checkFiledList);
			return oldResult;
		} else {
			log.info("[空跑控制]" + caller + ":走新逻辑");
			return newQuery.supplier();
		}
	}

	/**
	 * 双读空跑（返回list String）
	 *
	 * @param caller      调用放
	 * @param checkSwitch 开关
	 * @param oldQuery    老查询
	 * @param newQuery    新查询
	 * @return 响应
	 */
	public static List<String> doubleReaderReturnListString(String caller
			, Integer checkSwitch
			, DoubleReaderReturnListStringSupplier oldQuery
			, DoubleReaderReturnListStringSupplier newQuery
	) {

		if (Objects.equals(checkSwitch, 0)) {
			log.info("[空跑控制]" + caller + ":走老逻辑");
			return oldQuery.supplier();
		} else if (Objects.equals(checkSwitch, 2)) {
			log.info("[空跑控制]" + caller + ":走空跑逻辑");
			List<String> oldResult = oldQuery.supplier();
			List<String> newResult = null;

			try {
				newResult = newQuery.supplier();
			} catch (Exception e) {
				log.info("[空跑控制]" + caller + ":新逻辑执行失败", e);
			}

			CheckUtils.listStringCheck(caller, oldResult, newResult);
			return oldResult;
		} else {
			log.info("[空跑控制]" + caller + ":走新逻辑");
			return newQuery.supplier();
		}
	}


	/**
	 * 双读空跑（返回对象）
	 *
	 * @param caller         调用放
	 * @param checkSwitch    开关
	 * @param oldQuery       老查询
	 * @param newQuery       新查询
	 * @param checkFiledList 比对字段
	 * @param <E>            e
	 * @return 响应
	 */
	public static <E> E doubleReaderReturnObject(String caller
			, Integer checkSwitch
			, DoubleReaderReturnObjectSupplier<E> oldQuery
			, DoubleReaderReturnObjectSupplier<E> newQuery
			, List<String> checkFiledList) {

		if (Objects.equals(checkSwitch, 0)) {
			log.info("[空跑控制]" + caller + ":走老逻辑");
			return oldQuery.supplier();
		} else if (Objects.equals(checkSwitch, 2)) {
			log.info("[空跑控制]" + caller + ":走空跑逻辑");
			E oldResult = oldQuery.supplier();
			E newResult = null;

			try {
				newResult = newQuery.supplier();
			} catch (Exception e) {
				log.info("[空跑控制]" + caller + ":新逻辑执行失败", e);
			}

			CheckUtils.objectFieldCheck(caller, oldResult, newResult, checkFiledList);
			return oldResult;
		} else {
			log.info("[空跑控制]" + caller + ":走新逻辑");
			return newQuery.supplier();
		}
	}

	/**
	 * 双读空跑（返回boolean）
	 *
	 * @param caller      调用放
	 * @param checkSwitch 开关
	 * @param oldQuery    老查询
	 * @param newQuery    新查询
	 * @return 响应
	 */
	public static boolean doubleReaderReturnBoolean(String caller
			, Integer checkSwitch
			, DoubleReaderReturnBooleanSupplier oldQuery
			, DoubleReaderReturnBooleanSupplier newQuery
	) {

		if (Objects.equals(checkSwitch, 0)) {
			log.info("[空跑控制]" + caller + ":走老逻辑");
			return oldQuery.supplier();
		} else if (Objects.equals(checkSwitch, 2)) {
			log.info("[空跑控制]" + caller + ":走空跑逻辑");
			boolean oldResult = oldQuery.supplier();
			boolean newResult = false;

			try {
				newResult = newQuery.supplier();
			} catch (Exception e) {
				log.info("[空跑控制]" + caller + ":新逻辑执行失败", e);
			}

			if (oldResult != newResult) {
				log.info(caller + "空跑对比失败：{},{}", oldResult, newResult);
			}
			return oldResult;
		} else {
			log.info("[空跑控制]" + caller + ":走新逻辑");
			return newQuery.supplier();
		}
	}

	/**
	 * 双读空跑（返回 int）
	 *
	 * @param caller      调用方
	 * @param checkSwitch 开关
	 * @param oldQuery    老查询
	 * @param newQuery    新查询
	 * @return 响应
	 */
	public static int doubleReaderReturnInt(String caller
			, Integer checkSwitch
			, DoubleReaderReturnIntSupplier oldQuery
			, DoubleReaderReturnIntSupplier newQuery
	) {

		if (Objects.equals(checkSwitch, 0)) {
			log.info("[空跑控制]" + caller + ":走老逻辑");
			return oldQuery.supplier();
		} else if (Objects.equals(checkSwitch, 2)) {
			log.info("[空跑控制]" + caller + ":走空跑逻辑");
			int oldResult = oldQuery.supplier();
			int newResult = 0;
			try {
				newResult = newQuery.supplier();
			} catch (Exception e) {
				log.info("[空跑控制]" + caller + ":新逻辑执行失败", e);
			}

			if (oldResult != newResult) {
				log.info(caller + "空跑对比失败：{},{}", oldResult, newResult);
			}
			return oldResult;
		} else {
			log.info("[空跑控制]" + caller + ":走新逻辑");
			return newQuery.supplier();
		}
	}


	/**
	 * 双读空跑（返回String）
	 *
	 * @param caller      调用放
	 * @param checkSwitch 开关
	 * @param oldQuery    老查询
	 * @param newQuery    新查询
	 * @return 响应
	 */
	public static String doubleReaderReturnString(String caller
			, Integer checkSwitch
			, DoubleReaderReturnStringSupplier oldQuery
			, DoubleReaderReturnStringSupplier newQuery
	) {

		if (Objects.equals(checkSwitch, 0)) {
			log.info("[空跑控制]" + caller + ":走老逻辑");
			return oldQuery.supplier();
		} else if (Objects.equals(checkSwitch, 2)) {
			log.info("[空跑控制]" + caller + ":走空跑逻辑");
			String oldResult = oldQuery.supplier();
			String newResult = null;
			try {
				newResult = newQuery.supplier();
			} catch (Exception e) {
				log.info("[空跑控制]" + caller + ":新逻辑执行失败", e);
			}
			if (!Objects.equals(oldResult, newResult)) {
				log.info(caller + "空跑对比失败：{},{}", oldResult, newResult);
			}
			return oldResult;
		} else {
			log.info("[空跑控制]" + caller + ":走新逻辑");
			return newQuery.supplier();
		}
	}

}
