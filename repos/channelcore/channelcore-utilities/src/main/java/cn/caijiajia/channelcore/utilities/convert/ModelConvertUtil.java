package cn.caijiajia.channelcore.utilities.convert;

import org.dozer.DozerBeanMapper;
import org.dozer.Mapper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;


/**
 * PO->VO转换工具类,采用dozer工具 dozer:javabean之间属性相互copy的利器, dozer能完成以下自动转换:
 * 原生类型,String互相转换 list-list(NX) set-list(NX) array-array
 * 会进行属性深拷贝
 * @author xun.wang
 * @version 1.0
 */
public class ModelConvertUtil {
	private final static Mapper mapping= new DozerBeanMapper();

	/**
	 * 实例之间属性copy
	 * 
	 * @param src
	 * @param dest
	 */
	public static void copyProperties(Object src, Object dest) {
		if (src == null || dest == null)
			return;
		mapping.map(src, dest);
	}

	/**
	 * 复制并产生一个新的对象,从src中复制同名属性值,以clazz作为构造器产生实例
	 * (B)cloneBean(new A(),B.class)
	 * @param <T>
	 * @param clazz
	 * @param src
	 * @return Object
	 */
	public static <T> T cloneBean(Object src, Class<T> clazz) {

		if (src == null || clazz == null)
			return null;
		return (T)mapping.map(src, clazz);
	}

	/**
	 * VO与PO集合之间的相互转换
	 * cloneCollection(new HashSet<Po>,ArrayList.class,Vo.class)
	 * @param <T>
	 * @param src
	 * @param target
	 * @param cls
	 * @return
	 */
	public static <T,R> Collection<T> cloneCollection(Collection<R> src, Class<T> target,
			Class<T> cls) {
		if (src == null || target == null || cls == null)
			return null;
		Collection<T> data = null;
		try {
			data = (Collection<T>) target.newInstance();
		} catch (InstantiationException e) {
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			e.printStackTrace();
		}
		Iterator it = src.iterator();
		while (it.hasNext()) {
			data.add(ModelConvertUtil.cloneBean(it.next(), cls));
		}
		return data;
	}
	public static <T,R> List<T> cloneList(List<R> src,Class<T> cls) {
		if (src == null || cls == null)
			return null;
		List<T> data = new ArrayList<T>();
		
		Iterator it = src.iterator();
		while (it.hasNext()) {
			data.add(ModelConvertUtil.cloneBean(it.next(), cls));
		}
		return data;
	}

}
