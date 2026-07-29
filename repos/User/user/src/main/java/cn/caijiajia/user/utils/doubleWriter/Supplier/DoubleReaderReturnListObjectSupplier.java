package cn.caijiajia.user.utils.doubleWriter.Supplier;

import java.util.List;

/**
 * 响应是listObject
 * @param <E> e
 */
public interface DoubleReaderReturnListObjectSupplier<E> {
	/**
	 * supplier
	 * @return List<E>
	 */
	List<E> supplier();
}
