package cn.caijiajia.customercenter.customer.configuration;


import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * customerMapper配置重设置
 *
 * @author 付晓飞
 * @date 2024/11/7 19:41
 */
@Component
public class CustomerMapperConfig implements InitializingBean {

    @Resource
    private ModelMapper modelMapper;

    @Override
    public void afterPropertiesSet() throws Exception {
        modelMapper.createTypeMap(CustomerMainInfo.class, CustomerMainDto.class)
                .addMappings(mapper -> mapper.skip(CustomerMainDto::setRealname));
    }
}
