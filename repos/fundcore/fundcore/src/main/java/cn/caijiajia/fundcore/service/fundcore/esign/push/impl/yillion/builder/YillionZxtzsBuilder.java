package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.yillion.builder;

import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 赠险通知书
 *
 * @Author wangjingyuan
 * @Date 2020/6/1 10:07 上午
 * @Version 1.0
 **/
@Service
@ESignTemplateCode(value = "ylyh_zxtzs")
public class YillionZxtzsBuilder extends YillionBaseBuilder {

    @Override
    public Map<String, Object> build(String uid, String orderNo, Map<String, Object> exts) {
        return null;
    }
}
