package cn.caijiajia.fundcore.job.listener;

import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.util.AsmJobBeanDefinitionGenerator;
import cn.caijiajia.fundcore.job.util.JobBeanDefinitionGenerator;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundrecon.job.base.FundReconBaseJobExecutor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.asm.ClassWriter;
import org.springframework.asm.MethodVisitor;
import org.springframework.asm.Opcodes;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanNameGenerator;
import org.springframework.beans.factory.support.DefaultBeanNameGenerator;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class JobAutoLoadListener implements BeanFactoryPostProcessor, EnvironmentAware {
    private static final Bindable<String[]> FUND_LIST = Bindable.of(String[].class);

    private JobBeanDefinitionGenerator beanDefinitionGenerator = new AsmJobBeanDefinitionGenerator();

    private Environment environment;


    private List<String> autoLoad(DefaultListableBeanFactory beanRegistry, List<String> banks) {
        List<String> loadBeanName = Lists.newArrayList();
        BeanNameGenerator beanNameGenerator = new DefaultBeanNameGenerator();
        //这个将导致类提前被在bean的提前初始化小心使用
        Map<String, Object> beansWithAnnotation = beanRegistry.getBeansWithAnnotation(AutoGenerate.class);
        beansWithAnnotation.forEach((name, value) -> {
            if (value instanceof JobExecutor) {
                for (String bank : banks) {
                    BeanDefinition generator = null;
                    if ((value instanceof FundcoreJobExecutor ||
                            value instanceof FundReconBaseJobExecutor)
                            && value.getClass().getAnnotation(AutoGenerate.class).autoDateSource()) {
                        generator = beanDefinitionGenerator.generator(value.getClass(), bank, writer -> writeDateSource(writer, bank));
                    } else {
                        generator = beanDefinitionGenerator.generator(value.getClass(), bank);
                    }

                    String beanName = beanNameGenerator.generateBeanName(generator, beanRegistry);
                    beanRegistry.registerBeanDefinition(beanName, generator);
                    loadBeanName.add(beanName);
                }
            } else {
                log.warn("{} is not JobExecutor class{}", name, value.getClass().getName());
            }
            beanRegistry.destroySingleton(name);

            if (!value.getClass().isAnnotationPresent(JobInfo.class)) {
                beanRegistry.removeBeanDefinition(name);
            }
        });
        //这里删除掉对象
        return loadBeanName;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        String[] split = environment.getProperty("caijiajia.db.routing.initKeys").split(",");
        List<String> list = Lists.newArrayList(split);
        if (CollectionUtils.isNotEmpty(list)) {
            List<String> list1 = autoLoad((DefaultListableBeanFactory) beanFactory, list);
            log.info("auto bean name={}", list1);
        }
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    private void writeDateSource(ClassWriter classWriter, String bank) {
        String bankClass = BankEnum.class.getName();
        String bankPath = bankClass.replaceAll("\\.", "/");
        String dbName = DbKeyThreadlocalStore.class.getName();
        MethodVisitor analysisDbKey = classWriter.visitMethod(Opcodes.ACC_PROTECTED, "analysisDbKey", "(Ljava/lang/String;)Ljava/lang/String;", null, null);
        analysisDbKey.visitFieldInsn(Opcodes.GETSTATIC, bankPath, bank, "L" + bankPath + ";");
        analysisDbKey.visitMethodInsn(Opcodes.INVOKEVIRTUAL, bankPath, "name", "()Ljava/lang/String;", false);
        analysisDbKey.visitMethodInsn(Opcodes.INVOKESTATIC, dbName.replaceAll("\\.", "/"), "setBankThreadLocal", "(Ljava/lang/String;)V", false);
        analysisDbKey.visitVarInsn(Opcodes.ALOAD, 1);
        analysisDbKey.visitInsn(Opcodes.ARETURN);
        analysisDbKey.visitMaxs(1, 2);
        analysisDbKey.visitEnd();
    }
}
