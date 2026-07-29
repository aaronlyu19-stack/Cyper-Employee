package cn.caijiajia.fundcore.service.fundcore.converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;

@Service
public class ConverterService {
    private DefaultConversionService conversionService=new DefaultConversionService();

    public  ConversionService getConversionService(){
        return conversionService;
    }

    @Autowired
    public void init(List<Converter> converters){
       converters.stream().forEach(conversionService::addConverter);
    }
}
