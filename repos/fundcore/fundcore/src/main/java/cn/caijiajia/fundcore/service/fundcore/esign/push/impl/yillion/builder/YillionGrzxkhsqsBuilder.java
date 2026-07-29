package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.yillion.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 个人征信客户授权书
 *
 * @Author wangjingyuan
 * @Date 2020/5/18 2:53 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@ESignTemplateCode(value = {"ylyh_grzxkhsqs","ylyxbank_grzxkhsqs"})
public class YillionGrzxkhsqsBuilder extends YillionBaseBuilder {

    /**
     * @param lendTransBo
     * @param exts
     * @return
     */
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userIdNo",
                "signDay"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        return resources;
    }
}
