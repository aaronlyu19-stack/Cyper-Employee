package cn.caijiajia.hbloandeal.service;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Auther: houjun
 * @Date: 2018/5/16 19:15
 * @Description:
 */
@Configuration
public class HbloandealModelMapperConfig {

    @Bean
    public ModelMapper getModelMapper() {
        ModelMapper mapper=new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        return mapper;
    }
}
