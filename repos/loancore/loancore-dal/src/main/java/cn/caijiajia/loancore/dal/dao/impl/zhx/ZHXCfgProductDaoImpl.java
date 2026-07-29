package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ICfgProductDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgProductDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CfgProductConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXCfgProductMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgProductPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 中禾信产品配置实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXCfgProductDaoImpl extends CommonBaseMapper<ZHXCfgProductMapper, CfgProductPo> implements ICfgProductDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(CfgProductDO cfgProductDO) {
        final CfgProductPo cfgProductPo = CfgProductConvert.INSTANCE.convertCfgProduct(cfgProductDO);
        super.saveOrUpdate(cfgProductPo);
    }

    @Override
    public Optional<CfgProductDO> findByProductCode(String productCode) {
        Condition<CfgProductPo> condition = new Condition<>(CfgProductPo.class);
        condition.and()
                .andEqual(CfgProductPo::getProductCode, productCode)
        ;
        final List<CfgProductPo> cfgProductPoList = baseMapper.findAllByCondition(condition);
        final CfgProductPo cfgProductPo = super.findFirst(cfgProductPoList);
        return Optional.ofNullable(CfgProductConvert.INSTANCE.convertCfgProductDomain(cfgProductPo));
    }
}
