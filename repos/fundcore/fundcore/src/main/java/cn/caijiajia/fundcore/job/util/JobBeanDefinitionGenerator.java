package cn.caijiajia.fundcore.job.util;

import org.springframework.asm.ClassWriter;
import org.springframework.beans.factory.config.BeanDefinition;

import java.util.function.Consumer;

public interface JobBeanDefinitionGenerator {
     BeanDefinition generator(Class<?> supClass, String bank, Consumer<ClassWriter> classWriterConsumer);

    default BeanDefinition generator(Class<?> supClass, String bank){
        return generator(supClass, bank, classWriter -> {
            return;
        });
    };

}
