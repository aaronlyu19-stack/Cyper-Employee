package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.builder;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 空构建器
 *
 * @Author wangjingyuan
 * @Date 2019-09-25 13:44
 * @Version 1.0
 **/
@Slf4j
@Service
public class BlankContractBuilder implements ContractBuilder {

    @Override
    public Map<String, Object> build(String uid, String orderNo, Map<String, Object> exts) {
        return null;
    }
}
