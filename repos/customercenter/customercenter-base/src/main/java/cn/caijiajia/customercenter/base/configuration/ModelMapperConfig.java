package cn.caijiajia.customercenter.base.configuration;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 工具配置，利用反射快速完成类对象转换，比如PO和DTO之间的互转，简化代码
 *
 * @author 林选伟
 * @date 2024/04/29 19:15
 */
@Configuration
public class ModelMapperConfig {

    /**
     * 使用严格匹配模式注入ModelMapper
     *
     * @return modelMapper
     */
    @Bean
    @ConditionalOnMissingBean(ModelMapper.class)
    public ModelMapper getModelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setSkipNullEnabled(true);
        return mapper;
    }
}
