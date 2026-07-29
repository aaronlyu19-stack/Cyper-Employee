package cn.caijiajia.repayfront.service.impl.graycheckmode;

import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 * 置灰校验模式相关服务实现基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/3/13
 */
public class BaseGrayCheckModeService {

    @Autowired
    private ModelMapper modelMapper;

    /**
     * 深拷贝一个新对象,原对象聚合结果时需要
     *
     * @param repayOrderVo
     * @return
     */
    protected RepayOrderVo copy(RepayOrderVo repayOrderVo) {
        RepayOrderVo repayOrderVoNew = new RepayOrderVo();
        modelMapper.map(repayOrderVo, repayOrderVoNew);
        return repayOrderVoNew;
    }
}
