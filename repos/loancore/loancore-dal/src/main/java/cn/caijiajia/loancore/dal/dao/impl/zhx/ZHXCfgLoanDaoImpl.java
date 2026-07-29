package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ICfgLoanDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgLoanDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CfgLoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXCfgLoanMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgLoanPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 中禾信账务配置实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXCfgLoanDaoImpl extends CommonBaseMapper<ZHXCfgLoanMapper, CfgLoanPo> implements ICfgLoanDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(CfgLoanDO cfgLoanDO) {
        final CfgLoanPo cfgLoanPo = CfgLoanConvert.INSTANCE.convertCfgLoan(cfgLoanDO);
        super.saveOrUpdate(cfgLoanPo);
    }

    @Override
    public Optional<CfgLoanDO> findByProductCodeAndAssetIdAndChannel(String productCode, String assetId, String channel) {
        Condition<CfgLoanPo> condition = new Condition<>(CfgLoanPo.class);
        condition.and()
                .andEqual(CfgLoanPo::getProductCode, productCode)
                .andEqual(CfgLoanPo::getAssetId, assetId)
                .andEqual(CfgLoanPo::getChannel, channel)
        ;
        final List<CfgLoanPo> cfgLoanPoList = baseMapper.findAllByCondition(condition);
        final CfgLoanPo cfgLoanPo = super.findFirst(cfgLoanPoList);
        return Optional.ofNullable(CfgLoanConvert.INSTANCE.convertCfgLoanDomain(cfgLoanPo));
    }
}
