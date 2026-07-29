package cn.caijiajia.channelcore.openapi.filedhandle.hello;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.config.HelloAreaConfig;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 授信申请字段映射
 */
@Service
public class HelloCreditApplyFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CREDIT_APPLY.name();
    }

    @Override
    public String channel() {
        return SystemConstant.HELLO_ROUTENAME;
    }

    @Autowired
    private HelloAreaConfig helloAreaConfig;

    /**
     * 区号转换方法
     * 该方法用于将给定的区号转换为对应的名称
     * 主要用于信用申请处理过程中，对申请人区号的标准化处理
     *
     * @param handleVo 包含申请人信息的处理对象，包括区号信息
     * @return 如果区号存在且在预设的映射中，则返回对应的名称；否则返回空字符串
     */
    public String areaCodeConvert(CreditApplyFieldHandleVo handleVo){
        // 检查传入的区号是否为空，如果为空则直接返回空字符串
        if(StringUtils.isBlank(handleVo.getAreaCode())){
            return StringUtils.EMPTY;
        }
        // 检查区号是否存在于预设的映射中，如果存在则返回对应的名称
        if(helloAreaConfig.getHelloAreaMap().containsKey(handleVo.getAreaCode())){
            return helloAreaConfig.getHelloAreaMap().get(handleVo.getAreaCode()).getName();
        }
        // 如果区号不存在于映射中，返回空字符串
        return StringUtils.EMPTY;
    }

}
