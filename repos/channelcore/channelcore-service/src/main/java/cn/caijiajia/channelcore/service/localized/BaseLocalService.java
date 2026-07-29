package cn.caijiajia.channelcore.service.localized;

import cn.caijiajia.channelcore.facade.ReflectionKit;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Method;

/**
 * @author xun.wang
 * @description BaseLocalService
 * @date 2020/7/15 2:28 下午
 */
@Slf4j
public abstract class BaseLocalService<T,Entity> {
//    @Autowired
    protected T baseMapper;

    private Class<T> mapperClass;
    private Class<Entity> entityClass;

    public BaseLocalService(){
        this.mapperClass=currentModelClass(0);
        this.entityClass=currentModelClass(1);
        String beanName=ReflectionKit.firstToLowerCase(this.mapperClass.getSimpleName());
        this.baseMapper= SpringContextHelper.getBean(beanName);
    }

    protected Class currentModelClass(int idx) {
        return ReflectionKit.getSuperClassGenericType(getClass(), idx);
    }

    public int insert(Entity record){
        int rs=0;
        try {
            Method method=mapperClass.getMethod("insert",entityClass);
            rs=(int)method.invoke(baseMapper,record);
            log.info("插入记录条数：{},时间是：{}",rs, System.currentTimeMillis());
        } catch (Exception e) {
            log.error("mapper:"+mapperClass.toGenericString()+" 没有insert方法或调用insert方法异常..",e);
        }
        return rs;
    }

    public int insertSelective(Entity record){
        int rs=0;
        try {
            Method method=mapperClass.getMethod("insertSelective",entityClass);
            rs=(int)method.invoke(baseMapper,record);
        } catch (Exception e) {
            log.error("mapper:"+mapperClass.toGenericString()+" 没有insertSelective方法或调用insertSelective方法异常..",e);
        }
        return rs;
    }

    public Entity selectByPrimaryKey(Long id){
        Entity entity=null;
        try {
            Method method=mapperClass.getMethod("selectByPrimaryKey",Long.class);
            Object result=method.invoke(baseMapper,id);
            if(null!=result){
                entity=(Entity)result;
            }
        } catch (Exception e) {
            log.error("mapper:"+mapperClass.toGenericString()+" 没有selectByPrimaryKey方法或调用selectByPrimaryKey方法异常..",e);
        }
        return entity;
    }
//    public int deleteByPrimaryKey(Long id){
//        int result=0;
//        try {
//            Method method=mapperClass.getMethod("deleteByPrimaryKey",Long.class);
//            result=(int)method.invoke(mapper,id);
//        } catch (Exception e) {
//            log.error("mapper:"+mapperClass.toGenericString()+" 没有deleteByPrimaryKey方法或调用deleteByPrimaryKey方法异常..",e);
//        }
//        return result;
//    }
    public int updateByPrimaryKeySelective(Entity record){
        int result=0;
        try {
            Method method=mapperClass.getMethod("updateByPrimaryKeySelective",entityClass);
            result=(int)method.invoke(baseMapper,record);
        } catch (Exception e) {
            log.error("mapper:"+mapperClass.toGenericString()+" 没有updateByPrimaryKeySelective方法或调用updateByPrimaryKeySelective方法异常..",e);
        }
        return result;
    }

    public int updateByPrimaryKey(Entity record){
        int result=0;
        try {
            Method method=mapperClass.getMethod("updateByPrimaryKey",entityClass);
            result=(int)method.invoke(baseMapper,record);
        } catch (Exception e) {
            log.error("mapper:"+mapperClass.toGenericString()+" 没有updateByPrimaryKey方法或调用updateByPrimaryKey方法异常..",e);
        }
        return result;
    }

}
