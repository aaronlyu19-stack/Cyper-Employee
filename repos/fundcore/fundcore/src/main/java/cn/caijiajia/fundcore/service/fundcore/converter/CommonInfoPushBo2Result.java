package cn.caijiajia.fundcore.service.fundcore.converter;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Service;

@Service
public class CommonInfoPushBo2Result  implements Converter<CommonInfoPushBo,CommonPushInfoResult>{
    @Override
    public CommonPushInfoResult convert(CommonInfoPushBo source) {
        String resultClass = source.getAttch("resultClass", String.class);
        if(StringUtils.isBlank(resultClass)){
            throw new CjjServerException(1001,"确实必要返回结果的类信息");
        }
        try {
            return source.getAttch("result",(Class<CommonPushInfoResult>) this.getClass().getClassLoader().loadClass(resultClass));
        } catch (ClassNotFoundException e) {
            throw new CjjServerException(1001,"类名不正确="+resultClass);
        }
    }
}
