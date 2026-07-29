package cn.caijiajia.fundcore.service.fundcore.converter;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPrePushGwBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.service.fundcore.infopush.CommonPushGwService.*;
@Service
public class CommonInfoPushBo2GwPrePush implements Converter<CommonInfoPushBo,CommonPrePushGwBo> {
    @Override
    public CommonPrePushGwBo convert(CommonInfoPushBo source) {
        CommonPrePushGwBo commonPushGwBo = new CommonPrePushGwBo();
        commonPushGwBo.setBank(source.getAttch(BANK, String.class));
        commonPushGwBo.setObtainTypeEnum(source.getAttch(PRE_OBTAIN_TYPE_ENUM, ObtainTypeEnum.class));
        String resultClass = source.getAttch(RESULTCLASS, String.class);
        try {
            Class <? extends CommonPushInfoResult> aClass = (Class <? extends CommonPushInfoResult>) CommonPushBo2GwBo.class.getClassLoader().loadClass(resultClass);
            commonPushGwBo.setResultClass(aClass);
        } catch (ClassNotFoundException e) {
            throw new CjjServerException(1001, "转换类型错误 不存在需要的类型 或者非完全限定的类型名=" + resultClass, e);
        }
        commonPushGwBo.setTransCodeEnum(source.getAttch(PRE_TRANS_CODE_ENUM, TransCodeEnum.class));
        return commonPushGwBo;
    }
}
