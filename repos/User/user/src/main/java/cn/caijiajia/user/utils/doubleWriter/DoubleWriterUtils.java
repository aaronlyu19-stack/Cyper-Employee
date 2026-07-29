package cn.caijiajia.user.utils.doubleWriter;

import cn.caijiajia.user.utils.doubleWriter.Supplier.DoubleWriterNoResultSupplier;
import cn.caijiajia.user.utils.doubleWriter.Supplier.DoubleWriterReturnIntSupplier;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * 双写工具类
 */
@Slf4j
public class DoubleWriterUtils {

	/**
	 * 无返回值的双写
	 *
	 * @param caller       调用方
	 * @param doubleSwitch 双写开关
	 * @param oldSupplier  老逻辑
	 * @param newSupplier  新逻辑
	 */
	public static void doubleWriterNoReturn(String caller, Integer doubleSwitch, DoubleWriterNoResultSupplier oldSupplier, DoubleWriterNoResultSupplier newSupplier) {
		if (Objects.equals(doubleSwitch, 0)) {
			log.info("[双写控制]" + caller + ":走老逻辑");
			oldSupplier.supplier();
		} else if (Objects.equals(doubleSwitch, 2)) {
			log.info("[双写控制]" + caller + ":走双写逻辑");
			oldSupplier.supplier();

			try {
				newSupplier.supplier();
			}catch (Exception e){
				log.info("[双写控制]" + caller + ":新逻辑执行失败", e);
			}

		} else {
			log.info("[双写控制]" + caller + ":走新逻辑");
			newSupplier.supplier();
		}
	}


	/**
	 * 返回int的双写
	 *
	 * @param caller       调用方
	 * @param doubleSwitch 双写开关
	 * @param oldSupplier  老逻辑
	 * @param newSupplier  新逻辑
	 * @return    int
	 */
	public static int doubleWriterReturnInt(String caller, Integer doubleSwitch, DoubleWriterReturnIntSupplier oldSupplier, DoubleWriterReturnIntSupplier newSupplier) {
		if (Objects.equals(doubleSwitch, 0)) {
			log.info("[双写控制]" + caller + ":走老逻辑");
			return oldSupplier.supplier();
		} else if (Objects.equals(doubleSwitch, 2)) {
			log.info("[双写控制]" + caller + ":走双写逻辑");
			int supplier = oldSupplier.supplier();

			try {
				newSupplier.supplier();
			}catch (Exception e){
				log.info("[双写控制]" + caller + ":新逻辑执行失败", e);
			}

			return supplier;
		} else {
			log.info("[双写控制]" + caller + ":走新逻辑");
			return newSupplier.supplier();
		}
	}

}
