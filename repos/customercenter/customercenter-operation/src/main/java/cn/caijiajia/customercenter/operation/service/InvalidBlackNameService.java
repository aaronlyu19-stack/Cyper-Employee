package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.operation.constant.RedisKeyConstants;
import cn.caijiajia.customercenter.operation.repository.CustomerInvalidBlackNameRepository;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 功能描述：名字黑名单校服务
 *
 * @author 刘豪
 * @date 2024/5/27 15:50
 */
@Service
@Slf4j
public class InvalidBlackNameService {

    @Resource
    private RedisOperationHelper redisOperationHelper;

    @Resource
    private CustomerInvalidBlackNameRepository customerInvalidBlackNameRepository;


    /**
     * 检查提供的名字是否在黑名单中。
     * 如果名字为空或长度小于1，或者存在于黑名单中，则认为是不合法的。
     *
     * @param name 需要检查的名字
     * @return boolean 返回true表示名字合法，不在黑名单中；返回false表示名字不合法，存在于黑名单中。
     */
    public boolean isValidName(String name) {
        if (StringUtils.isBlank(name)) {
            return false;
        }
        List<String> allBlackName = getAllBlackName();
        return !allBlackName.contains(name);
    }

    /**
     * 获取所有黑名单的名字
     *
     * @return 黑名单的名字列表
     */
   public List<String> getAllBlackName() {
        String key = RedisKeyConstants.INVALID_BLACK_NAME;
        return redisOperationHelper.fetchAndCacheUseTypeReference(key,
                () -> customerInvalidBlackNameRepository.findAllBlackNames(),
                new TypeReference<List<String>>() {
                },
                null);
    }

}
