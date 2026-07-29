package cn.caijiajia.channelcore.openapi.filedhandle.msxj;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.QueryCardFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.constant.msxj.MsxjBankCode;
import org.springframework.stereotype.Service;

/**
 * 卡字段处理
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class MsxjQueryCardFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.QUERY_CARD.name();
    }

    @Override
    public String channel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }

    /**
     * 根据传入的处理vo对象，转换银行代码。
     *
     * @param handleVo 查询卡字段处理vo对象，包含需要转换的银行代码。
     * @return 返回转换后的银行代码字符串，如果找不到匹配的银行代码则返回null。
     */
    public String bankCodeConvert(QueryCardFieldHandleVo handleVo){
        // 遍历MsxjBankCode枚举中的所有银行代码
        for (MsxjBankCode msxjBankCode : MsxjBankCode.values()) {
            // 检查当前枚举项的name是否与传入的银行代码匹配
            if(msxjBankCode.name().equals(handleVo.getBankCode())){
                // 如果匹配，则返回当前枚举项的code值
                return msxjBankCode.getCode();
            }
        }
        // 如果遍历完成后没有找到匹配的银行代码，则返回null
        return null;
    }

}
