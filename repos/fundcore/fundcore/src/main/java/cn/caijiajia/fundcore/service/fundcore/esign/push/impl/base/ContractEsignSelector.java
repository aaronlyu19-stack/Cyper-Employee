package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.DefaultEsignBaseBuilder;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.builder.BlankContractBuilder;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.builder.ContractBuilder;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 合同生成参数构造器
 *
 * @Author wangjingyuan
 * @Date 2019-09-25 13:37
 * @Version 1.0
 **/
@Slf4j
@Service
public class ContractEsignSelector {

    @Autowired
    private List<ContractBuilder> builders;
    @Autowired
    private BlankContractBuilder blankContractBuilder;

    @Autowired
    private DefaultEsignBaseBuilder defaultEsignBaseBuilder;

    /**
     * 获取参数构造器
     *
     * @param templateCode
     * @return
     */
    public ContractBuilder select(String templateCode, BankEnum bank) {
        return builders.stream().filter(builder -> {
            Class<?> clazz = builder.getClass();
            ESignTemplateCode templateAnno = AnnotationUtils.findAnnotation(clazz, ESignTemplateCode.class);
            SupportBank supportBankAnno = AnnotationUtils.findAnnotation(clazz, SupportBank.class);
            if (templateAnno != null && supportBankAnno != null) {
                if (Lists.newArrayList(templateAnno.value()).contains(templateCode)
                        && bank == supportBankAnno.value()) {
                    return true;
                }
            }
            return false;
        }).findFirst().orElseGet(() -> blankContractBuilder);
    }

    /**
     * 获取参数构造器
     *
     * @param templateCode
     * @return
     */
    public ContractBuilder selectBuilder(String templateCode) {
        return builders.stream().filter(builder -> {
            Class<?> clazz = builder.getClass();
            if (clazz.isAnnotationPresent(ESignTemplateCode.class)) {
                ESignTemplateCode templateAnno = clazz.getAnnotation(ESignTemplateCode.class);
                if (Lists.newArrayList(templateAnno.value()).contains(templateCode)) {
                    return true;
                }
            }
            return false;
        }).findFirst().orElseGet(() -> defaultEsignBaseBuilder);
    }
}
