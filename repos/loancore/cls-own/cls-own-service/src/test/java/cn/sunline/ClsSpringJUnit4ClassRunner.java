package cn.sunline;

import cn.caijiajia.framework.global.Env;
import cn.caijiajia.framework.util.EnvUtil;
import org.junit.runners.model.InitializationError;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;

public class ClsSpringJUnit4ClassRunner extends SpringJUnit4ClassRunner {


  public ClsSpringJUnit4ClassRunner(Class<?> clazz) throws InitializationError {
    super(clazz);
    try {
      Field env = ReflectionUtils.findField(EnvUtil.class, "env");
      env.setAccessible(true);
      env.set(new EnvUtil(), Env.local);
    }catch (Exception ex){

    }

  }
}
