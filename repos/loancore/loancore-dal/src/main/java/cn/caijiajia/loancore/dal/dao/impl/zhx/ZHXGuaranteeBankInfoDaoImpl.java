package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.type.GuaranteeModelEnum;
import cn.caijiajia.loancore.dal.dao.IGuaranteeBankInfoDao;
import cn.caijiajia.loancore.dal.dao.domain.GuaranteeBankInfoDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.GuaranteeBankInfoConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXGuaranteeBankInfoMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.GuaranteeBankInfoPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 中禾信合作资方信息数据访问层实现
 *
 * @author zfl
 * @date 2025/5/14 11:43
 */
@Component
public class ZHXGuaranteeBankInfoDaoImpl extends CommonBaseMapper<ZHXGuaranteeBankInfoMapper, GuaranteeBankInfoPo> implements IGuaranteeBankInfoDao {

    @Autowired
    private ZHXGuaranteeBankInfoMapper mapper;

    @Override
    public void save(GuaranteeBankInfoDO bankInfoDO) {
        if (Objects.isNull(bankInfoDO)) {
            return;
        }
        GuaranteeBankInfoPo guaranteeBankInfoPo = GuaranteeBankInfoConvert.INSTANCE.convertGuaranteeBankInfo(bankInfoDO);
        saveOrUpdate(guaranteeBankInfoPo);
    }

    @Override
    public void saveAll(List<GuaranteeBankInfoDO> bankInfoDOs) {
        saveOrUpdate(GuaranteeBankInfoConvert.INSTANCE.convertGuaranteeBankInfoPos(bankInfoDOs));
    }

    @Override
    public GuaranteeBankInfoDO findGuaranteeBankInfo(String bank, String assetId, GuaranteeModelEnum guaranteeModel) {
        Condition<GuaranteeBankInfoPo> condition = new Condition<>(GuaranteeBankInfoPo.class);
        condition.and().andEqual(GuaranteeBankInfoPo::getBank, bank)
                .andEqual(GuaranteeBankInfoPo::getAssetId, assetId)
                .andEqual(GuaranteeBankInfoPo::getGuaranteeModel, guaranteeModel.name());
        GuaranteeBankInfoPo po = mapper.findOne(condition);
        return GuaranteeBankInfoConvert.INSTANCE.convertGuaranteeBankInfo(po);
    }

    @Override
    public List<GuaranteeBankInfoDO> findGuaranteeBankInfoList(String bank, String assetId) {
        Condition<GuaranteeBankInfoPo> condition = new Condition<>(GuaranteeBankInfoPo.class);
        condition.and().andEqual(GuaranteeBankInfoPo::getBank, bank)
                .andEqual(GuaranteeBankInfoPo::getAssetId, assetId);
        List<GuaranteeBankInfoPo> guaranteeBankInfoPos = mapper.findAllByCondition(condition);
        return GuaranteeBankInfoConvert.INSTANCE.convertGuaranteeBankInfoDos(guaranteeBankInfoPos);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
