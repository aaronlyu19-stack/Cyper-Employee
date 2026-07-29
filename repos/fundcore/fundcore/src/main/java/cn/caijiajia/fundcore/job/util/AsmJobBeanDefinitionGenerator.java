package cn.caijiajia.fundcore.job.util;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.schedulerplus.client.JobInfo;
import io.netty.util.internal.PlatformDependent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.asm.AnnotationVisitor;
import org.springframework.asm.ClassWriter;
import org.springframework.asm.MethodVisitor;
import org.springframework.asm.Opcodes;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.lang.Nullable;
import org.springframework.util.ClassUtils;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.function.Consumer;

@Slf4j
public class AsmJobBeanDefinitionGenerator implements JobBeanDefinitionGenerator {
    JobURLClassLoader childClassLoader=new JobURLClassLoader(ClassUtils.getDefaultClassLoader());

    private  Integer CURRENT_JAVA_VERSION;

     {
         initVersion();

    }

    @Override
    public BeanDefinition generator(Class <?> supClass, String bank, Consumer<ClassWriter> classWriterConsumer) {
        String name = supClass.getName();
        try {
            ClassWriter classWriter=new ClassWriter(ClassWriter.COMPUTE_FRAMES);
            supClass.getConstructor(null);
            String newClassName =name+"."+bank.substring(0,1).toUpperCase()+bank.substring(1,bank.length()).toLowerCase()+supClass.getSimpleName() ;
            String newClassNameSlash = newClassName.replaceAll("\\.", "/");
            String nameSlash = name.replaceAll("\\.", "/");
            classWriter.visit(CURRENT_JAVA_VERSION, Opcodes.ACC_PUBLIC,newClassNameSlash,null,nameSlash,null);
            String jonInfoName = JobInfo.class.getName().replaceAll("\\.", "/");
            AnnotationVisitor annotationVisitor = classWriter.visitAnnotation("L"+jonInfoName+";",true);
            annotationVisitor.visitEnd();
            MethodVisitor mw = classWriter.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null,null);
            mw.visitVarInsn(Opcodes.ALOAD, 0);
            mw.visitMethodInsn(Opcodes.INVOKESPECIAL, nameSlash, "<init>", "()V");
            mw.visitInsn(Opcodes.RETURN);
            mw.visitMaxs(1, 1);
            mw.visitEnd();
            if(classWriterConsumer!=null){
                classWriterConsumer.accept(classWriter);
            }
            byte[] bytes = classWriter.toByteArray();
            Class <?> jobClass = childClassLoader.defineClass(null, bytes);
            BeanDefinition beanDefinition=new RootBeanDefinition(jobClass);
            return beanDefinition;
        } catch (Exception e) {
            throw new CjjClientException(1001,"该类必须存在无参构造器 class={}"+name);
        }
    }

    public  static class JobURLClassLoader extends URLClassLoader {

        private static final URL[] NO_URLS = new URL[0];

        private int classesDefinedCount = 0;

        public  JobURLClassLoader(@Nullable ClassLoader classLoader) {
            super(NO_URLS, classLoader);
        }

        int getClassesDefinedCount() {
            return this.classesDefinedCount;
        }

        public Class<?> defineClass(String name, byte[] bytes) {
            Class<?> clazz = super.defineClass(name, bytes, 0, bytes.length);
            this.classesDefinedCount++;
            return clazz;
        }
    }

    private void initVersion(){
        int i = PlatformDependent.javaVersion();
        switch (i){
            case 1:
                CURRENT_JAVA_VERSION= Opcodes.V1_1;
                return;
            case 2:
                CURRENT_JAVA_VERSION=Opcodes.V1_2;
                return;
            case 3:
                CURRENT_JAVA_VERSION=Opcodes.V1_3;
                return;
            case 4:
                CURRENT_JAVA_VERSION=Opcodes.V1_4;
                return;
            case 5:
                CURRENT_JAVA_VERSION=Opcodes.V1_5;
                return;
            case 6:
                CURRENT_JAVA_VERSION=Opcodes.V1_6;
                return;
            case 7:
                CURRENT_JAVA_VERSION=Opcodes.V1_7;
                return;
            case 8:
                CURRENT_JAVA_VERSION=Opcodes.V1_8;
                return;
            case 17:
                CURRENT_JAVA_VERSION=Opcodes.V17;
                return;
            default:
                throw new IllegalStateException();

        }
    }
}
