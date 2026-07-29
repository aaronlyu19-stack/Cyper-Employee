package cn.caijiajia.user.utils;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Method;

/**
 * @author : zds
 * @date : 2023/7/9 下午 5:38
 */
@RunWith(MockitoJUnitRunner.class)
public class ConvertUtilTest {
	@Test
	public void test1(){
		ConvertUtils convertUtil = new ConvertUtils();
		Method[] declaredMethods = ConvertUtils.class.getDeclaredMethods();
		for (Method declaredMethod : declaredMethods) {
			if (declaredMethod.getName().contains("convert")) {
				declaredMethod.setAccessible(true);
				try {
					// 获取入参类型
					Class<?>[] parameterTypes = declaredMethod.getParameterTypes();
					// 获取入参类型的默认值
					Object[] objects = new Object[parameterTypes.length];
					for (int i = 0; i < parameterTypes.length; i++) {
						objects[i] = parameterTypes[i].newInstance();
					}
					declaredMethod.invoke(convertUtil, objects);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
	}
}
