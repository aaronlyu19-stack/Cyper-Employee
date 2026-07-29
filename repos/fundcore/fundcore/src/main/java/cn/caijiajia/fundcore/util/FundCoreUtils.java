package cn.caijiajia.fundcore.util;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.SpecificBank;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.util.ClassUtils;

import java.util.List;

public class FundCoreUtils {
    public static List <String> getBank(Object target) {
        Class <?> targetClass = ClassUtils.getUserClass(target);
        if (ClassUtils.isPrimitiveOrWrapper(targetClass)) {
            return Lists.newArrayList();
        }
        if (ClassUtils.isJavaLanguageInterface(targetClass)) {
            return Lists.newArrayList();
        }
        if (ClassUtils.isPrimitiveArray(targetClass)) {
            return Lists.newArrayList();
        }
        List <String> bankForAnnotation = getBankForAnnotation(targetClass);
        if (target instanceof SpecificBank) {
            bankForAnnotation.add(((SpecificBank) target).getBank());
        }
        return Lists.newArrayList(Sets.newHashSet(bankForAnnotation));
    }

    public static List <String> getBank(Object target, String name) {
        List <String> bank = getBank(target);
        String bankName = namedPrefix(target, name);
        try {
            bank.add(BankEnum.valueOf(bankName).toString());
        }catch (Exception e){

        }
        return Lists.newArrayList(Sets.newHashSet(bank));
    }

    private static List <String> getBankForAnnotation(Class target) {
        SupportBank annotation = AnnotationUtils.findAnnotation(target, SupportBank.class);
        if (annotation == null) {
            return Lists.newArrayList();
        }
        List <String> arrayList = Lists.newArrayList();
        arrayList.add(annotation.value().toString());
        if (annotation.supportBanks().length > 0) {
            for (BankEnum bankEnum : annotation.supportBanks()) {
                arrayList.add(bankEnum.toString());
            }
        }
        return arrayList;
    }


    public static String namedPrefix(Object target, String name) {
        Class <?> targetClass = ClassUtils.getUserClass(target.getClass());
        if (!targetClass.getSimpleName().equals(name) && targetClass.getSimpleName().contains(name)) {
            String simpleName = targetClass.getSimpleName();
            int i = simpleName.indexOf(name);
            if (i > 0) {
                return simpleName.substring(0, i).toUpperCase();
            }else {
                return null;
            }
        } else {
            return null;
        }
    }

    public static Runnable warpDb(Runnable runnable){
        String bank= DbKeyThreadlocalStore.getBankThreadLocal();
       return () -> {
           String oldBank=DbKeyThreadlocalStore.getBankThreadLocal();
           try{
            if(StringUtils.isNotBlank(bank)){
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
            }
               runnable.run();
           }finally {
               String bankThreadLocal = DbKeyThreadlocalStore.getBankThreadLocal();
               if(StringUtils.isNotBlank(bank)&&bankThreadLocal.equals(bank)){
                   DbKeyThreadlocalStore.setBankThreadLocal(oldBank);
               }
           }
       };
    }


    public static Runnable warpDb(Runnable runnable,String bank){
        return () -> {
            String oldBank=DbKeyThreadlocalStore.getBankThreadLocal();
            try{
                if(StringUtils.isNotBlank(bank)){
                    DbKeyThreadlocalStore.setBankThreadLocal(bank);
                }
                runnable.run();
            }finally {
                String bankThreadLocal = DbKeyThreadlocalStore.getBankThreadLocal();
                if(StringUtils.isNotBlank(bank)&&bankThreadLocal.equals(bank)){
                    DbKeyThreadlocalStore.setBankThreadLocal(oldBank);
                }
            }
        };
    }


}
