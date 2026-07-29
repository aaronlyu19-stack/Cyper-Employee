package cn.caijiajia.channelcore.openapi.filedhandle.ksjq;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.filedhandle.ksqb.KsqbCreditApplyFieldHandleServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 小赢快贷授信申请字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class KsjqCreditApplyFieldHandleServiceImpl extends KsqbCreditApplyFieldHandleServiceImpl {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CREDIT_APPLY.name();
    }

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }
}
